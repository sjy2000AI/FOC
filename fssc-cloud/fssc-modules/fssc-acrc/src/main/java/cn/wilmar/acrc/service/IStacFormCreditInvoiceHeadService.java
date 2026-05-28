package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.StacFormCreditInvoiceHead;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author xinpu
* @description 针对表【stac_form_credit_invoice_head(红字发票特殊流程表头数据)】的数据库操作Service
* @createDate 2025-11-19 09:03:41
*/
public interface IStacFormCreditInvoiceHeadService extends IService<StacFormCreditInvoiceHead> {
    /**
     * @Description 计算业务表头合计金额
     * @param businessId 业务表头ID
     */
    void countBusinessAmount(String businessId);

    /**
     * @Description 获取业务表头数据
     * @param businessId 业务表头ID
     */
    StacFormCreditInvoiceHead getBusinessHeadData(String businessId);
}
