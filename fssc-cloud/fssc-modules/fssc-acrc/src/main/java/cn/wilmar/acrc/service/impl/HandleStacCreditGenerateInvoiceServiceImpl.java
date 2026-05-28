package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.domain.StacFormCreditInvoiceHead;
import cn.wilmar.acrc.domain.StacFormCreditInvoiceReversal;
import cn.wilmar.acrc.service.*;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import cn.wilmar.invoice.dto.BizOrderRelRedConfirmOrderReq;
import cn.wilmar.invoice.dto.BizOrderRelRedConfirmOrderRes;
import cn.wilmar.invoice.service.IInvoicePlateFormService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: 红字特殊流程自动开票服务实现类
 * @Author: xinpu
 * @Date: 2025-12-19 4:54
 * @Version: v1.0
 **/
@Service
@Slf4j
public class HandleStacCreditGenerateInvoiceServiceImpl implements IHandleStacCreditGenerateInvoiceService {
    private final IStacCreditInvoiceService creditInvoiceService;
    private final ICommCcpHeadService headService;
    private final IStacFormCreditInvoiceHeadService ciHeadService;
    private final IStacFormCreditInvoiceReversalService reversalService;
    private final IInvoicePlateFormService invoicePlateFormService;
    private final IProcessService processService;

    @Autowired
    public HandleStacCreditGenerateInvoiceServiceImpl(IStacCreditInvoiceService creditInvoiceService,
                                                      ICommCcpHeadService headService,
                                                      IStacFormCreditInvoiceHeadService ciHeadService,
                                                      IStacFormCreditInvoiceReversalService reversalService,
                                                      IInvoicePlateFormService invoicePlateFormService,
                                                      IProcessService processService) {
        this.creditInvoiceService = creditInvoiceService;
        this.headService = headService;
        this.ciHeadService = ciHeadService;
        this.reversalService = reversalService;
        this.invoicePlateFormService = invoicePlateFormService;
        this.processService = processService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean autoGenerateInvoice(String businessId) {
        /*
            负数订单和红字确认单建立关联关系并触发开红票（YL21030）
         */
        boolean isSuccess = true;
        List<StacFormCreditInvoiceReversal> reversalData = creditInvoiceService.searchReversalData(businessId);
        StacFormCreditInvoiceHead stacFormCreditInvoiceHead = creditInvoiceService.searchBusinessHeadData(businessId);
        if (stacFormCreditInvoiceHead != null && CollUtil.isNotEmpty(reversalData)) {
            BizOrderRelRedConfirmOrderReq request = new BizOrderRelRedConfirmOrderReq();
            // 销方税号
            String sellerTaxNo = stacFormCreditInvoiceHead.getSellerTaxNo();
            request.setSellerTaxNo(sellerTaxNo);
            // 1个业务单，最多可以匹配5个红字信息，业务单号格式：业务单号+类型+序号
            Map<String, List<String>> bizOrderToRedLetters = new HashMap<>();
            List<List<String>> handleReversalData = ListUtil.partition(reversalData.stream()
                    .map(StacFormCreditInvoiceReversal::getConfirmationCode).distinct().toList(), 5);
            for (int i = 0; i < handleReversalData.size(); i++) {
                // key 为业务单号 value 为红字确认单号
                String tempkey = String.join("-", businessId, "R", String.valueOf(i + 1));
                bizOrderToRedLetters.put(tempkey, handleReversalData.get(i));
            }
            request.setBizOrderToRedLetters(bizOrderToRedLetters);
            try {
                BizOrderRelRedConfirmOrderRes resData = invoicePlateFormService.bizOrderRelRedConfirmOrder(request);
                // 只需要检查失败的数据
                Map<String, List<String>> failResult = resData.getFailResult();
                if (CollUtil.isNotEmpty(failResult)) {
                    isSuccess = false;
                    // 获取错误码集合
                    failResult.forEach((key, value) -> {
                        // 确认单清单
                        List<String> handleConfirmatCodeList = bizOrderToRedLetters.get(key);
                        if (CollUtil.isNotEmpty(handleConfirmatCodeList)) {
                            // 错误消息
                            String errorMsg = String.join(", ", value);
                            // 超200截取
                            errorMsg = StringUtils.substring(errorMsg, 200);
                            // 更新失败原因
                            reversalService.update(new LambdaUpdateWrapper<>(StacFormCreditInvoiceReversal.class)
                                    .eq(StacFormCreditInvoiceReversal::getBusinessId, businessId)
                                    .in(StacFormCreditInvoiceReversal::getConfirmationCode, handleConfirmatCodeList)
                                    .set(StacFormCreditInvoiceReversal::getConfirmationMsg, errorMsg));
                        }
                    });

                }
            } catch (Exception e) {
                log.error("关联业务单和红字信息失败", e);
                isSuccess = false;
                String errorMsg = "推送开票平台开票失败！" + e.getLocalizedMessage();
                errorMsg = StringUtils.substring(errorMsg, 200);
                reversalService.update(new LambdaUpdateWrapper<>(StacFormCreditInvoiceReversal.class)
                        .eq(StacFormCreditInvoiceReversal::getBusinessId, businessId)
                        .set(StacFormCreditInvoiceReversal::getConfirmationMsg, errorMsg));
            }
        } else {
            isSuccess = false;
        }
        
        if (!isSuccess) {
            // 失败时，结束等待节点
            ciHeadService.update(new LambdaUpdateWrapper<>(StacFormCreditInvoiceHead.class)
                    .eq(StacFormCreditInvoiceHead::getBusinessId, businessId)
                    .set(StacFormCreditInvoiceHead::getInvoiceResultFlag, AcrcConstant.OA_TRANSFER_NO));
            CommCcpHead commCcpHead = headService.searchHeadByBusinessId(businessId);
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
        return true;
    }
}