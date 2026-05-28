package cn.wilmar.acrc.rabbitmq;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.domain.AcrcFormRuleTime;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.domain.AcrcFormNotifyAcct;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.domain.vo.AcrcFormNotifyAcctVO;
import cn.wilmar.acrc.service.IAcrcFormNotifyAcctService;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.acrc.util.NotifyAcctUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqAcrcNotifyAcctConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import com.rabbitmq.client.Channel;
import com.ruoyi.common.log.service.AsyncLogService;
import com.ruoyi.system.api.domain.SysDeadQueueLog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 自动发起通知对账流程的消费者
 * @date 2025/3/22 16:50
 */
@Slf4j
@Component
public class AcrcNotifyAcctConsumer {

    /**
     * 重试次数
     */
    private static final int MAX_RETRIES = 3;
    /**
     * 重试间隔(秒)
     */
    private static final long RETRY_INTERVAL = 5;

    private final IAcrcFormNotifyAcctService acrcFormNotifyAcctService;
    private final AsyncLogService asyncLogService;
    private final IAcrcMdmService acrcMdmService;

    @Autowired
    public AcrcNotifyAcctConsumer(IAcrcFormNotifyAcctService acrcFormNotifyAcctService, AsyncLogService asyncLogService, IAcrcMdmService acrcMdmService) {
        this.acrcFormNotifyAcctService = acrcFormNotifyAcctService;
        this.asyncLogService = asyncLogService;
        this.acrcMdmService = acrcMdmService;
    }

    @RabbitListener(queues = RabbitmqAcrcNotifyAcctConfig.QUEUE_NAME_NOTIFY_ACCT)
    public void autoSubmit(Message message, Channel channel) throws IOException {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("消费者已收到自动发起通知对账流程的消息:{}", body);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            RabbitmqMessageEntity<?> messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
            JSONObject jsonObject = JSONUtil.parseObj(messageEntity.getData(), JSONConfig.create().setIgnoreCase(true));
            AcrcRuleForm acrcRuleForm = JSONUtil.toBean(jsonObject, AcrcRuleForm.class);
            AcrcFormNotifyAcctVO acrcFormNotifyAcctVO = new AcrcFormNotifyAcctVO();
            if (ObjectUtil.isNotEmpty(acrcRuleForm)) {
                CommCcpHead head = new CommCcpHead();
                AcrcFormNotifyAcct acrcFormNotifyAcct = new AcrcFormNotifyAcct();
                //申请人
                MasterData backendAccount = BatchFormUtils.getBackendAccount();
                head.setCreateBy(backendAccount.getValue());
                head.setCreateByTxt(backendAccount.getLabel());
                head.setApplicant(backendAccount.getValue());
                head.setApplicantTxt(backendAccount.getLabel());
                //公司代码
                head.setBukrs(acrcRuleForm.getBukrs());
                head.setBukrsTxt(acrcRuleForm.getBukrsTxt());
                //销售组织
                head.setSalesOrg(acrcRuleForm.getSalesOrg());
                head.setSalesOrgTxt(acrcRuleForm.getSalesOrgTxt());
                //事业部
                head.setBu(acrcRuleForm.getBu());
                head.setBuTxt(acrcRuleForm.getBuTxt());
                //客户
                head.setCustomer(acrcRuleForm.getCustomer());
                head.setCustomerTxt(acrcRuleForm.getCustomerTxt());
                //集团
                head.setGrpDesc(acrcRuleForm.getGrpDesc());
                //所属系统
                head.setSysCode(acrcRuleForm.getSysCode());
                head.setSysTxt(acrcRuleForm.getSysTxt());
                //业务员
                if (CollUtil.isNotEmpty(acrcRuleForm.getSalesMan())) {
                    head.setSaleEmployees(acrcRuleForm.getSalesMan().getFirst().getContactsEmpId());
                }
                //补全开票方式信息
                Map<String, String> invoiceMethodMap = acrcMdmService.loadDictDataMap(DictConstant.INVOICE_METHOD);
                String invoiceMethod = acrcRuleForm.getInvoiceMethod();
                head.setInvoiceMethod(invoiceMethod);
                head.setInvoiceMethodTxt(invoiceMethodMap.get(invoiceMethod));

                acrcFormNotifyAcct.setCreateBy(head.getCreateBy());
                //对账信息来源
                acrcFormNotifyAcct.setBalanceAccountSource(acrcRuleForm.getBalanceAccountSource());
                //是否共享审批
                acrcFormNotifyAcct.setFsscAppr(acrcRuleForm.getFsscAppr());
                //对账信息是否至共享
                acrcFormNotifyAcct.setAcctInfoShare(acrcRuleForm.getAcctInfoShare());
                //账单时间
                if (CollUtil.isNotEmpty(acrcRuleForm.getBillTimes())) {
                    acrcFormNotifyAcct.setBillDate(NotifyAcctUtil.getBillDate(acrcRuleForm.getBillTimes()));
                }
                // 结算数据区间从客户结算规则带出
                List<AcrcFormRuleTime> billTimes = acrcRuleForm.getBillTimes();
                if (CollUtil.isNotEmpty(billTimes)) {
                    acrcFormNotifyAcct.setSettlementPeriod(billTimes.getFirst().getSettlementPeriod());
                }
                //未结算区间
                String unsettledPeriod = acrcFormNotifyAcctService.getUnsettledPeriod(acrcRuleForm.getSalesOrg(), acrcRuleForm.getBu(), acrcRuleForm.getCustomer());
                acrcFormNotifyAcct.setUnsettledDatePeriod(unsettledPeriod);
                acrcFormNotifyAcctVO.setHead(head);
                acrcFormNotifyAcctVO.setNotifyAcct(acrcFormNotifyAcct);
            }
            acrcFormNotifyAcctService.AutoSubmit(acrcFormNotifyAcctVO);
            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            log.error("自动发起通知对账流程队列消费失败：", e);
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }

    @RabbitListener(queues = RabbitmqAcrcNotifyAcctConfig.DEAD_QUEUE_NAME_NOTIFY_ACCT)
    public void handleQueue(Message message, Channel channel) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        log.info("自动发起通知对账死信队列收到处理失败消息：{} MessageProperties={}  deliveryTag={}", body, message.getMessageProperties(), deliveryTag);
        try {
            /*
             * 消息应答方式：
             * channel.basicAck 用于肯定确认，RabbitMQ已经知道该消息并且成功地处理消息，可以将其丢弃了;
             * channel.basicNack 用于否定确认;
             * channel.basicReject 用于否定确认，与channel.basicNack相比少一个参数，不处理该消息了直接拒绝，可以将其丢弃了;
             */
            if (StringUtils.isNotEmpty(body)) {
                RabbitmqMessageEntity<?> messageEntity = JSONUtil.toBean(body, RabbitmqMessageEntity.class);
                SysDeadQueueLog sysDeadQueueLog = new SysDeadQueueLog();
                sysDeadQueueLog.setMessageEntity(body);
                sysDeadQueueLog.setServiceDesc("自动发起通知对账队列");
                sysDeadQueueLog.setExchangeName(RabbitmqAcrcNotifyAcctConfig.EXCHANGE_NAME);
                sysDeadQueueLog.setQueueName(RabbitmqAcrcNotifyAcctConfig.QUEUE_NAME_NOTIFY_ACCT);
                sysDeadQueueLog.setRoutingKey(messageEntity.getRoutingKey());
                sysDeadQueueLog.setCreateTime(new Date());
                asyncLogService.saveDeadQueueLog(sysDeadQueueLog);
            }
            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            log.error("死信队列处理异常：{}", e.toString());
        }
    }
}
