package cn.wilmar.acrc.service;

/**
 * @Description: 红字特殊流程自动开票服务
 * @Author: xinpu
 * @Date: 2025-12-19 4:53
 * @Version: v1.0
 **/
public interface IHandleStacCreditGenerateInvoiceService {
    /**
     * @Description: 红字特殊流程自动开票处理
     * @param businessId 业务单号
     */
    boolean autoGenerateInvoice(String businessId);
}