package cn.wilmar.common.rabbitmq.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.common.rabbitmq.config
 * @ClassName: RabbitmqAcrcBatchConfig
 * @Description: 生成对账批次RabbitMQ配置类
 * @Author: yangmingrui
 * @CreateAt: 2024-01-11 16:59
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-01-11 16:59
 * @Comments: 生成对账批次RabbitMQ配置类
 * @version: V1.0
 */
@Configuration
public class RabbitmqAcrcBatchConfig {

    /**
     * 生成对账批次用的MQ 交换机名称
     */
    public static final String EXCHANGE_NAME = "acrc.batch.exchange";

    /**
     * 生成对账批用的MQ 死信队列交换机名称
     */
    public static final String DEAD_EXCHANGE_NAME = "dead.acrc.batch.exchange";

    /**
     * 生成对账批用的QUEUE
     */
    public static final String QUEUE_NAME_GEN_BATCH = "acrc.gen.batch.queue";

    /**
     * 生成对账批用的QUEUE
     */
    public static final String QUEUE_NAME_GEN_BATCH_DIRECT = "acrc.gen.batch.direct.queue";

    /**
     * 更新开票状态的QUEUE
     */
    public static final String QUEUE_NAME_INVOICE_STATUS = "acrc.invoice.status.queue";

    /**
     * 更新未清状态的QUEUE
     */
    public static final String QUEUE_NAME_UNCLEAR_STATUS = "acrc.unclear.status.queue";

    /**
     * 自动匹配的QUEUE
     */
    public static final String QUEUE_NAME_AUTO_MATCH = "acrc.auto.match.queue";

    /**
     * 云砺财务数据的QUEUE
     */
    public static final String QUEUE_NAME_XFORCE_FI_DATA = "acrc.xforce.fi.data.queue";

    /**
     * 金税开票信息的QUEUE
     */
    public static final String QUEUE_NAME_TAX_BILLING = "acrc.tax.billing.queue";

    /**
     * 对账批次匹配处理的QUEUE
     */
    public static final String QUEUE_NAME_BATCH_MATCH = "acrc.batch.match.queue";

    /**
     * 死信队列的QUEUE
     */
    public static final String DEAD_QUEUE_NAME = "dead.acrc.batch.queue";

    /**
     * routing key 生成对账批次
     */
    public static final String ROUTING_KEY_GEN_BATCH = "acrc.gen.batch.key";

    /**
     * routing key 更新开票状态
     */
    public static final String ROUTING_KEY_INVOICE_STATUS = "acrc.invoice.status.key";

    /**
     * routing key 更新未清状态
     */
    public static final String ROUTING_KEY_UNCLEAR_STATUS = "acrc.unclear.status.key";

    /**
     * routing key 自动匹配
     */
    public static final String ROUTING_KEY_AUTO_MATCH = "acrc.auto.match.key";

    /**
     * routing key 云砺财务数据
     */
    public static final String ROUTING_KEY_XFORCE_FI_DATA = "acrc.xforce.fi.data.key";

    /**
     * routing key 云砺财务数据
     */
    public static final String ROUTING_KEY_TAX_BILLING = "acrc.tax.billing.key";

    /**
     * routing key 对账批次匹配
     */
    public static final String ROUTING_KEY_BATCH_MATCH = "acrc.batch.match.key";

    /**
     * routing key 死信队列
     */
    public static final String DEAD_ROUTING_KEY = "dead.acrc.batch.key";

    /**
     * routing key 生成直接对账批次
     */
    public static final String ROUTING_KEY_GEN_BATCH_DIRECT = "acrc.gen.batch.direct.key";

    /**
     * 生存时间ttl(Time To Live)为60s
     * 过期时间TTL表示可以对消息设置预期的时间,在这个时间内都可以被消费者接收获取;过了之后消息将自动被删除
     */
    public static final int MESSAGE_MAX_TTL = 60000;

