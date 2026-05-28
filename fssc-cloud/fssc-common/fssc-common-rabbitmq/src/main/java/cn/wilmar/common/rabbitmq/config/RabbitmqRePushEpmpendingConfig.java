package cn.wilmar.common.rabbitmq.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author kongjie
 * @version 1.0
 * @description: 审核结果重推EPM的rabbitmq
 * @date 2024/6/13 13:41
 */
@Configuration
public class RabbitmqRePushEpmpendingConfig {
    /**
     * 交换机
     * @author kongjie
     */
    public static final String EXCHANGE_REPUSH = "exchange.work.repush";
    public static final String DEAD_EXCHANGE_REPUSH = "dead.exchange.work.repush";

    /**
     * 队列
     * @author kongjie
     */
    public static final String QUEUE_REPUSH = "queue.work.repush";
    public static final String DEAD_QUEUE_REPUSH = "dead.queue.work.repush";

    /**
     * routing key
     * @author kongjie
     */
    public static final String ROUTING_KEY_REPUSH = "key.work.repush";
    public static final String DEAD_ROUTING_KEY_REPUSH = "dead.key.work.repush";

    /**
     * ttl时间为30分钟
     */
    public static final int MESSAGE_MAX_TTL = 60000;

    /**
     * 交换机（direct）
     * @author kongjie
     */
    @Bean("exchangeRepush")
    public DirectExchange exchangeRepush(){
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder
                .directExchange(EXCHANGE_REPUSH)
                .durable(true)
                .build();
    }

    /**
     * 死信队列 交换机（direct）
     * @author kongjie
     */
    @Bean("deadExchangeRepush")
    public DirectExchange deadExchangeRepush() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder
                .directExchange(DEAD_EXCHANGE_REPUSH)
                .durable(true)
                .build();
    }

    /**
     * 消息队列
     * @author kongjie
     */
    @Bean("queueRepush")
    public Queue queueRepush() {
        return QueueBuilder
                // queue名称
                .durable(QUEUE_REPUSH)
                // 死信交换机
                .deadLetterExchange(DEAD_EXCHANGE_REPUSH)
                // 死信routing key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_REPUSH)
                .build();
    }

    /**
     * 死信queue
     * @author kongjie
     */
    @Bean("deadQueueRepush")
    public Queue deadQueueRepush() {
        return new Queue(DEAD_QUEUE_REPUSH);
    }


    /**
     *  绑定交换机，指定routing key
     * @author kongjie
     */
    @Bean("bindingRepush")
    public Binding bindingRepush() {
        return BindingBuilder
                .bind(queueRepush())
                .to(exchangeRepush())
                .with(ROUTING_KEY_REPUSH);
    }

    /**
     * 死信队列绑定
     * @author kongjie
     */
    @Bean("bindingRepush")
    public Binding deadBindingRepush() {
        return BindingBuilder
                .bind(deadQueueRepush())
                .to(deadExchangeRepush())
                .with(DEAD_ROUTING_KEY_REPUSH);
    }
}
