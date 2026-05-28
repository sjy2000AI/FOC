package cn.wilmar.work.rabbitmq;

import cn.wilmar.common.rabbitmq.config.RabbitmqWorkAuditResultConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author kongjie
 * @version 1.0
 * @description: 审核结果接收rabbitmq的生产者
 * @date 2024/4/23 9:51
 */
@Slf4j
@Component
public class AuditResultProsucer implements RabbitTemplate.ConfirmCallback, RabbitTemplate.ReturnsCallback{
    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public AuditResultProsucer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void confirm(CorrelationData correlationData, boolean ack, String cause) {
        if (ack) {
            log.info("交换机{}已经收到消息", RabbitmqWorkAuditResultConfig.EXCHANGE_NAME_AUDITRESULT);
        } else {
            log.error("交换机{}未收到 ID为 {} 的消息,原因是 {}", RabbitmqWorkAuditResultConfig.EXCHANGE_NAME_AUDITRESULT, correlationData.getId(), cause);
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

    /**
     * 向审核结果的MQ发送消息
     * @author kongjie
     */
    public void sendAuditresultMQ(RabbitmqMessageEntity<JSONObject> messageEntity) {
        /*
         * 确保消息发送失败后可以重新返回到队列中
         * 注意：yml需要配置 publisher-returns: true
         */
        rabbitTemplate.setMandatory(true);
        //消费者确认收到消息后，手动ack回执回调处理
        rabbitTemplate.setConfirmCallback(this);
        //消息投递到队列失败回调处理
        rabbitTemplate.setReturnsCallback(this);
        //设置消息转换为JSON格式
//        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
        //发送消息
        rabbitTemplate.convertAndSend(
                RabbitmqWorkAuditResultConfig.EXCHANGE_NAME_AUDITRESULT,
                messageEntity.getRoutingKey(),
                messageEntity
        );
    }


}