    /**
     * @MethodName: acrcBatchExchange
     * @Description: 注册交换机
     * @Author: yangmingrui
     * @Date: 2024/3/13 17:27
     * @return: org.springframework.amqp.core.DirectExchange
     */
    @Bean
    public DirectExchange acrcBatchExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.directExchange(EXCHANGE_NAME).durable(true).build();
    }

    /**
     * @MethodName: deadAcrcBatchExchange
     * @Description: 注册死信队列交换机
     * @Author: yangmingrui
     * @Date: 2024/1/11 17:25
     * @return: org.springframework.amqp.core.DirectExchange
     */
    @Bean
    public DirectExchange deadAcrcBatchExchange() {
        return ExchangeBuilder.directExchange(DEAD_EXCHANGE_NAME).durable(true).build();
    }

    /**
     * @MethodName: genBatchQueue
     * @Description: 生成对账批次的Queue
     * @Author: yangmingrui
     * @Date: 2024/1/11 17:26
     * @return: org.springframework.amqp.core.Queue
     */
    @Bean
    public Queue genBatchQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_GEN_BATCH)
                //死信交换机声明
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                //死信消息的路由key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                //消息过期时间设置 超出时间未消费成为死信
//                .ttl(MESSAGE_MAX_TTL)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    @Bean
    public Queue genBatchDirectQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_GEN_BATCH_DIRECT)
                //死信交换机声明
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                //死信消息的路由key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                //消息过期时间设置 超出时间未消费成为死信
//                .ttl(MESSAGE_MAX_TTL)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    /**
     * @MethodName: invoiceStatusQueue
     * @Description: 更新开票状态的Queue
     * @Author: yangmingrui
     * @Date: 2024/1/11 17:26
     * @return: org.springframework.amqp.core.Queue
     */
    @Bean
    public Queue invoiceStatusQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_INVOICE_STATUS)
                //死信交换机声明
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                //死信消息的路由key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                //消息过期时间设置 超出时间未消费成为死信
//                .ttl(MESSAGE_MAX_TTL)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    /**
     * @MethodName: unclearStatusQueue
     * @Description: 更新未清状态的Queue
     * @Author: yangmingrui
     * @date: 2024/3/24 14:59
     * @return: org.springframework.amqp.core.Queue
     */
    @Bean
    public Queue unclearStatusQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_UNCLEAR_STATUS)
                //死信交换机声明
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                //死信消息的路由key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                //消息过期时间设置 超出时间未消费成为死信
//                .ttl(MESSAGE_MAX_TTL)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    /**
     * @MethodName: autoMatchQueue
     * @Description: 自动匹配对账批次队列
     * @Author: yangmingrui
     * @Date: 2024/5/25 20:05
     * @return: org.springframework.amqp.core.Queue
     */
    @Bean
    public Queue autoMatchQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_AUTO_MATCH)
                //死信交换机声明
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                //死信消息的路由key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                //消息过期时间设置 超出时间未消费成为死信
//                .ttl(MESSAGE_MAX_TTL)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    /**
     * @MethodName: xforceFiDataQueue
     * @Description: 云砺财务数据队列
     * @Author: yangmingrui
     * @Date: 2024/8/22 10:28
     * @return: org.springframework.amqp.core.Queue
     */
    @Bean
    public Queue xforceFiDataQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_XFORCE_FI_DATA)
                //死信交换机声明
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                //死信消息的路由key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                //消息过期时间设置 超出时间未消费成为死信
//                .ttl(MESSAGE_MAX_TTL)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    /**
     * @MethodName: taxBillingInfoQueue
     * @Description: 金税开票信息队列
     * @Author: yangmingrui
     * @Date: 2024/11/5 10:41
     * @return: org.springframework.amqp.core.Queue
     */
    @Bean
    public Queue taxBillingInfoQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_TAX_BILLING)
                //死信交换机声明
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                //死信消息的路由key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                //消息过期时间设置 超出时间未消费成为死信
//                .ttl(MESSAGE_MAX_TTL)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    /**
     * @MethodName: batchMatchQueue
     * @Description: 对账批次匹配队列
     * @Author: yangmingrui
     * @Date: 2025/1/7 17:28
     * @return: org.springframework.amqp.core.Queue
     */
    @Bean
    public Queue batchMatchQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_BATCH_MATCH)
                //死信交换机声明
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                //死信消息的路由key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                //消息过期时间设置 超出时间未消费成为死信
//                .ttl(MESSAGE_MAX_TTL)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
               .build();
    }

    /**
     * @MethodName: deadGenBatchQueue
     * @Description: 生成对账批次的死信队列
     * @Author: yangmingrui
     * @Date: 2024/1/11 17:28
     * @return: org.springframework.amqp.core.Queue
     */
    @Bean
    public Queue deadGenBatchQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_NAME).build();
    }

    /**
     * @MethodName: bindingGenBatchQueue
     * @Description: 生成对账批次的队列绑定交换机，指定routing key
     * @Author: yangmingrui
     * @Date: 2024/1/11 17:28
     * @return: org.springframework.amqp.core.Binding
     */
    @Bean
    public Binding bindingGenBatchQueue() {
        return BindingBuilder
                .bind(genBatchQueue())
                .to(acrcBatchExchange())
                .with(ROUTING_KEY_GEN_BATCH);
    }

    /**
     * @MethodName: bindingGenBatchQueue
     * @Description: 生成对账批次的队列绑定交换机，指定routing key
     * @Author: yangmingrui
     * @Date: 2024/1/11 17:28
     * @return: org.springframework.amqp.core.Binding
     */
    @Bean
    public Binding bindingGenBatchDirectQueue() {
        return BindingBuilder
                .bind(genBatchDirectQueue())
                .to(acrcBatchExchange())
                .with(ROUTING_KEY_GEN_BATCH_DIRECT);
    }

    /**
     * @MethodName: bindingInvoiceStatusQueue
     * @Description: 更新开票状态的队列绑定交换机，指定routing key
     * @Author: yangmingrui
     * @Date: 2024/3/13 17:33
     * @return: org.springframework.amqp.core.Binding
     */
    @Bean
    public Binding bindingInvoiceStatusQueue() {
        return BindingBuilder
                .bind(invoiceStatusQueue())
                .to(acrcBatchExchange())
                .with(ROUTING_KEY_INVOICE_STATUS);
    }

    /**
     * @MethodName: bindingUnclearStatusQueue
     * @Description: 更新未清状态的队列绑定交换机，指定routing key
     * @Author: yangmingrui
     * @Date: 2024/3/24 15:00
     * @return: org.springframework.amqp.core.Binding
     */
    @Bean
    public Binding bindingUnclearStatusQueue() {
        return BindingBuilder
                .bind(unclearStatusQueue())
                .to(acrcBatchExchange())
                .with(ROUTING_KEY_UNCLEAR_STATUS);
    }

    /**
     * @MethodName: bindingAutoMatchQueue
     * @Description: 自动匹配的队列绑定交换机，指定routing key
     * @Author: yangmingrui
     * @Date: 2024/5/25 20:07
     * @return: org.springframework.amqp.core.Binding
     */
    @Bean
    public Binding bindingAutoMatchQueue() {
        return BindingBuilder
                .bind(autoMatchQueue())
                .to(acrcBatchExchange())
                .with(ROUTING_KEY_AUTO_MATCH);
    }

    /**
     * @MethodName: bindingXforceFiDataQueue
     * @Description: 云砺财务数据队列绑定交换机，指定routing key
     * @Author: yangmingrui
     * @Date: 2024/8/22 10:29
     * @return: org.springframework.amqp.core.Binding
     */
    @Bean
    public Binding bindingXforceFiDataQueue() {
        return BindingBuilder
                .bind(xforceFiDataQueue())
                .to(acrcBatchExchange())
                .with(ROUTING_KEY_XFORCE_FI_DATA);
    }

    /**
     * @MethodName: bindingTaxBillingInfoQueue
     * @Description: 金税开票信息队列绑定交换机，指定routing key
     * @Author: yangmingrui
     * @Date: 2024/11/5 10:42
     * @return: org.springframework.amqp.core.Binding
     */
    @Bean
    public Binding bindingTaxBillingInfoQueue() {
        return BindingBuilder
                .bind(taxBillingInfoQueue())
                .to(acrcBatchExchange())
                .with(ROUTING_KEY_TAX_BILLING);
    }

    /**
     * @MethodName: bindingBatchMatchQueue
     * @Description: 对账批次匹配队列绑定交换机，指定routing key
     * @Author: yangmingrui
     * @Date: 2025/1/7 17:42
     * @return: org.springframework.amqp.core.Binding
     */
    @Bean
    public Binding bindingBatchMatchQueue() {
        return BindingBuilder
                .bind(batchMatchQueue())
                .to(acrcBatchExchange())
                .with(ROUTING_KEY_BATCH_MATCH);
    }

    /**
     * @MethodName: bindingDeadGenBatch
     * @Description: 生成对账批次的死信队列绑定交换机，指定routing key
     * @Author: yangmingrui
     * @Date: 2024/1/11 17:31
     * @return: org.springframework.amqp.core.Binding
     */
    @Bean
    public Binding bindingDeadGenBatch() {
        return BindingBuilder
                .bind(deadGenBatchQueue())
                .to(deadAcrcBatchExchange())
                .with(DEAD_ROUTING_KEY);
    }

}
