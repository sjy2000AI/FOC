package cn.wilmar.acrc.rabbitmq;

import cn.wilmar.common.rabbitmq.config.RabbitmqPaymentCollectionConfig;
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
 * @ClassName: StartPaymentCollectionProducer
 * @Description: 触发回款明细获取流程生产者
 * @Author: yangmingrui
 * @CreateAt: 2026-02-05 16:49
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2026-02-05 16:49
 * @Comments: 触发回款明细获取流程生产者
 * @version: V1.0
 */
@Service
@Slf4j
public class StartPaymentCollectionProducer implements RabbitTemplate.ConfirmCallback, RabbitTemplate.ReturnsCallback {

    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public StartPaymentCollectionProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendTriggerProcMsg(RabbitmqMessageEntity messageEntity){
        log.info("触发回款明细获取流程");
        /*
         * 确保消息发送失败后可以重新返回到队列中
         * 注意：需要配置 publisher-returns: true
         */
        rabbitTemplate.setMandatory(true);
        //消费者确认收到消息后，手动ack回执回调处理
        rabbitTemplate.setConfirmCallback(this);
        //消息投递到队列失败回调处理
        rabbitTemplate.setReturnsCallback(this);
        //设置消息转换为JSON格式
//        rabbitTemplate.setMessageConverter(new Jackson2JsonMessageConverter());
        //发送消息
        rabbitTemplate.convertAndSend(RabbitmqPaymentCollectionConfig.EXCHANGE_NAME, messageEntity.getRoutingKey(), messageEntity);
    }


    @Override
    public void confirm(CorrelationData correlationData, boolean ack, String cause) {
        if (ack) {
            log.info("交换机已经收到触发回款明细获取流程消息");
        } else {
            log.error("交换机未收到ID为{}的触发回款明细获取流程消息,原因是{}", correlationData.getId(), cause);
        }
    }

    @Override
    public void returnedMessage(ReturnedMessage returnedMessage) {
        log.error("触发回款明细获取流程消息{},被交换机{}退回原因{},响应码{}",
                returnedMessage.getMessage(),
                returnedMessage.getExchange(),
                returnedMessage.getReplyText(),
                returnedMessage.getReplyCode());
    }
}
