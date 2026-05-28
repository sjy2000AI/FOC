package com.ruoyi.system.rabbitmq;

import cn.wilmar.common.rabbitmq.config.RabbitmqMuleIBroadcastDataConfig;
import cn.wilmar.common.rabbitmq.config.RabbitmqSapIdocStatusConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: SAP IDOC状态回传的producer
 * @date 2024/3/24 14:05
 */
@Slf4j
@Component
public class SapIdocStatusProducer implements RabbitTemplate.ConfirmCallback, RabbitTemplate.ReturnsCallback {

    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public SapIdocStatusProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void receiveSapIdocStatus(RabbitmqMessageEntity<?> messageEntity) {
        //消费者确认收到消息后，手动ack回执回调处理
        rabbitTemplate.setConfirmCallback(this);
        //消息投递到队列失败回调处理
        rabbitTemplate.setReturnsCallback(this);
        //发送消息
        rabbitTemplate.convertAndSend(RabbitmqSapIdocStatusConfig.EXCHANGE_NAME, messageEntity.getRoutingKey(), messageEntity);
    }

    @Override
    public void confirm(CorrelationData correlationData, boolean ack, String cause) {
        if (ack) {
//            log.info("交换机{}已经收到消息", RabbitmqSapIdocStatusConfig.EXCHANGE_NAME);
        } else {
            log.error("交换机{}未收到 ID为 {} 的消息,原因是 {}", RabbitmqMuleIBroadcastDataConfig.EXCHANGE_NAME, correlationData.getId(), cause);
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
