package cn.wilmar.common.rabbitmq.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 通知对账流程的rabbitmq配置类
 * @date 2025/3/22 15:30
 */
@Configuration
public class RabbitmqAcrcNotifyAcctConfig {
    /**
     * 通知对账流程的MQ 交换机名称
     */
    public static final String EXCHANGE_NAME = "acrc.notify.acct.exchange";

    /**
     * 通知对账流程的MQ 死信队列交换机名称
     */
    public static final String DEAD_EXCHANGE_NAME = "dead.acrc.notify.acct.exchange";

    /**
     * 生成对账批用的QUEUE
     */
    public static final String QUEUE_NAME_NOTIFY_ACCT = "acrc.notify.acct.queue";

    public static final String DEAD_QUEUE_NAME_NOTIFY_ACCT = "dead.acrc.notify.acct.queue";

    public static final String ROUTING_KEY_NOTIFY_ACCT = "acrc.notify.acct.key";
    public static final String DEAD_ROUTING_KEY_NOTIFY_ACCT = "dead.acrc.notify.acct.key";

    @Bean
    public DirectExchange notifyAcctExchage() {
        return ExchangeBuilder
                .directExchange(EXCHANGE_NAME)
                .durable(true)
                .build();
    }

    @Bean
    public DirectExchange deadNotifyAcctExchage() {
        return ExchangeBuilder
                .directExchange(DEAD_EXCHANGE_NAME)
                .durable(true)
                .build();
    }

    @Bean
    public Queue notifyAcctQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_NOTIFY_ACCT)
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_NOTIFY_ACCT)
                .singleActiveConsumer()
                .build();
    }

    @Bean
    public Queue deadNotifyAcctQueue() {
        return QueueBuilder
                .durable(DEAD_QUEUE_NAME_NOTIFY_ACCT)
                .build();
    }

    @Bean
    public Binding bindNotifyAcctQueue() {
        return BindingBuilder
                .bind(notifyAcctQueue())
                .to(notifyAcctExchage())
                .with(ROUTING_KEY_NOTIFY_ACCT);

    }

    @Bean
    public Binding bindDeadNotifyAcctQueue() {
        return BindingBuilder
                .bind(deadNotifyAcctQueue())
                .to(deadNotifyAcctExchage())
                .with(DEAD_ROUTING_KEY_NOTIFY_ACCT);
    }

}
