package cn.wilmar.acrc.service;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service
 * @InterfaceName: IStacCreditInvoiceVoucherService
 * @Description: 红字发票特殊流程凭证接口
 * @Author: yangmingrui
 * @CreateAt: 2025-12-07 17:22
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-12-07 17:22
 * @Comments: 红字发票特殊流程凭证接口
 * @version: V1.0
 */
public interface IStacCreditInvoiceVoucherService {

    /**
     * @MethodName: handleStacCreditInvoiceVoucher
     * @Description: 红字发票特殊流程记账处理
     * @Author: yangmingrui
     * @Date: 2025/12/7 17:30
     * @param: businessId
     * @return: boolean
     */
    boolean handleStacCreditInvoiceVoucher(String businessId);

    /**
     * @MethodName: handleStacCrditInvoiceClearAcct
     * @Description: 红字发票特殊流程清账处理
     * @Author: yangmingrui
     * @Date: 2025/12/7 17:30
     * @param: businessId
     * @return: boolean
     */
    boolean handleStacCrditInvoiceClearAcct(String businessId);
}
