package cn.wilmar.common.rabbitmq.config;

import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.redis.service.RedisService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author zhoum
 * @version 1.0
 * @description OA广播方式通用的MQ
 * @date 2024年7月16日 15:31
 */
@Configuration
public class RabbitmqOaBroadcastConfig {

    private final RedisService redisService;
    public static final String OA_WAIT_TASK_QUEUE_TTL = "oa_wait_task_queue_ttl";

    public static final String EXCHANGE_NAME = "oa.broadcast.srv.exchange";
    public static final String DEAD_EXCHANGE_NAME = "dead.oa.broadcast.srv.exchange";
    public static final String BASIC_PREFIX = "oa.broadcast.srv.";
    public static final String DEAD_BASIC_PREFIX = "dead.oa.broadcast.srv.";

    @Autowired
    public RabbitmqOaBroadcastConfig(RedisService redisService) {
        this.redisService = redisService;
    }

    @Bean("oaBroadcastSrvExchange")
    public DirectExchange oaBroadcastExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.directExchange(EXCHANGE_NAME).durable(true).build();
    }

    @Bean("oaBroadcastSrvDeadExchange")
    public DirectExchange deadOaBroadcastExchange() {
        //durable(true)交换机持久化，mq重启也不会消失
        return ExchangeBuilder.directExchange(DEAD_EXCHANGE_NAME).durable(true).build();
    }

    private int getDelayQueueTtl() {
        String waitTaskQueueTtl = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + OA_WAIT_TASK_QUEUE_TTL);
        if (StringUtils.isNotEmpty(waitTaskQueueTtl) && StringUtils.isNumeric(waitTaskQueueTtl)) {
            return Integer.parseInt(waitTaskQueueTtl);
        }

        //默认值10s
        return 10000;
    }

    /**
     * 对账平台服务涉及到OA广播服务的队列
     */
    //清账
    public static final String QUEUE_NAME_ACCOUNT_VOUCHER = BASIC_PREFIX + "acrc.stac.queue";
    public static final String DEAD_QUEUE_ACCOUNT_VOUCHER = DEAD_BASIC_PREFIX + "acrc.stac.queue";
    public static final String ROUTING_KEY_ACCOUNT_VOUCHER = BASIC_PREFIX + "accountVoucher";
    public static final String DEAD_ROUTING_KEY_ACCOUNT_VOUCHER = DEAD_BASIC_PREFIX + "accountVoucher";

    @Bean("acrcStacQueueBinding")
    public Binding bindAccountVoucherQueue() {
        return BindingBuilder.bind(accountVoucherQueue()).to(oaBroadcastExchange()).with(ROUTING_KEY_ACCOUNT_VOUCHER);
    }

    @Bean("acrcStacQueue")
    public Queue accountVoucherQueue() {
        return QueueBuilder.durable(QUEUE_NAME_ACCOUNT_VOUCHER)
                .ttl(getDelayQueueTtl())
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_ACCOUNT_VOUCHER)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    @Bean("acrcStacDeadQueueBinding")
    public Binding bindAccountVoucherDeadQueue() {
        return BindingBuilder.bind(accountVoucherDeadQueue()).to(deadOaBroadcastExchange()).with(DEAD_ROUTING_KEY_ACCOUNT_VOUCHER);
    }

    @Bean("acrcStacDeadQueue")
    public Queue accountVoucherDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_ACCOUNT_VOUCHER).build();
    }

    // 价差借贷项服务
    public static final String QUEUE_NAME_SPREAD_LOAN_ITEM = BASIC_PREFIX + "spread.loan.queue";
    public static final String DEAD_QUEUE_SPREAD_LOAN_ITEM = DEAD_BASIC_PREFIX + "spread.loan.queue";
    public static final String ROUTING_KEY_SPREAD_LOAN_ITEM = BASIC_PREFIX + "spreadLoanItem";
    public static final String DEAD_ROUTING_KEY_SPREAD_LOAN_ITEM = DEAD_BASIC_PREFIX + "spreadLoanItem";

    // 票折等待节点-自动分摊
    public static final String QUEUE_NAME_BILL_MRTL_SHARE = BASIC_PREFIX + "bill.mrtl.queue";
    public static final String DEAD_QUEUE_BILL_MRTL_SHARE = DEAD_BASIC_PREFIX + "bill.mrtl.queue";
    // oa服务名
    public static final String ROUTING_KEY_BILL_MRTL_SHARE = BASIC_PREFIX + "billAutoShareMrtl";
    public static final String DEAD_ROUTING_KEY_BILL_MRTL_SHARE = DEAD_BASIC_PREFIX + "billMrtlItem";

    // 票折等待节点-借贷项调整
    public static final String QUEUE_NAME_BILL_LOAN_ITEM = BASIC_PREFIX + "bill.loan.queue";
    public static final String DEAD_QUEUE_BILL_LOAN_ITEM = DEAD_BASIC_PREFIX + "bill.loan.queue";
    // oa服务名
    public static final String ROUTING_KEY_BILL_LOAN_ITEM = BASIC_PREFIX + "billHandleLoan";
    public static final String DEAD_ROUTING_KEY_BILL_LOAN_ITEM = DEAD_BASIC_PREFIX + "billLoanItem";

    // 票折等待节点-合同条款冲销
    public static final String QUEUE_NAME_CONTRACT_TERM_WRITEOFF = BASIC_PREFIX + "bill.contract.writeoff.queue";
    public static final String DEAD_QUEUE_CONTRACT_TERM_WRITEOFF = DEAD_BASIC_PREFIX + "bill.contract.writeoff.queue";
    // oa服务名
    public static final String ROUTING_KEY_CONTRACT_TERM_WRITEOFF = BASIC_PREFIX + "contractWriteoff";
    public static final String DEAD_ROUTING_KEY_CONTRACT_TERM_WRITEOFF = DEAD_BASIC_PREFIX + "contractWriteoff";

    // 红字特殊流程等待节点-申请红字确认单
    public static final String QUEUE_NAME_APPLY_RED_INVOICE = BASIC_PREFIX + "apply.red.invoice.queue";
    public static final String DEAD_QUEUE_APPLY_RED_INVOICE = DEAD_BASIC_PREFIX + "apply.red.invoice.queue";
    //todo oa服务名
    public static final String ROUTING_KEY_APPLY_RED_INVOICE = BASIC_PREFIX + "applyRedInvoice";
    public static final String DEAD_ROUTING_KEY_APPLY_RED_INVOICE = DEAD_BASIC_PREFIX + "applyRedInvoice";

    // 红字特殊流程等待节点-确认红字确认单
    public static final String QUEUE_NAME_CONFIRM_RED_INVOICE = BASIC_PREFIX + "confirm.red.invoice.queue";
    public static final String DEAD_QUEUE_CONFIRM_RED_INVOICE = DEAD_BASIC_PREFIX + "confirm.red.invoice.queue";
    //todo oa服务名
    public static final String ROUTING_KEY_CONFIRM_RED_INVOICE = BASIC_PREFIX + "confirmRedInvoice";
    public static final String DEAD_ROUTING_KEY_CONFIRM_RED_INVOICE = DEAD_BASIC_PREFIX + "confirmRedInvoice";

    // 红字特殊流程等待节点-处理借贷项
    public static final String QUEUE_NAME_STAC_CREDIT_INVOICE_LOAN_ITEM = BASIC_PREFIX + "stac.credit.invoice.loan.queue";
    public static final String DEAD_QUEUE_STAC_CREDIT_INVOICE_LOAN_ITEM = DEAD_BASIC_PREFIX + "stac.credit.invoice.loan.queue";
    //todo oa服务名
    public static final String ROUTING_KEY_STAC_CREDIT_INVOICE_LOAN_ITEM = BASIC_PREFIX + "stacCreditInvoiceHandleLoan";
    public static final String DEAD_ROUTING_KEY_STAC_CREDIT_INVOICE_LOAN_ITEM = DEAD_BASIC_PREFIX + "stacCreditInvoiceLoanItem";

    // 红字特殊流程等待节点-开票
    public static final String QUEUE_NAME_STAC_CREDIT_INVOICE_GENERATE_INVOICE = BASIC_PREFIX + "stac.credit.invoice.generate.invoice.queue";
    public static final String DEAD_QUEUE_STAC_CREDIT_INVOICE_GENERATE_INVOICE = DEAD_BASIC_PREFIX + "stac.credit.invoice.generate.invoice.queue";
    //todo oa服务名
    public static final String ROUTING_KEY_STAC_CREDIT_INVOICE_GENERATE_INVOICE = BASIC_PREFIX + "stacCreditInvoiceGenerateInvoice";
    public static final String DEAD_ROUTING_KEY_STAC_CREDIT_INVOICE_GENERATE_INVOICE = DEAD_BASIC_PREFIX + "stacCreditInvoiceGenerateInvoice";


    // 红字特殊流程等待节点-记账
    public static final String QUEUE_NAME_CREDIT_INVOICE_ACCOUNT = BASIC_PREFIX + "credit.invoice.account.queue";
    public static final String DEAD_QUEUE_CREDIT_INVOICE_ACCOUNT = DEAD_BASIC_PREFIX + "credit.invoice.account.queue";
    // oa服务名
    public static final String ROUTING_KEY_CREDIT_INVOICE_ACCOUNT = BASIC_PREFIX + "stacCreditInvoiceAcct";
    public static final String DEAD_ROUTING_KEY_CREDIT_INVOICE_ACCOUNT = DEAD_BASIC_PREFIX + "stacCreditInvoiceAcct";

    // 红字特殊流程等待节点-清账
    public static final String QUEUE_NAME_CREDIT_INVOICE_CLEAR_ACCOUNT = BASIC_PREFIX + "credit.invoice.clear.account.queue";
    public static final String DEAD_QUEUE_CREDIT_INVOICE_CLEAR_ACCOUNT = DEAD_BASIC_PREFIX + "credit.invoice.clear.account.queue";
    // oa服务名
    public static final String ROUTING_KEY_CREDIT_INVOICE_CLEAR_ACCOUNT = BASIC_PREFIX + "stacCreditInvoiceClearAcct";
    public static final String DEAD_ROUTING_KEY_CREDIT_INVOICE_CLEAR_ACCOUNT = DEAD_BASIC_PREFIX + "stacCreditInvoiceClearAcct";

    // 销项开票流程等待节点
    public static final String QUEUE_NAME_OUTPUT_INVOICE_WAIT_NODE = BASIC_PREFIX + "output.invoice.wait.node.queue";
    public static final String DEAD_QUEUE_OUTPUT_INVOICE_WAIT_NODE = DEAD_BASIC_PREFIX + "output.invoice.wait.node.queue";
    public static final String ROUTING_KEY_OUTPUT_INVOICE_WAIT_NODE = BASIC_PREFIX + "outputInvoice";
    public static final String DEAD_ROUTING_KEY_OUTPUT_INVOICE_WAIT_NODE = DEAD_BASIC_PREFIX + "outputInvoiceWaitNode";

    // 账扣费用初始记账等待节点
    public static final String QUEUE_NAME_STAC_BILL_FEE_INIT_ACCOUNT = BASIC_PREFIX + "stac.fee.account.queue";
    public static final String DEAD_QUEUE_STAC_BILL_FEE_INIT_ACCOUNT = DEAD_BASIC_PREFIX + "stac.fee.account.queue";
    // oa服务名
    public static final String ROUTING_KEY_STAC_BILL_FEE_INIT_ACCOUNT = BASIC_PREFIX + "stacBillFeeInitFeeAcct";
    public static final String DEAD_ROUTING_KEY_STAC_BILL_FEE_INIT_ACCOUNT = DEAD_BASIC_PREFIX + "stacBillFeeInitFeeAcct";

    // 账扣费用最终处理记账清账等待节点
    public static final String QUEUE_NAME_STAC_BILL_FEE_FINAL_ACCOUNT = BASIC_PREFIX + "stac.fee.final.account.queue";
    public static final String DEAD_QUEUE_STAC_BILL_FEE_FINAL_ACCOUNT = DEAD_BASIC_PREFIX + "stac.fee.final.account.queue";
    // oa服务名
    public static final String ROUTING_KEY_STAC_BILL_FEE_FINAL_ACCOUNT = BASIC_PREFIX + "stacBillFeeFinalAcctAndClear";
    public static final String DEAD_ROUTING_KEY_STAC_BILL_FEE_FINAL_ACCOUNT = DEAD_BASIC_PREFIX + "stacBillFeeFinalAcctAndClear";

    // 账扣费用调整凭证记账等待节点
    public static final String QUEUE_NAME_STAC_BILL_FEE_ADJUST_ACCOUNT = BASIC_PREFIX + "stac.fee.adjust.account.queue";
    public static final String DEAD_QUEUE_STAC_BILL_FEE_ADJUST_ACCOUNT = DEAD_BASIC_PREFIX + "stac.fee.adjust.account.queue";
    // oa服务名
    public static final String ROUTING_KEY_STAC_BILL_FEE_ADJUST_ACCOUNT = BASIC_PREFIX + "stacBillFeeAdjustAcct";
    public static final String DEAD_ROUTING_KEY_STAC_BILL_FEE_ADJUST_ACCOUNT = DEAD_BASIC_PREFIX + "stacBillFeeAdjustAcct";


    @Bean("spreadLoanItemQueueBinding")
    public Binding bindSpreadLoanItemQueue() {
        return BindingBuilder.bind(spreadLoanItemQueue()).to(oaBroadcastExchange()).with(ROUTING_KEY_SPREAD_LOAN_ITEM);
    }

    @Bean("spreadLoanItemQueue")
    public Queue spreadLoanItemQueue() {
        return QueueBuilder.durable(QUEUE_NAME_SPREAD_LOAN_ITEM)
                .ttl(getDelayQueueTtl())
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_SPREAD_LOAN_ITEM)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    @Bean("spreadLoanItemDeadQueueBinding")
    public Binding bindSpreadLoanItemDeadQueue() {
        return BindingBuilder.bind(spreadLoanItemDeadQueue()).to(deadOaBroadcastExchange()).with(DEAD_ROUTING_KEY_SPREAD_LOAN_ITEM);
    }

    @Bean("spreadLoanItemDeadQueue")
    public Queue spreadLoanItemDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_SPREAD_LOAN_ITEM).build();
    }

    // 票折等待节点-自动分摊
    @Bean("billAutoShareMrtlQueueBinding")
    public Binding bindBillAutoShareMrtlQueue() {
        return BindingBuilder.bind(billAutoShareMrtlQueue()).to(oaBroadcastExchange()).with(ROUTING_KEY_BILL_MRTL_SHARE);
    }

    @Bean("billAutoShareMrtlQueue")
    public Queue billAutoShareMrtlQueue() {
        return QueueBuilder.durable(QUEUE_NAME_BILL_MRTL_SHARE)
                .ttl(getDelayQueueTtl())
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_BILL_MRTL_SHARE)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    @Bean("billAutoShareMrtlDeadQueueBinding")
    public Binding bindBillAutoShareMrtlDeadQueue() {
        return BindingBuilder.bind(billAutoShareMrtlDeadQueue()).to(deadOaBroadcastExchange()).with(DEAD_ROUTING_KEY_BILL_MRTL_SHARE);
    }

    @Bean("billAutoShareMrtlDeadQueue")
    public Queue billAutoShareMrtlDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_BILL_MRTL_SHARE).build();
    }

    // 票折等待节点-借贷项调整
    @Bean("billLoanItemQueueBinding")
    public Binding bindBillLoanItemQueue() {
        return BindingBuilder.bind(billLoanItemQueue()).to(oaBroadcastExchange()).with(ROUTING_KEY_BILL_LOAN_ITEM);
    }

    @Bean("billLoanItemQueue")
    public Queue billLoanItemQueue() {
        return QueueBuilder.durable(QUEUE_NAME_BILL_LOAN_ITEM)
                .ttl(getDelayQueueTtl())
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_BILL_LOAN_ITEM)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    @Bean("billLoanItemDeadQueueBinding")
    public Binding bindBillLoanItemDeadQueue() {
        return BindingBuilder.bind(billLoanItemDeadQueue()).to(deadOaBroadcastExchange()).with(DEAD_ROUTING_KEY_BILL_LOAN_ITEM);
    }

    @Bean("billLoanItemDeadQueue")
    public Queue billLoanItemDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_BILL_LOAN_ITEM).build();
    }

    // 票折等待节点-合同条款冲销
    @Bean("contractWriteoffQueue")
    public Queue contractWriteoffQueue() {
        return QueueBuilder.durable(QUEUE_NAME_CONTRACT_TERM_WRITEOFF)
                .ttl(getDelayQueueTtl())
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_CONTRACT_TERM_WRITEOFF)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    @Bean("contractWriteoffQueueBinding")
    public Binding bindContractWriteoffQueue() {
        return BindingBuilder.bind(contractWriteoffQueue()).to(oaBroadcastExchange()).with(ROUTING_KEY_CONTRACT_TERM_WRITEOFF);
    }

    @Bean("contractWriteoffDeadQueue")
    public Queue contractWriteoffDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_CONTRACT_TERM_WRITEOFF).build();
    }

    @Bean("contractWriteoffDeadQueueBinding")
    public Binding bindContractWriteoffDeadQueue() {
        return BindingBuilder.bind(contractWriteoffDeadQueue()).to(deadOaBroadcastExchange()).with(DEAD_ROUTING_KEY_CONTRACT_TERM_WRITEOFF);
    }

    //盘盈亏
    public static final String QUEUE_NAME_INVENTORY = BASIC_PREFIX + "acrc.inventory.queue";
    public static final String DEAD_QUEUE_INVENTORY = DEAD_BASIC_PREFIX + "acrc.inventory.queue";
    public static final String ROUTING_KEY_INVENTORY = BASIC_PREFIX + "inventory";
    public static final String DEAD_ROUTING_KEY_INVENTORY = DEAD_BASIC_PREFIX + "inventory";

    @Bean("acrcInventoryQueueBinding")
    public Binding bindInventoryQueue() {
        return BindingBuilder.bind(inventoryQueue()).to(oaBroadcastExchange()).with(ROUTING_KEY_INVENTORY);
    }

    @Bean("acrcInventoryQueue")
    public Queue inventoryQueue() {
        return QueueBuilder.durable(QUEUE_NAME_INVENTORY)
                .ttl(getDelayQueueTtl())
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_INVENTORY)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    @Bean("acrcInventoryDeadQueueBinding")
    public Binding bindInventoryDeadQueue() {
        return BindingBuilder.bind(inventoryDeadQueue()).to(deadOaBroadcastExchange()).with(DEAD_ROUTING_KEY_INVENTORY);
    }

    @Bean("acrcInventoryDeadQueue")
    public Queue inventoryDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_INVENTORY).build();
    }

    //PC通知功能
    public static final String QUEUE_NAME_PC_NOTIFICATION = BASIC_PREFIX + "pc.notification.queue";
    public static final String ROUTING_KEY_PC_NOTIFICATION = BASIC_PREFIX + "pcNotification";
    public static final String DEAD_QUEUE_PC_NOTIFICATION = DEAD_BASIC_PREFIX + "pc.notification.queue";
    public static final String DEAD_ROUTING_KEY_PC_NOTIFICATION = DEAD_BASIC_PREFIX + "pcNotification";

    @Bean("pcNotificationQueueBinding")
    public Binding bindPcNotificationQueue() {
        return BindingBuilder.bind(pcNotificationQueue()).to(oaBroadcastExchange()).with(ROUTING_KEY_PC_NOTIFICATION);
    }

    @Bean("pcNotificationQueue")
    public Queue pcNotificationQueue() {
        return QueueBuilder.durable(QUEUE_NAME_PC_NOTIFICATION)
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_PC_NOTIFICATION)
                .build();
    }

    @Bean("pcNotificationDeadQueueBinding")
    public Binding bindPcNotificationDeadQueue() {
        return BindingBuilder.bind(pcNotificationDeadQueue()).to(deadOaBroadcastExchange()).with(DEAD_ROUTING_KEY_PC_NOTIFICATION);
    }

    @Bean("pcNotificationDeadQueue")
    public Queue pcNotificationDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_PC_NOTIFICATION).build();
    }

    //wx通知功能
    public static final String QUEUE_NAME_WX_NOTIFICATION = BASIC_PREFIX + "wx.notification.queue";
    public static final String ROUTING_KEY_WX_NOTIFICATION = BASIC_PREFIX + "wxNotification";
    public static final String DEAD_QUEUE_WX_NOTIFICATION = DEAD_BASIC_PREFIX + "wx.notification.queue";
    public static final String DEAD_ROUTING_KEY_WX_NOTIFICATION = DEAD_BASIC_PREFIX + "wxNotification";

    @Bean("wxNotificationQueueBinding")
    public Binding bindWxNotificationQueue() {
        return BindingBuilder.bind(wxNotificationQueue()).to(oaBroadcastExchange()).with(ROUTING_KEY_WX_NOTIFICATION);
    }

    @Bean("wxNotificationQueue")
    public Queue wxNotificationQueue() {
        return QueueBuilder.durable(QUEUE_NAME_WX_NOTIFICATION)
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_WX_NOTIFICATION)
                .build();
    }

    @Bean("wxNotificationDeadQueueBinding")
    public Binding bindWxNotificationDeadQueue() {
        return BindingBuilder.bind(wxNotificationDeadQueue()).to(deadOaBroadcastExchange()).with(DEAD_ROUTING_KEY_WX_NOTIFICATION);
    }

    @Bean("wxNotificationDeadQueue")
    public Queue wxNotificationDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_WX_NOTIFICATION).build();
    }

    // 红字特殊流程等待节点-申请红字确认单
    @Bean("stacCreditInvoiceApplyRedInvoiceQueueBinding")
    public Binding bindStacCreditInvoiceApplyRedInvoiceQueue() {
        return BindingBuilder.bind(stacCreditInvoiceApplyRedInvoiceQueue()).to(oaBroadcastExchange()).with(ROUTING_KEY_APPLY_RED_INVOICE);
    }

    @Bean("stacCreditInvoiceApplyRedInvoiceQueue")
    public Queue stacCreditInvoiceApplyRedInvoiceQueue() {
        return QueueBuilder.durable(QUEUE_NAME_APPLY_RED_INVOICE)
                .ttl(getDelayQueueTtl())
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_APPLY_RED_INVOICE)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    @Bean("stacCreditInvoiceApplyRedInvoiceDeadQueueBinding")
    public Binding bindStacCreditInvoiceApplyRedInvoiceDeadQueue() {
        return BindingBuilder.bind(stacCreditInvoiceApplyRedInvoiceDeadQueue()).to(deadOaBroadcastExchange()).with(DEAD_ROUTING_KEY_APPLY_RED_INVOICE);
    }

    @Bean("stacCreditInvoiceApplyRedInvoiceDeadQueue")
    public Queue stacCreditInvoiceApplyRedInvoiceDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_APPLY_RED_INVOICE).build();
    }

    // 红字特殊流程等待节点-确认红字确认单
    @Bean("stacCreditInvoiceConfirmRedInvoiceQueueBinding")
    public Binding bindStacCreditInvoiceConfirmRedInvoiceQueue() {
        return BindingBuilder.bind(stacCreditInvoiceConfirmRedInvoiceQueue()).to(oaBroadcastExchange()).with(ROUTING_KEY_CONFIRM_RED_INVOICE);
    }

    @Bean("stacCreditInvoiceConfirmRedInvoiceQueue")
    public Queue stacCreditInvoiceConfirmRedInvoiceQueue() {
        return QueueBuilder.durable(QUEUE_NAME_CONFIRM_RED_INVOICE)
                .ttl(getDelayQueueTtl())
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_CONFIRM_RED_INVOICE)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    @Bean("stacCreditInvoiceConfirmRedInvoiceDeadQueueBinding")
    public Binding bindStacCreditInvoiceConfirmRedInvoiceDeadQueue() {
        return BindingBuilder.bind(stacCreditInvoiceConfirmRedInvoiceDeadQueue()).to(deadOaBroadcastExchange()).with(DEAD_ROUTING_KEY_CONFIRM_RED_INVOICE);
    }

    @Bean("stacCreditInvoiceConfirmRedInvoiceDeadQueue")
    public Queue stacCreditInvoiceConfirmRedInvoiceDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_CONFIRM_RED_INVOICE).build();
    }

    // 红字特殊流程等待节点-处理借贷项
    @Bean("stacCreditInvoiceLoanItemQueueBinding")
    public Binding bindStacCreditInvoiceLoanItemQueue() {
        return BindingBuilder.bind(stacCreditInvoiceLoanItemQueue()).to(oaBroadcastExchange()).with(ROUTING_KEY_STAC_CREDIT_INVOICE_LOAN_ITEM);
    }

    @Bean("stacCreditInvoiceLoanItemQueue")
    public Queue stacCreditInvoiceLoanItemQueue() {
        return QueueBuilder.durable(QUEUE_NAME_STAC_CREDIT_INVOICE_LOAN_ITEM)
                .ttl(getDelayQueueTtl())
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_STAC_CREDIT_INVOICE_LOAN_ITEM)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    @Bean("stacCreditInvoiceLoanItemDeadQueueBinding")
    public Binding bindStacCreditInvoiceLoanItemDeadQueue() {
        return BindingBuilder.bind(stacCreditInvoiceLoanItemDeadQueue()).to(deadOaBroadcastExchange()).with(DEAD_ROUTING_KEY_STAC_CREDIT_INVOICE_LOAN_ITEM);
    }

    @Bean("stacCreditInvoiceLoanItemDeadQueue")
    public Queue stacCreditInvoiceLoanItemDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_STAC_CREDIT_INVOICE_LOAN_ITEM).build();
    }

    // 红字特殊流程等待节点-开票
    @Bean("stacCreditInvoiceGenerateInvoiceQueueBinding")
    public Binding bindStacCreditInvoiceGenerateInvoiceQueue() {
        return BindingBuilder.bind(stacCreditInvoiceGenerateInvoiceQueue()).to(oaBroadcastExchange()).with(ROUTING_KEY_STAC_CREDIT_INVOICE_GENERATE_INVOICE);
    }

    @Bean("stacCreditInvoiceGenerateInvoiceQueue")
    public Queue stacCreditInvoiceGenerateInvoiceQueue() {
        return QueueBuilder.durable(QUEUE_NAME_STAC_CREDIT_INVOICE_GENERATE_INVOICE)
                .ttl(getDelayQueueTtl())
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_STAC_CREDIT_INVOICE_GENERATE_INVOICE)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    @Bean("stacCreditInvoiceGenerateInvoiceDeadQueueBinding")
    public Binding bindStacCreditInvoiceGenerateInvoiceDeadQueue() {
        return BindingBuilder.bind(stacCreditInvoiceGenerateInvoiceDeadQueue()).to(deadOaBroadcastExchange()).with(DEAD_ROUTING_KEY_STAC_CREDIT_INVOICE_GENERATE_INVOICE);
    }

    @Bean("stacCreditInvoiceGenerateInvoiceDeadQueue")
    public Queue stacCreditInvoiceGenerateInvoiceDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_STAC_CREDIT_INVOICE_GENERATE_INVOICE).build();
    }

    // 红字发票特殊流程等待节点-记账
    @Bean("stacCreditInvoiceAcctQueue")
    public Queue stacCreditInvoiceAcctQueue() {
        return QueueBuilder.durable(QUEUE_NAME_CREDIT_INVOICE_ACCOUNT)
                .ttl(getDelayQueueTtl())
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_CREDIT_INVOICE_ACCOUNT)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    @Bean("stacCreditInvoiceAcctQueueBinding")
    public Binding bindStacCreditInvoiceAcctQueue() {
        return BindingBuilder.bind(stacCreditInvoiceAcctQueue())
                .to(oaBroadcastExchange()).with(ROUTING_KEY_CREDIT_INVOICE_ACCOUNT);
    }

    @Bean("stacCreditInvoiceAcctDeadQueue")
    public Queue stacCreditInvoiceAcctDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_CREDIT_INVOICE_ACCOUNT).build();
    }

    @Bean("stacCreditInvoiceAcctDeadQueueBinding")
    public Binding bindStacCreditInvoiceAcctDeadQueue() {
        return BindingBuilder.bind(stacCreditInvoiceAcctDeadQueue())
                .to(deadOaBroadcastExchange()).with(DEAD_ROUTING_KEY_CREDIT_INVOICE_ACCOUNT);
    }

    // 红字发票特殊流程等待节点-清账
    @Bean("stacCreditInvoiceClearAcctQueue")
    public Queue stacCreditInvoiceClearAcctQueue() {
        return QueueBuilder.durable(QUEUE_NAME_CREDIT_INVOICE_CLEAR_ACCOUNT)
                .ttl(getDelayQueueTtl())
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_CREDIT_INVOICE_CLEAR_ACCOUNT)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    @Bean("stacCreditInvoiceClearAcctQueueBinding")
    public Binding bindStacCreditInvoiceClearAcctQueue() {
        return BindingBuilder.bind(stacCreditInvoiceClearAcctQueue())
                .to(oaBroadcastExchange()).with(ROUTING_KEY_CREDIT_INVOICE_CLEAR_ACCOUNT);
    }

    @Bean("stacCreditInvoiceClearAcctDeadQueue")
    public Queue stacCreditInvoiceClearAcctDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_CREDIT_INVOICE_CLEAR_ACCOUNT).build();
    }

    @Bean("stacCreditInvoiceClearAcctDeadQueueBinding")
    public Binding bindStacCreditInvoiceClearAcctDeadQueue() {
        return BindingBuilder.bind(stacCreditInvoiceClearAcctDeadQueue())
                .to(deadOaBroadcastExchange()).with(DEAD_ROUTING_KEY_CREDIT_INVOICE_CLEAR_ACCOUNT);
    }

    // 账扣费用初始记账等待节点
    @Bean("stacFeeInitAcctQueue")
    public Queue stacBillFeeInitAcctQueue() {
        return QueueBuilder.durable(QUEUE_NAME_STAC_BILL_FEE_INIT_ACCOUNT)
                .ttl(getDelayQueueTtl())
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_STAC_BILL_FEE_INIT_ACCOUNT)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    @Bean("stacFeeInitAcctQueueBinding")
    public Binding bindStacBillInitFeeAcctQueue() {
        return BindingBuilder.bind(stacBillFeeInitAcctQueue())
                .to(oaBroadcastExchange()).with(ROUTING_KEY_STAC_BILL_FEE_INIT_ACCOUNT);
    }

    @Bean("stacFeeInitAcctDeadQueue")
    public Queue stacBillFeeInitAcctDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_STAC_BILL_FEE_INIT_ACCOUNT).build();
    }

    @Bean("stacFeeInitAcctDeadQueueBinding")
    public Binding bindStacBillFeeInitAcctDeadQueue() {
        return BindingBuilder.bind(stacBillFeeInitAcctDeadQueue())
                .to(deadOaBroadcastExchange()).with(DEAD_ROUTING_KEY_STAC_BILL_FEE_INIT_ACCOUNT);
    }

    // 账扣费用最终记账清账等待节点
    @Bean("stacFeeFinalAcctQueue")
    public Queue stacBillFeeFinalAcctQueue() {
        return QueueBuilder.durable(QUEUE_NAME_STAC_BILL_FEE_FINAL_ACCOUNT)
                .ttl(getDelayQueueTtl())
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_STAC_BILL_FEE_FINAL_ACCOUNT)
                //单活消费者模式,RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    @Bean("stacFeeFinalAcctQueueBinding")
    public Binding bindStacBillFeeFinalAcctQueue() {
        return BindingBuilder.bind(stacBillFeeFinalAcctQueue())
                .to(oaBroadcastExchange()).with(ROUTING_KEY_STAC_BILL_FEE_FINAL_ACCOUNT);
    }

    @Bean("stacFeeFinalAcctDeadQueue")
    public Queue stacBillFeeFinalAcctDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_STAC_BILL_FEE_FINAL_ACCOUNT).build();
    }

    @Bean("stacBillFinalAcctDeadQueueBinding")
    public Binding bindStacBillFeeFinalAcctDeadQueue() {
        return BindingBuilder.bind(stacBillFeeFinalAcctDeadQueue())
                .to(deadOaBroadcastExchange()).with(DEAD_ROUTING_KEY_STAC_BILL_FEE_FINAL_ACCOUNT);
    }


    // ================================== 销项开票等待节点BEGIN===================================
    @Bean("outputInvoiceWaitNodeQueue")
    public Queue outputInvoiceWaitNodeQueue() {
        return QueueBuilder.durable(QUEUE_NAME_OUTPUT_INVOICE_WAIT_NODE)
                .ttl(getDelayQueueTtl())
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_OUTPUT_INVOICE_WAIT_NODE)
                .singleActiveConsumer()
                .build();
    }

    @Bean("outputInvoiceWaitNodeDeadQueue")
    public Queue outputInvoiceWaitNodeDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_OUTPUT_INVOICE_WAIT_NODE).build();
    }

    @Bean("outputInvoiceWaitNodeQueueBinding")
    public Binding outputInvoiceWaitNodeQueueBinding() {
        return BindingBuilder.bind(outputInvoiceWaitNodeQueue())
                .to(oaBroadcastExchange()).with(ROUTING_KEY_OUTPUT_INVOICE_WAIT_NODE);
    }

    @Bean("outputInvoiceWaitNodeDeadQueueBinding")
    public Binding outputInvoiceWaitNodeDeadQueueBinding() {
        return BindingBuilder.bind(outputInvoiceWaitNodeDeadQueue())
                .to(deadOaBroadcastExchange()).with(DEAD_ROUTING_KEY_OUTPUT_INVOICE_WAIT_NODE);
    }
    // ================================== 销项开票等待节点END===================================

    // 账扣费用调整凭证记账等待节点
    @Bean("stacFeeAdjustAcctQueue")
    public Queue stacBillFeeAdjustAcctQueue() {
        return QueueBuilder.durable(QUEUE_NAME_STAC_BILL_FEE_ADJUST_ACCOUNT)
                .ttl(getDelayQueueTtl())
                .deadLetterExchange(DEAD_EXCHANGE_NAME)
                .deadLetterRoutingKey(DEAD_ROUTING_KEY_STAC_BILL_FEE_ADJUST_ACCOUNT)
                // 单活消费者模式，RabbitMQ多消费者实例时，保证只有一个消费者进行消费
                .singleActiveConsumer()
                .build();
    }

    @Bean("stacFeeAdjustAcctQueueBinding")
    public Binding bindStacBillFeeAdjustAcctQueue() {
        return BindingBuilder.bind(stacBillFeeAdjustAcctQueue())
                .to(oaBroadcastExchange()).with(ROUTING_KEY_STAC_BILL_FEE_ADJUST_ACCOUNT);
    }

    @Bean("stacFeeAdjustAcctDeadQueue")
    public Queue stacBillFeeAdjustAcctDeadQueue() {
        return QueueBuilder.durable(DEAD_QUEUE_STAC_BILL_FEE_ADJUST_ACCOUNT).build();
    }

    @Bean("stacBillAdjustAcctDeadQueueBinding")
    public Binding bindStacBillFeeAdjustAcctDeadQueue() {
        return BindingBuilder.bind(stacBillFeeAdjustAcctDeadQueue())
                .to(deadOaBroadcastExchange()).with(DEAD_ROUTING_KEY_STAC_BILL_FEE_ADJUST_ACCOUNT);
    }
}
