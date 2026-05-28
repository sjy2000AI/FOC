package cn.wilmar.common.rabbitmq.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RedConfirmOrderReqCallbackConfig {

    /**
     * 凭证业务单据数据用的MQ 交换机名称
     */
    public static final String EXCHANGE_NAME = "red.confirm.order.req.callback.exchange";

    /**
     * 凭证业务数据用的MQ 死信队列交换机名称
     */
    public static final String DEAD_EXCHANGE_NAME = "dead.red.confirm.order.req.callback.exchange";

    /**
     * 凭证业务数据队列
     */
    public static final String QUEUE_NAME = "red.confirm.order.req.callback.queue";

    /**
     * 死信队列的QUEUE
     */
    public static final String DEAD_QUEUE_NAME = "dead.red.confirm.order.req.callback.queue";

    /**
     * 凭证业务数据队列routing key
     */
    public static final String ROUTING_KEY = "red.confirm.order.req.callback.key";

    /**
     * routing key 死信队列
     */
    public static final String DEAD_ROUTING_KEY = "dead.red.confirm.order.req.callback.key";

    /**
     * 生存时间ttl(Time To Live)为60s
     * 过期时间TTL表示可以对消息设置预期的时间,在这个时间内都可以被消费者接收获取;过了之后消息将自动被删除
     */
    public static final int MESSAGE_MAX_TTL = 60000;

    /**
     * 凭证业务数据交换机
     *
     * @return DirectExchange
     */
    @Bean
    public DirectExchange redConfirmOrderReqCallbackExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.directExchange(EXCHANGE_NAME).durable(true).build();
    }

    /**
     * 死信队列交换机
     *
     * @return DirectExchange
     */
    @Bean
    public DirectExchange deadRedConfirmOrderReqCallbackExchange() {
        return ExchangeBuilder.directExchange(DEAD_EXCHANGE_NAME).durable(true).build();
    }

    /**
     * 死信队列
     *
     * @return Queue
     */
    @Bean
    public Queue deadRedConfirmOrderReqCallbackQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_NAME).build();
    }

    /**
     * 绑定死信队列与死信交换机
     *
     * @return Binding
     */
    @Bean
    public Binding bindingDeadRedConfirmOrderReqCallbackQueue() {
        return BindingBuilder
                .bind(deadRedConfirmOrderReqCallbackQueue())
                .to(deadRedConfirmOrderReqCallbackExchange())
                .with(DEAD_ROUTING_KEY);
    }

    /**
     * 凭证业务数据队列
     *
     * @return Queue
     */
    @Bean
    public Queue redConfirmOrderReqCallbackQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME)
                //死信交换机声明
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                //死信消息的路由key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                .build();
    }

    /**
     * 绑定凭证业务数据队列
     *
     * @return Binding
     */
    @Bean
    public Binding bindRedConfirmOrderReqCallbackQueue() {
        return BindingBuilder
                .bind(redConfirmOrderReqCallbackQueue())
                .to(redConfirmOrderReqCallbackExchange())
                .with(ROUTING_KEY);
    }
}
