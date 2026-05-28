package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.api.domain.AcrcFormMarketData;
import cn.wilmar.acrc.api.domain.AcrcFormSapData;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import cn.wilmar.acrc.domain.rfc.VoucherStatusResponseDTO;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service
 * @InterfaceName: IAcrcSapWsService
 * @Description: 对账平台SAP接口服务
 * @Author: yangmingrui
 * @CreateAt: 2024-03-12 18:25
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-12 18:25
 * @Comments: 对账平台SAP接口服务
 * @version: V1.0
 */
public interface IAcrcSapWsService {

    /**
     * @MethodName: submitToInvoice
     * @Description: 满足条件的对账批次自动提交金税开票
     * @Author: yangmingrui
     * @Date: 2024/3/6 20:54
     * @param: batchNo 对账批次号
     * @param: fromMaster 是否从主库查询
     * @return: boolean
     */
    boolean submitToInvoice(String batchNo, boolean fromMaster, List<String> msgList);

    boolean submitToInvoiceForManualInvoice(String businessId, List<Long> sapIds, List<Long> marketIds);

    /**
     * @MethodName: updateInvoiceStatus
     * @Description: 更新对账批次开票状态
     * @Author: yangmingrui
     * @Date: 2024/3/11 21:33
     * @param: startDate 开始日期
     * @return: boolean
     */
    void updateInvoiceStatus(Date startDate);

    /**
     * @MethodName: invokeInvoiceStatusInterface
     * @Description: 调用SAP更新开票状态接口
     * @Author: yangmingrui
     * @Date: 2024/3/12 19:07
     * @param: batchNo 对账批次号
     * @return: boolean
     */
    boolean invokeInvoiceStatusWs(AcrcFormBatchHead head);

    /**
     * @MethodName: updateUnclearStatus
     * @Description: 更新对账批次未清状态
     * @Author: yangmingrui
     * @Date: 2024/3/24 14:57
     * @param: startDate
     * @return: boolean
     */
   void updateUnclearStatus(Date startDate);

    /**
     * @MethodName: invokeUnclearStatusWs
     * @Description: 调用SAP更新未清状态接口
     * @Author: yangmingrui
     * @Date: 2024/3/24 14:58
     * @param: head
     * @return: boolean
     */
    boolean invokeUnclearStatusWs(AcrcFormBatchHead head);

    /**
     * @MethodName: deleteSapAcctMark
     * @Description: 删除SAP已对账标记即撤销SAP提交金税开票操作
     * @Author: yangmingrui
     * @Date: 2024/5/23 11:46
     * @param: batchNo
     * @return: boolean
     */
    boolean deleteSapAcctMark(String batchNo);

    /**
     * @MethodName: getUnClearStatus
     * @Description: 获取系统发票未清状态
     * @Author: yangmingrui
     * @Date: 2024/6/19 14:56
     * @param: vkorg 销售组织
     * @param: invoiceList 系统发票list
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    Map<String, String> getUnClearStatus(String vkorg, List<String> invoiceList);

    /**
     * @MethodName: getUnClearVoucher
     * @Description: 获取未清凭证
     * @Author: yangmingrui
     * @Date: 2026/1/8 21:29
     * @param: bukrs 公司代码
     * @param: lifnr 供应商代码或客户代码
     * @return: cn.wilmar.acrc.domain.rfc.VoucherStatusResponseDTO
     *
     */
    VoucherStatusResponseDTO getUnClearVoucher(String cType, String bukrs, String lifnr);

    /**
     * @MethodName: zgzdSubmitToInvoice
     * @Description: 直挂直对提交金税开票
     * @Author: yangmingrui
     * @Date: 2025-12-29 20:47:38
     * @return: boolean
     */
    boolean zgzdSubmitToInvoice();

    /**
     * @MethodName: submitToInvoiceForZgzd
     * @Description: 直挂直对多个批次统一提交开票
     * @Author: yangmingrui
     * @Date: 2026/1/29 13:35
     * @param: batchNoList
     * @param: sapList
     * @return: boolean
     */
    ReturnMsg submitToInvoiceForZgzd(List<String> batchNoList, List<AcrcFormSapData> sapList);
}
