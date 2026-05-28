package cn.wilmar.acrc.rabbitmq;

import cn.wilmar.common.rabbitmq.config.RabbitmqSyncPayDataConfig;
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
 * @className: SyncPayData2OriginProducer
 * @description: 同步客户收退货结算单数据至2.0系统消息队列生产者
 * @author: guofeng5
 * @createAt: 2024-04-07 10:04
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-04-07 10:04
 * @comments: 同步客户收退货结算单数据至2.0系统消息队列生产者
 * @version: V1.0
 */
@Service
@Slf4j
public class SyncPayData2OriginProducer  implements RabbitTemplate.ConfirmCallback, RabbitTemplate.ReturnsCallback {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void sendSyncPayData(RabbitmqMessageEntity rabbitmqMessageEntity){
        log.info("往exchange发送同步到2.0系统的客户数据消息");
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
        rabbitTemplate.convertAndSend(RabbitmqSyncPayDataConfig.EXCHANGE_NAME, rabbitmqMessageEntity.getRoutingKey(), rabbitmqMessageEntity);
    }

    @Override
    public void confirm(CorrelationData correlationData, boolean ack, String cause) {
        if (ack) {
            log.info("交换机已经收到同步到2.0系统的收退货结算单数据消息");
        } else {
            log.error("交换机未收到ID为{}的同步到2.0系统的收退货结算单数据消息,原因是{}", correlationData.getId(), cause);
        }
    }

    @Override
    public void returnedMessage(ReturnedMessage returnedMessage) {
        log.error("同步到2.0系统的收退货结算单数据消息{},被交换机{}退回原因{},响应码{}",
                returnedMessage.getMessage(),
                returnedMessage.getExchange(),
                returnedMessage.getReplyText(),
                returnedMessage.getReplyCode());
    }
}