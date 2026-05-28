package cn.wilmar.acrc.jobhandler;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.api.domain.DiffFormBatchHead;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.NotifyAcctConstant;
import cn.wilmar.acrc.constant.SpreadConstant;
import cn.wilmar.acrc.domain.AcrcFormNotifyAcct;
import cn.wilmar.acrc.domain.vo.AcrcMarketGrossProfitVO;
import cn.wilmar.acrc.service.*;
import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.utils.StringUtils;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.jobhandler
 * @ClassName: FsscAcrcJob
 * @Description: 对账模块后台任务
 * @Author: yangmingrui
 * @CreateAt: 2024-03-05 17:19
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-05 17:19
 * @Comments: 对账模块后台任务
 * @version: V1.0
 */
@Component
@Slf4j
public class FsscAcrcJob {
    private final IAcrcBatchBizLogicService acrcBatchBizLogicService;
    private final IAcrcSapWsService sapWsService;
    private final IDiffFormInventoryService inventoryService;
    private final IWriteBackLoanVoucherService writeBackLoanVoucherService;
    private final IDiffFormBatchHeadService diffFormBatchHeadService;
    private final IAcrcFormStacService formStacService;
    private final IStacEmailPayDetailService stacEmailPayDetailService;
    private final IDiffFormLoanService diffFormLoanService;
    private final IProcessService processService;
    private final IHandleBillItemService handleBillItemService;
    private final ICommCcpHeadService headService;
    private final IAcrcFormRuleService acrcFormRuleService;

    private final IAcrcFormNotifyAcctService acrcFormNotifyAcctService;

    private final IAcrcFormConfirmationService confirmationService;

    private final IAcrcFormStacService stacService;

    private final IAcrcMarketGrossProfitService marketGrossProfitService;
    private final IContractRptService contractRptService;

    private final IAcrcOnetimeInvoiceHeadService onetimeInvoiceHeadService;

    @Autowired
    public FsscAcrcJob(IAcrcBatchBizLogicService acrcBatchBizLogicService,
                       IAcrcSapWsService sapWsService,
                       IDiffFormInventoryService inventoryService,
                       IWriteBackLoanVoucherService writeBackLoanVoucherService,
                       IDiffFormBatchHeadService diffFormBatchHeadService,
                       IAcrcFormStacService formStacService,
                       IStacEmailPayDetailService stacEmailPayDetailService,
                       IDiffFormLoanService diffFormLoanService,
                       IProcessService processService,
                       IHandleBillItemService handleBillItemService,
                       ICommCcpHeadService headService,
                       IAcrcFormRuleService acrcFormRuleService,
                       IAcrcFormNotifyAcctService acrcFormNotifyAcctService,
                       IAcrcFormConfirmationService confirmationService,
                       IAcrcFormStacService stacService, IAcrcMarketGrossProfitService marketGrossProfitService,
                       IContractRptService contractRptService, IAcrcOnetimeInvoiceHeadService onetimeInvoiceHeadService) {
        this.acrcBatchBizLogicService = acrcBatchBizLogicService;
        this.sapWsService = sapWsService;
        this.inventoryService = inventoryService;
        this.writeBackLoanVoucherService = writeBackLoanVoucherService;
        this.diffFormBatchHeadService = diffFormBatchHeadService;
        this.formStacService = formStacService;
        this.stacEmailPayDetailService = stacEmailPayDetailService;
        this.diffFormLoanService = diffFormLoanService;
        this.processService = processService;
        this.handleBillItemService = handleBillItemService;
        this.headService = headService;
        this.acrcFormRuleService = acrcFormRuleService;
        this.acrcFormNotifyAcctService = acrcFormNotifyAcctService;
        this.confirmationService = confirmationService;
        this.stacService = stacService;
        this.marketGrossProfitService = marketGrossProfitService;
        this.contractRptService = contractRptService;
        this.onetimeInvoiceHeadService = onetimeInvoiceHeadService;
    }

