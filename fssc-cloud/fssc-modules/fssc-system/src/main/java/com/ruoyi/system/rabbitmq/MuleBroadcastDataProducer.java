package com.ruoyi.system.rabbitmq;

import cn.wilmar.common.rabbitmq.config.RabbitmqMuleIBroadcastDataConfig;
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
 * @description: MDG通过MULE广播的基础项和关联关系生产者
 * @date 2024/1/31 15:29
 */
@Slf4j
@Component
public class MuleBroadcastDataProducer implements RabbitTemplate.ConfirmCallback, RabbitTemplate.ReturnsCallback {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * 将MDG通过MULE广播的基础项和关联关系数据推送到MQ
     *
     * @param messageEntity 消息内容
     * @return: void
     * @author: zhanliangliang
     * @time: 2024/1/31 15:37
     */
    public void receiveBroadcastData(RabbitmqMessageEntity<?> messageEntity) {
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
        rabbitTemplate.convertAndSend(RabbitmqMuleIBroadcastDataConfig.EXCHANGE_NAME, messageEntity.getRoutingKey(), messageEntity);
    }

    @Override
    public void confirm(CorrelationData correlationData, boolean ack, String cause) {
        if (ack) {
//            log.info("交换机{}已经收到消息", RabbitmqMuleIBroadcastDataConfig.EXCHANGE_NAME);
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
