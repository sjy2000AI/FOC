package com.ruoyi.system.rabbitmq;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqMailConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import com.rabbitmq.client.Channel;
import com.ruoyi.common.log.service.AsyncLogService;
import com.ruoyi.system.api.domain.StandardMail;
import com.ruoyi.system.api.domain.SysDeadQueueLog;
import com.ruoyi.system.service.ISendMailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.rabbitmq
 * @ClassName: MailConsumer
 * @Description: 发送邮件消费者
 * @Author: yangmingrui
 * @CreateAt: 2025-04-23 21:14
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-23 21:14
 * @Comments: 发送邮件消费者
 * @version: V1.0
 */
@Component
@Slf4j
public class MailConsumer {

    /**
     * 重试次数
     */
    private static final int MAX_RETRIES = 3;
    /**
     * 重试间隔(秒)
     */
    private static final long RETRY_INTERVAL = 5;
    private final AsyncLogService asyncLogService;
    private final ISendMailService sendMailService;


    @Autowired
    public MailConsumer(AsyncLogService asyncLogService,
                        ISendMailService sendMailService) {
        this.asyncLogService = asyncLogService;
        this.sendMailService = sendMailService;
    }

    /**
     * @MethodName: sendMail
     * @Description: 发送邮件
     * @Author: yangmingrui
     * @Date: 2025/4/23 21:19
     * @param: message
     * @param: channel
     */
    @RabbitListener(queues = RabbitmqMailConfig.QUEUE_NAME_SEND_MAIL)
    public void sendMail(Message message, Channel channel) throws IOException {
        log.info("消费者已收到发送邮件的消息");
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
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
                    JSONObject jsonObject = JSONUtil.parseObj(msgData, JSONConfig.create().setIgnoreCase(true));
                    StandardMail mail = JSONUtil.toBean(jsonObject, StandardMail.class);
                    success = sendMailService.sendMail(mail);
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
                log.info("发送邮件成功!");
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
                log.error("发送邮件失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("发送邮件失败, 异常信息：", e);
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    /**
     * @MethodName: deadStacProc
     * @Description: 死信队列处理
     * @Author: guof
     * @Date: 2024年4月21日14:41:12
     * @param: message
     * @param: channel
     */
    @RabbitListener(queues = RabbitmqMailConfig.DEAD_QUEUE_NAME_SEND_MAIL)
    public void deadSendMail(Message message, Channel channel) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("死信队列收到发送邮件数据：{}", body);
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
            sysDeadQueueLog.setServiceDesc("发送邮件");
            sysDeadQueueLog.setExchangeName(RabbitmqMailConfig.EXCHANGE_NAME);
            sysDeadQueueLog.setQueueName(RabbitmqMailConfig.QUEUE_NAME_SEND_MAIL);
            sysDeadQueueLog.setRoutingKey(RabbitmqMailConfig.ROUTING_KEY_SEND_MAIL);
            sysDeadQueueLog.setCreateTime(new Date());
            asyncLogService.saveDeadQueueLog(sysDeadQueueLog);
            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            log.error("死信队列收到发送邮件数据处理失败, 参数信息：{}，异常信息：{}", body, e.toString());
        }
    }

}
