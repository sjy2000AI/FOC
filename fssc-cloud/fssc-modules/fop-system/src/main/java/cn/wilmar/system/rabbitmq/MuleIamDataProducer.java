package cn.wilmar.system.rabbitmq;


import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import cn.wilmar.system.config.RabbitmqFocIamConfig;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MuleIamDataProducer implements RabbitTemplate.ConfirmCallback, RabbitTemplate.ReturnsCallback{

    private RabbitTemplate rabbitTemplate;

    public MuleIamDataProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }


    /**
     * 接收iam的信息
     *
     * @param messageEntity 消息内容
     * @return: void
     * @author: shijunyi生产者
     */
    public void receiveIamData(RabbitmqMessageEntity<?> messageEntity) {
        log.info("已经收到信息",messageEntity);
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
        String jsonString = JSON.toJSONString(messageEntity);
        //发送消息
        rabbitTemplate.convertAndSend(
                RabbitmqFocIamConfig.EXCHANGE_NAME_IAM,
                RabbitmqFocIamConfig.ROUTING_KEY_IAM_USER,
                jsonString
        );
    }

    @Override
    public void confirm(CorrelationData correlationData, boolean ack, String cause) {
        if (ack) {
            log.info("交换机{}已经收到消息", RabbitmqFocIamConfig.EXCHANGE_NAME_IAM);
        } else {
            log.error("交换机{}未收到 ID为 {} 的消息,原因是 {}", RabbitmqFocIamConfig.EXCHANGE_NAME_IAM, correlationData.getId(), cause);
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
