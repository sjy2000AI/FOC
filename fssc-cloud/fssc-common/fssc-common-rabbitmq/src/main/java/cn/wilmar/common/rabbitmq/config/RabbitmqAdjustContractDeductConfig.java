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
 * @ClassName: RabbitmqAdjustContractDeductConfig
 * @Description: 修正合同扣费rabbitmq配置类
 * @Author: yangmingrui
 * @CreateAt: 2025-12-23 20:08
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-12-23 20:08
 * @Comments: 修正合同扣费rabbitmq配置类
 * @version: V1.0
 */
@Configuration
public class RabbitmqAdjustContractDeductConfig {

    /**
     * 自动关联RV单的MQ 交换机名称
     */
    public static final String EXCHANGE_NAME = "acrc.adjust.contract.deduct.exchange";

    /**
     * 自动关联RV单的MQ 死信队列交换机名称
     */
    public static final String DEAD_EXCHANGE_NAME = "dead.acrc.adjust.contract.deduct.exchange";

    /**
     * 自动关联RV单的QUEUE
     */
    public static final String QUEUE_NAME_ADJUST_CONTRACT_DEDUCT = "acrc.adjust.contract.deduct.queue";

    public static final String DEAD_QUEUE_NAME_ADJUST_CONTRACT_DEDUCT = "dead.acrc.adjust.contract.deduct.queue";

    public static final String ROUTING_KEY_ADJUST_CONTRACT_DEDUCT = "acrc.adjust.contract.deduct.key";
    public static final String DEAD_ROUTING_KEY_ADJUST_CONTRACT_DEDUCT = "dead.acrc.adjust.contract.deduct.key";

    @Bean
    public DirectExchange adjustContractDeductExchage() {
        return ExchangeBuilder
                .directExchange(EXCHANGE_NAME)
                .durable(true)
                .build();
    }

    @Bean
    public DirectExchange deadAdjustContractDeductExchage() {
        return ExchangeBuilder
                .directExchange(DEAD_EXCHANGE_NAME)
                .durable(true)
                .build();
    }

    @Bean
    public Queue adjustContractDeductQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_ADJUST_CONTRACT_DEDUCT)
                .deadLetterExchange(DEAD_QUEUE_NAME_ADJUST_CONTRACT_DEDUCT)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_ADJUST_CONTRACT_DEDUCT)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    @Bean
    public Queue deadAdjustContractDeductQueue() {
        return QueueBuilder
                .durable(DEAD_QUEUE_NAME_ADJUST_CONTRACT_DEDUCT)
                .build();
    }

    @Bean
    public Binding bindAdjustContractDeductQueue() {
        return BindingBuilder
                .bind(adjustContractDeductQueue())
                .to(adjustContractDeductExchage())
                .with(ROUTING_KEY_ADJUST_CONTRACT_DEDUCT);

    }

    @Bean
    public Binding bindDeadAdjustContractDeductQueue() {
        return BindingBuilder
                .bind(deadAdjustContractDeductQueue())
                .to(deadAdjustContractDeductExchage())
                .with(DEAD_ROUTING_KEY_ADJUST_CONTRACT_DEDUCT);
    }

}
