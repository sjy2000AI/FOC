package cn.wilmar.common.rabbitmq.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 接收MULE分发的关联关系数据和基础项数据MQ配置类
 * @date 2024/1/30 17:23
 */
@Configuration
public class RabbitmqMuleIBroadcastDataConfig {

    /**
     * 接收关联关系交换机
     */
    public static final String EXCHANGE_NAME = "mule.broadcast.exchange";
    /**
     * 接收关联关系死信队列交换机
     */
    public static final String DEAD_EXCHANGE_NAME = "dead.mule.broadcast.exchange";
    /**
     * 接收关联关系队列名称
     */
    public static final String QUEUE_NAME_BASIC = "mule.broadcast.basic.queue";
    public static final String QUEUE_NAME_RELATION = "mule.broadcast.relation.queue";

    /**
     * SAP提单队列
     */
    public static final String QUEUE_NAME_SAP_DELVO = "mule.broadcast.sap.delvo.queue";
    /**
     * SAP销售订单
     */
    public static final String QUEUE_NAME_SAP_SO = "mule.broadcast.sap.so.queue";
    /**
     * SAP系统发票
     */
    public static final String QUEUE_NAME_SAP_INVOICE = "mule.broadcast.sap.invoice.queue";
    /**
     * SAP HR员工信息
     */
    public static final String QUEUE_NAME_HR_USER = "mule.broadcast.hr.user.queue";
    /**
     * SAP HR组织信息
     */
    public static final String QUEUE_NAME_HR_ORG = "mule.broadcast.hr.org.queue";
    /**
     * SAP物料信息
     */
    public static final String QUEUE_NAME_SAP_MAT = "mule.broadcast.sap.mat.queue";

    /**
     * 死信队列
     */
    public static final String DEAD_QUEUE_NAME = "dead.mule.broadcast.queue";

    /**
     * 基础项的routing key
     */
    public static final String ROUTING_KEY_BASIC = "mule.broadcast.basic";
    /**
     * 关联关系(key:value类型数据)的routing key
     */
    public static final String ROUTING_KEY_RELATION = "mule.broadcast.relation";

    /**
     * SAP提单队列routing key
     */
    public static final String ROUTING_KEY_SAP_DELVO = "mule.broadcast.sap.delvo";
    /**
     * SAP销售订单routing key
     */
    public static final String ROUTING_KEY_SAP_SO = "mule.broadcast.sap.so";
    /**
     * SAP系统发票routing key
     */
    public static final String ROUTING_KEY_SAP_INVOICE = "mule.broadcast.sap.invoice";
    /**
     * SAP HR员工信息的routing key
     */
    public static final String ROUTING_KEY_HR_USER = "mule.broadcast.hr.user";
    /**
     * SAP HR组织信息的routing key
     */
    public static final String ROUTING_KEY_HR_ORG = "mule.broadcast.hr.org";
    /**
     * SAP物料信息的routing key
     */
    public static final String ROUTING_KEY_SAP_MAT = "mule.broadcast.sap.mat";
    /**
     * IAM员工信息
     */
    public static final String QUEUE_NAME_IAM_USER = "mule.broadcast.iam.user.queue";
    /**
     * IAM员工信息的routing key
     */
    public static final String ROUTING_KEY_IAM_USER = "mule.broadcast.iam.user";

    /**
     * SAP金税发票VAT数据队列
     */
    public static final String QUEUE_NAME_SAP_VAT_INVOICE = "mule.broadcast.sap.vat.invoice.queue";
    /**
     * SAP金税发票VAT数据routing key
     */
    public static final String ROUTING_KEY_SAP_VAT_INVOICE = "mule.broadcast.sap.vat.invoice";

    /**
     * 死信队列的routing key
     */
    public static final String DEAD_ROUTING_KEY = "dead.mule.broadcast";

    /**
     * ttl时间为30分钟
     */
    public static final int MESSAGE_MAX_TTL = 1800000;

    @Bean
    public DirectExchange muleBroadcastExchange() {
        return ExchangeBuilder.directExchange(EXCHANGE_NAME).durable(true).build();
    }

    @Bean
    public DirectExchange deadMuleBroadcastExchange() {
        return ExchangeBuilder.directExchange(DEAD_EXCHANGE_NAME).durable(true).build();
    }

