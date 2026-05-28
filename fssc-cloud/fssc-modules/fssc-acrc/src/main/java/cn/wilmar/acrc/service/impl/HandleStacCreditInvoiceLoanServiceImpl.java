package cn.wilmar.acrc.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.SapSoInvoiceConstant;
import cn.wilmar.acrc.constant.SpreadConstant;
import cn.wilmar.acrc.domain.*;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.YhsoUtil;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 处理红字特殊流程借贷项服务实现类
 * @Author: xinpu
 * @Date: 2025-12-09 16:09
 * @Version: v1.0
 **/
@Service
@Slf4j
public class HandleStacCreditInvoiceLoanServiceImpl implements IHandleStacCreditInvoiceLoanService {
    private final ICommCcpHeadService commCcpHeadService;
    private final IStacFormCreditInvoiceHeadService ciHeadService;
    private final IStacFormCreditInvoiceDeductionService deductionService;
    private final IStacFormCreditInvoiceReversalService reversalService;
    private final IStacFormCreditInvoiceLoanService stacLoanService;
    private final IDiffFormLoanService loanService;
    private final IProcessService processService;

    @Autowired
    public HandleStacCreditInvoiceLoanServiceImpl(ICommCcpHeadService commCcpHeadService,
                                                  IStacFormCreditInvoiceHeadService ciHeadService,
                                                  IStacFormCreditInvoiceDeductionService deductionService,
                                                  IStacFormCreditInvoiceReversalService reversalService,
                                                  IStacFormCreditInvoiceLoanService stacLoanService,
                                                  IDiffFormLoanService loanService,
                                                  IProcessService processService) {
        this.commCcpHeadService = commCcpHeadService;
        this.ciHeadService = ciHeadService;
        this.deductionService = deductionService;
        this.reversalService = reversalService;
        this.stacLoanService = stacLoanService;
        this.loanService = loanService;
        this.processService = processService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleLoan(String businessId) {
        // 公共表头数据
        CommCcpHead commCcpHead = commCcpHeadService.searchHeadByBusinessId(businessId);
        if (commCcpHead == null) {
            throw new ServiceException(MessageFormat.format("未找到业务单号：{0}的公共表头数据", businessId));
        }
        // 转换借贷项数据
        try {
            saveLoanData(businessId, commCcpHead);
            loanService.sentToSap(businessId);
            
        } catch (Exception e) {
            log.error("转换红字特殊流程借贷项数据失败，业务单号：{}", businessId, e);
            commCcpHeadService.update(new LambdaUpdateWrapper<>(CommCcpHead.class)
                    .eq(CommCcpHead::getBusinessId, businessId)
                    .set(CommCcpHead::getRemarks, "转换红字特殊流程借贷项数据失败！"));

            // 异常时，更新业务oa借贷项字段，并结束等待节点
            ciHeadService.update(new LambdaUpdateWrapper<>(StacFormCreditInvoiceHead.class)
                    .eq(StacFormCreditInvoiceHead::getBusinessId, businessId)
                    .set(StacFormCreditInvoiceHead::getLoanIntegrityFlag, AcrcConstant.OA_TRANSFER_NO));
            // 更新流程数据，并结束当前等待节点
            // #7685提交流程事务管理逻辑优化 xinpu 20250113
            // 更新流程公共表头
            // processService.updateDraft(commCcpHead, ProcessConstants.Status.IN_PROCESS.getState());
            // 结束等待节点
            FlowTaskVo taskVo = new FlowTaskVo();
            taskVo.setFlowInstanceId(commCcpHead.getFlowInstanceId());
            // 是否进入FOC任务池, Y-是, N-否
            taskVo.setIsFocPool(CommonConstants.YES_FLAG);
            if (processService.autoCompleteWaitTask(taskVo)) {
                log.info("单据号：{}自动完成流程", businessId);
                return true;
            } else {
                log.error("单据号：{}自动完成流程失败", businessId);
                return false;
            }
        }
        return true;
    }

    private void saveLoanData(String businessId, CommCcpHead commCcpHead) {
        // 查询：账扣数据
        List<StacFormCreditInvoiceDeduction> deductionList = deductionService.list(new LambdaQueryWrapper<>(StacFormCreditInvoiceDeduction.class)
                .eq(StacFormCreditInvoiceDeduction::getBusinessId, businessId));
        // 查询红冲明细
        List<StacFormCreditInvoiceReversal> reversalList = reversalService.list(new LambdaQueryWrapper<>(StacFormCreditInvoiceReversal.class)
                .eq(StacFormCreditInvoiceReversal::getBusinessId, businessId));
        if (CollUtil.isEmpty(deductionList)) {
            throw new ServiceException(MessageFormat.format("未找到业务单号：{0}的账扣数据", businessId));
        }
        if (CollUtil.isEmpty(reversalList)) {
            throw new ServiceException(MessageFormat.format("未找到业务单号：{0}的红冲明细", businessId));
        }

        String loan60 = commCcpHead.getSalesOrg().substring(0, 2) + SpreadConstant.LOAN_60;
        // 1、根据红冲明细，按物料号+蓝字发票号汇总本次红冲金额
        // 物料号+蓝字发票号的分组数据
        Map<String, StacFormCreditInvoiceReversal> reversalMap = new HashMap<>();
        // 物料号+蓝字发票号的占比
        Map<String, BigDecimal> ratioMap = new HashMap<>();
        Map<String, BigDecimal> groupedAmounts = reversalList.stream()
                .collect(Collectors.groupingBy(
                        item -> String.join("#", item.getMrtl(), item.getOriginalInvoice()),
                        Collectors.reducing(BigDecimal.ZERO, StacFormCreditInvoiceReversal::getCurrAmount, BigDecimal::add)
                ));
        reversalList.forEach(item -> {
            String key = String.join("#", item.getMrtl(), item.getOriginalInvoice());
            if (!reversalMap.containsKey(key)) {
                StacFormCreditInvoiceReversal copy = new StacFormCreditInvoiceReversal();
                copy.setMrtl(item.getMrtl());
                copy.setMrtlTxt(item.getMrtlTxt());
                copy.setOriginalInvoice(item.getOriginalInvoice());
                // 使用聚合后的金额
                copy.setCurrAmount(groupedAmounts.get(key));
                reversalMap.put(key, copy);
            }
        });
        // 获取红冲总金额
        BigDecimal reversalTotalAmount = groupedAmounts.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        // 计算占比，最后一行按减法处理
        List<StacFormCreditInvoiceReversal> handledReversalList = new ArrayList<>(reversalMap.values());
        for (int i = 0; i < handledReversalList.size() - 1; i++) {
            StacFormCreditInvoiceReversal item = handledReversalList.get(i);
            BigDecimal ratio;
            if (i < handledReversalList.size() - 1) {
                ratio = item.getCurrAmount().divide(reversalTotalAmount, 4, RoundingMode.HALF_UP);
            } else {
                // 最后一行,按减法处理，防止有尾差
                ratio = BigDecimal.ONE.subtract(ratioMap.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add));
            }
            ratioMap.put(String.join("#", item.getMrtl(), item.getOriginalInvoice()), ratio);
        }

        // 2、根据未清账扣，按业务类型+合同条款编号+合同条款附加编号+内部审批编号+合同费用区间（年月）汇总金额。即为借贷项明细数据的汇总行
        this.assignReason(deductionList);
        // 校验业务原因和订单原因，空是抛出异常
        if (deductionList.stream().anyMatch(item -> StringUtils.isEmpty(item.getOrderReason()))) {
            throw new ServiceException("订单原因不能为空！");
        }
        // 更新数据
        deductionService.updateBatchById(deductionList, 200);
        Map<String, List<StacFormCreditInvoiceDeduction>> deductionGroupMap = deductionList.stream()
                .collect(Collectors.groupingBy(item -> String.join("#",
                        item.getBusiReason(),
                        item.getContractTermsId(),
                        item.getContractTermsSubId(),
                        item.getContractOrderId(),
                        item.getContractFeePeriod())));
        // 3、借贷项明细数据的汇总行
        List<StacFormCreditInvoiceDeduction> handleDeductionData = deductionGroupMap.values().stream().map(group -> {
            // 取第一条作为模板
            StacFormCreditInvoiceDeduction first = group.getFirst();
            BigDecimal totalAmount = group.stream()
                    .map(StacFormCreditInvoiceDeduction::getDeductionAmountInclTax)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            StacFormCreditInvoiceDeduction result = new StacFormCreditInvoiceDeduction();
            BeanUtil.copyProperties(first, result);
            result.setDeductionAmountInclTax(totalAmount);
            return result;
        }).toList();
        // 4、结合步骤1，拆分：一个汇总行的金额，分摊给步骤1的每行数据，每行数据的占用金额=汇总行的金额*步骤1的占比
        List<StacFormCreditInvoiceLoan> stacLoanList = new ArrayList<>();
        List<DiffFormLoan> diffLoanList = new ArrayList<>();
        List<String> ratioKeyList = new ArrayList<>(ratioMap.keySet());
        int ratioKeySize = ratioKeyList.size();
        handleDeductionData.forEach(item -> {
            // 金额是：折前含税的
            BigDecimal totalAmount = item.getDeductionAmountInclTax().abs();
            BigDecimal assignAmount = BigDecimal.ZERO;
            BigDecimal currAmount;
            for (int i = 0; i < ratioKeySize; i++) {
                String key = ratioKeyList.get(i);
                if (i == ratioKeySize - 1) {
                    // 最后一行,按减法处理，防止有尾差
                    currAmount = totalAmount.subtract(assignAmount);
                } else {
                    // 每行数据的占用金额=汇总行的金额*步骤1的占比
                    currAmount = totalAmount.multiply(ratioMap.get(key)).setScale(2, RoundingMode.HALF_UP);
                    assignAmount = assignAmount.add(currAmount);
                }
                StacFormCreditInvoiceReversal reversalItem = reversalMap.get(key);
                StacFormCreditInvoiceLoan stacLoan = convertToStacLoan(item, reversalItem);
                stacLoan.setItemNum(i + 1);
                // 订单类型
                stacLoan.setOrderType(loan60);
                // 处理金额
                // 折前含税金额：金额
                stacLoan.setPriceBefDisc(currAmount);
                // 折后含税金额：金额
                stacLoan.setPriceAftDisc(currAmount);
                // 折后含税单价：金额
                stacLoan.setUnitPriceAftDisc(currAmount);
                // 折前含税单价：金额
                stacLoan.setUnitPriceBefDisc(currAmount);
                // 收入回调（未税金额）：金额/（1+税率）
                BigDecimal tax = stacLoan.getTax();
                // 税率/100
                tax = tax.divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
                stacLoan.setPretaxrevenue(currAmount.divide(BigDecimal.ONE.add(tax), 2, RoundingMode.HALF_UP));
                // 税金：金额-收入回调（未税金额）
                stacLoan.setTaxAmount(currAmount.subtract(stacLoan.getPretaxrevenue()));
                stacLoanList.add(stacLoan);

                DiffFormLoan diffLoan = convertToDiffLoan(commCcpHead, item, reversalItem, currAmount);
                diffLoan.setItemNum(i + 1);
                // 订单类型
                diffLoan.setOrderType(loan60);
                diffLoanList.add(diffLoan);
            }
        });

        // 保存红字借贷项数据
        stacLoanService.saveBatch(stacLoanList);
        // 保存SAP借贷项数据，注意：更新关联字段：proc_id-差异数据的序号
        for (int i = 0; i < stacLoanList.size(); i++) {
            diffLoanList.get(i).setProcId(stacLoanList.get(i).getId());
        }
        // 对借贷项数据按：合并维度分组并赋值：INTID 唯一标识
        List<List<DiffFormLoan>> handleData = diffLoanList.stream()
                .collect(Collectors.groupingBy(YhsoUtil::generateBillHandleKey))
                .values().stream().toList();
        for (int i = 0; i < handleData.size(); i++) {
            // INTID 唯一标识，多个借贷项订单时按intid区分，规则：CCP3.0_业务单号_6位序号
            String intId = String.join("_", SapSoInvoiceConstant.INTID_SERVICE_NAME, businessId, YhsoUtil.generateSoIntId(i + 1));
            // 循环赋值行项目编码
            List<DiffFormLoan> diffFormLoans = handleData.get(i);
            int soItemNum = 1;
            for (DiffFormLoan diffFormLoan : diffFormLoans) {
                diffFormLoan.setYhsoIntId(intId);
                // 销售凭证项目 	自己赋值，000010，00000020，00000030
                diffFormLoan.setYhsoItmNumber(YhsoUtil.generateSapItmNumber(SapSoInvoiceConstant.SAP_ITEM_NUMBER_MULTIPLIER * soItemNum++));
            }
        }
        loanService.saveBatch(diffLoanList);
        ciHeadService.update(new LambdaUpdateWrapper<>(StacFormCreditInvoiceHead.class)
                .eq(StacFormCreditInvoiceHead::getBusinessId, businessId)
                .set(StacFormCreditInvoiceHead::getLoanIntegrityFlag, AcrcConstant.OA_TRANSFER_YES));
    }

