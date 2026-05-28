package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapDelvoItem;
import com.ruoyi.system.api.domain.MdmSapInvoiceItem;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_invoice_item(订单(系统)发票明细ZSGSD021)】的数据库操作Service
 * @createDate 2024-01-31 17:35:19
 */
public interface IMdmSapInvoiceItemService extends IService<MdmSapInvoiceItem> {

    /**
     * @MethodName: saveOrUpdate
     * @Description: 批量保存或者更新SAP系统发票行项目信息
     * @Author: yangmingrui
     * @Date: 2024/2/1 17:39
     * @param: list
     * @return: int
     */
    int saveOrUpdate(List<MdmSapInvoiceItem> list);

    /**
     * @MethodName: getSapInvoiceItem
     * @Description: 查询SAP系统发票行项目信息
     * @Author: yangmingrui
     * @Date: 2024/2/2 10:52
     * @param: filter
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapInvoiceItem>
     */
    List<MdmSapInvoiceItem> getSapInvoiceItem(MdmSapInvoiceItem filter);

    /**
     * @MethodName: delete
     * @Description: 删除SAP系统发票行项目信息
     * @Author: yangmingrui
     * @Date: 2024/2/21 12:34
     * @param: invoiceList
     * @return: int
     */
    int delete(List<String> invoiceList);

    /**
     * @MethodName: selectByVbelnList
     * @Description: 根据vbelnList查询SAP系统发票行项目信息
     * @Author: yangmingrui
     * @Date: 2024/2/23 17:43
     * @param: vbelnList
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapInvoiceItem>
     */
    List<MdmSapInvoiceItem> selectByVbelnList(List<String> invoiceList);

    /**
     * @MethodName: getInvoiceItemByDelvo
     * @Description: 根据DELVO查询SAP系统发票行项目信息
     * @Author: yangmingrui
     * @Date: 2024/4/22 22:23
     * @param: delvoList
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapInvoiceItem>
     */
    List<MdmSapInvoiceItem> getInvoiceItemByDelvo(List<MdmSapDelvoItem> delvoList);

    /**
     * @MethodName: batchQuery
     * @Description: 批量查询系统发票行项目信息
     * @Author: yangmingrui
     * @Date: 2024/12/4 13:07
     * @param: list
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapInvoiceItem>
     */
    List<MdmSapInvoiceItem> batchQuery(List<MdmSapInvoiceItem> list);

    /**
     * 根据发票号查询项目列表
     * @param invoice 发票号(对应item表的invoice字段)
     * @return 发票项目列表
     */
    List<MdmSapInvoiceItem> selectByInvoice(String invoice);
}
