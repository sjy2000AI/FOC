package cn.wilmar.common.rabbitmq.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author zhoum
 * @version 1.0
 * @description 通知FOC审核的MQ
 * @date 2024/4/14 11:34
 */
@Configuration
public class RabbitmqNotifyFocConfig {

    public static final String EXCHANGE_NAME = "workflow.notify.foc.exchange";

    public static final String DEAD_EXCHANGE_NAME = "dead.workflow.notify.foc.exchange";

    public static final String QUEUE_NAME_NOTIFY_FOC = "workflow.notify.foc.queue";
    //通知FOC需要额外处理的队列; 使用TTL实现延迟队列 延迟30s
    public static final int QUEUE_NAME_NOTIFY_FOC_TTL = 30000;
    public static final String DEAD_QUEUE_NAME_NOTIFY_FOC = "dead.workflow.notify.foc.queue";

    public static final String ROUTING_KEY_NOTIFY_FOC = "workflow.notify.foc.key";
    public static final String DEAD_ROUTING_KEY_NOTIFY_FOC = "dead.workflow.notify.foc.key";

    @Bean("workflowNotifyFocExchange")
    public DirectExchange notifyFocExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.directExchange(EXCHANGE_NAME).durable(true).build();
    }

    @Bean("workflowNotifyFocDeadExchange")
    public DirectExchange deadNotifyFocExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.directExchange(DEAD_EXCHANGE_NAME).durable(true).build();
    }

    @Bean("workflowNotifyFocQueueBinding")
    public Binding bindNotifyFocQueue() {
        return BindingBuilder.bind(notifyFocQueue()).to(notifyFocExchange()).with(ROUTING_KEY_NOTIFY_FOC);
    }

    @Bean("workflowNotifyFocQueue")
    public Queue notifyFocQueue() {
        return QueueBuilder.durable(QUEUE_NAME_NOTIFY_FOC)
                .ttl(QUEUE_NAME_NOTIFY_FOC_TTL)
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_NOTIFY_FOC)
                .build();
    }

    @Bean("workflowNotifyFocDeadQueueBinding")
    public Binding bindNotifyFocDeadQueue() {
        return BindingBuilder.bind(notifyFocDeadQueue()).to(deadNotifyFocExchange()).with(DEAD_ROUTING_KEY_NOTIFY_FOC);
    }

    @Bean("workflowNotifyFocDeadQueue")
    public Queue notifyFocDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_NAME_NOTIFY_FOC).build();
    }

}
