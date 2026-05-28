package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.StacFormCreditInvoiceContractFee;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author xinpu
* @description 针对表【stac_form_credit_invoice_contract_fee(红字发票合同费用明细表)】的数据库操作Service
* @createDate 2025-11-14 13:08:21
*/
public interface IStacFormCreditInvoiceContractFeeService extends IService<StacFormCreditInvoiceContractFee> {

    void handleItemNum(String businessId);
}
