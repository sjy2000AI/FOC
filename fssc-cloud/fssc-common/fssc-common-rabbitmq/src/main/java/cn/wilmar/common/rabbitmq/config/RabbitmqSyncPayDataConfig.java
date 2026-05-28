package cn.wilmar.common.rabbitmq.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.common.rabbitmq.config
 * @className: RabbitmqSyncPayDataConfig
 * @description: 同步客户收退货结算单数据至2.0系统消息队列生产者
 * @author: guofeng5
 * @createAt: 2024-04-07 10:56
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-04-07 10:56
 * @comments: 同步客户收退货结算单数据至2.0系统消息队列生产者
 * @version: V1.0
 */
@Configuration
public class RabbitmqSyncPayDataConfig {
    public static final String EXCHANGE_NAME = "sync.payData.exchange";

    public static final String ROUTING_KEY = "sync.payData.key";
    public static final String DEAD_EXCHANGE_NAME = "dead.sync.payData.exchange";

    public static final String QUEUE_NAME = "sync.payData.queue";

    public static final String DEAD_QUEUE_NAME = "dead.sync.payData.queue";

    public static final String DEAD_ROUTING_KEY = "dead.sync.payData.key";

    @Bean("syncPayDataExchange")
    public DirectExchange syncPayDataExchange() {
        return ExchangeBuilder.directExchange(EXCHANGE_NAME).durable(true).build();
    }

    @Bean("syncPayDataDeadExchange")
    public DirectExchange syncPayDataDeadExchange() {
        return ExchangeBuilder.directExchange(DEAD_EXCHANGE_NAME).durable(true).build();
    }

    @Bean("syncPayDataQueue")
    public Queue queue() {
        return QueueBuilder
                .durable(QUEUE_NAME)
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    @Bean("syncPayDataDeadQueue")
    public Queue deadQueue() {
        return QueueBuilder
                .durable(DEAD_QUEUE_NAME)
                .build();
    }

    @Bean("syncPayDataBinding")
    public Binding binding() {
        return BindingBuilder
                .bind(queue())
                .to(syncPayDataExchange())
                .with(ROUTING_KEY);
    }

    @Bean("syncPayDataDeadBinding")
    public Binding deadBinding() {
        return BindingBuilder
                .bind(deadQueue())
                .to(syncPayDataDeadExchange())
                .with(DEAD_ROUTING_KEY);
    }
}
