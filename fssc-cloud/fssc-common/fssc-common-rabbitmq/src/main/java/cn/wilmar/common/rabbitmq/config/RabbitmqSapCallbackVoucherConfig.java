package cn.wilmar.common.rabbitmq.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitmqSapCallbackVoucherConfig {

    /**
     * 交换机名称
     */
    public static final String SAP_VOUCHER_RESULT_CALLBACK_EXCHANGE_NAME = "sap.voucher.result.callback.exchange";

    /**
     * 死信交换机名称
     */
    public static final String SAP_VOUCHER_RESULT_CALLBACK_DEAD_EXCHANGE_NAME = "dead.sap.voucher.result.callback.exchange";

    /**
     * 队列
     */
    public static final String SAP_VOUCHER_RESULT_CALLBACK_QUEUE_NAME = "sap.voucher.result.callback.queue";

    /**
     * 死信队列
     */
    public static final String SAP_VOUCHER_RESULT_CALLBACK_DEAD_QUEUE_NAME = "dead.sap.voucher.result.callback.queue";

    /**
     * 队列routing key
     */
    public static final String SAP_VOUCHER_RESULT_CALLBACK_ROUTING_KEY = "sap.voucher.result.callback.key";

    /**
     * routing key 死信队列
     */
    public static final String SAP_VOUCHER_RESULT_CALLBACK_DEAD_ROUTING_KEY = "dead.sap.voucher.result.callback.key";

    /**
     * 交换机
     *
     * @return DirectExchange
     */
    @Bean
    public DirectExchange sapVoucherResultCallbackExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.directExchange(SAP_VOUCHER_RESULT_CALLBACK_EXCHANGE_NAME).durable(true).build();
    }

    /**
     * 死信队列交换机
     *
     * @return DirectExchange
     */
    @Bean
    public DirectExchange deadSapVoucherResultCallbackExchange() {
        return ExchangeBuilder.directExchange(SAP_VOUCHER_RESULT_CALLBACK_DEAD_EXCHANGE_NAME).durable(true).build();
    }

    /**
     * 死信队列
     *
     * @return Queue
     */
    @Bean
    public Queue deadSapVoucherResultCallbackQueue() {
        return QueueBuilder.durable(SAP_VOUCHER_RESULT_CALLBACK_DEAD_QUEUE_NAME).build();
    }

    /**
     * 绑定死信队列与死信交换机
     *
     * @return Binding
     */
    @Bean
    public Binding bindingDeadSapVoucherResultCallbackQueue() {
        return BindingBuilder
                .bind(deadSapVoucherResultCallbackQueue())
                .to(deadSapVoucherResultCallbackExchange())
                .with(SAP_VOUCHER_RESULT_CALLBACK_DEAD_ROUTING_KEY);
    }

    /**
     * 凭证业务数据队列
     *
     * @return Queue
     */
    @Bean
    public Queue sapVoucherResultCallbackQueue() {
        return QueueBuilder
                .durable(SAP_VOUCHER_RESULT_CALLBACK_QUEUE_NAME)
                //死信交换机声明
                .deadLetterExchange(SAP_VOUCHER_RESULT_CALLBACK_DEAD_EXCHANGE_NAME)
                //死信消息的路由key
                .deadLetterRoutingKey(SAP_VOUCHER_RESULT_CALLBACK_DEAD_ROUTING_KEY)
                .build();
    }

    /**
     * 绑定凭证业务数据队列
     *
     * @return Binding
     */
    @Bean
    public Binding bindSapVoucherResultCallbackQueue() {
        return BindingBuilder
                .bind(sapVoucherResultCallbackQueue())
                .to(sapVoucherResultCallbackExchange())
                .with(SAP_VOUCHER_RESULT_CALLBACK_ROUTING_KEY);
    }


}
