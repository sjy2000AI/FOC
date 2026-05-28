package cn.wilmar.acrc.rabbitmq;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.service.IStacCreditInvoiceVoucherService;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.common.rabbitmq.config.RabbitmqOaBroadcastConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.flowable.api.domain.oa.FlowTaskResult;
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
 * @ClassName: CreditInvoiceAccountConsumer
 * @Description: 红字发票特殊流程记账处理
 * @Author: yangmingrui
 * @CreateAt: 2025-12-07 17:18
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-12-07 17:18
 * @Comments: 红字发票特殊流程记账处理
 * @version: V1.0
 */
@Component
@Slf4j
public class CreditInvoiceAccountConsumer {

    // 日志服务
    private final AsyncLogService asyncLogService;

    private final IStacCreditInvoiceVoucherService stacCreditInvoiceVoucherService;

    @Autowired
    public CreditInvoiceAccountConsumer(AsyncLogService asyncLogService,
                                        IStacCreditInvoiceVoucherService stacCreditInvoiceVoucherService) {
        this.asyncLogService = asyncLogService;
        this.stacCreditInvoiceVoucherService = stacCreditInvoiceVoucherService;
    }

    /**
     * 重试次数
     */
    private static final int MAX_RETRIES = 3;
    /**
     * 重试间隔(秒)
     */
    private static final long RETRY_INTERVAL = 5;

    /**
     * @MethodName: handleCreditInvoiceAccountVoucher
     * @Description: 红字发票特殊流程记账处理
     * @Author: yangmingrui
     * @Date: 2025/12/7 17:27
     * @param: message
     * @param: channel
     */
    @RabbitListener(queues = RabbitmqOaBroadcastConfig.DEAD_QUEUE_CREDIT_INVOICE_ACCOUNT)
    public void handleCreditInvoiceAccountVoucher(Message message, Channel channel) throws IOException {
        //使用死信队列实现延迟队列的效果，该队列TTL设置为1分钟，1分钟后超时进入私信队列，再进行业务逻辑处理
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        log.info("消费者延迟队列已收到红字发票特殊流程记账处理消息!" + body);

        SysDeadQueueLog sysDeadQueueLog = new SysDeadQueueLog();
        sysDeadQueueLog.setMessageEntity(body);
        sysDeadQueueLog.setServiceDesc("红字发票特殊流程记账");
        sysDeadQueueLog.setExchangeName(RabbitmqOaBroadcastConfig.EXCHANGE_NAME);
        sysDeadQueueLog.setQueueName(RabbitmqOaBroadcastConfig.QUEUE_NAME_CREDIT_INVOICE_ACCOUNT);
        sysDeadQueueLog.setRoutingKey(RabbitmqOaBroadcastConfig.ROUTING_KEY_CREDIT_INVOICE_ACCOUNT);
        sysDeadQueueLog.setCreateTime(new Date());

        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            //转化消息
            RabbitmqMessageEntity<?> messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            JSONObject jsonObject = JSONUtil.parseObj(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
            FlowTaskResult flowTaskResult = JSONUtil.toBean(jsonObject, FlowTaskResult.class);
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                if (ObjectUtil.isNotEmpty(flowTaskResult)) {
                    String flowInstanceId = flowTaskResult.getOaRequestId();
                    String businessId = BatchFormUtils.getBusIdByInstId(flowInstanceId);
                    if (StringUtils.isNotEmpty(businessId)) {
                        // 红字发票特殊流程记账逻辑：不需要考虑转换和推送结果，后续都会结束等待节点
                        success = stacCreditInvoiceVoucherService.handleStacCreditInvoiceVoucher(businessId);
                    }
                }

                if (!success) {
                    log.error("第{}次消费失败{}",
                            retryCount,
                            ((retryCount < 3) ? ("," + RETRY_INTERVAL + "s后重试") : (",进入死信队列")));
                    Thread.sleep(RETRY_INTERVAL * 1000);
                }
            }
            if (success) {
                log.info("红字发票特殊流程记账处理成功!");
            } else {
                log.error("红字发票特殊流程记账处理失败, 参数信息：{}", body);
                //处理失败，记录到日志表
                asyncLogService.saveDeadQueueLog(sysDeadQueueLog);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("红字发票特殊流程记账处理出现异常, 参数信息：{}，异常信息：{}", body, e.toString());
            //处理失败，记录到日志表
            sysDeadQueueLog.setErrorMsg(StringUtils.substring(e.toString(), 0, 2000));
            asyncLogService.saveDeadQueueLog(sysDeadQueueLog);
        } finally {
            //消息确认
            channel.basicAck(deliveryTag, false);
        }
    }

}
