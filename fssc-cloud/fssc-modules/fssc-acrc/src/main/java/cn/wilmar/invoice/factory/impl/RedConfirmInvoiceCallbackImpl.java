package cn.wilmar.invoice.factory.impl;

import cn.wilmar.acrc.service.IStacCreditInvoiceService;
import cn.wilmar.invoice.dto.InvoiceCallback;
import cn.wilmar.invoice.dto.SalesInvoiceCallback;
import cn.wilmar.invoice.factory.Callback;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 红字确认单
 */
@Slf4j
@Service
public class RedConfirmInvoiceCallbackImpl implements Callback {
    /**
     * 红字发票特殊流程业务服务类
     */
    private final IStacCreditInvoiceService stacCreditInvoiceService;

    @Autowired
    public RedConfirmInvoiceCallbackImpl(IStacCreditInvoiceService stacCreditInvoiceService) {
        this.stacCreditInvoiceService = stacCreditInvoiceService;
    }

    /**
     * @see #handleInvoiceCallback(InvoiceCallback)
     */
    @Override
    public Boolean handleInvoiceCallback(InvoiceCallback callback) {
        return stacCreditInvoiceService.handleAutoInvoiceResult(callback);
    }

    /**
     * @see #handleSalesInvoiceCallback(SalesInvoiceCallback)
     */
    @Override
    public Boolean handleSalesInvoiceCallback(SalesInvoiceCallback callback) {
        return stacCreditInvoiceService.handleCreditInvoiceResult(callback);
    }
}
