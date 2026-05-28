package cn.wilmar.common.rabbitmq.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Description: KMIS和中台MDP主数据的rabbitmq配置类
 * @Author: xinpu
 * @Date: 2025-12-15 8:50
 * @Version: v1.0
 **/
@Configuration
public class RabbitmqKmisAndMdpMasterConfig {
    /**
     * 交换机名称
     */
    public static final String EXCHANGE_NAME = "kmis.and.mdp.master.exchange";

    /**
     * 死信交换机名称
     */
    public static final String DEAD_EXCHANGE_NAME = "dead.kmis.and.mdp.master.exchange";

    // 价策队列和路由
    /**
     * 队列名称：价策
     */
    public static final String QUEUE_NAME_PRICE_STRATEGY = "price.strategy.master.queue";

    /**
     * 死信队列名称：价策
     */
    public static final String DEAD_QUEUE_NAME_PRICE_STRATEGY = "dead.price.strategy.master.queue";

    /**
     * 路由key：价策
     */
    public static final String ROUTING_KEY_PRICE_STRATEGY = "price.strategy.master.key";

    /**
     * 死信路由key：价策
     */
    public static final String DEAD_ROUTING_KEY_PRICE_STRATEGY = "dead.price.strategy.master.key";

    // 厂编队列和路由
    /**
     * 队列名称：厂编
     */
    public static final String QUEUE_NAME_CUSTOMER_SERIAL = "customer.serial.master.queue";

    /**
     * 死信队列名称：厂编
     */
    public static final String DEAD_QUEUE_NAME_CUSTOMER_SERIAL = "dead.customer.serial.master.queue";

    /**
     * 路由key：厂编
     */
    public static final String ROUTING_KEY_CUSTOMER_SERIAL = "customer.serial.master.key";

    /**
     * 死信路由key：厂编
     */
    public static final String DEAD_ROUTING_KEY_CUSTOMER_SERIAL = "dead.customer.serial.master.key";

    @Bean
    public DirectExchange kmisAndMdpMasterExchange() {
        return ExchangeBuilder
                .directExchange(EXCHANGE_NAME)
                .durable(true)
                .build();
    }

    @Bean
    public DirectExchange deadKmisAndMdpMasterExchange() {
        return ExchangeBuilder
                .directExchange(DEAD_EXCHANGE_NAME)
                .durable(true)
                .build();
    }

    // 价策
    @Bean
    public Queue priceStrategyMasterQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_PRICE_STRATEGY)
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_PRICE_STRATEGY)
                .singleActiveConsumer()
                .build();
    }

    @Bean
    public Queue deadPriceStrategyMasterQueue() {
        return QueueBuilder
                .durable(DEAD_QUEUE_NAME_PRICE_STRATEGY)
                .build();
    }

    @Bean
    public Binding bindPriceStrategyMasterQueue() {
        return BindingBuilder
                .bind(priceStrategyMasterQueue())
                .to(kmisAndMdpMasterExchange())
                .with(ROUTING_KEY_PRICE_STRATEGY);
    }

    @Bean
    public Binding bindDeadPriceStrategyMasterQueue() {
        return BindingBuilder
                .bind(deadPriceStrategyMasterQueue())
                .to(deadKmisAndMdpMasterExchange())
                .with(DEAD_ROUTING_KEY_PRICE_STRATEGY);
    }
    
    // 厂编
    @Bean
    public Queue customerSerialMasterQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_CUSTOMER_SERIAL)
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_CUSTOMER_SERIAL)
                .singleActiveConsumer()
                .build();
    }

    @Bean
    public Queue deadCustomerSerialMasterQueue() {
        return QueueBuilder
                .durable(DEAD_QUEUE_NAME_CUSTOMER_SERIAL)
                .build();
    }

    @Bean
    public Binding bindCustomerSerialMasterQueue() {
        return BindingBuilder
                .bind(customerSerialMasterQueue())
                .to(kmisAndMdpMasterExchange())
                .with(ROUTING_KEY_CUSTOMER_SERIAL);
    }

    @Bean
    public Binding bindDeadCustomerSerialMasterQueue() {
        return BindingBuilder
                .bind(deadCustomerSerialMasterQueue())
                .to(deadKmisAndMdpMasterExchange())
                .with(DEAD_ROUTING_KEY_CUSTOMER_SERIAL);
    }
}