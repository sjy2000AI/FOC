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
 * @Description: Acrc对账规则客户信贷范围账期控制类型变更RabbitMQ配置类
 * @Author: xinpu
 * @Date: 2024-06-25 14:31
 * @Version: v1.0
 **/
@Configuration
public class RabbitmqAcrcRuleCaConfig {

    /**
     * 交换机名称
     */
    public static final String EXCHANGE_NAME = "acrc.ruleca.exchange";
    /**
     * 死信队列交换机名称
     */
    public static final String DEAD_EXCHANGE_NAME = "dead.acrc.ruleca.exchange";
    /**
     * 路由key
     */
    public static final String ROUTING_KEY = "acrc.ruleca.key";
    /**
     * 死信路由key
     */
    public static final String DEAD_ROUTING_KEY = "dead.acrc.ruleca.key";
    /**
     * 对账规则客户信贷范围账期控制类型变更处理队列名
     */
    public static final String QUEUE_NAME = "acrc.ruleca.queue";
    /**
     * 对账规则客户信贷范围账期控制类型变更处理死信队列名
     */
    public static final String DEAD_QUEUE_NAME = "dead.acrc.ruleca.queue";


    /**
     * @Description 注册直连交换机
     * @return org.springframework.amqp.core.DirectExchange
     * @Author xinpu
     * @Date 2024-06-25 14:47
     */
    @Bean
    public DirectExchange acrcRuleCaExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.directExchange(EXCHANGE_NAME).durable(true).build();
    }

    /**
     * @Description 注册死信直连交换机
     * @return org.springframework.amqp.core.DirectExchange
     * @Author xinpu
     * @Date 2024-06-25 14:48
     */
    @Bean
    public DirectExchange deadAcrcRuleCaExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.directExchange(DEAD_EXCHANGE_NAME).durable(true).build();
    }

    /**
     * @Description Acrc对账规则客户信贷范围账期控制类型变更队列
     * @return org.springframework.amqp.core.Queue
     * @Author xinpu
     * @Date 2024-06-25 14:57
     */
    @Bean
    public Queue handleAcrcRuleCaQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME)
                //死信交换机声明
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                //死信消息的路由key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                //消息过期时间设置 超出时间未消费成为死信
                //.ttl(MESSAGE_MAX_TTL)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    /**
     * @Description Acrc对账规则客户信贷范围账期控制类型变更死信队列
     * @return org.springframework.amqp.core.Queue
     * @Author xinpu
     * @Date 2024-06-25 15:01
     */
    @Bean
    public Queue deadAcrcRuleCaQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_NAME).build();
    }

    /**
     * @Description 绑定交换机和队列，指定routing key
     * @return org.springframework.amqp.core.Binding
     * @Author xinpu
     * @Date 2024-06-25 15:02
     */
    @Bean
    public Binding bindingHandleAcrcRuleCaQueue() {
        return BindingBuilder.bind(handleAcrcRuleCaQueue())
                .to(acrcRuleCaExchange())
                .with(ROUTING_KEY);
    }

    /**
     * @Description 绑定死信交换机和队列，指定routing key
     * @return org.springframework.amqp.core.Binding
     * @Author xinpu
     * @Date 2024-06-25 15:05
     */
    @Bean
    public Binding bindingDeadHandleAcrcRuleCaData() {
        return BindingBuilder.bind(deadAcrcRuleCaQueue())
                .to(deadAcrcRuleCaExchange())
                .with(DEAD_ROUTING_KEY);
    }
}
