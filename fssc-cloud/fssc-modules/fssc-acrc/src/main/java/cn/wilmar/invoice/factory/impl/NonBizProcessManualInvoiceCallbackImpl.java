package cn.wilmar.invoice.factory.impl;

import cn.wilmar.acrc.service.IAcrcNonBizProcessManualInvoiceService;
import cn.wilmar.invoice.dto.ManualInvoiceCallback;
import cn.wilmar.invoice.dto.SalesInvoiceCallback;
import cn.wilmar.invoice.factory.Callback;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 勾选开票
 */
@Slf4j
@Service
public class NonBizProcessManualInvoiceCallbackImpl implements Callback {
    /**
     * 勾选开票头
     */
    private final IAcrcNonBizProcessManualInvoiceService acrcNonBizProcessManualInvoiceService;

    @Autowired
    public NonBizProcessManualInvoiceCallbackImpl(IAcrcNonBizProcessManualInvoiceService acrcNonBizProcessManualInvoiceService) {
        this.acrcNonBizProcessManualInvoiceService = acrcNonBizProcessManualInvoiceService;
    }

    /**
     * @see #handleSalesInvoiceCallback(SalesInvoiceCallback)
     */
    @Override
    public Boolean handleManualInvoiceCallback(ManualInvoiceCallback callback) {
        return acrcNonBizProcessManualInvoiceService.createInvoiceProcess(callback);
    }
}
