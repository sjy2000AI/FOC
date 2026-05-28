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
 * @ClassName: RabbitmqMailConfig
 * @Description: 发送邮件RabbitMQ配置类
 * @Author: yangmingrui
 * @CreateAt: 2025-04-23 17:40
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-23 17:40
 * @Comments: 发送邮件RabbitMQ配置类
 * @version: V1.0
 */
@Configuration
public class RabbitmqMailConfig {

    /**
     * 发送邮件的MQ 交换机名称
     */
    public static final String EXCHANGE_NAME = "sys.send.mail.exchange";

    /**
     * 发送邮件的MQ 死信队列交换机名称
     */
    public static final String DEAD_EXCHANGE_NAME = "dead.sys.send.mail.exchange";

    /**
     * 发送邮件用的QUEUE
     */
    public static final String QUEUE_NAME_SEND_MAIL = "sys.send.mail.queue";

    public static final String DEAD_QUEUE_NAME_SEND_MAIL = "dead.sys.send.mail.queue";

    public static final String ROUTING_KEY_SEND_MAIL = "sys.send.mail.key";
    public static final String DEAD_ROUTING_KEY_SEND_MAIL = "dead.sys.send.mail.key";

    @Bean
    public DirectExchange sendMailExchage() {
        return ExchangeBuilder
                .directExchange(EXCHANGE_NAME)
                .durable(true)
                .build();
    }

    @Bean
    public DirectExchange deadSendMailExchage() {
        return ExchangeBuilder
                .directExchange(DEAD_EXCHANGE_NAME)
                .durable(true)
                .build();
    }

    @Bean
    public Queue sendMailQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_SEND_MAIL)
                .deadLetterExchange(DEAD_QUEUE_NAME_SEND_MAIL)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_SEND_MAIL)
                .build();
    }

    @Bean
    public Queue deadSendMailQueue() {
        return QueueBuilder
                .durable(DEAD_QUEUE_NAME_SEND_MAIL)
                .build();
    }

    @Bean
    public Binding bindSendMailQueue() {
        return BindingBuilder
                .bind(sendMailQueue())
                .to(sendMailExchage())
                .with(ROUTING_KEY_SEND_MAIL);

    }

    @Bean
    public Binding bindDeadSendMailQueue() {
        return BindingBuilder
                .bind(deadSendMailQueue())
                .to(deadSendMailExchage())
                .with(DEAD_ROUTING_KEY_SEND_MAIL);
    }

}
