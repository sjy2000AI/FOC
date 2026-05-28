package cn.wilmar.invoice.rabbitmq;

import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.service.IStacCreditInvoiceService;
import cn.wilmar.common.rabbitmq.config.RedConfirmOrderReqCallbackConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.invoice.dto.RedConfirmOrderReqCallback;
import cn.wilmar.invoice.dto.base.Result;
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

/**
 * 凭证业务数据消费者
 */
@Slf4j
@Component
public class RedConfirmOrderReqCallbackConsumer {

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
    /**
     * 红字发票特殊流程业务服务类
     */
    private final IStacCreditInvoiceService stacCreditInvoiceService;


    @Autowired
    public RedConfirmOrderReqCallbackConsumer(AsyncLogService asyncLogService, IStacCreditInvoiceService stacCreditInvoiceService) {
        this.asyncLogService = asyncLogService;
        this.stacCreditInvoiceService = stacCreditInvoiceService;
    }

    /**
     * 接收凭证业务单据数据
     *
     * @param message
     * @param channel
     */
    @RabbitListener(queues = RedConfirmOrderReqCallbackConfig.QUEUE_NAME)
    public void listen(Message message, Channel channel) throws Exception {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("YL10032-红字确认单操作结果反馈队列收到数据{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            RabbitmqMessageEntity<?> messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            JSONObject jsonObject = JSONUtil.parseObj(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
            Result<RedConfirmOrderReqCallback> callback = JSONUtil.toBean(jsonObject, Result.class);
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                // 业务逻辑
                success = stacCreditInvoiceService.handleApplyRedInvoiceResult(callback);
                // 如果失败则重试
                if (!success) {
                    log.error("YL10032-红字确认单操作结果反馈队列第{}次消费失败{}",
                            retryCount,
                            ((retryCount < 3) ? ("," + RETRY_INTERVAL + "s后重试") : (",进入死信队列")));
                    Thread.sleep(RETRY_INTERVAL * 1000);
                }
            }

            if (success) {
                channel.basicAck(deliveryTag, false);
                log.info("保存YL10032-红字确认单操作结果反馈成功!");
            } else {
                //试多次之后仍失败，进入死信队列
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("保存YL10032-红字确认单操作结果反馈失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("保存YL10032-红字确认单操作结果反馈出现异常，{}", e.getMessage());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = RedConfirmOrderReqCallbackConfig.DEAD_QUEUE_NAME)
    public void deadListen(Message message, Channel channel) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("YL10032-红字确认单操作结果反馈死信队列消息：{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            RabbitmqMessageEntity<?> messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            SysDeadQueueLog sysDeadQueueLog = new SysDeadQueueLog();
            sysDeadQueueLog.setMessageEntity(body);
            sysDeadQueueLog.setServiceDesc("YL10032-红字确认单操作结果反馈队列");
            sysDeadQueueLog.setExchangeName(RedConfirmOrderReqCallbackConfig.EXCHANGE_NAME);
            sysDeadQueueLog.setRoutingKey(messageEntity.getRoutingKey());
            sysDeadQueueLog.setCreateTime(new Date());
            asyncLogService.saveDeadQueueLog(sysDeadQueueLog);

            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            log.error("YL10032-红字确认单操作结果反馈死信队列处理异常：{}", e.getMessage());
        }
    }
}
