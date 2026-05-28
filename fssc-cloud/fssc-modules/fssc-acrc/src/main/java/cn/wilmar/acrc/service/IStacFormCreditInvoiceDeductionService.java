package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.StacFormCreditInvoiceDeduction;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author xinpu
* @description 针对表【stac_form_credit_invoice_deduction(红字发票账扣明细表)】的数据库操作Service
* @createDate 2025-11-14 13:08:21
*/
public interface IStacFormCreditInvoiceDeductionService extends IService<StacFormCreditInvoiceDeduction> {

    void handleItemNum(String businessId);
}