    /**
     * 接收MDG/SAP通过MULE广播的基础项数据队列
     *
     * @param
     * @return: org.springframework.amqp.core.Queue
     * @author: zhanliangliang
     * @time: 2024/1/31 11:10
     */
    @Bean
    public Queue basicDataQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_BASIC)
                //死信交换机声明
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                //死信消息的路由key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                //消息过期时间设置 超出时间未消费成为死信
//                .ttl(MESSAGE_MAX_TTL)
                .build();
    }

    /**
     * 接收MDG/SAP通过MULE广播的关联关系数据队列
     *
     * @param
     * @return: org.springframework.amqp.core.Queue
     * @author: zhanliangliang
     * @time: 2024/1/31 14:12
     */
    @Bean
    public Queue relationDataQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_RELATION)
                //死信交换机声明
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                //死信消息的路由key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                //消息过期时间设置 超出时间未消费成为死信
//                .ttl(MESSAGE_MAX_TTL)
                .singleActiveConsumer()
                .build();
    }

    /**
     * @MethodName: sapDelvoQueue
     * @Description: 接收SAP提单数据队列
     * @Author: yangmingrui
     * @Date: 2024/3/9 13:35
     * @return: org.springframework.amqp.core.Queue
     */
    @Bean
    public Queue sapDelvoQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_SAP_DELVO)
                //死信交换机声明
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                //死信消息的路由key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                .build();
    }

    /**
     * @MethodName: sapSoQueue
     * @Description: 接收SAP销售订单数据队列
     * @Author: yangmingrui
     * @Date: 2024/3/9 13:50
     * @return: org.springframework.amqp.core.Queue
     */
    @Bean
    public Queue sapSoQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_SAP_SO)
                //死信交换机声明
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                //死信消息的路由key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                .build();
    }

    /**
     * @MethodName: sapInvoiceQueue
     * @Description: 接收SAP系统发票数据队列
     * @Author: yangmingrui
     * @Date: 2024/3/9 13:51
     * @return: org.springframework.amqp.core.Queue
     */
    @Bean
    public Queue sapInvoiceQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_SAP_INVOICE)
                //死信交换机声明
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                //死信消息的路由key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                .build();
    }

    /**
     * 接收SAP HR员工信息队列
     *
     * @param
     * @return: org.springframework.amqp.core.Queue
     * @author: zhanliangliang
     * @time: 2024/3/9 17:28
     */
    @Bean
    public Queue sapHrUserQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_HR_USER)
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                .build();
    }

    /**
     * 接收SAP HR组织信息队列
     *
     * @param
     * @return: org.springframework.amqp.core.Queue
     * @author: zhanliangliang
     * @time: 2024/3/9 17:29
     */
    @Bean
    public Queue sapHrOrgQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_HR_ORG)
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                .build();
    }

    /**
     * @MethodName: sapMatQueue
     * @Description: 接收SAP物料信息队列
     * @Author: yangmingrui
     * @Date: 2024/3/21 20:30
     * @return: org.springframework.amqp.core.Queue
     */
    @Bean
    public Queue sapMatQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_SAP_MAT)
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                .build();
    }

    /**
     * 接收IAM员工信息队列
     *
     * @param
     * @return org.springframework.amqp.core.Queue
     * @author zhoum
     * @date 2024年8月5日 15:54
     */
    @Bean
    public Queue iamUserQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_IAM_USER)
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                .build();
    }

    /**
     * 声明死信队列
     *
     * @param
     * @return: org.springframework.amqp.core.Queue
     * @author: zhanliangliang
     * @time: 2024/1/31 11:11
     */
    @Bean
    public Queue deadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_NAME).build();
    }

    /**
     * 绑定队列到交换机
     *
     * @param
     * @return: org.springframework.amqp.core.Binding
     * @author: zhanliangliang
     * @time: 2024/1/31 14:11
     */
    @Bean
    public Binding bindBasicDataQueue() {
        return BindingBuilder
                .bind(basicDataQueue())
                .to(muleBroadcastExchange())
                .with(ROUTING_KEY_BASIC);
    }

    @Bean
    public Binding bindRelationDataQueue() {
        return BindingBuilder
                .bind(relationDataQueue())
                .to(muleBroadcastExchange())
                .with(ROUTING_KEY_RELATION);
    }

    /**
     * @MethodName: bindSapDelvoQueue
     * @Description: 绑定SAP提单队列到交换机
     * @Author: yangmingrui
     * @Date: 2024/3/9 13:55
     * @return: org.springframework.amqp.core.Binding
     */
    @Bean
    public Binding bindSapDelvoQueue() {
        return BindingBuilder
                .bind(sapDelvoQueue())
                .to(muleBroadcastExchange())
                .with(ROUTING_KEY_SAP_DELVO);
    }

    /**
     * @MethodName: bindSapSoQueue
     * @Description: 绑定SAP销售订单队列到交换机
     * @Author: yangmingrui
     * @Date: 2024/3/9 13:56
     * @return: org.springframework.amqp.core.Binding
     */
    @Bean
    public Binding bindSapSoQueue() {
        return BindingBuilder
                .bind(sapSoQueue())
                .to(muleBroadcastExchange())
                .with(ROUTING_KEY_SAP_SO);
    }

    /**
     * @MethodName: bindSapInvoiceQueue
     * @Description: 绑定SAP系统发票队列到交换机
     * @Author: yangmingrui
     * @Date: 2024/3/9 13:56
     * @return: org.springframework.amqp.core.Binding
     */
    @Bean
    public Binding bindSapInvoiceQueue() {
        return BindingBuilder
                .bind(sapInvoiceQueue())
                .to(muleBroadcastExchange())
                .with(ROUTING_KEY_SAP_INVOICE);
    }

    /**
     * 将SAP HR员工信息队列绑定到交换机
     *
     * @param
     * @return: org.springframework.amqp.core.Binding
     * @author: zhanliangliang
     * @time: 2024/3/9 17:32
     */
    @Bean
    public Binding bindSapHrUserQueue() {
        return BindingBuilder
                .bind(sapHrUserQueue())
                .to(muleBroadcastExchange())
                .with(ROUTING_KEY_HR_USER);
    }

    /**
     * 将SAP HR组织信息队列绑定到交换机
     *
     * @param
     * @return: org.springframework.amqp.core.Binding
     * @author: zhanliangliang
     * @time: 2024/3/9 17:33
     */
    @Bean
    public Binding bindSapHrOrgQueue() {
        return BindingBuilder
                .bind(sapHrOrgQueue())
                .to(muleBroadcastExchange())
                .with(ROUTING_KEY_HR_ORG);
    }

    /**
     * @MethodName: bindSapMatQueue
     * @Description: 绑定SAP物料信息队列到交换机
     * @Author: yangmingrui
     * @Date: 2024/3/21 20:31
     * @return: org.springframework.amqp.core.Binding
     */
    @Bean
    public Binding bindSapMatQueue() {
        return BindingBuilder
                .bind(sapMatQueue())
                .to(muleBroadcastExchange())
                .with(ROUTING_KEY_SAP_MAT);
    }

    /**
     * 将IAM员工信息队列绑定到交换机
     *
     * @return: org.springframework.amqp.core.Binding
     * @author: zhoum
     * @date 2024年8月5日 15:54
     */
    @Bean
    public Binding bindIamUserQueue() {
        return BindingBuilder
                .bind(iamUserQueue())
                .to(muleBroadcastExchange())
                .with(ROUTING_KEY_IAM_USER);
    }

    /**
     * @MethodName: sapVatInvoiceQueue
     * @Description: 接收SAP金税发票VAT数据队列
     * @return: org.springframework.amqp.core.Queue
     */
    @Bean
    public Queue sapVatInvoiceQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_SAP_VAT_INVOICE)
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                .build();
    }

    /**
     * @MethodName: bindSapVatInvoiceQueue
     * @Description: 绑定SAP金税发票VAT队列到交换机
     * @return: org.springframework.amqp.core.Binding
     */
    @Bean
    public Binding bindSapVatInvoiceQueue() {
        return BindingBuilder
                .bind(sapVatInvoiceQueue())
                .to(muleBroadcastExchange())
                .with(ROUTING_KEY_SAP_VAT_INVOICE);
    }

    @Bean
    public Binding bindDeadMuleBroadcastQueue() {
        return BindingBuilder
                .bind(deadQueue())
                .to(deadMuleBroadcastExchange())
                .with(DEAD_ROUTING_KEY);
    }
}
