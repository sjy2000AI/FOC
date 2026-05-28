package cn.wilmar.common.rabbitmq.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 客户主数据对应的rabbitmq配置类
 * @date 2023/12/27 14:28
 */
@Configuration
public class RabbitmqVendorDataConfig {
    /**
     * 交换机名称
     */
    public static final String EXCHANGE_NAME = "vendor.data.exchange";
    /**
     * 死信队列交换机名称
     */
    public static final String DEAD_EXCHANGE_NAME = "dead.vendor.data.exchange";
    /**
     * 队列
     */
    public static final String QUEUE_NAME_VENDOR_DATA = "vendor.data.queue";
    /**
     * 死信队列
     */
    public static final String DEAD_QUEUE_NAME = "dead.vendor.data.queue";
    /**
     * routing key
     */
    public static final String ROUTING_KEY = "vendor.data.key";
    /**
     * routing key 死信队列
     */
    public static final String DEAD_ROUTING_KEY = "dead.vendor.data.key";

    /**
     * 注册交换机
     */
    @Bean("vendorDataExchange")
    public DirectExchange vendorDataExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.directExchange(EXCHANGE_NAME).durable(true).build();
    }

    /**
     * 注册死信交换机
     */
    @Bean("vendorDataDeadExchange")
    public DirectExchange vendorDataDeadExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.directExchange(DEAD_EXCHANGE_NAME).durable(true).build();
    }

    /**
     * 注册QUEUE
     */
    @Bean("vendorDataQueue")
    public Queue vendorDataQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_VENDOR_DATA)
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                .singleActiveConsumer()
                .build();
    }

    /**
     * 注册死信队列
     *
     * @return Queue
     */
    @Bean("vendorDataDeadQueue")
    public Queue vendorDataDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_NAME).build();
    }

    /**
     * 绑定死信队列与死信交换机
     *
     * @return Binding
     */
    @Bean("bindingVendorDataDeadQueue")
    public Binding bindingVendorDataDeadQueue() {
        return BindingBuilder
                .bind(vendorDataDeadQueue())
                .to(vendorDataDeadExchange())
                .with(DEAD_ROUTING_KEY);
    }

    /**
     * 绑定数据队列与交换机
     *
     * @return Binding
     */
    @Bean("bindingVendorDataQueue")
    public Binding bindingVendorDataQueue() {
        return BindingBuilder
                .bind(vendorDataQueue())
                .to(vendorDataExchange())
                .with(ROUTING_KEY);
    }
}
