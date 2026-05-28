package cn.wilmar.voucher.rabbitmq;

import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqVoucherConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.voucher.domain.BussDataBase;
import cn.wilmar.voucher.service.IBussDataBaseService;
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
public class ReceiveBussDataConsumer {

    /**
     * 重试次数
     */
    private static final int MAX_RETRIES = 3;
    /**
     * 重试间隔(秒)
     */
    private static final long RETRY_INTERVAL = 5;
    /**
     * 业务数据基本信息Service
     */
    private final IBussDataBaseService bussDataBaseService;
    /**
     * 异步调用日志服务
     */
    private final AsyncLogService asyncLogService;


    @Autowired
    public ReceiveBussDataConsumer(IBussDataBaseService bussDataBaseService, AsyncLogService asyncLogService) {
        this.bussDataBaseService = bussDataBaseService;
        this.asyncLogService = asyncLogService;
    }

    /**
     * 接收凭证业务单据数据
     *
     * @param message
     * @param channel
     */
    @RabbitListener(queues = RabbitmqVoucherConfig.QUEUE_NAME_VOUCHER_BUSS_DATA)
    public void revBussData(Message message, Channel channel) throws Exception {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("凭证业务数据保存队列收到数据{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            RabbitmqMessageEntity<?> messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            JSONObject jsonObject = JSONUtil.parseObj(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
            BussDataBase bussDataBase = JSONUtil.toBean(jsonObject, BussDataBase.class);
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                //保存IAM员工数据
                if (Objects.nonNull(bussDataBase)) {
                    success = bussDataBaseService.receive(bussDataBase);
                }

                // 如果失败则重试
                if (!success) {
                    log.error("凭证业务数据保存队列第{}次消费失败{}",
                            retryCount,
                            ((retryCount < 3) ? ("," + RETRY_INTERVAL + "s后重试") : (",进入死信队列")));
                    Thread.sleep(RETRY_INTERVAL * 1000);
                }
            }

            if (success) {
                channel.basicAck(deliveryTag, false);
                log.info("保存凭证业务数据成功!");
            } else {
                //试多次之后仍失败，进入死信队列
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("保存凭证业务数据失败, 参数信息：{}", body);
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                // 特殊处理 InterruptedException，重新设置中断状态
                Thread.currentThread().interrupt();
            }
            log.error("保存凭证业务数据出现异常，{}", e.getMessage());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = RabbitmqVoucherConfig.DEAD_QUEUE_NAME)
    public void deadVoucherBussData(Message message, Channel channel) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("凭证业务数据死信队列消息：{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            RabbitmqMessageEntity messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            SysDeadQueueLog sysDeadQueueLog = new SysDeadQueueLog();
            sysDeadQueueLog.setMessageEntity(body);
            sysDeadQueueLog.setServiceDesc("凭证业务数据队列");
            sysDeadQueueLog.setExchangeName(RabbitmqVoucherConfig.EXCHANGE_NAME);
            sysDeadQueueLog.setRoutingKey(messageEntity.getRoutingKey());
            sysDeadQueueLog.setCreateTime(new Date());
            asyncLogService.saveDeadQueueLog(sysDeadQueueLog);

            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            log.error("凭证业务数据死信队列处理异常：{}", e.getMessage());
        }
    }
}
