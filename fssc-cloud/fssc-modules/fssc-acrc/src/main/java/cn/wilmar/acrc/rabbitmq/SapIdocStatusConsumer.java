package cn.wilmar.acrc.rabbitmq;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.factory.SapIdocStatusOperator;
import cn.wilmar.acrc.factory.SapIdocStatusOperatorFactory;
import cn.wilmar.common.rabbitmq.config.RabbitmqSapIdocStatusConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import com.rabbitmq.client.Channel;
import com.ruoyi.common.log.service.AsyncLogService;
import com.ruoyi.system.api.domain.SapIdocStatusData;
import com.ruoyi.system.api.domain.SysDeadQueueLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: SAP IDOC状态返回
 * @date 2024/3/24 14:42
 */
@Slf4j
@Component
public class SapIdocStatusConsumer {

    private final AsyncLogService asyncLogService;
    /**
     * 重试次数
     */
    private static final int MAX_RETRIES = 3;
    /**
     * 重试间隔(秒)
     */
    private static final long RETRY_INTERVAL = 5;

    @Autowired
    public SapIdocStatusConsumer(AsyncLogService asyncLogService) {
        this.asyncLogService = asyncLogService;
    }

    @RabbitListener(queues = RabbitmqSapIdocStatusConfig.QUEUE_NAME)
    public void consumeSapIdocStatus(Message message, Channel channel) throws IOException {
        log.info("SAP IDOC状态队列收到消息!");
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            // 消费失败并且重试次数<=重试上限次数
            RabbitmqMessageEntity<?> messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            String serviceName = messageEntity.getServiceName();
            JSONArray jsonArray = JSONUtil.parseArray(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
            List<SapIdocStatusData> sapIdocStatusList = JSONUtil.toList(jsonArray, SapIdocStatusData.class);
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                if (CollUtil.isNotEmpty(sapIdocStatusList)) {
                    SapIdocStatusOperator operator = SapIdocStatusOperatorFactory
                            .getOperation(serviceName)
                            .orElseThrow(() -> new IllegalArgumentException("Invalid service name"));
                    success = operator.handleIdocStatus(sapIdocStatusList);
                }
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
                log.info("更新SAP IDOC返回状态成功!");
            } else {
                /*
                 * 试多次之后仍失败，进入死信队列
                 * 消息应答方式：
                 * basicAck用于肯定确认，RabbitMQ已经知道该消息并且成功地处理消息,可以将其丢弃了;
                 * basicNack用于否定确认;
                 * basicReject用于否定确认，与channel.basicNack相比少一个参数，不处理该消息了直接拒绝，可以将其丢弃了;
                 * 第二个参数Multiple：
                 * true代表批量应答channel上未应答的消息，比如说channel上有传送tag的消息5,6,7,8，当前tag是8，那么此时5-8的这些还未应答的消息都会被确认收到消息应答
                 * false同上面相比，只会应答tag=8的消息，5,6,7这3个消息依然会不被确认收到消息应答
                 */
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("更新SAP IDOC返回状态失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("更新SAP IDOC返回状态失败, 异常信息：{}", e.getMessage());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = RabbitmqSapIdocStatusConfig.DEAD_QUEUE_NAME)
    public void deadSapIdocStatus(Message message, Channel channel) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("SAP IDOC状态返回死信队列收到消息：{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            /*
             * 消息应答方式：
             * channel.basicAck 用于肯定确认，RabbitMQ已经知道该消息并且成功地处理消息，可以将其丢弃了;
             * channel.basicNack 用于否定确认;
             * channel.basicReject 用于否定确认，与channel.basicNack相比少一个参数，不处理该消息了直接拒绝，可以将其丢弃了;
             */
            SysDeadQueueLog sysDeadQueueLog = new SysDeadQueueLog();
            sysDeadQueueLog.setMessageEntity(body);
            sysDeadQueueLog.setServiceDesc("SAP IDOC状态返回队列");
            sysDeadQueueLog.setExchangeName(RabbitmqSapIdocStatusConfig.EXCHANGE_NAME);
            sysDeadQueueLog.setQueueName(RabbitmqSapIdocStatusConfig.QUEUE_NAME);
            sysDeadQueueLog.setRoutingKey(RabbitmqSapIdocStatusConfig.ROUTING_KEY);
            sysDeadQueueLog.setCreateTime(new Date());

            asyncLogService.saveDeadQueueLog(sysDeadQueueLog);
            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            log.error("SAP IDOC状态返回死信队列处理异常：{}", e.getMessage());
        }
    }
}
