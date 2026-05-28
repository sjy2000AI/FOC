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
 * @ClassName: RabbitmqPaymentCollectionConfig
 * @Description: 回款明细获取流程MQ配置类
 * @Author: yangmingrui
 * @CreateAt: 2026-02-05 16:56
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2026-02-05 16:56
 * @Comments: 回款明细获取流程MQ配置类
 * @version: V1.0
 */
@Configuration
public class RabbitmqPaymentCollectionConfig {

    /**
     * 回款明细获取流程用的MQ 交换机名称
     */
    public static final String EXCHANGE_NAME = "start.payment.collection.exchange";
    /**
     * 回款明细获取流程的MQ 死信队列交换机名称
     */
    public static final String DEAD_EXCHANGE_NAME = "dead.start.payment.collection.exchange";
    /**
     * 回款明细获取流程发起流程用的MQ 数据保存的QUEUE
     */
    public static final String QUEUE_NAME = "payment.collection.queue";
    public static final String DEAD_QUEUE_NAME = "dead.payment.collection.queue";
    /**
     * routing key 死信队列
     */
    public static final String DEAD_ROUTING_KEY = "dead.payment.collection.key";

    /**
     * 发起回款明细获取流程的routing key
     */
    public static final String ROUTING_KEY_START_PROC = "payment.collection.proc";

    /**
     * @MethodName: fanoutExchange
     * @Description: 注册交换机
     * @Author: yangmingrui
     * @Date: 2026-2-5 17:00:54
     * @return: org.springframework.amqp.core.FanoutExchange
     */
    @Bean("PaymentCollectionFanoutExchange")
    public DirectExchange directExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.directExchange(EXCHANGE_NAME).durable(true).build();
    }

    /**
     * @MethodName: deadExchange
     * @Description: 注册死信队列交换机
     * @Author: yangmingrui
     * @Date: 2026-2-5 17:01:22
     * @return: org.springframework.amqp.core.DirectExchange
     */
    @Bean("deadPaymentCollectionFanoutExchange")
    public DirectExchange deadExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.directExchange(DEAD_EXCHANGE_NAME).durable(true).build();
    }

    /**
     * @MethodName: paymentCollectionProcQueue
     * @Description: 回款明细获取流程发起流程的Queue
     * @Author: yangmingrui
     * @Date: 2026-2-5 17:01:27
     * @return: org.springframework.amqp.core.Queue
     */
    @Bean
    public Queue paymentCollectionProcQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME)
                //死信交换机声明
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                //死信消息的路由key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    /**
     * @MethodName: deadPaymentCollectionProcQueueProcQueue
     * @Description: 回款明细获取流程发起流程的死信队列
     * @Author: yangmingrui
     * @Date: 2026-2-5 17:01:31
     * @return: org.springframework.amqp.core.Queue
     */
    @Bean
    public Queue deadPaymentCollectionProcQueueProcQueue() {
        return new Queue(DEAD_QUEUE_NAME);
    }

    /**
     * @MethodName: bindingPaymentCollectionProcData
     * @Description: 回款明细获取流程发起流程的队列绑定交换机，指定routing key
     * @Author: yangmingrui
     * @Date: 2026-2-5 17:01:35
     * @return: org.springframework.amqp.core.Binding
     */
    @Bean
    public Binding bindingPaymentCollectionProcData() {
        return BindingBuilder
                .bind(paymentCollectionProcQueue())
                .to(directExchange())
                .with(ROUTING_KEY_START_PROC);
    }

    /**
     * @MethodName: bindingDeadPaymentCollectionProcQueue
     * @Description: 回款明细获取流程发起流程的死信队列绑定交换机，指定routing key
     * @Author: yangmingrui
     * @Date: 2026-2-5 17:01:40
     * @return: org.springframework.amqp.core.Binding
     */
    @Bean
    public Binding bindingDeadPaymentCollectionProcQueue() {
        return BindingBuilder.bind(deadPaymentCollectionProcQueueProcQueue()).to(deadExchange()).with(DEAD_ROUTING_KEY);
    }
    
}
