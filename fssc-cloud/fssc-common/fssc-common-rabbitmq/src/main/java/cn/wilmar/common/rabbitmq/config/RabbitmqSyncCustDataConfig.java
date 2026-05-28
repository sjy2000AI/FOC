package cn.wilmar.common.rabbitmq.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.common.rabbitmq.config
 * @ClassName: RabbitmqSyncCustDataConfig
 * @Description: 同步客户数据至2.0系统RabbitMQ配置类
 * @Author: yangmingrui
 * @CreateAt: 2024-02-27 20:36
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-27 20:36
 * @Comments: 同步客户数据至2.0系统RabbitMQ配置类
 * @version: V1.0
 */
@Configuration
public class RabbitmqSyncCustDataConfig {

    /**
     * 生成对账批次用的MQ 交换机名称
     */
    public static final String EXCHANGE_NAME = "synccustdata.exchange";

    public static final String ROUTING_KEY = "synccustdata.key";

    /**
     * 生成对账批用的MQ 死信队列交换机名称
     */
    public static final String DEAD_EXCHANGE_NAME = "dead.synccustdata.exchange";

    /**
     * 生成对账批用的MQ 数据保存的QUEUE
     */
    public static final String QUEUE_NAME = "synccustdata.queue";

    /**
     * 生成对账批用的MQ 数据保存的QUEUE
     */
    public static final String DEAD_QUEUE_NAME = "dead.synccustdata.queue";

    /**
     * routing key 死信队列
     */
    public static final String DEAD_ROUTING_KEY = "dead.synccustdata.key";


    /**
     * @MethodName: fanoutExchange
     * @Description: 注册交换机
     * @Author: yangmingrui
     * @Date: 2024/1/11 17:24
     * @return: org.springframework.amqp.core.FanoutExchange
     */
    @Bean("syncCustDataExchange")
    public DirectExchange syncCustDataExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.directExchange(EXCHANGE_NAME).durable(true).build();
    }

    /**
     * @MethodName: deadExchange
     * @Description: 注册死信队列交换机
     * @Author: yangmingrui
     * @Date: 2024/1/11 17:25
     * @return: org.springframework.amqp.core.DirectExchange
     */
    @Bean("deadSyncCustDataFanoutExchange")
    public DirectExchange deadExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.directExchange(DEAD_EXCHANGE_NAME).durable(true).build();
    }

    /**
     * @MethodName: syncCustDataQueue
     * @Description: 同步客户对账数据的Queue
     * @Author: yangmingrui
     * @Date: 2024/1/11 17:26
     * @return: org.springframework.amqp.core.Queue
     */
    @Bean
    public Queue syncCustDataQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME)
                //死信交换机声明
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                //死信消息的路由key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                //消息过期时间设置 超出时间未消费成为死信
//                .ttl(MESSAGE_MAX_TTL)
//                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
//                .singleActiveConsumer()
                .build();
    }

    /**
     * @MethodName: deadSyncCustDataQueue
     * @Description: 同步客户对账数据的死信队列
     * @Author: yangmingrui
     * @Date: 2024/1/11 17:28
     * @return: org.springframework.amqp.core.Queue
     */
    @Bean
    public Queue deadSyncCustDataQueue() {
        return new Queue(DEAD_QUEUE_NAME);
    }

    /**
     * @MethodName: bindingSyncCustData
     * @Description: 同步客户对账数据的队列绑定交换机，指定routing key
     * @Author: yangmingrui
     * @Date: 2024/1/11 17:28
     * @return: org.springframework.amqp.core.Binding
     */
    @Bean
    public Binding bindingSyncCustData() {
        return BindingBuilder
                .bind(syncCustDataQueue())
                .to(syncCustDataExchange())
                .with(ROUTING_KEY);
    }

    /**
     * @MethodName: bindingDeadSyncCustData
     * @Description: 同步客户对账数据的死信队列绑定交换机，指定routing key
     * @Author: yangmingrui
     * @Date: 2024/1/11 17:31
     * @return: org.springframework.amqp.core.Binding
     */
    @Bean
    public Binding bindingDeadSyncCustData() {
        return BindingBuilder.bind(deadSyncCustDataQueue()).to(deadExchange()).with(DEAD_ROUTING_KEY);
    }
}
