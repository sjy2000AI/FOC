package cn.wilmar.acrc.rabbitmq;

import cn.wilmar.common.rabbitmq.config.RabbitmqAutoMatchRvConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.rabbitmq
 * @ClassName: SatcAutoMtchRvProducer
 * @Description: 自动匹配RV单的生产者
 * @Author: yangmingrui
 * @CreateAt: 2025-05-16 16:30
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-05-16 16:30
 * @Comments: 自动匹配RV单的生产者
 * @version: V1.0
 */
@Slf4j
@Service
public class SatcAutoMtchRvProducer implements RabbitTemplate.ConfirmCallback, RabbitTemplate.ReturnsCallback {

    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public SatcAutoMtchRvProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendMessage(RabbitmqMessageEntity<?> messageEntity) {
        /*
         * 确保消息发送失败后可以重新返回到队列中
         * 注意：yml需要配置 publisher-returns: true
         */
        rabbitTemplate.setMandatory(true);
        //消费者确认收到消息后，手动ack回执回调处理
        rabbitTemplate.setConfirmCallback(this);
        //消息投递到队列失败回调处理
        rabbitTemplate.setReturnsCallback(this);
        //发送消息
        rabbitTemplate.convertAndSend(RabbitmqAutoMatchRvConfig.EXCHANGE_NAME, messageEntity.getRoutingKey(), messageEntity);
    }

    @Override
    public void confirm(CorrelationData correlationData, boolean ack, String cause) {
        if (ack) {
            log.info("交换机已经收到自动匹配RV单的消息");
        } else {
            log.error("交换机未收到ID为{}的自动匹配RV单的消息,原因是{}", correlationData.getId(), cause);
        }
    }

    @Override
    public void returnedMessage(ReturnedMessage returnedMessage) {
        log.error("自动匹配RV单的消息{},被交换机{}退回原因{},响应码{}",
                returnedMessage.getMessage(),
                returnedMessage.getExchange(),
                returnedMessage.getReplyText(),
                returnedMessage.getReplyCode());
    }
}
