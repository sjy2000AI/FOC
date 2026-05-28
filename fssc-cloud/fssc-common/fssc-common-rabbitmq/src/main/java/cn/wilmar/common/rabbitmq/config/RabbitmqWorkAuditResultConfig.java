package cn.wilmar.common.rabbitmq.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author kongjie
 * @version 1.0
 * @description: 智能审核结果接收的rabbitmq配置类
 * @date 2024/4/22 17:03
 */
@Configuration
public class RabbitmqWorkAuditResultConfig {
    /**
     * 审核结果接收 交换机名称
     * @author kongjie
     */
    public static final String EXCHANGE_NAME_AUDITRESULT = "work.auditresult.exchange";
    public static final String DEAD_EXCHANGE_NAME_AUDITRESULT = "dead.work.auditresult.exchange";

    /**
     * 审核结果接收(s3) 交换机名称
     */
    public static final String EXCHANGE_NAME_AUDITRESULT_S3 = "work.auditresult.exchange.s3";
    public static final String DEAD_EXCHANGE_NAME_AUDITRESULT_S3 = "dead.work.auditresult.exchange.s3";

    /**
     * 审核结果接收 queue
     * @author kongjie
     */
    public static final String QUEUE_NAME_AUDITRESULT = "work.auditresult.queue";
    public static final String DEAD_QUEUE_NAME_AUDITRESULT = "dead.work.auditresult.queue";

    /**
     * 审核结果接收(s3) queue
     * @author kongjie
     */
    public static final String QUEUE_NAME_AUDITRESULT_S3 = "work.auditresult.s3.queue";
    public static final String DEAD_QUEUE_NAME_AUDITRESULT_S3 = "dead.work.auditresult.s3.queue";

    /**
     * routing key 审核结果
     */
    public static final String ROUTING_KEY_AUDITRESULT = "work.auditresult.key";

    public static final String DEAD_ROUTING_KEY_AUDITRESULT = "dead.work.auditresult.key";

    /**
     * routing key 审核结果s3
     */
    public static final String ROUTING_KEY_AUDITRESULT_S3 = "work.auditresult.s3.key";

    public static final String DEAD_ROUTING_KEY_AUDITRESULT_S3 = "dead.work.auditresult.s3.key";

    /**
     * ttl时间为30分钟
     */
    public static final int MESSAGE_MAX_TTL = 60000;

    /**
     * 审核结果 交换机（direct）
     * @author kongjie
     */
    @Bean("exchangeAuditresult")
    public DirectExchange exchangeAuditresult(){
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder
                .directExchange(EXCHANGE_NAME_AUDITRESULT)
                .durable(true)
                .build();
    }

    /**
     * 审核结果s3 交换机（direct）
     * @author kongjie
     */
    @Bean("exchangeAuditresultS3")
    public DirectExchange exchangeAuditresultS3(){
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder
                .directExchange(EXCHANGE_NAME_AUDITRESULT_S3)
                .durable(true)
                .build();
    }

    /**
     * 审核结果 死信队列的交换机（direct）
     * @author kongjie
     */
    @Bean("deadExchangeAuditresult")
    public DirectExchange deadExchangeAuditresult() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder
                .directExchange(DEAD_EXCHANGE_NAME_AUDITRESULT)
                .durable(true)
                .build();
    }

    /**
     * 审核结果s3 死信队列的交换机（direct）
     * @author kongjie
     */
    @Bean("deadExchangeAuditresultS3")
    public DirectExchange deadExchangeAuditresultS3() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder
                .directExchange(DEAD_EXCHANGE_NAME_AUDITRESULT_S3)
                .durable(true)
                .build();
    }

    /**
     * 审核结果接收 的queue
     * @author kongjie
     */
    @Bean("queueAuditresult")
    public Queue queueAuditresult() {
        return QueueBuilder
                // queue名称
                .durable(QUEUE_NAME_AUDITRESULT)
                // 死信交换机
                .deadLetterExchange(DEAD_EXCHANGE_NAME_AUDITRESULT)
                // 死信routing key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_AUDITRESULT)
                .build();
    }

    /**
     * 审核结果接收s3 的queue
     * @author kongjie
     */
    @Bean("queueAuditresultS3")
    public Queue queueAuditresultS3() {
        return QueueBuilder
                // queue名称
                .durable(QUEUE_NAME_AUDITRESULT_S3)
                // 死信交换机
                .deadLetterExchange(DEAD_EXCHANGE_NAME_AUDITRESULT_S3)
                // 死信routing key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_AUDITRESULT_S3)
                .build();
    }

    /**
     * 审核结果 的死信queue
     * @author kongjie
     */
    @Bean("deadQueueAuditresult")
    public Queue deadQueueAuditresult() {
        return new Queue(DEAD_QUEUE_NAME_AUDITRESULT);
    }

    /**
     * 审核结果s3 的死信queue
     * @author kongjie
     */
    @Bean("deadQueueAuditresultS3")
    public Queue deadQueueAuditresultS3() {
        return new Queue(DEAD_QUEUE_NAME_AUDITRESULT_S3);
    }

    /**
     * 审核结果的队列 绑定交换机，指定routing key
     * @author kongjie
     */
    @Bean("bindingAuditresult")
    public Binding bindingAuditresult() {
        return BindingBuilder
                .bind(queueAuditresult())
                .to(exchangeAuditresult())
                .with(ROUTING_KEY_AUDITRESULT);
    }

    /**
     * 审核结果死信队列 绑定交换机，指定routing key
     * @author kongjie
     */
    @Bean("deadBindingAuditresult")
    public Binding deadBindingAuditresult() {
        return BindingBuilder
                .bind(deadQueueAuditresult())
                .to(deadExchangeAuditresult())
                .with(DEAD_ROUTING_KEY_AUDITRESULT);
    }

    /**
     * 审核结果的队列S3 绑定交换机，指定routing key
     * @author kongjie
     */
    @Bean("bindingAuditresultS3")
    public Binding bindingAuditresultS3() {
        return BindingBuilder
                .bind(queueAuditresultS3())
                .to(exchangeAuditresultS3())
                .with(ROUTING_KEY_AUDITRESULT_S3);
    }

    /**
     * 审核结果S3死信队列 绑定交换机，指定routing key
     * @author kongjie
     */
    @Bean("deadBindingAuditresultS3")
    public Binding deadBindingAuditresultS3() {
        return BindingBuilder
                .bind(deadQueueAuditresultS3())
                .to(deadExchangeAuditresultS3())
                .with(DEAD_ROUTING_KEY_AUDITRESULT_S3);
    }

}
