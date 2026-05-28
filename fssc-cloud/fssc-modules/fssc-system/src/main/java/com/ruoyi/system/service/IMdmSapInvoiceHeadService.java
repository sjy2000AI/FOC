package com.ruoyi.system.service;

import cn.wilmar.acrc.api.domain.AcctFilterVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapInvoiceHead;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_invoice_head(订单(系统)发票抬头ZSGSD020)】的数据库操作Service
 * @createDate 2024-01-31 17:35:19
 */
public interface IMdmSapInvoiceHeadService extends IService<MdmSapInvoiceHead> {

    /**
     * @MethodName: saveOrUpdate
     * @Description: 批量新增或保存SAP系统发票抬头信息
     * @Author: yangmingrui
     * @Date: 2024/2/1 17:33
     * @param: list
     * @return: int
     */
    int saveOrUpdate(List<MdmSapInvoiceHead> list);

    /**
     * @MethodName: getSapInvoiceHead
     * @Description: 查询SAP系统发票抬头信息
     * @Author: yangmingrui
     * @Date: 2024/2/2 10:42
     * @param: filter
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapInvoiceHead>
     */
    List<MdmSapInvoiceHead> getSapInvoiceHead(MdmSapInvoiceHead filter);

    /**
     * @MethodName: delete
     * @Description: 删除订单(系统)发票抬头信息
     * @Author: yangmingrui
     * @Date: 2024/2/21 12:32
     * @param: vbelnList
     * @return: int
     */
    int delete(List<String> vbelnList);

    /**
     * @Description 根据提单清单查询开票状态
     * @param bolNoList 提单清单
     * @return java.util.List<com.ruoyi.system.api.domain.MdmSapDelvoHead>
     * @Author xinpu
     * @Date 2024-04-16 9:34
     */
    List<MdmSapInvoiceHead> getSapInvoiceStatusByBolNo(List<String> bolNoList);

    /**
     * @MethodName: getSapInvoiceHeadByInvoice
     * @Description: 根据系统发票号获取系统发票信息
     * @Author: yangmingrui
     * @Date: 2024/6/14 13:37
     * @param: invoiceList
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapInvoiceHead>
     */
    List<MdmSapInvoiceHead> getSapInvoiceHeadByInvoice(List<String> invoiceList);

    /**
     * @MethodName: getWwriteOffIvHead
     * @Description: 获取被冲销的系统发票信息
     * @Author: yangmingrui
     * @Date: 2024/6/14 13:38
     * @param: invoiceList
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapInvoiceHead>
     */
    List<MdmSapInvoiceHead> getWriteOffIvHead(List<String> invoiceList);


    /**
     * @MethodName: queryUnAcctInvoice
     * @Description: 查询未对账的系统发票信息
     * @Author: yangmingrui
     * @Date: 2024/12/3 15:29
     * @param: filter
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapInvoiceHead>
     */
    List<MdmSapInvoiceHead> queryUnAcctInvoice(AcctFilterVO filter);

    /**
     * 分页查询发票抬头列表（按发票号筛选）
     * @param vbeln 发票号
     * @return 发票抬头列表
     */
    List<MdmSapInvoiceHead> selectPageList(String vbeln);
}
