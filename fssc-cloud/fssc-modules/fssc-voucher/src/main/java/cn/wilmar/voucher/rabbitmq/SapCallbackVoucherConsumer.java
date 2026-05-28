package cn.wilmar.voucher.rabbitmq;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqSapCallbackVoucherConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.voucher.dto.VoucherPostingResultDTO;
import cn.wilmar.voucher.service.IVoucherDataInfoService;
import com.rabbitmq.client.Channel;
import com.ruoyi.common.log.service.AsyncLogService;
import com.ruoyi.system.api.domain.SysDeadQueueLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

@Slf4j
@Component
public class SapCallbackVoucherConsumer {
    /**
     * 重试次数
     */
    private static final int MAX_RETRIES = 3;
    /**
     * 重试间隔(秒)
     */
    private static final long RETRY_INTERVAL = 5;
    /**
     * 凭证数据信息Service
     */
    private final IVoucherDataInfoService voucherDataInfoService;
    /**
     * 异步调用日志服务
     */
    private final AsyncLogService asyncLogService;


    @Autowired
    public SapCallbackVoucherConsumer(IVoucherDataInfoService voucherDataInfoService, AsyncLogService asyncLogService) {
        this.voucherDataInfoService = voucherDataInfoService;
        this.asyncLogService = asyncLogService;
    }

    /**
     * 接收凭证业务单据数据
     *
     * @param message
     * @param channel
     */
    @RabbitListener(queues = RabbitmqSapCallbackVoucherConfig.SAP_VOUCHER_RESULT_CALLBACK_QUEUE_NAME)
    public void revSapVoucherResult(Message message, Channel channel) throws Exception {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("凭证记账结果保存队列收到数据{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            RabbitmqMessageEntity<?> messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            JSONArray jsonObject = JSONUtil.parseArray(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
            List<VoucherPostingResultDTO> voucherPostingResultDTOList = JSONUtil.toList(jsonObject, VoucherPostingResultDTO.class);

            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                if (!CollectionUtils.isEmpty(voucherPostingResultDTOList)) {
                    success = voucherDataInfoService.revSapVoucherResult(voucherPostingResultDTOList);
                }

                // 如果失败则重试
                if (!success) {
                    log.error("凭证记账结果保存队列第{}次消费失败{}",
                            retryCount,
                            ((retryCount < 3) ? ("," + RETRY_INTERVAL + "s后重试") : (",进入死信队列")));
                    Thread.sleep(RETRY_INTERVAL * 1000);
                }
            }

            if (success) {
                channel.basicAck(deliveryTag, false);
                log.info("保存凭证记账结果成功!");
            } else {
                //试多次之后仍失败，进入死信队列
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("保存凭证记账结果失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("保存凭证记账结果出现异常，{}", e.getMessage());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = RabbitmqSapCallbackVoucherConfig.SAP_VOUCHER_RESULT_CALLBACK_DEAD_QUEUE_NAME)
    public void deadVoucherBussData(Message message, Channel channel) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("凭证记账结果死信队列消息：{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            RabbitmqMessageEntity messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            SysDeadQueueLog sysDeadQueueLog = new SysDeadQueueLog();
            sysDeadQueueLog.setMessageEntity(body);
            sysDeadQueueLog.setServiceDesc("凭证记账结果队列");
            sysDeadQueueLog.setExchangeName(RabbitmqSapCallbackVoucherConfig.SAP_VOUCHER_RESULT_CALLBACK_EXCHANGE_NAME);
            sysDeadQueueLog.setRoutingKey(messageEntity.getRoutingKey());
            sysDeadQueueLog.setCreateTime(new Date());
            asyncLogService.saveDeadQueueLog(sysDeadQueueLog);

            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            log.error("凭证记账结果死信队列处理异常：{}", e.getMessage());
        }
    }
}
