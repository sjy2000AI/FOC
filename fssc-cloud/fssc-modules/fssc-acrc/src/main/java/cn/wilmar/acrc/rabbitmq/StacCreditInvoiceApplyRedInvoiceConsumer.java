package cn.wilmar.acrc.rabbitmq;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.service.IHandleStacCreditInvoiceToInvoicePlateService;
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
 * @Description: 红字特殊流程等待节点-申请红字确认单 
 * @Author: xinpu
 * @Date: 2025-12-07 17:47
 * @Version: v1.0
 **/
@Component
@Slf4j
public class StacCreditInvoiceApplyRedInvoiceConsumer {
    // 日志服务
    private final AsyncLogService asyncLogService;
    private final IHandleStacCreditInvoiceToInvoicePlateService handleService;
    
    // 重试次数
    private static final int MAX_RETRIES = 3;
    // 重试间隔(秒)
    private static final long RETRY_INTERVAL = 5;

    @Autowired
    public StacCreditInvoiceApplyRedInvoiceConsumer(AsyncLogService asyncLogService,
                                                    IHandleStacCreditInvoiceToInvoicePlateService handleService) {
        this.asyncLogService = asyncLogService;
        this.handleService = handleService;
    }

    @RabbitListener(queues = RabbitmqOaBroadcastConfig.DEAD_QUEUE_APPLY_RED_INVOICE)
    public void handleApplyRedInvoice(Message message, Channel channel) throws IOException {
        //使用死信队列实现延迟队列的效果，超时进入死信队列，再进行业务逻辑处理
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        log.info("消费者延迟队列已收到红字特殊流程等待节点-申请红字确认单节点处理消息!" + body);

        SysDeadQueueLog sysDeadQueueLog = new SysDeadQueueLog();
        sysDeadQueueLog.setMessageEntity(body);
        sysDeadQueueLog.setServiceDesc("红字特殊流程申请红字确认单");
        sysDeadQueueLog.setExchangeName(RabbitmqOaBroadcastConfig.EXCHANGE_NAME);
        sysDeadQueueLog.setQueueName(RabbitmqOaBroadcastConfig.QUEUE_NAME_APPLY_RED_INVOICE);
        sysDeadQueueLog.setRoutingKey(RabbitmqOaBroadcastConfig.ROUTING_KEY_APPLY_RED_INVOICE);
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
                        // 等待节点处理逻辑
                        success = handleService.handleApplyRedInvoice(businessId);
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
                log.info("红字特殊流程申请红字确认单处理成功!");
            } else {
                log.error("红字特殊流程申请红字确认单处理失败, 参数信息：{}", body);
                //处理失败，记录到日志表
                asyncLogService.saveDeadQueueLog(sysDeadQueueLog);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("红字特殊流程申请红字确认单出现异常, 参数信息：{}，异常信息：{}", body, e.toString());
            //处理失败，记录到日志表
            sysDeadQueueLog.setErrorMsg(StringUtils.substring(e.toString(), 0, 2000));
            asyncLogService.saveDeadQueueLog(sysDeadQueueLog);
        } finally {
            //消息确认
            channel.basicAck(deliveryTag, false);
        }
    }
}