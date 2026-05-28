package cn.wilmar.common.rabbitmq.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.common.rabbitmq.config
 * @ClassName: RabbitmqConfirmationConfig
 * @Description: 客户询证流程RabbitMQ配置类
 * @Author: yangmingrui
 * @CreateAt: 2025-04-19 14:29
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-19 14:29
 * @Comments: 客户询证流程RabbitMQ配置类
 * @version: V1.0
 */
@Configuration
public class RabbitmqConfirmationConfig {

    /**
     * 客户询证流程的MQ 交换机名称
     */
    public static final String EXCHANGE_NAME = "acrc.confirmation.exchange";

    /**
     * 客户询证流程的MQ 死信队列交换机名称
     */
    public static final String DEAD_EXCHANGE_NAME = "dead.acrc.confirmation.exchange";

    /**
     * 客户询证流程用的QUEUE
     */
    public static final String QUEUE_NAME_CONFIRMATION = "acrc.confirmation.queue";

    /**
     * 客户询证流程用的DEAD QUEUE
     */
    public static final String DEAD_QUEUE_NAME_CONFIRMATION = "dead.acrc.confirmation.queue";

    /**
     * 客户询证流程用的ROUTING KEY
     */
    public static final String ROUTING_KEY_CONFIRMATION = "acrc.confirmation.key";

    /**
     * 客户询证流程用的死信队列ROUTING KEY
     */
    public static final String DEAD_ROUTING_KEY_CONFIRMATION = "dead.acrc.confirmation.key";

    @Bean
    public DirectExchange confirmationExchage() {
        return ExchangeBuilder
                .directExchange(EXCHANGE_NAME)
                .durable(true)
                .build();
    }

    @Bean
    public DirectExchange deadConfirmationExchage() {
        return ExchangeBuilder
                .directExchange(DEAD_EXCHANGE_NAME)
                .durable(true)
                .build();
    }

    @Bean
    public Queue confirmationQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_CONFIRMATION)
                .deadLetterExchange(DEAD_QUEUE_NAME_CONFIRMATION)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_CONFIRMATION)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    @Bean
    public Queue deadConfirmationQueue() {
        return QueueBuilder
                .durable(DEAD_QUEUE_NAME_CONFIRMATION)
                .build();
    }

    @Bean
    public Binding bindConfirmationQueue() {
        return BindingBuilder
                .bind(confirmationQueue())
                .to(confirmationExchage())
                .with(ROUTING_KEY_CONFIRMATION);

    }

    @Bean
    public Binding bindDeadConfirmationQueue() {
        return BindingBuilder
                .bind(deadConfirmationQueue())
                .to(deadConfirmationExchage())
                .with(DEAD_ROUTING_KEY_CONFIRMATION);
    }
    
}
