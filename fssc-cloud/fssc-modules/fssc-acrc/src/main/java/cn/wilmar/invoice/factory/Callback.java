package cn.wilmar.invoice.factory;

import cn.wilmar.invoice.dto.InvoiceCallback;
import cn.wilmar.invoice.dto.ManualInvoiceCallback;
import cn.wilmar.invoice.dto.SalesInvoiceCallback;

public interface Callback {
    /**
     * YL10020处理逻辑
     *
     * @param callback 回调参数
     * @return Boolean
     */
    default Boolean handleInvoiceCallback(InvoiceCallback callback) {
        return true;
    }

    /**
     * YL10019处理逻辑
     *
     * @param callback 回调参数
     * @return Boolean
     */
    default Boolean handleSalesInvoiceCallback(SalesInvoiceCallback callback) {
        return true;
    }

    /**
     * 是否人工开票回调处理逻辑
     *
     * @param callback 回调参数
     * @return Boolean
     */
    default Boolean handleManualInvoiceCallback(ManualInvoiceCallback callback) {
        return true;
    }
}
