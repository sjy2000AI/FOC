package cn.wilmar.common.rabbitmq.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author shijunyi
 */
@Configuration
public class RabbitmqWorkFlawCreateConfig {
    /**
     * flaw 交换机名称
     * @author shijunyi
     */
    public static final String EXCHANGE_NAME_FLAW = "fop.flaw.exchange";
    public static final String DEAD_EXCHANGE_NAME_FLAW = "dead.fop.flaw.exchange";
    
    /**
     * flaw接收 queue
     * @author shijunyi
     */
    public static final String QUEUE_NAME_FLAW = "fop.flaw.queue";
    public static final String DEAD_QUEUE_NAME_FLAW = "dead.fop.flaw.queue";

    /**
     * routing key 审核结果
     */
    public static final String ROUTING_KEY_FLAW = "fop.flaw.key";

    public static final String DEAD_ROUTING_KEY_FLAW = "dead.fop.flaw.key";

    /**
     * ttl时间为30分钟
     */
    public static final int MESSAGE_MAX_TTL = 1800000;

    /**
     * 确保RabbitMQ队列、交换机等资源在启动时创建
     */
    @Bean(name = "flawRabbitAdmin")
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        RabbitAdmin rabbitAdmin = new RabbitAdmin(connectionFactory);
        rabbitAdmin.setAutoStartup(true);
        rabbitAdmin.setIgnoreDeclarationExceptions(true);
        return rabbitAdmin;
    }

    /**
     * 审核结果 交换机（direct）
     * @author shijunyi
     */
    @Bean
    public DirectExchange exchangeFlaw(){
        return ExchangeBuilder
                .directExchange(EXCHANGE_NAME_FLAW)
                .durable(true)
                .build();
    }

    /**
     * 审核结果 死信队列的交换机（direct）
     * @author shijunyi
     */
    @Bean
    public DirectExchange deadExchangeFlaw() {
        return ExchangeBuilder
                .directExchange(DEAD_EXCHANGE_NAME_FLAW)
                .durable(true)
                .build();
    }


    /**
     * 审核结果接收 的queue
     * @author shijunyi
     */
    @Bean
    public Queue queueFlaw() {
        return QueueBuilder
                // queue名称
                .durable(QUEUE_NAME_FLAW)
                // 死信交换机
                .deadLetterExchange(DEAD_QUEUE_NAME_FLAW)
                // 死信routing key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_FLAW)
                .build();
    }

    /**
     * 审核结果 的死信queue
     * @author shijunyi
     */
    @Bean
    public Queue deadQueueFlaw() {

        return new Queue(DEAD_QUEUE_NAME_FLAW, true, false, false);
    }

    /**
     * 审核结果的队列 绑定交换机，指定routing key
     * @author shijunyi
     */
    @Bean
    public Binding bindingFlaw() {
        return BindingBuilder
                .bind(queueFlaw())
                .to(exchangeFlaw())
                .with(ROUTING_KEY_FLAW);
    }

    /**
     * 审核结果死信队列 绑定交换机，指定routing key
     * @author shijunyi
     */
    @Bean
    public Binding deadBindingFlaw() {
        return BindingBuilder
                .bind(deadQueueFlaw())
                .to(deadExchangeFlaw())
                .with(DEAD_ROUTING_KEY_FLAW);
    }
}
