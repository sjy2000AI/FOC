package cn.wilmar.common.rabbitmq.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitmqWorkEpmCompleteConfig {
    /**
     * iam 交换机名称
     * @author shijunyi
     */
    public static final String EXCHANGE_NAME_COMPLETE = "fop.complete.exchange";
    public static final String DEAD_EXCHANGE_NAME_COMPLETE = "dead.fop.complete.exchange";
    /**
     * 审核结果接收 queue
     * @author shijunyi
     */
    public static final String QUEUE_NAME_COMPLETE = "fop.complete.queue";
    public static final String DEAD_QUEUE_NAME_COMPLETE = "dead.fop.complete.queue";

    /**
     * routing key 审核结果
     */
    public static final String ROUTING_KEY_COMPLETE = "fop.complete.key";

    public static final String DEAD_ROUTING_KEY_COMPLETE = "dead.fop.complete.key";

    /**
     * ttl时间为30分钟
     */
    public static final int MESSAGE_MAX_TTL = 1800000;

    /**
     * 确保RabbitMQ队列、交换机等资源在启动时创建
     */
    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        RabbitAdmin rabbitAdmin = new RabbitAdmin(connectionFactory);
        rabbitAdmin.setAutoStartup(true);
        rabbitAdmin.setIgnoreDeclarationExceptions(true);
        return rabbitAdmin;
    }

    /**
     * 审核结果 交换机（direct）
     * @author kongjie
     */
    @Bean
    public DirectExchange exchangeComplete(){
        return ExchangeBuilder
                .directExchange(EXCHANGE_NAME_COMPLETE)
                .durable(true)
                .build();
    }

    /**
     * 审核结果 死信队列的交换机（direct）
     * @author kongjie
     */
    @Bean
    public DirectExchange deadExchangeComplete() {
        return ExchangeBuilder
                .directExchange(DEAD_EXCHANGE_NAME_COMPLETE)
                .durable(true)
                .build();
    }


    /**
     * 审核结果接收 的queue
     * @author kongjie
     */
    @Bean
    public Queue queueComplete() {
        return QueueBuilder
                // queue名称
                .durable(QUEUE_NAME_COMPLETE)
                // 死信交换机
                .deadLetterExchange(DEAD_QUEUE_NAME_COMPLETE)
                // 死信routing key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_COMPLETE)
                .build();
    }

    /**
     * 审核结果 的死信queue
     * @author kongjie
     */
    @Bean
    public Queue deadQueueComplete() {

        return new Queue(DEAD_QUEUE_NAME_COMPLETE, true, false, false);
    }

    /**
     * 审核结果的队列 绑定交换机，指定routing key
     * @author kongjie
     */
    @Bean
    public Binding bindingComplete() {
        return BindingBuilder
                .bind(queueComplete())
                .to(exchangeComplete())
                .with(ROUTING_KEY_COMPLETE);
    }

    /**
     * 审核结果死信队列 绑定交换机，指定routing key
     * @author kongjie
     */
    @Bean
    public Binding deadBindingIam() {
        return BindingBuilder
                .bind(deadQueueComplete())
                .to(deadExchangeComplete())
                .with(DEAD_ROUTING_KEY_COMPLETE);
    }
}