    private StacFormCreditInvoiceLoan convertToStacLoan(StacFormCreditInvoiceDeduction deductionItem,
                                                        StacFormCreditInvoiceReversal reversalItem) {
        StacFormCreditInvoiceLoan stacLoan = new StacFormCreditInvoiceLoan();
        // 单据号
        stacLoan.setBusinessId(deductionItem.getBusinessId());
        // 行项目编码
        // 物料号
        stacLoan.setMrtl(deductionItem.getMrtl());
        // 物料描述
        stacLoan.setMrtlTxt(deductionItem.getMrtlTxt());
        // 业务原因
        stacLoan.setBusiReason(deductionItem.getBusiReason());
        // 业务原因描述
        stacLoan.setBusiReasonTxt(deductionItem.getBusiReasonTxt());
        // sap订单原因
        stacLoan.setOrderReason(deductionItem.getOrderReason());
        // sap订单原因描述
        stacLoan.setOrderReasonTxt(deductionItem.getOrderReasonTxt());
        // 送达方编码
        stacLoan.setSendTo(reversalItem.getSendTo());
        // 扣点
        stacLoan.setDeductPoint(BigDecimal.ZERO);
        // 订单类型
        // 合同条款编号
        stacLoan.setContractTermsId(deductionItem.getContractTermsId());
        // 合同条款附加编号
        stacLoan.setContractTermsSubId(deductionItem.getContractTermsSubId());
        // 内部审批单号
        stacLoan.setContractOrderId(deductionItem.getContractOrderId());
        // 币种
        stacLoan.setCurrency("CNY");
        // 数量
        stacLoan.setNum(BigDecimal.ONE);
        // 厂编编码
        stacLoan.setCsCode(reversalItem.getCsCode());
        // 厂编财年
        stacLoan.setCsYear(reversalItem.getCsYear());
        // 厂编类型
        stacLoan.setCsType(reversalItem.getCsType());
        // 厂编描述
        stacLoan.setCsType(reversalItem.getCsText());
        // 税率
        stacLoan.setTax(reversalItem.getTax());
        //todo 取物料数据
        // 物料中类
        stacLoan.setMrtlMidClss("");
        // 品牌
        stacLoan.setBrand("");
        // 品种
        stacLoan.setCategory("");
        // 产线
        stacLoan.setProdLine("");
        // 费用类型
        stacLoan.setCostType(deductionItem.getCostType());
        return stacLoan;
    }

