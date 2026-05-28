package cn.wilmar.flowable.rabbitmq;

import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqOaBroadcastConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.flowable.api.domain.oa.FlowTaskResult;
import cn.wilmar.flowable.service.IFlowNotificationService;
import com.rabbitmq.client.Channel;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.log.service.AsyncLogService;
import com.ruoyi.system.api.domain.SysDeadQueueLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * @author zhouming
 * @version 1.0
 * @description  OA广播消息通知的消费者
 * @date 2024年5月22日 16:49
 */
@Component
@Slf4j
public class WxNotificationConsumer {

    private final IFlowNotificationService flowNotificationService;

    private final AsyncLogService asyncLogService;

    private static final int MAX_RETRIES = 6;

    /**
     * 重试间隔(秒)
     */
    private static final long RETRY_INTERVAL = 10;

    @Autowired
    public WxNotificationConsumer(IFlowNotificationService flowNotificationService, AsyncLogService asyncLogService) {
        this.flowNotificationService = flowNotificationService;
        this.asyncLogService = asyncLogService;
    }

    @RabbitListener(queues = RabbitmqOaBroadcastConfig.QUEUE_NAME_WX_NOTIFICATION)
    public void wxNotification(Message message, Channel channel) throws IOException {
        log.info("消费者已收到企业微信通知的消息");
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            RabbitmqMessageEntity<?> messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            //create新的JSONConfig，设置不区分大小写
            JSONObject jsonObj = JSONUtil.parseObj(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
            FlowTaskResult flowTaskResult = JSONUtil.toBean(jsonObj, FlowTaskResult.class);
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                if (null != flowTaskResult) {
                    try {
                        boolean result = flowNotificationService.sendMessage(flowTaskResult);
                        if (result) {
                            success = true;
                        }
                    }catch (ServiceException e){
                        log.error("消费OA推送的通知数据失败, {}", e.getMessage());
                    }
                }

                // 如果失败则重试
                if (!success) {
                    log.error("第{}次消费失败{}",
                            retryCount,
                            ((retryCount < MAX_RETRIES) ? ("," + RETRY_INTERVAL + "s后重试") : (",进入死信队列")));
                    Thread.sleep(RETRY_INTERVAL * 1000);
                }
            }

            if (success) {
                /*
                 * 确认消息，参数说明：
                 * long deliveryTag：唯一标识 ID。
                 * boolean multiple：是否批处理，当该参数为 true 时，
                 * 则可以一次性确认 deliveryTag 小于等于传入值的所有消息。
                 */
                channel.basicAck(deliveryTag, false);
                log.info("企业微信通知成功!");
            } else {
                /*
                 * 试多次之后仍失败，进入死信队列
                 * 消息应答方式：
                 * basicAck用于肯定确认，RabbitMQ已经知道该消息并且成功地处理消息，可以将其丢弃了;
                 * basicNack用于否定确认;
                 * basicReject用于否定确认，与channel.basicNack相比少一个参数，不处理该消息了直接拒绝，可以将其丢弃了;
                 * 第二个参数Multiple：
                 * true代表批量应答channel上未应答的消息，比如说channel上有传送tag的消息5,6,7,8，当前tag是8，那么此时5-8的这些还未应答的消息都会被确认收到消息应答
                 * false同上面相比，只会应答tag=8的消息，5,6,7这3个消息依然会不被确认收到消息应答
                 */
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("企业微信通知失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("企业微信通知出现异常, 参数信息：{}，异常信息：{}", body, e.getMessage());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    /**
     * 死信队列
     *
     * @param message
     * @param channel
     * @return: void
     * @author: zhanliangliang
     * @time: 2024/4/17 14:37
     */
    @RabbitListener(queues = RabbitmqOaBroadcastConfig.DEAD_QUEUE_WX_NOTIFICATION)
    public void deadWxNotification(Message message, Channel channel) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("死信队列收到消费者已收到企业微信通知的消息：{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();

        try {
            /*
             * 消息应答方式：
             * channel.basicAck 用于肯定确认，RabbitMQ已经知道该消息并且成功地处理消息，可以将其丢弃了;
             * channel.basicNack 用于否定确认;
             * channel.basicReject 用于否定确认，与channel.basicNack相比少一个参数，不处理该消息了直接拒绝，可以将其丢弃了;
             */
            //进入死信队列时，保存到数据库后续手工干预
            SysDeadQueueLog sysDeadQueueLog = new SysDeadQueueLog();
            sysDeadQueueLog.setMessageEntity(body);
            sysDeadQueueLog.setServiceDesc("企业微信通知");
            sysDeadQueueLog.setExchangeName(RabbitmqOaBroadcastConfig.EXCHANGE_NAME);
            sysDeadQueueLog.setQueueName(RabbitmqOaBroadcastConfig.QUEUE_NAME_WX_NOTIFICATION);
            sysDeadQueueLog.setRoutingKey(RabbitmqOaBroadcastConfig.ROUTING_KEY_WX_NOTIFICATION);sysDeadQueueLog.setCreateTime(new Date());
            asyncLogService.saveDeadQueueLog(sysDeadQueueLog);
            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            log.error("死信队列收到企业微信通知的消息后，处理出现异常！参数信息：{}，异常信息：{}", body, e.getMessage());
        }
    }

}
