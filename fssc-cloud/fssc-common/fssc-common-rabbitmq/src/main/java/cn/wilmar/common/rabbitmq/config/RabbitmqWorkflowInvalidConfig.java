package cn.wilmar.common.rabbitmq.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Description: 流程结束的MQ配置
 * @Author: xinpu
 * @Date: 2024-10-25 9:10
 * @Version: v1.0
 **/
@Configuration
public class RabbitmqWorkflowInvalidConfig {

    public static final String EXCHANGE_NAME = "workflow.invalid.exchage";
    public static final String ROUTING_KEY = "acrc";
    public static final String DEAD_EXCHANGE_NAME = "dead.workflow.invalid.exchange";

    /**
     * 对账平台服务涉及到的流程作废队列
     */
    public static final String QUEUE_NAME_ACRC = "workflow.invalid.acrc.queue";
    public static final String QUEUE_NAME_ACRC_ROUTING_KEY = "#.acrc.#";
    public static final String QUEUE_NAME_ACRC_ROUTING_KEY_FULL = "workflow.invalid.acrc";
    public static final String DEAD_QUEUE_NAME_ACRC = "dead.workflow.invalid.acrc.queue";
    public static final String DEAD_ROUTING_KEY_ACRC = "dead.workflow.invalid.acrc.key";


    @Bean("workflowInvalidExchange")
    public TopicExchange topicExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.topicExchange(EXCHANGE_NAME).durable(true).build();
    }

    @Bean("workflowInvalidDeadExchange")
    public DirectExchange deadExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.directExchange(DEAD_EXCHANGE_NAME).durable(true).build();
    }

    @Bean("acrcWorkflowInvalidQueue")
    public Queue acrcQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_ACRC)
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_ACRC)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    @Bean("acrcWorkflowInvalidDeadQueue")
    public Queue acrcDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_NAME_ACRC).build();
    }

    @Bean("acrcWorkflowInvalidQueueBinding")
    public Binding bindAcrcQueue() {
        return BindingBuilder
                .bind(acrcQueue())
                .to(topicExchange())
                .with(QUEUE_NAME_ACRC_ROUTING_KEY);
    }

    @Bean("acrcWorkflowInvalidDeadQueueBinding")
    public Binding bindAcrcDeadQueue() {
        return BindingBuilder.bind(acrcDeadQueue()).to(deadExchange()).with(DEAD_ROUTING_KEY_ACRC);
    }
}
