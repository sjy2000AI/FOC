package cn.wilmar.flowable.rabbitmq;

import cn.wilmar.common.rabbitmq.config.RabbitmqDeleteDraftConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 删除草稿的消费者
 * @date 2024/4/14 12:06
 */
@Slf4j
@Service
public class DeleteDraftProducer implements RabbitTemplate.ConfirmCallback, RabbitTemplate.ReturnsCallback {

    private final RabbitTemplate rabbitTemplate;

    public void sendMessage(RabbitmqMessageEntity<?> messageEntity) {
        log.info("往exchange发送删除草稿消息");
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
        rabbitTemplate.convertAndSend(RabbitmqDeleteDraftConfig.EXCHANGE_NAME, messageEntity.getRoutingKey(), messageEntity);
    }

    @Autowired
    public DeleteDraftProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void confirm(CorrelationData correlationData, boolean ack, String cause) {
        if (ack) {
            log.info("交换机已经收到删除草稿的消息");
        } else {
            log.error("交换机未收到ID为{}的删除草稿消息,原因是{}", correlationData.getId(), cause);
        }

    }

    @Override
    public void returnedMessage(ReturnedMessage returnedMessage) {
        log.error("删除草稿消息{},被交换机{}退回原因{},响应码{}",
                returnedMessage.getMessage(),
                returnedMessage.getExchange(),
                returnedMessage.getReplyText(),
                returnedMessage.getReplyCode());

    }
}
