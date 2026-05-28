package cn.wilmar.voucher.rabbitmq;

import cn.hutool.json.JSONUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqVoucherHandleFailNotifyConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.voucher.domain.VoucherDataInfo;
import cn.wilmar.voucher.service.IVoucherHandleFailNotifyService;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.rabbitmq.client.Channel;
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
import java.util.Objects;

/**
 * 凭证业务数据消费者
 */
@Slf4j
@Component
public class VoucherHandleFailNotifyConsumer {
    /**
     * 凭证处理失败通知服务
     */
    private final IVoucherHandleFailNotifyService voucherHandleFailNotifyService;
    /**
     * 重试次数
     */
    private static final int MAX_RETRIES = 3;
    /**
     * 重试间隔(秒)
     */
    private static final long RETRY_INTERVAL = 5;
    /**
     * 异步调用日志服务
     */
    private final AsyncLogService asyncLogService;

    @Autowired
    public VoucherHandleFailNotifyConsumer(IVoucherHandleFailNotifyService voucherHandleFailNotifyService, AsyncLogService asyncLogService) {
        this.voucherHandleFailNotifyService = voucherHandleFailNotifyService;
        this.asyncLogService = asyncLogService;
    }

    /**
     * 消费凭证业务数据失败邮件通知消息
     */
    @RabbitListener(queues = RabbitmqVoucherHandleFailNotifyConfig.QUEUE_NAME_VOUCHER_HANDLE_FAIL_MAIL_NOTIFY)
    public void handleFailMailNotify(Message message, Channel channel) throws Exception {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("凭证处理失败邮件通知队列收到数据{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            RabbitmqMessageEntity<VoucherDataInfo> messageEntity = JSON.parseObject(
                    body,
                    new TypeReference<>() {
                    }
            );
            VoucherDataInfo voucherDataInfo = messageEntity.getData();
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                if (Objects.nonNull(voucherDataInfo)) {
                    success = voucherHandleFailNotifyService.mailNotify(voucherDataInfo);
                }
                // 如果失败则重试
                if (!success) {
                    log.error("凭证处理失败邮件通知队列第{}次消费失败{}",
                            retryCount,
                            ((retryCount < 3) ? ("," + RETRY_INTERVAL + "s后重试") : (",进入死信队列")));
                    Thread.sleep(RETRY_INTERVAL * 1000);
                }
            }
            if (success) {
                channel.basicAck(deliveryTag, false);
                log.info("凭证处理失败邮件通知成功!");
            } else {
                //试多次之后仍失败，进入死信队列
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("凭证处理失败邮件通知失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            log.error("凭证处理失败邮件通知出现异常，{}", e.getMessage());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }


    /**
     * 消费凭证业务数据失败企微通知消息
     */
    @RabbitListener(queues = RabbitmqVoucherHandleFailNotifyConfig.QUEUE_NAME_VOUCHER_HANDLE_FAIL_WX_NOTIFY)
    public void handleFailWxNotify(Message message, Channel channel) throws Exception {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("凭证处理失败企微通知队列收到数据{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            RabbitmqMessageEntity<VoucherDataInfo> messageEntity = JSON.parseObject(
                    body,
                    new TypeReference<>() {
                    }
            );
            VoucherDataInfo voucherDataInfo = messageEntity.getData();
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                if (Objects.nonNull(voucherDataInfo)) {
                    success = voucherHandleFailNotifyService.wxNotify(voucherDataInfo);
                }
                // 如果失败则重试
                if (!success) {
                    log.error("凭证处理失败企微通知队列第{}次消费失败{}",
                            retryCount,
                            ((retryCount < 3) ? ("," + RETRY_INTERVAL + "s后重试") : (",进入死信队列")));
                    Thread.sleep(RETRY_INTERVAL * 1000);
                }
            }
            if (success) {
                channel.basicAck(deliveryTag, false);
                log.info("处理凭证处理失败企微通知成功!");
            } else {
                //试多次之后仍失败，进入死信队列
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("处理凭证处理失败企微通知失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            log.error("处理凭证处理失败企微通知出现异常，{}", e.getMessage());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }


    /**
     * 消费凭证业务数据失败短信消息
     */
    @RabbitListener(queues = RabbitmqVoucherHandleFailNotifyConfig.QUEUE_NAME_VOUCHER_HANDLE_FAIL_MSG_NOTIFY)
    public void handleFailMsgNotify(Message message, Channel channel) throws Exception {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("凭证处理失败短信通知队列收到数据{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            RabbitmqMessageEntity<VoucherDataInfo> messageEntity = JSON.parseObject(
                    body,
                    new TypeReference<>() {
                    }
            );
            VoucherDataInfo voucherDataInfo = messageEntity.getData();
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                if (Objects.nonNull(voucherDataInfo)) {
                    success = voucherHandleFailNotifyService.msgNotify(voucherDataInfo);
                }
                // 如果失败则重试
                if (!success) {
                    log.error("凭证处理失败短信通知队列第{}次消费失败{}",
                            retryCount,
                            ((retryCount < 3) ? ("," + RETRY_INTERVAL + "s后重试") : (",进入死信队列")));
                    Thread.sleep(RETRY_INTERVAL * 1000);
                }
            }
            if (success) {
                channel.basicAck(deliveryTag, false);
                log.info("处理凭证处理失败短信通知成功!");
            } else {
                //试多次之后仍失败，进入死信队列
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("处理凭证处理失败短信通知失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            log.error("处理凭证处理失败短信通知出现异常，{}", e.getMessage());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = RabbitmqVoucherHandleFailNotifyConfig.DEAD_QUEUE_NAME)
    public void listenDeadQueue(Message message, Channel channel) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("凭证处理失败通知死信队列消息：{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            RabbitmqMessageEntity messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            SysDeadQueueLog sysDeadQueueLog = new SysDeadQueueLog();
            sysDeadQueueLog.setMessageEntity(body);
            sysDeadQueueLog.setServiceDesc("凭证处理失败通知死信队列");
            sysDeadQueueLog.setExchangeName(RabbitmqVoucherHandleFailNotifyConfig.EXCHANGE_NAME);
            sysDeadQueueLog.setRoutingKey(messageEntity.getRoutingKey());
            sysDeadQueueLog.setCreateTime(new Date());
            asyncLogService.saveDeadQueueLog(sysDeadQueueLog);

            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            log.error("凭证处理失败通知死信队列处理异常：{}", e.getMessage());
        }
    }
}
