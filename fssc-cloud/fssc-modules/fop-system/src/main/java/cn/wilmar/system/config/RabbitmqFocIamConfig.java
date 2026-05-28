package cn.wilmar.system.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitmqFocIamConfig {
    /**
     * iam 交换机名称
     * @author shijunyi
     */
    public static final String EXCHANGE_NAME_IAM = "fop.iam.exchange";
    public static final String DEAD_EXCHANGE_NAME_IAM = "dead.fop.iam.exchange";
    /**
     * 审核结果接收 queue
     * @author kongjie
     */
    public static final String QUEUE_NAME_IAM = "fop.iam.queue";
    public static final String DEAD_QUEUE_NAME_IAM = "dead.fop.iam.queue";

    /**
     * routing key 审核结果
     */
    public static final String ROUTING_KEY_IAM_USER = "fop.iam.key";

    public static final String DEAD_ROUTING_KEY_IAM_USER = "dead.fop.iam.key";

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
    public DirectExchange exchangeIam(){
        return ExchangeBuilder
                .directExchange(EXCHANGE_NAME_IAM)
                .durable(true)
                .build();
    }

    /**
     * 审核结果 死信队列的交换机（direct）
     * @author kongjie
     */
    @Bean
    public DirectExchange deadExchangeIam() {
        return ExchangeBuilder
                .directExchange(DEAD_EXCHANGE_NAME_IAM)
                .durable(true)
                .build();
    }


    /**
     * 审核结果接收 的queue
     * @author kongjie
     */
    @Bean
    public Queue queueIam() {
        return QueueBuilder
                // queue名称
                .durable(QUEUE_NAME_IAM)
                // 死信交换机
                .deadLetterExchange(DEAD_EXCHANGE_NAME_IAM)
                // 死信routing key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_IAM_USER)
                .build();
    }

    /**
     * 审核结果 的死信queue
     * @author kongjie
     */
    @Bean
    public Queue deadQueueIam() {

        return new Queue(DEAD_QUEUE_NAME_IAM, true, false, false);
    }

    /**
     * 审核结果的队列 绑定交换机，指定routing key
     * @author kongjie
     */
    @Bean
    public Binding bindingIam() {
        return BindingBuilder
                .bind(queueIam())
                .to(exchangeIam())
                .with(ROUTING_KEY_IAM_USER);
    }

    /**
     * 审核结果死信队列 绑定交换机，指定routing key
     * @author kongjie
     */
    @Bean
    public Binding deadBindingIam() {
        return BindingBuilder
                .bind(deadQueueIam())
                .to(deadExchangeIam())
                .with(DEAD_ROUTING_KEY_IAM_USER);
    }
}
