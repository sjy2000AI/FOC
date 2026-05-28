package cn.wilmar.work.rabbitmq;

import cn.wilmar.common.rabbitmq.config.RabbitmqWorkAuditResultConfig;
import cn.wilmar.common.rabbitmq.config.RabbitmqWorkEpmCompleteConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author shijunyi
 * @version 1.0
 * @description: 流程异常待办rabbitmq的生产者
 */
@Slf4j
@Component
public class EpmCompleteProsucer implements RabbitTemplate.ConfirmCallback, RabbitTemplate.ReturnsCallback{
    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public EpmCompleteProsucer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void confirm(CorrelationData correlationData, boolean ack, String cause) {
        if (ack) {
            log.info("交换机{}已经收到消息", RabbitmqWorkEpmCompleteConfig.EXCHANGE_NAME_COMPLETE);
        } else {
            log.error("交换机{}未收到 ID为 {} 的消息,原因是 {}", RabbitmqWorkEpmCompleteConfig.EXCHANGE_NAME_COMPLETE, correlationData.getId(), cause);
        }
    }

    @Override
    public void returnedMessage(ReturnedMessage returnedMessage) {
        log.error("消息 {} ,被交换机 {} 退回原因 {}, 响应码{}",
                new String(returnedMessage.getMessage().getBody()),
                returnedMessage.getExchange(),
                returnedMessage.getReplyText(),
                returnedMessage.getReplyCode());
    }

    /**
     * 向审核结果的MQ发送消息
     * @author kongjie
     */
    public void sendStatus(RabbitmqMessageEntity<?> messageEntity) {
        try {
            if (messageEntity == null) {
                log.error("发送的消息实体不能为空");
                return;
            }

            log.info("准备发送流程异常待办信息: {}", messageEntity);
            rabbitTemplate.setMandatory(true);
            rabbitTemplate.setConfirmCallback(this);
            rabbitTemplate.setReturnsCallback(this);

            // 关键：直接发送对象，而非手动转JSON字符串！convertAndSend会自动序列化
            rabbitTemplate.convertAndSend(
                    RabbitmqWorkEpmCompleteConfig.EXCHANGE_NAME_COMPLETE,
                    RabbitmqWorkEpmCompleteConfig.ROUTING_KEY_COMPLETE,
                    messageEntity
            );

            log.info("消息发送成功，消息内容: {}", messageEntity);
        } catch (Exception e) {
            log.error("消息发送失败", e);
        }
    }



}
