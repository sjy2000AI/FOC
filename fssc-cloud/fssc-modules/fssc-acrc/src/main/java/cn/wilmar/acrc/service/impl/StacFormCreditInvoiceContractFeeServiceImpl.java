package cn.wilmar.acrc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.StacFormCreditInvoiceContractFee;
import cn.wilmar.acrc.service.IStacFormCreditInvoiceContractFeeService;
import cn.wilmar.acrc.mapper.StacFormCreditInvoiceContractFeeMapper;
import org.springframework.stereotype.Service;

/**
* @author xinpu
* @description 针对表【stac_form_credit_invoice_contract_fee(红字发票合同费用明细表)】的数据库操作Service实现
* @createDate 2025-11-14 13:08:21
*/
@Service
public class StacFormCreditInvoiceContractFeeServiceImpl extends ServiceImpl<StacFormCreditInvoiceContractFeeMapper, StacFormCreditInvoiceContractFee>
    implements IStacFormCreditInvoiceContractFeeService {

    @Override
    public void handleItemNum(String businessId) {
        this.baseMapper.handleItemNum(businessId);
    }
}




