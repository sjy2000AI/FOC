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
public class RabbitmqWorkflowCompleteConfig {

    public static final String EXCHANGE_NAME = "workflow.complete.exchage";

    public static final String DEAD_EXCHANGE_NAME = "dead.workflow.complete.exchange";

    public static final String ROUTING_KEY = "complete.acrc.foc";


    /**
     * 流程结束更新流程状态的队列
     */
    public static final int QUEUE_NAME_COMPLETE_TTL = 10000;
    public static final String QUEUE_NAME_COMPLETE_WF = "workflow.complete.delay.queue";
    public static final String QUEUE_NAME_COMPLETE_WF_ROUTING_KEY = "#.complete.#";
    public static final String QUEUE_NAME_COMPLETE_WF_ROUTING_KEY_FULL = "workflow.complete.delay";
    public static final String DEAD_QUEUE_NAME_COMPLETE_WF = "dead.workflow.complete.delay.queue";
    public static final String DEAD_ROUTING_KEY_COMPLETE_WF = "dead.workflow.complete.delay.key";

    @Bean("workflowCompleteExchange")
    public TopicExchange topicExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.topicExchange(EXCHANGE_NAME).durable(true).build();
    }

    @Bean("workflowCompleteDeadExchange")
    public DirectExchange deadExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.directExchange(DEAD_EXCHANGE_NAME).durable(true).build();
    }

    @Bean("workflowCompleteQueue")
    public Queue workflowCompleteQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_COMPLETE_WF)
                .ttl(QUEUE_NAME_COMPLETE_TTL)
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_COMPLETE_WF)
                .build();
    }

    @Bean("workflowCompleteDeadQueue")
    public Queue workflowCompleteDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_NAME_COMPLETE_WF).build();
    }

    @Bean("workflowCompleteQueueBinding")
    public Binding bindWorkflowCompleteQueue() {
        return BindingBuilder
                .bind(workflowCompleteQueue())
                .to(topicExchange())
                .with(QUEUE_NAME_COMPLETE_WF_ROUTING_KEY);
    }

    @Bean("workflowCompleteDeadQueueBinding")
    public Binding bindWorkflowCompleteDeadQueue() {
        return BindingBuilder.bind(workflowCompleteDeadQueue()).to(deadExchange()).with(DEAD_ROUTING_KEY_COMPLETE_WF);
    }

    /**
     * 对账平台服务涉及到的流程结束后需要额外处理的队列;使用TTL实现延迟队列 延迟1分钟
     */
    public static final int QUEUE_NAME_ACRC_TTL = 60000;
    public static final String QUEUE_NAME_ACRC = "workflow.complete.acrc.queue";
    public static final String QUEUE_NAME_ACRC_ROUTING_KEY = "#.acrc.#";
    public static final String QUEUE_NAME_ACRC_ROUTING_KEY_FULL = "workflow.acrc";
    public static final String DEAD_QUEUE_NAME_ACRC = "dead.workflow.complete.acrc.queue";
    public static final String DEAD_ROUTING_KEY_ACRC = "dead.workflow.complete.acrc.key";

    @Bean("acrcWorkflowCompleteQueue")
    public Queue acrcQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_ACRC)
                .ttl(QUEUE_NAME_ACRC_TTL)
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_ACRC)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    @Bean("acrcWorkflowCompleteDeadQueue")
    public Queue acrcDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_NAME_ACRC).build();
    }

    @Bean("acrcWorkflowCompleteQueueBinding")
    public Binding bindAcrcQueue() {
        return BindingBuilder
                .bind(acrcQueue())
                .to(topicExchange())
                .with(QUEUE_NAME_ACRC_ROUTING_KEY);
    }

    @Bean("acrcWorkflowCompleteDeadQueueBinding")
    public Binding bindAcrcDeadQueue() {
        return BindingBuilder.bind(acrcDeadQueue()).to(deadExchange()).with(DEAD_ROUTING_KEY_ACRC);
    }


    /**
     * 差异处理服务涉及到的流程删除草稿队列
     */
    public static final int QUEUE_NAME_DIFF_TTL = 60000;
    public static final String QUEUE_NAME_DIFF = "workflow.complete.diff.queue";
    public static final String QUEUE_NAME_DIFF_ROUTING_KEY = "#.diff.#";
    public static final String QUEUE_NAME_DIFF_ROUTING_KEY_FULL = "workflow.diff";
    public static final String DEAD_QUEUE_NAME_DIFF = "dead.workflow.complete.diff.queue";
    public static final String DEAD_ROUTING_KEY_DIFF = "dead.workflow.complete.diff.key";

    @Bean("diffWorkflowCompleteQueue")
    public Queue diffQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_DIFF)
                .ttl(QUEUE_NAME_DIFF_TTL)
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_DIFF)
                .build();
    }

    @Bean("diffWorkflowCompleteDeadQueue")
    public Queue diffDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_NAME_DIFF).build();
    }

    @Bean("diffWorkflowCompleteQueueBinding")
    public Binding bindDiffQueue() {
        return BindingBuilder
                .bind(diffQueue())
                .to(topicExchange())
                .with(QUEUE_NAME_DIFF_ROUTING_KEY);
    }

    @Bean("diffWorkflowCompleteDeadQueueBinding")
    public Binding bindDiffDeadQueue() {
        return BindingBuilder.bind(diffDeadQueue()).to(deadExchange()).with(DEAD_ROUTING_KEY_DIFF);
    }

    /**
     * 瑕疵待办服务涉及到的流程结束后需要额外处理的队列:使用TTL实现延迟队列 延迟1分钟(FOC)
     */
    public static final int QUEUE_NAME_FOC_TTL = 60000;
    public static final String QUEUE_NAME_FOC = "workflow.complete.foc.queue";
    public static final String QUEUE_NAME_FOC_ROUTING_KEY = "#.foc.#";
    public static final String QUEUE_NAME_FOC_ROUTING_KEY_FULL = "workflow.foc";
    public static final String DEAD_QUEUE_NAME_FOC = "dead.workflow.complete.foc.queue";
    public static final String DEAD_ROUTING_KEY_FOC = "dead.workflow.complete.foc.key";

    @Bean("focWorkflowCompleteQueue")
    public Queue focQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_FOC)
                .ttl(QUEUE_NAME_FOC_TTL)
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_FOC)
                .build();
    }

    @Bean("focWorkflowCompleteDeadQueue")
    public Queue focDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_NAME_FOC).build();
    }

    @Bean("focWorkflowCompleteQueueBinding")
    public Binding bindFocQueue() {
        return BindingBuilder
                .bind(focQueue())
                .to(topicExchange())
                .with(QUEUE_NAME_FOC_ROUTING_KEY);
    }

    @Bean("focWorkflowCompleteDeadQueueBinding")
    public Binding bindFocDeadQueue() {
        return BindingBuilder.bind(focDeadQueue()).to(deadExchange()).with(DEAD_ROUTING_KEY_FOC);
    }
}
