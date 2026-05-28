package cn.wilmar.work.rabbitmq;

import cn.hutool.json.JSONUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqCustomerDataConfig;
import cn.wilmar.common.rabbitmq.config.RabbitmqWorkAuditResultConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.work.service.impl.DocumentAuditService;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.rabbitmq.client.Channel;
import com.ruoyi.common.core.exception.CustomException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * @author kongjie
 * @version 1.0
 * @description: 审核结果接收rabbitmq的消费者
 * @date 2024/4/23 11:01
 */
@Slf4j
@Component
public class AuditResultConsumer {
    /**
     * 重试次数
     */
    private static final int MAX_RETRIES = 3;
    /**
     * 重试间隔(秒)
     */
    private static final long RETRY_INTERVAL = 5;

    private final DocumentAuditService documentAuditService;

    @Autowired
    public AuditResultConsumer(DocumentAuditService documentAuditService) {
        this.documentAuditService = documentAuditService;
    }

    /**
     * 解析审核结果并保存的consumer
     * @author kongjie
     */
    // @RabbitListener(queues = RabbitmqWorkAuditResultConfig.QUEUE_NAME_AUDITRESULT)
    public void saveAuditResultMQ(Message message, Channel channel) throws IOException, InterruptedException {
        String messageBody = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("rabbitmq消费者[cvm审核结果保存队列]:收到数据{}", messageBody.substring(0,500));
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        // 重试次数
        int retryCount = 0;
        boolean success = false;
        try {
            JSONObject bodyJson = JSON.parseObject(messageBody);
            if (bodyJson == null){
                throw new CustomException("消费的message解析出错");
            }
            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                // 解析保存审核结果报文
                success = documentAuditService.saveAuditResult(null, bodyJson.getJSONObject("data"));
                // 如果失败则重试
                if (!success) {
                    log.error("[cvm审核结果保存队列]第{}次消费失败{}",
                            retryCount,
                            ((retryCount < 3) ? ("," + RETRY_INTERVAL + "s后重试") : (",进入死信队列")));
                    Thread.sleep(RETRY_INTERVAL * 1000);
                }
            }
            // 消费成功
            if (success){
                /*
                 * 确认消息，参数说明：
                 * long deliveryTag：唯一标识 ID。
                 * boolean multiple：是否批处理，当该参数为 true 时，
                 * 则可以一次性确认 deliveryTag 小于等于传入值的所有消息。
                 */
                channel.basicAck(deliveryTag, false);
                log.info("rabbitmq消费者[cvm审核结果保存队列]: 消费成功!");
            }
            // 所有重试均失败，进入死信队列
            else{
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                log.error("rabbitmq消费者[cvm审核结果保存队列]: 3次消费失败全部失败, 报文信息：{}", messageBody.substring(0,500));
            }
        }catch(InterruptedException e){
            log.error("rabbitmq消费者[cvm审核结果保存队列]: 消费中出现异常，异常信息：{}", e.getMessage());
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    /**
     * 审核结果解析的死信队列
     *
     * @author kongjie
     */
    // @RabbitListener(queues = RabbitmqWorkAuditResultConfig.DEAD_QUEUE_NAME_AUDITRESULT)
    public void deadSaveAuditResultMQ(Message message, Channel channel) throws IOException {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("rabbitmq消费者[cvm审核结果死信队列]: 死信队列收到消息：{}", body.substring(0,500));
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            // 进入死信队列
            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            throw e;
        }
    }
}
