package cn.wilmar.common.rabbitmq.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.common.rabbitmq.config
 * @className: RabbitmqStacProcConfig
 * @description: 接收SAP收款信息后，发起流程
 * @author: guofeng5
 * @createAt: 2024-04-21 13:43
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-04-21 13:43
 * @comments: 接收SAP收款信息后，发起流程
 * @version: V1.0
 */
@Configuration
public class RabbitmqStacProcConfig {
    /**
     * 赊销客户应收清账申请用的MQ 交换机名称
     */
    public static final String EXCHANGE_NAME = "startstacproc.exchange";
    /**
     * 赊销客户应收清账申请的MQ 死信队列交换机名称
     */
    public static final String DEAD_EXCHANGE_NAME = "dead.startstacproc.exchange";
    /**
     * 赊销客户应收清账申请发起流程用的MQ 数据保存的QUEUE
     */
    public static final String QUEUE_NAME = "stacproc.queue";
    public static final String DEAD_QUEUE_NAME = "dead.stacproc.queue";
    /**
     * routing key 死信队列
     */
    public static final String DEAD_ROUTING_KEY = "dead.stacproc.key";

    /**
     * 发起赊销客户应收清账流程的routing key
     */
    public static final String ROUTING_KEY_STACPROC = "stac.proc";

    /**
     * @MethodName: fanoutExchange
     * @Description: 注册交换机
     * @Author: guof
     * @Date: 2024/4/21 14:05
     * @return: org.springframework.amqp.core.FanoutExchange
     */
    @Bean("StacProcFanoutExchange")
    public DirectExchange directExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.directExchange(EXCHANGE_NAME).durable(true).build();
    }

    /**
     * @MethodName: deadExchange
     * @Description: 注册死信队列交换机
     * @Author: guof
     * @Date: 2024/4/21 14:05
     * @return: org.springframework.amqp.core.DirectExchange
     */
    @Bean("deadStacProcFanoutExchange")
    public DirectExchange deadExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.directExchange(DEAD_EXCHANGE_NAME).durable(true).build();
    }

    /**
     * @MethodName: stacProcQueue
     * @Description: 赊销客户应收清账申请发起流程的Queue
     * @Author: guof
     * @Date: 2024/4/21 14:05
     * @return: org.springframework.amqp.core.Queue
     */
    @Bean
    public Queue stacProcQueue() {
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
     * @MethodName: deadStacProcQueue
     * @Description: 赊销客户应收清账申请发起流程的死信队列
     * @Author: guof
     * @Date: 2024/4/21 14:05
     * @return: org.springframework.amqp.core.Queue
     */
    @Bean
    public Queue deadStacProcQueue() {
        return new Queue(DEAD_QUEUE_NAME);
    }

    /**
     * @MethodName: bindingStacProcData
     * @Description: 赊销客户应收清账申请发起流程的队列绑定交换机，指定routing key
     * @Author: guof
     * @Date: 2024/1/11 17:28
     * @return: org.springframework.amqp.core.Binding
     */
    @Bean
    public Binding bindingStacProcData() {
        return BindingBuilder
                .bind(stacProcQueue())
                .to(directExchange())
                .with(ROUTING_KEY_STACPROC);
    }

    /**
     * @MethodName: bindingDeadStacProcQueue
     * @Description: 赊销客户应收清账申请发起流程的死信队列绑定交换机，指定routing key
     * @Author: guof
     * @Date: 2024/4/21 17:31
     * @return: org.springframework.amqp.core.Binding
     */
    @Bean
    public Binding bindingDeadStacProcQueue() {
        return BindingBuilder.bind(deadStacProcQueue()).to(deadExchange()).with(DEAD_ROUTING_KEY);
    }
}