    /**
     * @MethodName: autoReconciliation
     * @Description: 自动对账定时任务
     * @Author: yangmingrui
     * @Date: 2024/3/5 17:23
     */
    @XxlJob("autoAcrcHandler")
    public void autoReconciliation() throws Exception {
        try {
            // 获取参数
            log.info("自动对账定时任务开始执行");

            String salesOrg = "";
            String cust = "";
            String bu = "";
            String param = XxlJobHelper.getJobParam();
            log.info("自动对账定时任务参数..[{}]", param);
            if (StringUtils.isNotEmpty(param)) {
                String[] methodParams = param.split(",");
                salesOrg = methodParams[0];
                cust = methodParams[1];
                bu = methodParams[2];
                log.info("销售组织..[{}]", salesOrg);
                log.info("客户...[{}]", cust);
                log.info("事业部...[{}]", bu);
            }

            //自动对账定时任务
            //不传任何参数则自动执行对账
            boolean rs = acrcBatchBizLogicService.getDataToAcrc(salesOrg, cust, bu);
            if (rs) {
                log.info("自动对账定时任务执行成功");
            }
        } catch (Exception e) {
            log.error("自动对账定时任务异常", e);
            throw e;
        }
    }

    /**
     * @MethodName: updateBatchData
     * @Description: 更新对账批次数据
     * @Author: yangmingrui
     * @Date: 2024/3/5 17:49
     */
    @XxlJob("updateBatchDataHandler")
    public void updateBatchData() throws Exception {
        // TODO
    }

    /**
     * @MethodName: refreshSapData
     * @Description: 刷新对账批次我司数据，包括系统发票信息及ZDF提单信息
     * @Author: yangmingrui
     * @Date: 2024/5/5 21:44
     */
    @XxlJob("refreshSapDataHandler")
    public void refreshSapData() throws Exception {
        try {
            // 获取参数
            String param = XxlJobHelper.getJobParam();
            log.info("刷新对账批次我司数据定时任务开始执行参数...[{}]", param);

            //自刷新对账批次我司数据定时任务
            boolean rs = acrcBatchBizLogicService.refreshSapData(param);
            if (rs) {
                log.info("刷新对账批次我司数据定时任务执行成功");
            }
        } catch (Exception e) {
            log.error("刷新对账批次我司数据定时任务异常", e);
            throw e;
        }
    }

    /**
     * @MethodName: submitInvoice
     * @Description: 提交开票定时任务
     * @Author: yangmingrui
     * @Date: 2024/3/5 17:46
     */
    @XxlJob("submitInvoiceHandler")
    public void submitInvoice() throws Exception {
        try {
            // 获取参数
            String param = XxlJobHelper.getJobParam();
            log.info("自动提交金税开票定时任务开始执行参数...[{}]", param);

            //自动提交金税开票定时任务
            //不传任何参数则自动执行提交金税开票
            List<String> msgList = new ArrayList<>();
            boolean rs = sapWsService.submitToInvoice(param, true, msgList);
            if (rs) {
                log.info("自动提交金税开票定时任务执行成功");
            }
        } catch (Exception e) {
            log.error("自动提交金税开票定时任务异常", e);
            throw e;
        }
    }

    /**
     * @MethodName: updateInvoiceStatus
     * @Description: 更新对账批次开票状态
     * @Author: yangmingrui
     * @Date: 2024/3/5 17:47
     */
    @XxlJob("updateInvoiceStatusHandler")
    public void updateInvoiceStatus() throws Exception {
        try {
            // 获取参数
            String param = XxlJobHelper.getJobParam();
            Date startDate = null;
            if (StringUtils.isNotEmpty(param)) {
                startDate = DateUtil.parse(param, AcrcConstant.DATE_FORMAT_PART2);
            }
            log.info("自动更新对账批次开票状态定时任务开始执行参数...[{}]", param);

            //自动更新对账批次开票状态定时任务
            sapWsService.updateInvoiceStatus(startDate);
            log.info("自动更新对账批次开票状态定时任务执行成功");
        } catch (Exception e) {
            log.error("自动更新对账批次开票状态定时任务异常", e);
            throw e;
        }
    }

    /**
     * @MethodName: invokeInventoryWs
     * @Description: 针对审批完成，但盘盈亏操作未完成的自动盘盈亏操作
     * @Author: yangmingrui
     * @Date: 2024/5/24 14:46
     */
    @XxlJob("autoInventoryHandler")
    public void invokeInventoryWs() {
        try {
            // 获取参数
            String param = XxlJobHelper.getJobParam();
            Date startDate = null;
            if (StringUtils.isNotEmpty(param)) {
                startDate = DateUtil.parse(param, AcrcConstant.DATE_FORMAT_PART2);
            }
            log.info("自动调用盘盈亏接口定时任务开始执行参数...[{}]", param);

            //自动更新对账批次开票状态定时任务
            inventoryService.autoInvnetoryWs(startDate);
            log.info("自动调用盘盈亏接口定时任务执行成功");
        } catch (Exception e) {
            log.error("调用盘盈亏接口异常", e);
            throw e;
        }
    }

