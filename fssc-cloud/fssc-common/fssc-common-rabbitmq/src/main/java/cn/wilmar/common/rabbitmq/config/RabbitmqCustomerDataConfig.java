package cn.wilmar.common.rabbitmq.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 客户主数据对应的rabbitmq配置类
 * @date 2023/12/27 14:28
 */
@Configuration
public class RabbitmqCustomerDataConfig {

    /**
     * 客户主数据用的MQ 交换机名称
     */
    public static final String EXCHANGE_NAME = "customerdata.exchage";

    public static final String ROUTING_KEY = "save.rule";

    /**
     * 客户主数据用的MQ 死信队列交换机名称
     */
    public static final String DEAD_EXCHANGE_NAME = "dead.customerdata.exchange";

    /**
     * 客户主数据用的MQ 数据保存的QUEUE
     */
    public static final String QUEUE_NAME_SAVE = "customerdata.save.queue";
    public static final String QUEUE_NAME_SAVE_ROUTING_KEY = "#.save.#";
    public static final String QUEUE_NAME_SAVE_ROUTING_KEY_FULL = "customerdata.save";
    public static final String DEAD_QUEUE_NAME_SAVE = "dead.customerdata.save.queue";

    /**
     * 客户主数据用的MQ 发起对账开票规则的QUEUE
     */
    public static final String QUEUE_NAME_ACRC_RULE = "customerdata.rule.queue";
    public static final String QUEUE_NAME_ACRC_RULE_ROUTING_KEY = "#.rule.#";
    public static final String QUEUE_NAME_ACRC_RULE_ROUTING_KEY_FULL = "customerdata.rule";
    public static final String DEAD_QUEUE_NAME_ACRC_RULE = "dead.customerdata.rule.queue";


    /**
     * routing key 死信队列
     */
    public static final String DEAD_ROUTING_KEY_SAVE = "dead.customerdata.save.key";
    public static final String DEAD_ROUTING_KEY_ACRC_RULE = "dead.customerdata.rule.key";


    /**
     * 注册交换机
     *
     * @param
     * @return: org.springframework.amqp.core.DirectExchange
     * @author: zhanliangliang
     * @time: 2023/12/27 14:35
     */
    @Bean("customerDataExchange")
    public TopicExchange customerDataExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.topicExchange(EXCHANGE_NAME).durable(true).build();
    }

    /**
     * 定义死信队列的交换机
     *
     * @param
     * @return: org.springframework.amqp.core.DirectExchange
     * @author: zhanliangliang
     * @time: 2023/12/27 17:00
     */
    @Bean("customerDataDeadExchange")
    public DirectExchange deadExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.directExchange(DEAD_EXCHANGE_NAME).durable(true).build();
    }

    /**
     * 保存客户主数据的QUEUE
     *
     * @param
     * @return: org.springframework.amqp.core.Queue
     * @author: zhanliangliang
     * @time: 2023/12/27 14:51
     */
    @Bean
    public Queue dataSaveQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_SAVE)
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_SAVE)
                .singleActiveConsumer()
                .build();
    }

    /**
     * 发起对账开票规则流程的QUEUE
     *
     * @param
     * @return: org.springframework.amqp.core.Queue
     * @author: zhanliangliang
     * @time: 2023/12/27 14:51
     */
    @Bean
    public Queue acrcRuleQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_ACRC_RULE)
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_ACRC_RULE)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    /**
     * 保存客户主数据的DEAD LETTER QUEUE
     *
     * @param
     * @return: org.springframework.amqp.core.Queue
     * @author: zhanliangliang
     * @time: 2023/12/27 17:18
     */
    @Bean
    public Queue deadDataSaveQueue() {
        return new Queue(DEAD_QUEUE_NAME_SAVE);
    }

    /**
     * 发起对账开票规则流程的DEAD LETTER QUEUE
     *
     * @param
     * @return: org.springframework.amqp.core.Queue
     * @author: zhanliangliang
     * @time: 2023/12/27 17:18
     */
    @Bean
    public Queue deadAcrcRuleQueue() {
        return new Queue(DEAD_QUEUE_NAME_ACRC_RULE);
    }

    /**
     * 保存客户主数据的队列绑定交换机，指定routing key
     *
     * @param
     * @return: org.springframework.amqp.core.Binding
     * @author: zhanliangliang
     * @time: 2023/12/27 14:56
     */
    @Bean
    public Binding bindingDataSave() {
        return BindingBuilder
                .bind(dataSaveQueue())
                .to(customerDataExchange())
                .with(QUEUE_NAME_SAVE_ROUTING_KEY);
    }

    /**
     * 保存客户主数据的死信队列绑定交换机，指定routing key
     *
     * @param
     * @return: org.springframework.amqp.core.Binding
     * @author: zhanliangliang
     * @time: 2023/12/27 17:22
     */
    @Bean
    public Binding bindingDeadDataSave() {
        return BindingBuilder.bind(deadDataSaveQueue()).to(deadExchange()).with(DEAD_ROUTING_KEY_SAVE);
    }

    /**
     * 发起对账开票规则流程队列绑定交换机，指定routing key
     *
     * @param
     * @return: org.springframework.amqp.core.Binding
     * @author: zhanliangliang
     * @time: 2023/12/27 14:58
     */
    @Bean
    public Binding bindingAcrcRule() {
        return BindingBuilder
                .bind(acrcRuleQueue())
                .to(customerDataExchange())
                .with(QUEUE_NAME_ACRC_RULE_ROUTING_KEY);
    }

    /**
     * 发起对账开票规则流程死信队列绑定交换机，指定routing key
     *
     * @param
     * @return: org.springframework.amqp.core.Binding
     * @author: zhanliangliang
     * @time: 2023/12/27 17:23
     */
    @Bean
    public Binding bindingDeadAcrcRule() {
        return BindingBuilder.bind(deadAcrcRuleQueue()).to(deadExchange()).with(DEAD_ROUTING_KEY_ACRC_RULE);
    }
}
