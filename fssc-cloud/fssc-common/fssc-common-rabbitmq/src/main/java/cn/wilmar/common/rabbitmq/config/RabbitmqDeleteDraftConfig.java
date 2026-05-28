package cn.wilmar.common.rabbitmq.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 删除草稿的MQ
 * @date 2024/4/14 11:34
 */
@Configuration
public class RabbitmqDeleteDraftConfig {

    public static final String EXCHANGE_NAME = "deletedraft.exchage";
    public static final String ROUTING_KEY = "acrc";

    public static final String DEAD_EXCHANGE_NAME = "dead.deletedraft.exchange";

    /**
     * 对账平台服务涉及到的流程删除草稿队列
     */
    public static final String QUEUE_NAME_ACRC = "deletedraft.acrc.queue";
    public static final String QUEUE_NAME_ACRC_ROUTING_KEY = "#.acrc.#";
    public static final String QUEUE_NAME_ACRC_ROUTING_KEY_FULL = "deletedraft.acrc";
    public static final String DEAD_QUEUE_NAME_ACRC = "dead.deletedraft.acrc.queue";
    public static final String DEAD_ROUTING_KEY_ACRC = "dead.deletedraft.acrc.key";
    /**
     * 差异处理服务涉及到的流程删除草稿队列
     */
    public static final String QUEUE_NAME_DIFF = "deletedraft.diff.queue";
    public static final String QUEUE_NAME_DIFF_ROUTING_KEY = "#.diff.#";
    public static final String QUEUE_NAME_DIFF_ROUTING_KEY_FULL = "deletedraft.diff";
    public static final String DEAD_QUEUE_NAME_DIFF = "dead.deletedraft.diff.queue";
    public static final String DEAD_ROUTING_KEY_DIFF = "dead.deletedraft.diff.key";

    @Bean("deleteDraftExchange")
    public TopicExchange topicExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.topicExchange(EXCHANGE_NAME).durable(true).build();
    }

    @Bean("deleteDraftDeadExchange")
    public DirectExchange deadExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.directExchange(DEAD_EXCHANGE_NAME).durable(true).build();
    }

    @Bean("acrcDeleteDraftQueue")
    public Queue acrcQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_ACRC)
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_ACRC)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    @Bean("acrcDeleteDraftDeadQueue")
    public Queue acrcDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_NAME_ACRC).build();
    }

    @Bean("acrcDeleteDraftQueueBinding")
    public Binding bindAcrcQueue() {
        return BindingBuilder
                .bind(acrcQueue())
                .to(topicExchange())
                .with(QUEUE_NAME_ACRC_ROUTING_KEY);
    }

    @Bean("acrcDeleteDraftDeadQueueBinding")
    public Binding bindAcrcDeadQueue() {
        return BindingBuilder.bind(acrcDeadQueue()).to(deadExchange()).with(DEAD_ROUTING_KEY_ACRC);
    }

    @Bean("diffDeleteDraftQueue")
    public Queue diffQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_DIFF)
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_DIFF)
                .build();
    }

    @Bean("diffDeleteDraftDeadQueue")
    public Queue diffDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_NAME_DIFF).build();
    }

    @Bean("diffDeleteDraftQueueBinding")
    public Binding bindDiffQueue() {
        return BindingBuilder
                .bind(diffQueue())
                .to(topicExchange())
                .with(QUEUE_NAME_DIFF_ROUTING_KEY);
    }

    @Bean("diffDeleteDraftDeadQueueBinding")
    public Binding bindDiffDeadQueue() {
        return BindingBuilder.bind(diffDeadQueue()).to(deadExchange()).with(DEAD_ROUTING_KEY_DIFF);
    }
}
