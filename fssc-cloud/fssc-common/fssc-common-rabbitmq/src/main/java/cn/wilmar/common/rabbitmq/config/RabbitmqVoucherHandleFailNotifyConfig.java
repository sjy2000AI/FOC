package cn.wilmar.common.rabbitmq.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitmqVoucherHandleFailNotifyConfig {
    /**
     * 凭证处理失败通知 交换机名称
     */
    public static final String EXCHANGE_NAME = "voucher.handle.fail.notify.topic.exchange";

    /**
     * 凭证处理失败通知 死信队列交换机名称
     */
    public static final String DEAD_EXCHANGE_NAME = "dead.voucher.handle.fail.notify.exchange";

    /**
     * 死信队列的QUEUE
     */
    public static final String DEAD_QUEUE_NAME = "dead.voucher.handle.fail.notify.queue";

    /**
     * routing key 死信队列
     */
    public static final String DEAD_ROUTING_KEY = "dead.voucher.handle.fail.notify.key";

    /**
     * 凭证业务数据失败邮件通知队列
     */
    public static final String QUEUE_NAME_VOUCHER_HANDLE_FAIL_MAIL_NOTIFY = "voucher.handle.fail.notify.mail.queue";
    /**
     * 邮件通知routing key
     */
    public static final String QUEUE_NAME_VOUCHER_HANDLE_FAIL_MAIL_NOTIFY_ROUTING_KEY = "#.mail.#";

    /**
     * 凭证业务数据失败企微通知队列
     */
    public static final String QUEUE_NAME_VOUCHER_HANDLE_FAIL_WX_NOTIFY = "voucher.handle.fail.notify.wx.queue";
    /**
     * 企微通知routing key
     */
    public static final String QUEUE_NAME_VOUCHER_HANDLE_FAIL_WX_NOTIFY_ROUTING_KEY = "#.wx.#";
    /**
     * 凭证业务数据失败短信队列
     */
    public static final String QUEUE_NAME_VOUCHER_HANDLE_FAIL_MSG_NOTIFY = "voucher.handle.fail.notify.msg.queue";
    /**
     * 短信通知routing key
     */
    public static final String QUEUE_NAME_VOUCHER_HANDLE_FAIL_MSG_NOTIFY_ROUTING_KEY = "#.msg.#";

    /**
     * 交换机
     *
     * @return DirectExchange
     */
    @Bean
    public TopicExchange topicExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.topicExchange(EXCHANGE_NAME).durable(true).build();
    }

    /**
     * 死信队列交换机
     *
     * @return DirectExchange
     */
    @Bean
    public DirectExchange deadExchange() {
        return ExchangeBuilder.directExchange(DEAD_EXCHANGE_NAME).durable(true).build();
    }

    /**
     * 死信队列
     *
     * @return Queue
     */
    @Bean
    public Queue notifyDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_NAME).build();
    }

    /**
     * 绑定死信队列与死信交换机
     *
     * @return Binding
     */
    @Bean
    public Binding bindingNotifyDeadQueue() {
        return BindingBuilder
                .bind(notifyDeadQueue())
                .to(deadExchange())
                .with(DEAD_ROUTING_KEY);
    }

    /**
     * 凭证生成失败邮件通知队列
     *
     * @return Queue
     */
    @Bean
    public Queue voucherHandleFailMailNotifyQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_VOUCHER_HANDLE_FAIL_MAIL_NOTIFY)
                //死信交换机声明
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                //死信消息的路由key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                .build();
    }

    /**
     * 绑定凭证生成失败邮件通知队列
     *
     * @return Binding
     */
    @Bean
    public Binding bindVoucherHandleFailMailNotifyQueue() {
        return BindingBuilder
                .bind(voucherHandleFailMailNotifyQueue())
                .to(topicExchange())
                .with(QUEUE_NAME_VOUCHER_HANDLE_FAIL_MAIL_NOTIFY_ROUTING_KEY);
    }

    /**
     * 凭证推送失败企业微信通知队列
     *
     * @return Queue
     */
    @Bean
    public Queue voucherHandleFailWxNotifyQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_VOUCHER_HANDLE_FAIL_WX_NOTIFY)
                //死信交换机声明
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                //死信消息的路由key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                .build();
    }

    /**
     * 绑定凭证推送失败企业微信通知队列
     *
     * @return Binding
     */
    @Bean
    public Binding bindVoucherHandleFailWxNotifyQueue() {
        return BindingBuilder
                .bind(voucherHandleFailWxNotifyQueue())
                .to(topicExchange())
                .with(QUEUE_NAME_VOUCHER_HANDLE_FAIL_WX_NOTIFY_ROUTING_KEY);
    }

    /**
     * 凭证记账失败短信通知队列
     *
     * @return Queue
     */
    @Bean
    public Queue voucherHandleFailMsgNotifyQueue() {
        return QueueBuilder
                .durable(QUEUE_NAME_VOUCHER_HANDLE_FAIL_MSG_NOTIFY)
                //死信交换机声明
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                //死信消息的路由key
                .deadLetterRoutingKey(DEAD_ROUTING_KEY)
                .build();
    }

    /**
     * 绑定凭证记账失败短信通知队列
     *
     * @return Binding
     */
    @Bean
    public Binding bindVoucherHandleFailMsgNotifyQueue() {
        return BindingBuilder
                .bind(voucherHandleFailMsgNotifyQueue())
                .to(topicExchange())
                .with(QUEUE_NAME_VOUCHER_HANDLE_FAIL_MSG_NOTIFY_ROUTING_KEY);
    }
}
