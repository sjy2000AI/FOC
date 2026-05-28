package cn.wilmar.invoice.factory.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.domain.AcrcFuturesInvoiceHead;
import cn.wilmar.acrc.service.IAcrcFuturesInvoiceHeadService;
import cn.wilmar.acrc.service.IProcessService;
import cn.wilmar.flowable.api.RemoteFlowInstanceService;
import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import cn.wilmar.invoice.dto.ManualInvoiceCallback;
import cn.wilmar.invoice.dto.SalesInvoiceCallback;
import cn.wilmar.invoice.factory.Callback;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 勾选开票
 */
@Slf4j
@Service
public class FuturesInvoiceCallbackImpl implements Callback {
    /**
     * 勾选开票头
     */
    private final IAcrcFuturesInvoiceHeadService acrcFuturesInvoiceHeadService;
    /**
     * 流程服务
     */
    private final IProcessService processService;
    /**
     * 流程服务
     */
    private final RemoteFlowInstanceService flowInstanceService;

    @Autowired
    public FuturesInvoiceCallbackImpl(IAcrcFuturesInvoiceHeadService acrcFuturesInvoiceHeadService, IProcessService processService, RemoteFlowInstanceService flowInstanceService) {
        this.acrcFuturesInvoiceHeadService = acrcFuturesInvoiceHeadService;
        this.processService = processService;
        this.flowInstanceService = flowInstanceService;
    }


    /**
     * @see #handleSalesInvoiceCallback(SalesInvoiceCallback)
     */
    @Override
    public Boolean handleManualInvoiceCallback(ManualInvoiceCallback callback) {
        // 成功推送foc，失败回到提单人
        ManualInvoiceCallback.BillInfo billInfo = callback.getBillList().getFirst();
        R<FlowInstance> result = flowInstanceService.getProcInstInfo(billInfo.getSourceOrderNos(), SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == result.getCode() && ObjectUtil.isNotEmpty(result.getData())) {
            String invoiceProcParam = CommonConstants.NO_FLAG;
            if (billInfo.getCode().equals("1")) {
                invoiceProcParam = CommonConstants.YES_FLAG;
            }
            String invoicePlatformBizOrder = String.join(",", billInfo.getBizOrderNoList());
            acrcFuturesInvoiceHeadService.lambdaUpdate()
                    .set(AcrcFuturesInvoiceHead::getInvoicePlatformBizOrder, invoicePlatformBizOrder)
                    .set(AcrcFuturesInvoiceHead::getCustomerBizOrderCategory, billInfo.getCustomerBizOrderCategory())
                    .set(AcrcFuturesInvoiceHead::getInvoiceProcParam, invoiceProcParam)
                    .eq(AcrcFuturesInvoiceHead::getBusinessId, billInfo.getSourceOrderNos())
                    .update();
            FlowInstance flowInstance = result.getData();
            FlowTaskVo taskVo = new FlowTaskVo();
            taskVo.setFlowInstanceId(flowInstance.getFlowInstanceId());
            processService.autoCompleteWaitTask(taskVo);
        } else {
            log.error("单据号：{}查询流程信息失败", billInfo.getSourceOrderNos());
            throw new ServiceException(billInfo.getSourceOrderNos() + "查询流程信息失败");
        }
        return true;
    }
}
