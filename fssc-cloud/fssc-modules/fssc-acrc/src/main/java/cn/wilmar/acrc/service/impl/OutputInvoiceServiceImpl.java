package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.api.domain.InvoiceRequireDTO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.service.*;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Slf4j
@Service
public class OutputInvoiceServiceImpl implements IOutputInvoiceService {
    /**
     * 通用表头服务
     */
    private final ICommCcpHeadService commCcpHeadService;
    /**
     * 勾选开票表头服务
     */
    private final IAcrcCheckInvoiceHeadService acrcCheckInvoiceHeadService;
    /**
     * 一次性开票表头服务
     */
    private final IAcrcOnetimeInvoiceHeadService acrcOnetimeInvoiceHeadService;
    /**
     * 一次性开票表头服务
     */
    private final IAcrcNonBizProcessManualInvoiceService acrcNonBizProcessManualInvoiceService;

    @Autowired
    public OutputInvoiceServiceImpl(ICommCcpHeadService commCcpHeadService, IAcrcCheckInvoiceHeadService acrcCheckInvoiceHeadService, IAcrcOnetimeInvoiceHeadService acrcOnetimeInvoiceHeadService, IAcrcNonBizProcessManualInvoiceService acrcNonBizProcessManualInvoiceService) {
        this.commCcpHeadService = commCcpHeadService;
        this.acrcCheckInvoiceHeadService = acrcCheckInvoiceHeadService;
        this.acrcOnetimeInvoiceHeadService = acrcOnetimeInvoiceHeadService;
        this.acrcNonBizProcessManualInvoiceService = acrcNonBizProcessManualInvoiceService;
    }

    /**
     * @see cn.wilmar.acrc.service.IOutputInvoiceService#invoiceInstructionApply(java.lang.String)
     */
    @Override
    public Boolean invoiceInstructionApply(String businessId) {
        CommCcpHead commCcpHead = commCcpHeadService.searchHeadByBusinessId(businessId);
        if (Objects.isNull(commCcpHead)) {
            throw new ServiceException(businessId + "未找到对应的表头数据");
        }
        String businessType = commCcpHead.getBusinessType();
        if (StringUtils.equals(AcrcProcTypeEnum.AR1501.getProcType(), businessType)) {
            return acrcCheckInvoiceHeadService.invoiceInstructionApply(businessId);
        } else if (AcrcProcTypeEnum.AR1601.getProcType().equals(businessType)) {
            return acrcOnetimeInvoiceHeadService.invoiceInstructionApply(businessId);
        } else {
            throw new ServiceException("不支持的开票类型");
        }
    }

    /**
     * @see cn.wilmar.acrc.service.IOutputInvoiceService#getRequireAndBizOrderList(java.lang.String)
     */
    @Override
    public InvoiceRequireDTO getRequireAndBizOrderList(String businessId) {
        CommCcpHead commCcpHead = commCcpHeadService.searchHeadByBusinessId(businessId);
        if (Objects.isNull(commCcpHead)) {
            throw new ServiceException(businessId + "未找到对应的表头数据");
        }
        String businessType = commCcpHead.getBusinessType();
        if (StringUtils.equals(AcrcProcTypeEnum.AR1501.getProcType(), businessType)) {
            return acrcCheckInvoiceHeadService.getRequireAndBizOrderList(businessId);
        } else if (AcrcProcTypeEnum.AR1601.getProcType().equals(businessType)) {
            return acrcOnetimeInvoiceHeadService.getRequireAndBizOrderList(businessId);
        }else if (AcrcProcTypeEnum.AR1701.getProcType().equals(businessType)) {
            return acrcNonBizProcessManualInvoiceService.getRequireAndBizOrderList(businessId);
        } else {
            throw new ServiceException("不支持的开票类型");
        }
    }
}
