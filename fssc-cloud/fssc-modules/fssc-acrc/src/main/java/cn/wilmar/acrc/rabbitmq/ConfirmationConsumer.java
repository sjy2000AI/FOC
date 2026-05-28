package cn.wilmar.acrc.rabbitmq;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.domain.vo.ConfirmationQueryVO;
import cn.wilmar.common.rabbitmq.config.RabbitmqConfirmationConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import com.rabbitmq.client.Channel;
import com.ruoyi.common.log.service.AsyncLogService;
import com.ruoyi.system.api.domain.SysDeadQueueLog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.rabbitmq
 * @ClassName: ConfirmationConsumer
 * @Description: 客户询证流程消费者
 * @Author: yangmingrui
 * @CreateAt: 2025-04-19 15:22
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-19 15:22
 * @Comments: 客户询证流程消费者
 * @version: V1.0
 */
@Slf4j
@Component
public class ConfirmationConsumer {

    /**
     * 重试次数
     */
    private static final int MAX_RETRIES = 3;
    /**
     * 重试间隔(秒)
     */
    private static final long RETRY_INTERVAL = 5;

    private final AsyncLogService asyncLogService;

    @Autowired
    public ConfirmationConsumer(AsyncLogService asyncLogService) {
        this.asyncLogService = asyncLogService;
    }

    /**
     * @MethodName: StartProc
     * @Description: 触发客户询证流程
     * @Author: yangmingrui
     * @Date: 2025/4/19 15:31
     * @param: message
     * @param: channel
     */
    @RabbitListener(queues = RabbitmqConfirmationConfig.QUEUE_NAME_CONFIRMATION)
    public void StartProc(Message message, Channel channel) throws IOException {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("消费者已收到自动触发客户询证流程消息");
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                RabbitmqMessageEntity messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
                Object msgData = messageEntity.getData();
                if (ObjectUtil.isNotEmpty(msgData)) {
                    //create新的JSONConfig，设置不区分大小写
                    String jsonStr = JSONUtil.toJsonStr(msgData, JSONConfig.create().setIgnoreCase(true));
                    ConfirmationQueryVO filter = JSONUtil.toBean(
                            jsonStr, JSONConfig.create().setIgnoreCase(true), ConfirmationQueryVO.class);
                    if (ObjectUtil.isNotEmpty(filter)) {
                        success = true;
                    }
                }

                // 如果失败则重试
                if (!success) {
                    log.error("第{}次消费失败{}",
                            retryCount,
                            ((retryCount < 3) ? ("," + RETRY_INTERVAL + "s后重试") : (",进入死信队列")));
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
                log.info("自动触发客户询证流程成功!");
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
                log.error("自动触发客户询证流程失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("自动触发客户询证流程失败，异常信息：{}", e.toString());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = RabbitmqConfirmationConfig.DEAD_QUEUE_NAME_CONFIRMATION)
    public void handleDeadQueue(Message message, Channel channel) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        log.info("自动发起客户询证流程死信队列收到处理失败消息：{} MessageProperties={}  deliveryTag={}",
                body, message.getMessageProperties(), deliveryTag);
        try {
            /*
             * 消息应答方式：
             * channel.basicAck 用于肯定确认，RabbitMQ已经知道该消息并且成功地处理消息，可以将其丢弃了;
             * channel.basicNack 用于否定确认;
             * channel.basicReject 用于否定确认，与channel.basicNack相比少一个参数，不处理该消息了直接拒绝，可以将其丢弃了;
             */
            if (StringUtils.isNotEmpty(body)) {
                RabbitmqMessageEntity<?> messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
                SysDeadQueueLog sysDeadQueueLog = new SysDeadQueueLog();
                sysDeadQueueLog.setMessageEntity(body);
                sysDeadQueueLog.setServiceDesc("自动发起客户询证流程队列");
                sysDeadQueueLog.setExchangeName(RabbitmqConfirmationConfig.EXCHANGE_NAME);
                sysDeadQueueLog.setQueueName(RabbitmqConfirmationConfig.QUEUE_NAME_CONFIRMATION);
                sysDeadQueueLog.setRoutingKey(messageEntity.getRoutingKey());
                sysDeadQueueLog.setCreateTime(new Date());
                asyncLogService.saveDeadQueueLog(sysDeadQueueLog);
            }
            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            log.error("自动触发客户询证流程死信队列处理异常：{}", e.toString());
        }
    }

}