    /**
     * @MethodName: autoMatch
     * @Description: 自动执行匹配方法
     * @Author: yangmingrui
     * @Date: 2024/5/24 14:53
     */
    @XxlJob("autoMatchHandler")
    public void autoMatch() {
        try {
            // 获取参数
            String param = XxlJobHelper.getJobParam();
            Date startDate = null;
            if (StringUtils.isNotEmpty(param)) {
                startDate = DateUtil.parse(param, AcrcConstant.DATE_FORMAT_PART2);
            }
            log.info("对账批次自动匹配定时任务开始执行参数...[{}]", param);

            //对账批次自动匹配
            acrcBatchBizLogicService.autoMatch(startDate);
            log.info("对账批次自动匹配定时任务执行成功");
        } catch (Exception e) {
            log.error("调用自动匹配方法异常", e);
            throw e;
        }
    }

    @XxlJob("writeBackLoanVoucher")
    public void writeBackLoanVoucher() {
        // 回写借贷项对账数据到对账平台
        // 查询待处理业务单据号清单：回写对账批次标识：0-不回写,1-准备回写，2-已回写,3-回写失败
        List<Integer> statusList = Arrays.asList(SpreadConstant.BACK_BATCH_FLAG_PREPARE, SpreadConstant.BACK_BATCH_FLAG_FAILED);
        List<DiffFormBatchHead> handleHeadData = diffFormBatchHeadService.list(new LambdaQueryWrapper<DiffFormBatchHead>()
                .select(DiffFormBatchHead::getBusinessId, DiffFormBatchHead::getAttemptNum)
                .in(DiffFormBatchHead::getBackBatchFlag, statusList));
        if (CollectionUtils.isNotEmpty(handleHeadData)) {
            handleHeadData.forEach(head -> {
                try {
                    writeBackLoanVoucherService.handleWriteBackBatch(head.getBusinessId());
                } catch (Exception e) {
                    log.error("回写借贷项对账数据到对账平台异常", e);
                    diffFormBatchHeadService.update(new LambdaUpdateWrapper<DiffFormBatchHead>()
                            .set(DiffFormBatchHead::getAttemptNum, head.getAttemptNum() + 1)
                            .eq(DiffFormBatchHead::getBusinessId, head.getBusinessId()));
                    headService.updateCommCcpHeadRemarks(head.getBusinessId(), "回写借贷项对账数据异常");
                }
            });
        }
    }

    /**
     * @MethodName: updateTwsHkInvoiceInfo
     * @Description: 更新通威回款发票信息
     * @Author: yangmingrui
     * @Date: 2024/11/22 15:46
     */
    @XxlJob("updateTwsHkInvoice")
    public void updateTwsHkInvoiceInfo() {
        try {
            // 获取参数
            String param = XxlJobHelper.getJobParam();
            Date startDate = null;
            if (StringUtils.isNotEmpty(param)) {
                startDate = DateUtil.parse(param, AcrcConstant.DATE_FORMAT_PART2);
            }
            log.info("更新通威回款发票信息定时任务开始执行参数...[{}]", param);

            //对账批次自动匹配
            formStacService.updateTwsHkInvoiceInfo(startDate);
            log.info("更新通威回款发票信息定时任务执行成功");
        } catch (Exception e) {
            log.error("更新通威回款发票信息定时任务异常", e);
            throw e;
        }
    }

    /**
     * @MethodName: autoStacExtractMail
     * @Description: 自动清账定时抽取邮件
     * @Author: zhouming
     * @Date: 2024/12/01 17:23
     */
    @XxlJob("autoStacExtractMail")
    public void autoStacExtractMail() {
        try {
            // 获取参数
            log.error("自动清账定时抽取邮件开始执行");
            //执行抽取邮件
            stacEmailPayDetailService.extractStacMail();
        } catch (Exception e) {
            log.error("自动清账定时抽取邮件任务异常", e);
            throw e;
        }
    }

