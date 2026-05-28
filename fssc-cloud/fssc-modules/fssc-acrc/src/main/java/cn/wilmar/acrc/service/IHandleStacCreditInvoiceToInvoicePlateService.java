package cn.wilmar.acrc.service;

/**
 * @Description: 处理红字特殊流程到开票平台服务
 * @Author: xinpu
 * @Date: 2025-12-07 17:58
 * @Version: v1.0
 **/
public interface IHandleStacCreditInvoiceToInvoicePlateService {
    /**
     * @Description 处理申请红字确认单
     * @param businessId 业务ID
     * @return boolean
     */
    boolean handleApplyRedInvoice(String businessId);
}