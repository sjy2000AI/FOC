package cn.wilmar.acrc.rabbitmq;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.service.IHandleStacBillFeeService;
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
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * @Description: 账扣费用最终记账消费类
 * @Author: xinpu
 * @Date: 2026-03-03 9:08
 * @Version: v1.0
 **/
@Component
@Slf4j
public class StacBillFeeFinalAcctConsumer {
    private final AsyncLogService asyncLogService;
    private final IHandleStacBillFeeService handleService;
    // 重试次数
    private static final int MAX_RETRIES = 3;
    // 重试间隔(秒)
    private static final long RETRY_INTERVAL = 5;
    public StacBillFeeFinalAcctConsumer(AsyncLogService asyncLogService,
                                        IHandleStacBillFeeService handleService) {
        this.asyncLogService = asyncLogService;
        this.handleService = handleService;
    }
    
    @RabbitListener(queues = RabbitmqOaBroadcastConfig.DEAD_QUEUE_STAC_BILL_FEE_FINAL_ACCOUNT)
    public void handleBillFeeAcct(Message message, Channel channel) throws IOException {
        //使用死信队列实现延迟队列的效果，超时进入死信队列，再进行业务逻辑处理
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        log.info("消费者延迟队列已收到票折借贷项处理消息!" + body);

        SysDeadQueueLog sysDeadQueueLog = new SysDeadQueueLog();
        sysDeadQueueLog.setMessageEntity(body);
        sysDeadQueueLog.setServiceDesc("账扣费用记账");
        sysDeadQueueLog.setExchangeName(RabbitmqOaBroadcastConfig.EXCHANGE_NAME);
        sysDeadQueueLog.setQueueName(RabbitmqOaBroadcastConfig.QUEUE_NAME_STAC_BILL_FEE_FINAL_ACCOUNT);
        sysDeadQueueLog.setRoutingKey(RabbitmqOaBroadcastConfig.ROUTING_KEY_STAC_BILL_FEE_FINAL_ACCOUNT);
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
                        // 票折借贷项业务处理逻辑：转换并推送借贷项数据，不需要考虑转换和推送结果，后续都会结束等待节点
                        success = handleService.handleMqFinalAcctAndClear(businessId);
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
                log.info("账扣费用记账处理成功!");
            } else {
                log.error("账扣费用记账处理失败, 参数信息：{}", body);
                //处理失败，记录到日志表
                asyncLogService.saveDeadQueueLog(sysDeadQueueLog);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("票折借贷项处理出现异常, 参数信息：{}，异常信息：{}", body, e.toString());
            //处理失败，记录到日志表
            sysDeadQueueLog.setErrorMsg(com.ruoyi.common.core.utils.StringUtils.substring(e.toString(), 0, 2000));
            asyncLogService.saveDeadQueueLog(sysDeadQueueLog);
        } finally {
            //消息确认
            channel.basicAck(deliveryTag, false);
        }
    }
}