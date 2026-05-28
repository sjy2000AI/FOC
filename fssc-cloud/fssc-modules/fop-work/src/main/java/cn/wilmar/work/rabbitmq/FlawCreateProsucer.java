package cn.wilmar.work.rabbitmq;

import cn.wilmar.common.rabbitmq.config.RabbitmqWorkFlawCreateConfig;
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
public class FlawCreateProsucer implements RabbitTemplate.ConfirmCallback, RabbitTemplate.ReturnsCallback{
    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public FlawCreateProsucer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void confirm(CorrelationData correlationData, boolean ack, String cause) {
        if (ack) {
            log.info("交换机{}已经收到消息", RabbitmqWorkFlawCreateConfig.EXCHANGE_NAME_FLAW);
        } else {
            log.error("交换机{}未收到 ID为 {} 的消息,原因是 {}", RabbitmqWorkFlawCreateConfig.EXCHANGE_NAME_FLAW, correlationData.getId(), cause);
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
     * @author shijunyi
     */
    public void createFlawData(RabbitmqMessageEntity<?> messageEntity) {
        /*
         * 确保消息发送失败后可以重新返回到队列中
         * 注意：yml需要配置 publisher-returns: true
         */
        log.info("已经收到瑕疵生成信息");
        rabbitTemplate.setMandatory(true);
        //消费者确认收到消息后，手动ack回执回调处理
        rabbitTemplate.setConfirmCallback(this);
        //消息投递到队列失败回调处理
        rabbitTemplate.setReturnsCallback(this);
        //发送消息
        rabbitTemplate.convertAndSend(
                RabbitmqWorkFlawCreateConfig.EXCHANGE_NAME_FLAW,
                RabbitmqWorkFlawCreateConfig.ROUTING_KEY_FLAW,
                messageEntity
        );
    }


}
