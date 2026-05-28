package cn.wilmar.acrc.service;

/**
 * @Description: 处理红字特殊流程借贷项服务
 * @Author: xinpu
 * @Date: 2025-12-09 16:08
 * @Version: v1.0
 **/
public interface IHandleStacCreditInvoiceLoanService {
    /**
     * @Description 转换借贷项数据
     * @param businessId
     * @return void
     * @Author xinpu
     * @Date 2025-12-09 16:11
     */
    boolean handleLoan(String businessId);
}