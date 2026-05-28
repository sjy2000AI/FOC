package cn.wilmar.work.rabbitmq;

import cn.hutool.core.lang.TypeReference;
import cn.hutool.json.JSONUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqWorkAuditResultConfig;
import cn.wilmar.common.rabbitmq.config.RabbitmqWorkEpmCompleteConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.work.domain.vo.EpmDataRequest;
import cn.wilmar.work.service.impl.ProcessExceptionPendingServiceImpl;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * @author kongjie
 * @version 1.0
 * @description: 审核结果接收（S3） rabbitmq的消费者
 * @date 2024/4/23 11:01
 */
@Slf4j
@Component
public class EpmCompleteConsumer {
    /**
     * 重试次数
     */
    private static final int MAX_RETRIES = 3;
    /**
     * 重试间隔(秒)
     */
    private static final long RETRY_INTERVAL = 5;

    private final ProcessExceptionPendingServiceImpl processExceptionPendingService;

    @Autowired
    public EpmCompleteConsumer(ProcessExceptionPendingServiceImpl processExceptionPendingService) {
        this.processExceptionPendingService = processExceptionPendingService;
    }


    /**
     * 解析审核结果(S3)并保存的consumer
     * @author kongjie
     */
    @RabbitListener(queues = RabbitmqWorkEpmCompleteConfig.QUEUE_NAME_COMPLETE)
    public void saveEpmStatus(Message message, Channel channel) throws IOException, InterruptedException {
        String messageBody = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("rabbitmq消费者接收Epm流程异常待办状态: {}", messageBody);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();

        // 先检查消息是否为空或非JSON格式
        if (StringUtils.isEmpty(messageBody) || !messageBody.trim().startsWith("{") || !messageBody.trim().endsWith("}")) {
            log.error("收到无效消息，不是有效的JSON格式: {}", messageBody);
            channel.basicNack(deliveryTag, false, false);
            return;
        }

        // 重试次数
        int retryCount = 0;
        boolean success = false;
        String documentNumber = null;
        try {
            // 2. 关键修改：反序列化泛型改为String（因为生产者data是字符串）
            RabbitmqMessageEntity messageEntity = JSON.parseObject(
                    messageBody,
                    RabbitmqMessageEntity.class
            );

            // 手动获取data字段（生产者data是字符串，直接强转）
            documentNumber = (String) messageEntity.getData();
            log.info("解析到documentNumber: {}", documentNumber);

            // 消费失败并且重试次数<=重试上限次数
            while (!success && retryCount < MAX_RETRIES) {
                retryCount++;
                // 解析保存审核结果报文（仍用documentNumber调用服务，也可根据需求传递完整epmData）
                if(StringUtils.isNotEmpty(documentNumber)){
                    success = processExceptionPendingService.saveEpmStatus(documentNumber);
                } else {
                    log.error("documentNumber为空，无需重试");
                    break;
                }

                // 如果失败则重试
                if (!success) {
                    log.error("rabbitmq消费者[接收流程异常待办状态]:第{}次消费失败{}",
                            retryCount,
                            ((retryCount < MAX_RETRIES) ? ("," + RETRY_INTERVAL + "s后重试") : (",进入死信队列")));
                    Thread.sleep(RETRY_INTERVAL * 1000);
                }
            }

            // 消费成功
            if (success){
                channel.basicAck(deliveryTag, false);
                log.info("rabbitmq消费者[接收流程待办状态]: 接收流程待办状态成功!");
            }
            // 所有重试均失败，进入死信队列
            else{
                channel.basicNack(deliveryTag, false, false);
                log.error("rabbitmq消费者[接收流程待办状态]: 接收流程待办状态失败, 报文信息：{}", messageBody);
            }
        }  catch(Exception e){
            log.error("rabbitmq消费者[接收流程待办状态]: 接收流程待办状态发生异常，原因：{}", e.getMessage());
            channel.basicNack(deliveryTag, false, false);
        }
    }

    /**
     * 审核结果解析的死信队列
     *
     * @author kongjie
     */
    @RabbitListener(queues = RabbitmqWorkEpmCompleteConfig.DEAD_QUEUE_NAME_COMPLETE)
    public void deadSaveEpmStatus(Message message, Channel channel) throws IOException {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("rabbitmq消费者[接收流程异常待办状态]: 死信队列收到消息：{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            // 进入死信队列
            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            throw e;
        }
    }
}
