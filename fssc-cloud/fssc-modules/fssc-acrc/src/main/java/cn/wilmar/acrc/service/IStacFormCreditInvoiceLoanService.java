package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.StacFormCreditInvoiceLoan;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author xinpu
* @description 针对表【stac_form_credit_invoice_loan(红字发票订单明细表（借项信息）)】的数据库操作Service
* @createDate 2025-11-14 13:08:21
*/
public interface IStacFormCreditInvoiceLoanService extends IService<StacFormCreditInvoiceLoan> {

    void handleItemNum(String businessId);
}
