package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.domain.StacFormCreditInvoiceHead;
import cn.wilmar.acrc.domain.StacFormCreditInvoiceReversal;
import cn.wilmar.acrc.service.*;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import cn.wilmar.invoice.dto.RedConfirmOrderApplyReq;
import cn.wilmar.invoice.dto.RedConfirmOrderApplyRes;
import cn.wilmar.invoice.service.IInvoicePlateFormService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.ProcessConstants;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * @Description: 处理红字特殊流程到开票平台服务实现类
 * @Author: xinpu
 * @Date: 2025-12-07 17:59
 * @Version: v1.0
 **/
@Service
@Slf4j
public class HandleStacCreditInvoiceToInvoicePlateImpl implements IHandleStacCreditInvoiceToInvoicePlateService {
    private final ICommCcpHeadService commCcpHeadService;
    private final IStacFormCreditInvoiceHeadService stacHeadService;
    private final IStacFormCreditInvoiceReversalService reversalService;
    private final IInvoicePlateFormService invoicePlateFormService;
    private final IProcessService processService;

    @Autowired
    public HandleStacCreditInvoiceToInvoicePlateImpl(ICommCcpHeadService commCcpHeadService,
                                                     IStacFormCreditInvoiceHeadService stacHeadService,
                                                     IStacFormCreditInvoiceReversalService reversalService,
                                                     IInvoicePlateFormService invoicePlateFormService,
                                                     IProcessService processService) {
        this.commCcpHeadService = commCcpHeadService;
        this.stacHeadService = stacHeadService;
        this.reversalService = reversalService;
        this.invoicePlateFormService = invoicePlateFormService;
        this.processService = processService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleApplyRedInvoice(String businessId) {
        // 是否销方申请红字确认单 = 是时，不再重新推送
        CommCcpHead commCcpHead = commCcpHeadService.searchHeadByBusinessId(businessId);
        StacFormCreditInvoiceHead businessHeadData = stacHeadService.getBusinessHeadData(businessId);
        if (businessHeadData.getSellerApplyCreditInvoice() == 1) {
            log.info(MessageFormat.format("业务单号：{0}，已申请红字确认单，不再重新推送", businessId));
            // #7685提交流程事务管理逻辑优化 xinpu 20250113
            // 更新流程公共表头
            // processService.updateDraft(commCcpHead, ProcessConstants.Status.IN_PROCESS.getState());
            // 结束等待节点
            FlowTaskVo taskVo = new FlowTaskVo();
            taskVo.setFlowInstanceId(commCcpHead.getFlowInstanceId());
            // 是否进入FOC任务池, Y-是, N-否
            taskVo.setIsFocPool(CommonConstants.YES_FLAG);
            return processService.autoCompleteWaitTask(taskVo);
        }
        // 获取无红字确认单数据
        List<StacFormCreditInvoiceReversal> data = reversalService.list(new LambdaQueryWrapper<>(StacFormCreditInvoiceReversal.class)
                .eq(StacFormCreditInvoiceReversal::getBusinessId, businessId)
                .isNull(StacFormCreditInvoiceReversal::getConfirmationCode));
        if (CollUtil.isNotEmpty(data)) {
            // YL10031-红字确认单申请
            RedConfirmOrderApplyReq request = new RedConfirmOrderApplyReq();
            // 转换数据
            // accountType-账户类型：AR
            request.setAccountType("AR");
            RedConfirmOrderApplyReq.InputRedLetterConfirmationSheetDTO sheetDTO = new RedConfirmOrderApplyReq.InputRedLetterConfirmationSheetDTO();
            // sellerName-销方名称：公司名称
            sheetDTO.setSellerName(commCcpHead.getBukrsTxt());
            // buyerName-购方名称：客户名称
            sheetDTO.setBuyerName(commCcpHead.getCustomerTxt());
            // buyerTaxNo-购方税号：专电为必填项   暂不传
            // todo amountWithTax-含税金额：总金额 待确认
            // sheetDTO.setAmountWithTax();
            // applyReason-申请原因：sales_allowance-发生销售折让
            sheetDTO.setApplyReason("sales_allowance");

            List<RedConfirmOrderApplyReq.InputRedLetterConfirmationSheetDTO.InputRedLetterConfirmationDetail> detailList = new ArrayList<>();
            data.forEach(reversal -> {
                RedConfirmOrderApplyReq.InputRedLetterConfirmationSheetDTO.InputRedLetterConfirmationDetail tempDetail = new RedConfirmOrderApplyReq.InputRedLetterConfirmationSheetDTO.InputRedLetterConfirmationDetail();
                //todo itemName-项目名称：待定（SAP）
                //todo originalInvoiceRowNum-原发票明细行：待定（SAP）
                
                // taxRate-税率
                BigDecimal tax = reversal.getTax();
                // 税率正数，除以100
                BigDecimal handleTax = tax.divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                tempDetail.setTaxRate(handleTax.toPlainString());
                // amountWithTax-含税金额：项目名称对应的本次红冲金额
                BigDecimal currAmount = reversal.getCurrAmount();
                tempDetail.setAmountWithTax(currAmount.toPlainString());
                // amountWithoutTax-不含税金额：含税金额/(1+税率%）
                BigDecimal amountWithoutTax = currAmount.divide(BigDecimal.ONE.add(handleTax), 2, RoundingMode.HALF_UP);
                tempDetail.setAmountWithoutTax(amountWithoutTax.toPlainString());
                // taxAmount-税额：含税金额/(1+税率%）*税率
                BigDecimal taxAmount = amountWithoutTax.multiply(handleTax);
                tempDetail.setTaxAmount(taxAmount.toPlainString());
                // goodsTaxNo-税收分类编码：待确定
                detailList.add(tempDetail);
            });
            sheetDTO.setDetails(detailList);

            request.setRedLetters(List.of(sheetDTO));
            try {
                RedConfirmOrderApplyRes res = invoicePlateFormService.redConfirmOrderApply(request);
                // 发起成功返回任务ID，否则该值为空
                String taskId = res.getTaskId();
                int result = StringUtils.isNotEmpty(taskId) ? AcrcConstant.OA_TRANSFER_YES : AcrcConstant.OA_TRANSFER_NO;
                // 更新结果：申请红字确认结果标识 0-false, 1-true
                stacHeadService.update(new LambdaUpdateWrapper<StacFormCreditInvoiceHead>()
                        .eq(StacFormCreditInvoiceHead::getBusinessId, businessId)
                        .set(StacFormCreditInvoiceHead::getApplyCreditInvoiceResultFlag, result));

                // 更新流程数据，并结束当前等待节点
                // #7685提交流程事务管理逻辑优化 xinpu 20250113
                // 更新流程公共表头
                // processService.updateDraft(commCcpHead, ProcessConstants.Status.IN_PROCESS.getState());
                // 结束等待节点
                FlowTaskVo taskVo = new FlowTaskVo();
                taskVo.setFlowInstanceId(commCcpHead.getFlowInstanceId());
                // 是否进入FOC任务池, Y-是, N-否
                taskVo.setIsFocPool(result == 1 ? CommonConstants.NO_FLAG : CommonConstants.YES_FLAG);
                if (processService.autoCompleteWaitTask(taskVo)) {
                    log.info("单据号：{}自动完成流程", businessId);
                    return true;
                } else {
                    log.error("单据号：{}自动完成流程失败", businessId);
                    return false;
                }
            } catch (Exception e) {
                log.error("申请红字确认单失败：{}", e.getMessage());
            }
            return true;
        }
        return false;
    }
}