    private DiffFormLoan convertToDiffLoan(CommCcpHead commCcpHead,
                                           StacFormCreditInvoiceDeduction deductionItem,
                                           StacFormCreditInvoiceReversal reversalItem,
                                           BigDecimal currAmount) {
        DiffFormLoan diffLoan = new DiffFormLoan();
        // 业务单号
        diffLoan.setBusinessId(deductionItem.getBusinessId());
        // 行项目编码
        // 差异数据的序号
        // 销售组织
        diffLoan.setSalesOrg(commCcpHead.getSalesOrg());
        // 销售组织名称
        diffLoan.setSalesOrgTxt(commCcpHead.getSalesOrgTxt());
        // 事业部
        diffLoan.setBu(commCcpHead.getBu());
        // 分销渠道
        diffLoan.setVtweg(reversalItem.getVtweg());
        // 分销渠道名称
        diffLoan.setVtwegTxt(reversalItem.getVtwegTxt());
        // 信贷控制范围-事业部（产线）
        diffLoan.setKkber(reversalItem.getKkber());
        // 信贷控制范围名称
        diffLoan.setKkberTxt(reversalItem.getKkberTxt());
        // 生产线-产品组
        diffLoan.setProdLine(reversalItem.getProdLine());
        // 生产线名称
        diffLoan.setProdLineTxt(reversalItem.getProdLineTxt());
        // sap扣点比例
        diffLoan.setDeductPoint(BigDecimal.ZERO);
        // 折扣金额
        diffLoan.setDiscountAmount(BigDecimal.ZERO);
        // 订单原因
        diffLoan.setOrderReason(deductionItem.getOrderReason());
        // 订单原因描述
        diffLoan.setOrderReasonTxt(deductionItem.getOrderReasonTxt());
        // 对账差异金额
        diffLoan.setDiffAmount(currAmount);
        // 订单类型
        // 折前金额（含税）
        diffLoan.setPriceBefDisc(currAmount);
        // 折后金额（含税）
        diffLoan.setPriceAftDisc(currAmount);
        // 销售单位
        // 客户
        diffLoan.setCust(commCcpHead.getCustomer());
        // 客户名称
        diffLoan.setCustTxt(commCcpHead.getCustomerTxt());
        // 物料
        diffLoan.setMrtl(deductionItem.getMrtl());
        // 物料名称
        diffLoan.setMrtlTxt(deductionItem.getMrtlTxt());
        // 币种
        diffLoan.setCurrency("CNY");
        // 送达方
        diffLoan.setSendTo(reversalItem.getSendTo());
        // 厂编编码
        diffLoan.setCsCode(reversalItem.getCsCode());
        // 厂编描述
        diffLoan.setCsText(reversalItem.getCsText());
        // 装运类型
        // 装运条件
        // 价格组(客户)
        diffLoan.setPriceGrp(reversalItem.getOrderChannel());
        // 工厂
        // 装运点/接收点
        // 国际贸易条款 (部分1)

        // 厂编类型
        diffLoan.setCsType(reversalItem.getCsType());
        return diffLoan;
    }

