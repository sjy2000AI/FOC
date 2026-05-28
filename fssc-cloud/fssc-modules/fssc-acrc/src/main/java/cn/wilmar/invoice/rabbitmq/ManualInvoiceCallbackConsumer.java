package cn.wilmar.invoice.rabbitmq;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.common.rabbitmq.config.ManualInvoiceCallbackConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.invoice.dto.ManualInvoiceCallback;
import cn.wilmar.invoice.factory.CallbackFactory;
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
import java.util.List;

/**
 * 凭证业务数据消费者
 */
@Slf4j
@Component
public class ManualInvoiceCallbackConsumer {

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
     * 回调接口工厂类
     */
    private final CallbackFactory callbackFactory;


    @Autowired
    public ManualInvoiceCallbackConsumer(AsyncLogService asyncLogService, CallbackFactory callbackFactory) {
        this.asyncLogService = asyncLogService;
        this.callbackFactory = callbackFactory;
    }

    /**
     * 接收凭证业务单据数据
     *
     * @param message
     * @param channel
     */
    @RabbitListener(queues = ManualInvoiceCallbackConfig.QUEUE_NAME)
    public void listen(Message message, Channel channel) throws Exception {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("是否人工开票反馈队列收到数据{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            RabbitmqMessageEntity<?> messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            JSONConfig ignoreCase = JSONConfig.create().setIgnoreCase(true);
            JSONObject jsonObject = JSONUtil.parseObj(messageEntity.getData(), ignoreCase);
            JSONArray jsonArray = jsonObject.getJSONArray("billList");
            // 重新用忽略大小写配置解析数组，确保驼峰字段能匹配全小写 key
            JSONArray jsonArrayCI = JSONUtil.parseArray(jsonArray.toString(), ignoreCase);
            List<ManualInvoiceCallback.BillInfo> billList = jsonArrayCI.toList(ManualInvoiceCallback.BillInfo.class);

            ManualInvoiceCallback callback = new ManualInvoiceCallback();
            callback.setBillList(billList);
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                // 业务逻辑
                success = callbackFactory.getCallback(billList.getFirst().getSourceOrderNos()).handleManualInvoiceCallback(callback);
                // 如果失败则重试
                if (!success) {
                    log.error("是否人工开票反馈队列第{}次消费失败{}",
                            retryCount,
                            ((retryCount < 3) ? ("," + RETRY_INTERVAL + "s后重试") : (",进入死信队列")));
                    Thread.sleep(RETRY_INTERVAL * 1000);
                }
            }

            if (success) {
                channel.basicAck(deliveryTag, false);
                log.info("保存是否人工开票反馈成功!");
            } else {
                //试多次之后仍失败，进入死信队列
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("保存是否人工开票反馈失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("保存是否人工开票反馈出现异常，{}", e.getMessage());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = ManualInvoiceCallbackConfig.DEAD_QUEUE_NAME)
    public void deadListen(Message message, Channel channel) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("是否人工开票反馈死信队列消息：{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            RabbitmqMessageEntity<?> messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            SysDeadQueueLog sysDeadQueueLog = new SysDeadQueueLog();
            sysDeadQueueLog.setMessageEntity(body);
            sysDeadQueueLog.setServiceDesc("是否人工开票反馈队列");
            sysDeadQueueLog.setExchangeName(ManualInvoiceCallbackConfig.EXCHANGE_NAME);
            sysDeadQueueLog.setRoutingKey(messageEntity.getRoutingKey());
            sysDeadQueueLog.setCreateTime(new Date());
            asyncLogService.saveDeadQueueLog(sysDeadQueueLog);

            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            log.error("是否人工开票反馈死信队列处理异常：{}", e.getMessage());
        }
    }
}
