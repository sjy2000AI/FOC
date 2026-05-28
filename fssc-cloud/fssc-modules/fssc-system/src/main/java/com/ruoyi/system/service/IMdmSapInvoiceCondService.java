package com.ruoyi.system.service;

import com.ruoyi.system.api.domain.MdmSapInvoiceCond;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author xinpu
* @description 针对表【mdm_sap_invoice_cond(销售发票定价)】的数据库操作Service
* @createDate 2025-09-19 16:40:07
*/
public interface IMdmSapInvoiceCondService extends IService<MdmSapInvoiceCond> {

    /**
     * @Description 根据系统发票号清单查询系统发票定价清单
     * @param vbelnList 系统发票号清单
     * @return java.util.List<com.ruoyi.system.api.domain.MdmSapInvoiceCond>
     * @Author xinpu
     * @Date 2025-09-23 11:20
     */
    List<MdmSapInvoiceCond> selectByVbelnList(List<String> vbelnList);
}
