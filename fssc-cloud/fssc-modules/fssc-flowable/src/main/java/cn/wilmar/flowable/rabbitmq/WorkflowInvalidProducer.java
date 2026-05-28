package cn.wilmar.flowable.rabbitmq;

import cn.wilmar.common.rabbitmq.config.RabbitmqWorkflowInvalidConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Description: 流程作废mq生产者
 * @Author: xinpu
 * @Date: 2024-10-25 11:05
 * @Version: v1.0
 **/
@Slf4j
@Service
public class WorkflowInvalidProducer implements RabbitTemplate.ConfirmCallback, RabbitTemplate.ReturnsCallback {

    private final RabbitTemplate rabbitTemplate;

    public void sendMessage(RabbitmqMessageEntity<?> messageEntity) {
        log.info("往exchange发送流程作废消息");
        /*
         * 确保消息发送失败后可以重新返回到队列中
         * 注意：yml需要配置 publisher-returns: true
         */
        //消费者确认收到消息后，手动ack回执回调处理
        rabbitTemplate.setConfirmCallback(this);
        //消息投递到队列失败回调处理
        rabbitTemplate.setReturnsCallback(this);
        //设置消息转换为JSON格式
        //发送消息
        rabbitTemplate.convertAndSend(RabbitmqWorkflowInvalidConfig.EXCHANGE_NAME, messageEntity.getRoutingKey(), messageEntity);
    }

    @Autowired
    public WorkflowInvalidProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void confirm(CorrelationData correlationData, boolean ack, String cause) {
        if (ack) {
            log.info("交换机已经收到流程作废的消息");
        } else {
            log.error("交换机未收到ID为{}的流程作废消息,原因是{}", correlationData.getId(), cause);
        }

    }

    @Override
    public void returnedMessage(ReturnedMessage returnedMessage) {
        log.error("流程作废消息{},被交换机{}退回原因{},响应码{}",
                returnedMessage.getMessage(),
                returnedMessage.getExchange(),
                returnedMessage.getReplyText(),
                returnedMessage.getReplyCode());

    }
}