    @XxlJob("sendBillLoanOrder")
    @Deprecated
    public void sendBillLoanOrder() {
        // 弃用，在票折第二个等待节点推送借贷项
        // 创建票折SAP借贷项
        // 查询待处理业务单据号清单：流程类型：AR05，借贷项是否创建完成：1-true，是否需要调借贷项：ture
        /*
        List<DiffFormBatchHead> handleHeadData = diffFormBatchHeadService.list(new LambdaQueryWrapper<DiffFormBatchHead>()
                .select(DiffFormBatchHead::getBusinessId)
                .eq(DiffFormBatchHead::getLoanStatus, AcrcConstant.OA_TRANSFER_NO)
                .eq(DiffFormBatchHead::getYhsoFlag, 1));
        if(CollectionUtils.isNotEmpty(handleHeadData)){
            handleHeadData.forEach(head -> {
                String businessId = head.getBusinessId();
                if (Constants.SUCCESS == diffFormLoanService.sentToSap(businessId).getCode()) {
                    // 推送借贷项项数到SAP系统成功
                    // 更新准备推送借贷项标识，0-不推送，1-准备推送，2-推送完成，3-推送失败
                    head.setYhsoFlag(2);
                    diffFormBatchHeadService.updateById(head);
                } else {
                    // 更新准备推送借贷项标识，0-不推送，1-准备推送，2-推送完成，3-推送失败
                    head.setYhsoFlag(3);
                    diffFormBatchHeadService.updateById(head);
                    // 推送借贷项数到SAP系统据失败：进入foc任务池
                    processService.completeLoanWaitTask(businessId, AcrcConstant.OA_TRANSFER_NO, CommonConstants.YES_FLAG);
                }
            });
        }
        */
    }

    @XxlJob("handleBillAutoMrtlWaitNode")
    public void handleBillAutoMrtlWaitNode() {
        List<DiffFormBatchHead> handleHeadData = diffFormBatchHeadService.list(new LambdaQueryWrapper<DiffFormBatchHead>()
                .select(DiffFormBatchHead::getBusinessId)
                .eq(DiffFormBatchHead::isJobAutoMrtlFlag, true)
        );
        if (CollectionUtils.isNotEmpty(handleHeadData)) {
            handleHeadData.forEach(head -> {
                if (head != null) {
                    log.info("处理自动分摊物料任务开始执行...单据号：[{}]", head.getBusinessId());
                    handleBillItemService.handleMqAutoShareMrtl(head.getBusinessId());
                }
            });
        }
    }

    /**
     * 自动发起通知对账流程
     *
     * @param
     * @return: void
     * @author: zhanliangliang
     * @time: 2025/3/22 15:22
     */
    @XxlJob("autoNotifyAcct")
    public void autoNotifyAcct() {
        //1.查询账单日期是当前时间的数据
        List<AcrcRuleForm> ruleData = acrcFormRuleService.queryAcrcRuleByForNofifyAcct(AcrcRuleConstant.ACRC_RULE_BILL_TIME);
        //2.找出ruleData中对账信息来源为“非直连-网站/非直连-邮件/非直连-其他的数据
        List<AcrcRuleForm> filterRuleData = ruleData.stream().filter(item ->
                        item.getBalanceAccountSource() != null
                                && (item.getBalanceAccountSource().equals(AcrcRuleConstant.ACRC_ACCOUNT_SOURCE_WEBSITE)
                                || item.getBalanceAccountSource().equals(AcrcRuleConstant.ACRC_ACCOUNT_SOURCE_EMAIL)
                                || item.getBalanceAccountSource().equals(AcrcRuleConstant.ACRC_ACCOUNT_SOURCE_OTHER)))
                .toList();
        //3.发起通知对账流程,将数据丢入到MQ
        filterRuleData.forEach(acrcFormNotifyAcctService::sendNotifyAcctToMQ);
    }

    /**
     * @MethodName: confirmationForCashSale
     * @Description: 现销客户询证
     * @Author: yangmingrui
     * @Date: 2025/4/19 11:45
     */
    @XxlJob("confirmationForCashSale")
    public void confirmationForCashSale() {
        try {
            // 获取参数
            log.info("现销客户询证定时任务开始执行");

            String salesOrg = "";
            String cust = "";
            String param = XxlJobHelper.getJobParam();
            log.info("现销客户询证定时任务参数..[{}]", param);
            if (StringUtils.isNotEmpty(param)) {
                String[] methodParams = param.split(",");
                salesOrg = methodParams[0];
                cust = methodParams[1];
                log.info("现销客户询证定时任务参数..销售组织[{}]，客户[{}]", salesOrg, cust);
            }

            confirmationService.autoConfirmation(salesOrg, cust, true);
            log.info("现销客户询证定时任务执行成功");
        } catch (Exception e) {
            log.error("现销客户询证定时任务异常", e);
            throw e;
        }
    }

