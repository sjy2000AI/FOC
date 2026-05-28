package cn.wilmar.flowable.rabbitmq;


import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqNotifyFocConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.flowable.api.domain.oa.FlowTaskResult;
import cn.wilmar.flowable.service.IFlowTaskService;
import com.rabbitmq.client.Channel;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.log.service.AsyncLogService;
import com.ruoyi.system.api.domain.SysDeadQueueLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * @author zhouming
 * @version 1.0
 * @description  通知FOC审核的消息消费者
 * @date 2024年5月22日 16:49
 */
@Component
@Slf4j
public class NotifyFocConsumer {

    private final IFlowTaskService flowTaskService;

    private final AsyncLogService logService;

    private static final int MAX_RETRIES = 3;
    /**
     * 重试间隔(秒)
     */
    private static final long RETRY_INTERVAL = 5;

    public NotifyFocConsumer(IFlowTaskService flowTaskService, AsyncLogService logService) {
        this.flowTaskService = flowTaskService;
        this.logService = logService;
    }

    /**
     * 死信队列
     *
     * @param message:
     * @param channel:
     * @author zhouming
     * @date 2024年5月22日 17:06
     */
    @RabbitListener(queues = RabbitmqNotifyFocConfig.DEAD_QUEUE_NAME_NOTIFY_FOC)
    public void notifyFoc(Message message, Channel channel) throws IOException {
        //使用死信队列实现延迟队列的效果，该队列TTL设置为1分钟，1分钟后超时进入私信队列，再进行业务逻辑处理
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        log.info("通知FOC审核延迟队列收到的消息：{}", body);

        SysDeadQueueLog sysDeadQueueLog = new SysDeadQueueLog();
        sysDeadQueueLog.setMessageEntity(body);
        sysDeadQueueLog.setServiceDesc("通知FOC审核延迟队列业务逻辑处理");
        sysDeadQueueLog.setExchangeName(RabbitmqNotifyFocConfig.EXCHANGE_NAME);
        sysDeadQueueLog.setQueueName(RabbitmqNotifyFocConfig.QUEUE_NAME_NOTIFY_FOC);
        sysDeadQueueLog.setRoutingKey(RabbitmqNotifyFocConfig.ROUTING_KEY_NOTIFY_FOC);
        sysDeadQueueLog.setCreateTime(new Date());

        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            RabbitmqMessageEntity<?> messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            //create新的JSONConfig，设置不区分大小写
            JSONObject jsonObj = JSONUtil.parseObj(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
            FlowTaskResult taskResult = JSONUtil.toBean(jsonObj, FlowTaskResult.class);
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                if (ObjectUtil.isNotEmpty(taskResult)) {
                    AjaxResult ajaxResult = flowTaskService.notifyFocApprove(taskResult);
                    if (ajaxResult.isSuccess()) {
                        success = true;
                    }
                }

                // 如果失败则重试
                if (!success) {
                    log.error("第{}次消费失败{}", retryCount,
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
                log.info("通知FOC审核延迟队列处理成功!");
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
                log.error("通知FOC审核延迟队列处理失败, 参数信息：{}", body);
                //处理失败，记录到日志表
                logService.saveDeadQueueLog(sysDeadQueueLog);
            }
        } catch (Exception e) {
            e.printStackTrace();
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("通知FOC审核延迟队列处理出现异常, 参数信息：{}，异常信息：{}", body, e.toString());
            //处理失败，记录到日志表
            logService.saveDeadQueueLog(sysDeadQueueLog);
        } finally {
            channel.basicAck(deliveryTag, false);
        }
    }

}