    /**
     * @Description 分配也无怨言
     * @param deductionList 数据
     */
    private void assignReason(List<StacFormCreditInvoiceDeduction> deductionList) {
        // 赋值业务原因和订单原因，注意，如果已经有了业务原因，则不再处理，处理前先过滤出无值的，有值的跳过
        if (CollUtil.isEmpty(deductionList)) {
            return;
        }
        /*
            费用类型	费用投入小类	业务原因	订单原因	费用类型（投入小类）
            返利费用	合同返点-直销佣金	YW0021-与返利相关的借贷项-发票折扣不显示	950-促销奖励-发票折扣不显示	返利
            直销费用	DM	YW0032-从订单中票折的除返利外的卖场费用-发票折扣不显示 	960-直销卖场费折扣-发票折扣不显示	直销（非买减、满减、补差）
            营销费用	新品费	YW0033-营销促销费折扣-发票折扣不显示	961-营销促销费折扣-发票折扣不显示	营销（非买减、满减、补差）
            营销费用	买减	YW0090-营销费用承担的卖场促销折让费用（买减、满减、补差）-发票折扣不显示	981-营销促销折让-发票折扣不显示	营销（买减、满减、补差）
            直销费用	补差	YW0092-直销费用承担的卖场促销折让费用（买减、满减、补差）-发票折扣不显示	983-直销促销折让-发票折扣不显示	直销（买减、满减、补差）

         */
        deductionList.forEach(item -> {
            // 只处理无业务原因的数据
            if (item == null || StringUtils.isNotEmpty(item.getBusiReason())) {
                return;
            }
            // todo 处理前，校验必填项：费用类型，费用投入小类
            switch (item.getCostType()){
                case "返利费用":
                    item.setBusiReason("YW0021");
                    item.setBusiReasonTxt("与返利相关的借贷项-发票折扣不显示");
                    item.setOrderReason("950");
                    item.setOrderReasonTxt("促销奖励-发票折扣不显示");
                    break;
                case "直销费用":
                    if (isBuyAndReduce(item)) {
                        item.setBusiReason("YW0092");
                        item.setBusiReasonTxt("直销费用承担的卖场促销折让费用（买减、满减、补差）-发票折扣不显示");
                        item.setOrderReason("983");
                        item.setOrderReasonTxt("直销促销折让-发票折扣不显示");
                    } else {
                        item.setBusiReason("YW0032");
                        item.setBusiReasonTxt("从订单中票折的除返利外的卖场费用-发票折扣不显示");
                        item.setOrderReason("960");
                        item.setOrderReasonTxt("直销卖场费折扣-发票折扣不显示");
                    }
                    break;
                case "营销费用":
                    if (isBuyAndReduce(item)) {
                        item.setBusiReason("YW0090");
                        item.setBusiReasonTxt("营销费用承担的卖场促销折让费用（买减、满减、补差）-发票折扣不显示");
                        item.setOrderReason("981");
                        item.setOrderReasonTxt("营销促销折让-发票折扣不显示");
                    } else {
                        item.setBusiReason("YW0033");
                        item.setBusiReasonTxt("营销促销费折扣-发票折扣不显示");
                        item.setOrderReason("961");
                        item.setOrderReasonTxt("营销促销费折扣-发票折扣不显示");
                    }
                    break;
                default:
                    break;
            }
        });
    }
    
    /**
     * @Description 是否买减、满减、补差
     * @param item 行项目数据
     * @return boolean
     */
    private boolean isBuyAndReduce (StacFormCreditInvoiceDeduction item) {
        if (item == null) {
            return false;
        }
        String littleBudgetTxt = item.getLittleBudgetTxt();
        if (littleBudgetTxt == null) {
            return false;
        }
        return StringUtils.containsAny(item.getLittleBudgetTxt(), "买减", "满减", "补差");
    }
}