package cn.wilmar.acrc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.StacFormCreditInvoiceLoan;
import cn.wilmar.acrc.service.IStacFormCreditInvoiceLoanService;
import cn.wilmar.acrc.mapper.StacFormCreditInvoiceLoanMapper;
import org.springframework.stereotype.Service;

/**
* @author xinpu
* @description 针对表【stac_form_credit_invoice_loan(红字发票订单明细表（借项信息）)】的数据库操作Service实现
* @createDate 2025-11-14 13:08:21
*/
@Service
public class StacFormCreditInvoiceLoanServiceImpl extends ServiceImpl<StacFormCreditInvoiceLoanMapper, StacFormCreditInvoiceLoan>
    implements IStacFormCreditInvoiceLoanService {

    @Override
    public void handleItemNum(String businessId) {
        this.baseMapper.handleItemNum(businessId);
    }
}




