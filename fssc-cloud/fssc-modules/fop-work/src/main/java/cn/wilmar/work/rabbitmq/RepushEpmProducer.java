package cn.wilmar.work.rabbitmq;

import cn.wilmar.common.rabbitmq.config.RabbitmqRePushEpmpendingConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.work.domain.Epmpending;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author kongjie
 * @version 1.0
 * @description: 审批结果重推EPM的生产者
 * @date 2024/6/13 13:52
 */
@Slf4j
@Component
public class RepushEpmProducer implements RabbitTemplate.ConfirmCallback, RabbitTemplate.ReturnsCallback{

    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public RepushEpmProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void confirm(CorrelationData correlationData, boolean ack, String cause) {
        if (ack) {
            log.info("交换机{}已经收到消息", RabbitmqRePushEpmpendingConfig.EXCHANGE_REPUSH);
        } else {
            log.error("交换机{}未收到 ID为 {} 的消息,原因是 {}", RabbitmqRePushEpmpendingConfig.EXCHANGE_REPUSH, correlationData.getId(), cause);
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
    public void sendRepushMq(RabbitmqMessageEntity<List<Epmpending>> messageEntity) {
        /*
         * 确保消息发送失败后可以重新返回到队列中
         * 注意：yml需要配置 publisher-returns: true
         */
        log.info("向审批结果重推EPM交换机发送消息");
        rabbitTemplate.setMandatory(true);
        //消费者确认收到消息后，手动ack回执回调处理
        rabbitTemplate.setConfirmCallback(this);
        //消息投递到队列失败回调处理
        rabbitTemplate.setReturnsCallback(this);
        //设置消息转换为JSON格式
//        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
        //发送消息
        rabbitTemplate.convertAndSend(
                RabbitmqRePushEpmpendingConfig.EXCHANGE_REPUSH,
                RabbitmqRePushEpmpendingConfig.ROUTING_KEY_REPUSH,
                messageEntity
        );
    }
}
