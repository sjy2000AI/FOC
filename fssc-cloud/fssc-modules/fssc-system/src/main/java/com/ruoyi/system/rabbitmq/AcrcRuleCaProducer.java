package com.ruoyi.system.rabbitmq;

import cn.wilmar.common.rabbitmq.config.RabbitmqAcrcRuleCaConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import com.ruoyi.system.api.domain.AcrcCustomerAvCreditDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Description: 对账规则账期控制类型变更生产者
 * @Author: xinpu
 * @Date: 2024-06-26 11:01
 * @Version: v1.0
 **/
@Slf4j
@Component
public class AcrcRuleCaProducer implements RabbitTemplate.ConfirmCallback, RabbitTemplate.ReturnsCallback {
    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public AcrcRuleCaProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendAcrcRuleCaData(RabbitmqMessageEntity<List<AcrcCustomerAvCreditDto>> messageEntity) {
        /*
         * 确保消息发送失败后可以重新返回到队列中
         * 注意：yml需要配置 publisher-returns: true
         */
        rabbitTemplate.setMandatory(true);
        //消费者确认收到消息后，手动ack回执回调处理
        rabbitTemplate.setConfirmCallback(this);
        //消息投递到队列失败回调处理
        rabbitTemplate.setReturnsCallback(this);
        rabbitTemplate.convertAndSend(RabbitmqAcrcRuleCaConfig.EXCHANGE_NAME, messageEntity.getRoutingKey(), messageEntity);
    }

    @Override
    public void confirm(CorrelationData correlationData, boolean ack, String cause) {
        if (ack) {
            log.info("交换机{}已经收到消息", RabbitmqAcrcRuleCaConfig.EXCHANGE_NAME);
        } else {
            log.error("交换机{}未收到 ID为 {} 的消息,原因是 {}", RabbitmqAcrcRuleCaConfig.EXCHANGE_NAME, correlationData.getId(), cause);
        }
    }

    @Override
    public void returnedMessage(ReturnedMessage returnedMessage) {
        log.error("消息 {} ,被交换机 {} 退回原因 {}, 响应码{}",
                returnedMessage.getMessage(),
                returnedMessage.getExchange(),
                returnedMessage.getReplyText(),
                returnedMessage.getReplyCode());
    }
}