    /**
     * @MethodName: confirmationForCreditSale
     * @Description: 赊销客户询证
     * @Author: yangmingrui
     * @Date: 2025/4/19 11:46
     */
    @XxlJob("confirmationForCreditSale")
    public void confirmationForCreditSale() {
        try {
            // 获取参数
            log.info("赊销客户询证定时任务开始执行");

            String salesOrg = "";
            String cust = "";
            String param = XxlJobHelper.getJobParam();
            log.info("赊销客户询证定时任务参数..[{}]", param);
            if (StringUtils.isNotEmpty(param)) {
                String[] methodParams = param.split(",");
                salesOrg = methodParams[0];
                cust = methodParams[1];
                log.info("赊销客户询证定时任务参数..销售组织[{}]，客户[{}]", salesOrg, cust);
            }

            confirmationService.autoConfirmation(salesOrg, cust, false);
            log.info("赊销客户询证定时任务执行成功");
        } catch (Exception e) {
            log.error("赊销客户询证定时任务异常", e);
            throw e;
        }
    }

    /**
     * @MethodName: autoMatchRv
     * @Description: 自动匹配rv单和未清明细
     * @Author: yangmingrui
     * @Date: 2025/5/16 11:11
     */
    @XxlJob("autoMatchRv")
    public void autoMatchRv() {
        try {
            log.info("自动匹配rv单和未清明细定时任务开始执行");

            // 获取参数
            String param = XxlJobHelper.getJobParam();
            log.info("自动匹配rv单和未清明细定时任务参数{}", param);
            stacService.autoMatchRvForJob(param);
            log.info("自动匹配rv单和未清明细定时任务执行成功");
        } catch (Exception e) {
            log.error("自动匹配rv单和未清明细定时任务异常", e);
            throw e;
        }
    }

    @XxlJob("getMarketGrossProfitFromDp")
    public void getMarketGrossProfitFromDp() {
        // 获取参数，参数是年月 eg:202606
        String param = XxlJobHelper.getJobParam();
        log.info("获取营销毛利定时任务参数{}", param);
        if (StringUtils.isEmpty(param)) {
            // 获取上一个月份
            // 获取当前日期
            Date now = new Date();
            // 获取上个月的同一天
            Date lastMonth = DateUtil.offsetMonth(now, -1);
            // 格式化为yyyyMM
            param = DateUtil.format(lastMonth, "yyyyMM");
        }

        try {
            AcrcMarketGrossProfitVO filter = new AcrcMarketGrossProfitVO();
            filter.setYearMonth(param);
            marketGrossProfitService.getAcrcMarketGrossProfits(filter);
        } catch (Exception e) {
            log.error("定时查询营销毛利表数据任务异常", e);
        }
    }

    /**
     * @MethodName: autoCcp2InvoicedMarketData
     * @Description: 同步CCP2已开金税卖场数据
     * @Author: fanbinbingv
     * @Date: 2025/09/24 14:32
     */
    @XxlJob("autoCcp2InvoicedMarketData")
    public void autoCcp2InvoicedMarketData() {
        try {
            // 获取参数
            log.info("同步CCP2已开金税卖场数据任务开始执行");

            String salesOrg = "";
            String bu = "";
            String customer = "";
            String param = XxlJobHelper.getJobParam();

            log.info("同步CCP2已开金税卖场数据定时任务参数..[{}]", param);
            if (StringUtils.isNotEmpty(param)) {
                String[] methodParams = param.split(",");
                salesOrg = methodParams[0];
                bu = methodParams[1];
                customer = methodParams[2];
                log.info("同步CCP2已开金税卖场数据参数..销售组织代码[{}]，事业部代码[{}],客户代码[{}]", salesOrg, bu, customer);
            }

            acrcFormRuleService.autoCcp2InvoicedMarketData(salesOrg, bu, customer);
            log.info("同步CCP2已开金税卖场数据参数定时任务执行成功");
        } catch (Exception e) {
            log.error("同步CCP2已开金税卖场数据定时任务异常", e);
            throw e;
        }
    }

    /**
     * 通威直接开票定时任务
     *
     * @throws Exception
     */
    @XxlJob("directInvoiceHandler")
    public void directInvoiceHandler() throws Exception {
        try {
            // 获取参数
            log.info("通威直接开票定时任务开始执行");
            boolean rs = acrcBatchBizLogicService.directInvoice();
            if (rs) {
                log.info("通威直接开票定时任务执行成功");
            }
        } catch (Exception e) {
            log.error("通威直接开票定时任务异常", e);
            throw e;
        }
    }

