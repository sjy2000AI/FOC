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
 * @ClassName: RabbitmqAutoMatchRvConfig
 * @Description: 自动关联RV单rabbitmq配置类
 * @Author: yangmingrui
 * @CreateAt: 2025-05-16 16:09
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-05-16 16:09
 * @Comments: 自动关联RV单rabbitmq配置类
 * @version: V1.0
 */
@Configuration
public class RabbitmqAutoMatchRvConfig {

    /**
     * 自动关联RV单的MQ 交换机名称
     */
    public static final String EXCHANGE_NAME = "acrc.auto.mtch.rv.exchange";

    /**
     * 自动关联RV单的MQ 死信队列交换机名称
     */
    public static final String DEAD_EXCHANGE_NAME = "dead.acrc.auto.mtch.rv.exchange";

    /**
     * 自动关联RV单的QUEUE
     */
    public static final String QUEUE_NAME_AUTO_MTCH_RV = "acrc.auto.mtch.rv.queue";

    public static final String DEAD_QUEUE_NAME_AUTO_MTCH_RV = "dead.acrc.auto.mtch.rv.queue";

    public static final String ROUTING_KEY_AUTO_MTCH_RV = "acrc.auto.mtch.rv.key";
    public static final String DEAD_ROUTING_KEY_AUTO_MTCH_RV = "dead.acrc.auto.mtch.rv.key";

    @Bean
    public DirectExchange autoMtchRvExchage() {
        return ExchangeBuilder
                .directExchange(EXCHANGE_NAME)
                .durable(true)
                .build();
    }

    @Bean
    public DirectExchange deadAutoMtchRvExchage() {
        return ExchangeBuilder
                .directExchange(DEAD_EXCHANGE_NAME)
                .durable(true)
                .build();
    }

    @Bean
    public Queue autoMtchRvQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_AUTO_MTCH_RV)
                .deadLetterExchange(DEAD_QUEUE_NAME_AUTO_MTCH_RV)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_AUTO_MTCH_RV)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    @Bean
    public Queue deadAutoMtchRvQueue() {
        return QueueBuilder
                .durable(DEAD_QUEUE_NAME_AUTO_MTCH_RV)
                .build();
    }

    @Bean
    public Binding bindAutoMtchRvQueue() {
        return BindingBuilder
                .bind(autoMtchRvQueue())
                .to(autoMtchRvExchage())
                .with(ROUTING_KEY_AUTO_MTCH_RV);

    }

    @Bean
    public Binding bindDeadAutoMtchRvQueue() {
        return BindingBuilder
                .bind(deadAutoMtchRvQueue())
                .to(deadAutoMtchRvExchage())
                .with(DEAD_ROUTING_KEY_AUTO_MTCH_RV);
    }

}
