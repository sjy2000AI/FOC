package cn.wilmar.acrc.rabbitmq;

import cn.wilmar.common.rabbitmq.config.RabbitmqStacProcConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.rabbitmq
 * @className: StartStacProcProducer
 * @description: 接收SAP收款信息后，发起流程
 * @author: guofeng5
 * @createAt: 2024-04-21 12:39
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-04-21 12:39
 * @comments: 触发收款流程、客户明细附件流程
 * @version: V1.0
 */
@Service
@Slf4j
public class StartStacProcProducer implements RabbitTemplate.ConfirmCallback, RabbitTemplate.ReturnsCallback {
    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public StartStacProcProducer(RabbitTemplate rabbitTemplate){
        this.rabbitTemplate = rabbitTemplate;
    }

    public void triggerStacProc(RabbitmqMessageEntity messageEntity){
        log.info("用SAP推送过来的银行流水发起流程");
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
        rabbitTemplate.convertAndSend(RabbitmqStacProcConfig.EXCHANGE_NAME, messageEntity.getRoutingKey(), messageEntity);
    }

    @Override
    public void confirm(CorrelationData correlationData, boolean ack, String cause) {
        if (ack) {
            log.info("交换机已经收到SAP推送过来的银行流水数据消息");
        } else {
            log.error("交换机未收到ID为{}的SAP推送过来的银行流水数据消息,原因是{}", correlationData.getId(), cause);
        }
    }

    @Override
    public void returnedMessage(ReturnedMessage returnedMessage) {
        log.error("SAP推送过来的银行流水数据消息{},被交换机{}退回原因{},响应码{}",
                returnedMessage.getMessage(),
                returnedMessage.getExchange(),
                returnedMessage.getReplyText(),
                returnedMessage.getReplyCode());
    }
}