    @XxlJob("zgzdInvoiceHandler")
    public void zgzdSubmitInvoice() throws Exception {
        try {
            //不传任何参数则自动执行提交金税开票
            boolean rs = sapWsService.zgzdSubmitToInvoice();
            if (rs) {
                log.info("直挂直对提交金税开票定时任务执行成功");
            }
        } catch (Exception e) {
            log.error("直挂直对提交金税开票定时任务异常", e);
            throw e;
        }
    }


    @XxlJob("syncCcp2ContractReport")
    public void syncCcp2ContractReport() {
        log.info("同步CCP2合同报表数据任务开始执行");
        // 从对账规则中获取所有销售组织清单
        Map<String, List<String>> saleOrgSysMap = acrcFormRuleService.getSaleOrgSysMap();
        // 执行同步
        if (CollUtil.isNotEmpty(saleOrgSysMap)) {
            saleOrgSysMap.forEach((saleOrg, sysList) -> {
                log.info("同步CCP2合同报表数据任务参数..销售组织[{}]，系统[{}]", saleOrg, sysList);
                try {
                    contractRptService.syncCcp2ContractReport(saleOrg, sysList);
                } catch (Exception e) {
                    log.error("同步CCP2合同报表数据：销售组织[{}]定时任务异常", saleOrg, e);
                    throw e;
                }
            });
        }
    }

    /**
     * @MethodName: notifyAcctByEstimatedDate
     * @Description: 按预计结算时间触发通知对账
     * @Author: yangmingrui
     * @Date: 2026/2/3 14:40
     */
    @XxlJob("notifyAcctByEstimatedDate")
    public void notifyAcctByEstimatedDate() {
        /*
         * 自动发起的通知对账流程（包含明细至企业和明细至共享），若本期是否结算选择否-暂缓结算，显示预计结算时间（非必填），日历格式;
         * 选择预计结算时间后，按照选择的预计结算日期再次触发通知对账流程，默认时间点为早上8点
         */
        List<AcrcFormNotifyAcct> notifyAcctList = acrcFormNotifyAcctService.list(new LambdaQueryWrapper<AcrcFormNotifyAcct>()
                .apply(" estimated_settlement_date = CURDATE() ")
                .eq(AcrcFormNotifyAcct::getSettlementFlag, NotifyAcctConstant.DELAY_SETTLEMENT_FLAG)
                .eq(AcrcFormNotifyAcct::getEstimatedSettlementFlag, 0));

        if (CollUtil.isNotEmpty(notifyAcctList)) {
            for (AcrcFormNotifyAcct notifyAcct : notifyAcctList) {
                String businessId = notifyAcct.getBusinessId();
                CommCcpHead head = headService.searchHeadByBusinessId(businessId);
                log.info("按预计结算时间触发通知对账任务参数..业务ID[{}]", businessId);
                if (ObjectUtil.isNotEmpty(head)) {
                    AcrcRuleForm ruleForm = acrcFormRuleService.queryRuleFormByBusKey(
                            head.getSalesOrg(), head.getBu(), head.getCustomer());
                    if (ObjectUtil.isNotEmpty(ruleForm)) {
                        //已经发起过的，需要打标记不能再次发起
                        boolean rs = acrcFormNotifyAcctService.update(new LambdaUpdateWrapper<AcrcFormNotifyAcct>()
                                .eq(AcrcFormNotifyAcct::getBusinessId, businessId)
                                .set(AcrcFormNotifyAcct::getEstimatedSettlementFlag, 1));
                        log.info("按预计结算时间触发通知对账任务参数..业务ID[{}]，更新暂缓结算标志结果[{}]", businessId, rs);
                        if (rs) {
                            acrcFormNotifyAcctService.sendNotifyAcctToMQ(ruleForm);
                        }
                    } else {
                        log.info("按预计结算时间触发通知对账任务参数..业务ID[{}]，未找到对应的规则", businessId);
                    }
                }
            }
        }
    }

    /**
     * 一次性开票定时任务
     *
     * @throws Exception
     */
    @XxlJob("onetimeInvoiceHandler")
    public void onetimeInvoiceHandler() throws Exception {
        try {
            // 获取参数
            log.info("一次性开票定时任务开始执行");
            boolean rs = onetimeInvoiceHeadService.onetimeInvoice();
            if (rs) {
                log.info("一次性开票定时任务执行成功");
            }
        } catch (Exception e) {
            log.error("一次性开票定时任务异常", e);
            throw e;
        }
    }
}
