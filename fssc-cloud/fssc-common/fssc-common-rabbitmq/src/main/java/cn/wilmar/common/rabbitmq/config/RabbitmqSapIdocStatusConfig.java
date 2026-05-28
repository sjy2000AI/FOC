package cn.wilmar.common.rabbitmq.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 接收SAP IDOC状态回传
 * @date 2024/3/24 11:15
 */
@Configuration
public class RabbitmqSapIdocStatusConfig {

    public static final String EXCHANGE_NAME = "sap.idoc.exchange";

    public static final String ROUTING_KEY = "sap.idoc.key";

    public static final String DEAD_EXCHANGE_NAME = "dead.sap.idoc.exchange";

    public static final String QUEUE_NAME = "sap.idoc.queue";

    public static final String DEAD_QUEUE_NAME = "dead.sap.idoc.queue";

    public static final String DEAD_ROUTING_KEY = "dead.sap.idoc.key";

    @Bean("sapIdocStatusExchange")
    public DirectExchange sapIdocStatusExchange() {
        return ExchangeBuilder.directExchange(EXCHANGE_NAME).durable(true).build();
    }

    @Bean("sapIdocStatusDeadExchange")
    public DirectExchange sapIdocStatusDeadExchange() {
        return ExchangeBuilder.directExchange(DEAD_EXCHANGE_NAME).durable(true).build();
    }

    @Bean("sapIdocStatusQueue")
    public Queue queue() {
        return QueueBuilder
                .durable(QUEUE_NAME)
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    @Bean("sapIdocStatusDeadQueue")
    public Queue deadQueue() {
        return QueueBuilder
                .durable(DEAD_QUEUE_NAME)
                .build();
    }

    @Bean("sapIdocStatusBinding")
    public Binding binding() {
        return BindingBuilder
                .bind(queue())
                .to(sapIdocStatusExchange())
                .with(ROUTING_KEY);
    }

    @Bean("sapIdocStatusDeadBinding")
    public Binding deadBinding() {
        return BindingBuilder.bind(deadQueue()).to(sapIdocStatusDeadExchange()).with(DEAD_ROUTING_KEY);
    }
}
