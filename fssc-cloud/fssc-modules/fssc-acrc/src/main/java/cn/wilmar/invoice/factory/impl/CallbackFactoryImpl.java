package cn.wilmar.invoice.factory.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.flowable.api.RemoteFlowInstanceService;
import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.invoice.factory.Callback;
import cn.wilmar.invoice.factory.CallbackFactory;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CallbackFactoryImpl implements CallbackFactory {
    /**
     * 勾选开票
     */
    private final CheckInvoiceCallbackImpl checkInvoiceCallback;
    /**
     * 一次性开票
     */
    private final OnetimeInvoiceCallbackImpl onetimeInvoiceCallback;
    /**
     * 无业务流程人工开票
     */
    private final NonBizProcessManualInvoiceCallbackImpl nonBizProcessManualInvoiceCallback;
    /**
     * 流程服务
     */
    private final RemoteFlowInstanceService flowInstanceService;
    /**
     * 红字发票特殊流程业务服务类
     */
    private final RedConfirmInvoiceCallbackImpl redConfirmInvoiceCallback;

    @Autowired
    public CallbackFactoryImpl(CheckInvoiceCallbackImpl checkInvoiceCallback, OnetimeInvoiceCallbackImpl onetimeInvoiceCallback, NonBizProcessManualInvoiceCallbackImpl nonBizProcessManualInvoiceCallback, RemoteFlowInstanceService flowInstanceService, RedConfirmInvoiceCallbackImpl redConfirmInvoiceCallback) {
        this.checkInvoiceCallback = checkInvoiceCallback;
        this.onetimeInvoiceCallback = onetimeInvoiceCallback;
        this.nonBizProcessManualInvoiceCallback = nonBizProcessManualInvoiceCallback;
        this.flowInstanceService = flowInstanceService;
        this.redConfirmInvoiceCallback = redConfirmInvoiceCallback;
    }

    /**
     * 获取callback 类
     *
     * @param businessId 业务ID
     * @return Callback
     */
    public Callback getCallback(String businessId) {
        if (StringUtils.isBlank(businessId)) {
            return nonBizProcessManualInvoiceCallback;
        }
        R<FlowInstance> result = flowInstanceService.getProcInstInfo(businessId, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == result.getCode() && ObjectUtil.isNotEmpty(result.getData())) {
            FlowInstance flowInstance = result.getData();
            if (flowInstance.getFormCode().equals(AcrcProcTypeEnum.AR15.getProcType())) {
                return checkInvoiceCallback;
            } else if (flowInstance.getFormCode().equals(AcrcProcTypeEnum.AR16.getProcType())) {
                return onetimeInvoiceCallback;
            } else if (flowInstance.getFormCode().equals(AcrcProcTypeEnum.AR11.getProcType())) {
                return redConfirmInvoiceCallback;
            }
            throw new ServiceException("未找到对应的流程类型回调类");
        } else {
            throw new ServiceException("未找到对应的流程");
        }
    }
}
