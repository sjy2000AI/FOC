package cn.wilmar.acrc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.StacFormCreditInvoiceDeduction;
import cn.wilmar.acrc.service.IStacFormCreditInvoiceDeductionService;
import cn.wilmar.acrc.mapper.StacFormCreditInvoiceDeductionMapper;
import org.springframework.stereotype.Service;

/**
* @author xinpu
* @description 针对表【stac_form_credit_invoice_deduction(红字发票账扣明细表)】的数据库操作Service实现
* @createDate 2025-11-14 13:08:21
*/
@Service
public class StacFormCreditInvoiceDeductionServiceImpl extends ServiceImpl<StacFormCreditInvoiceDeductionMapper, StacFormCreditInvoiceDeduction>
    implements IStacFormCreditInvoiceDeductionService {

    @Override
    public void handleItemNum(String businessId) {
        this.baseMapper.handleItemNum(businessId);
    }
}




