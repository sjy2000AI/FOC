package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.domain.StacFormCreditInvoiceReversal;
import cn.wilmar.acrc.domain.dto.redinvoice.BillingResultDto;
import cn.wilmar.acrc.mapper.StacFormCreditInvoiceReversalMapper;
import cn.wilmar.acrc.service.IStacFormCreditInvoiceReversalService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author xinpu
* @description 针对表【stac_form_credit_invoice_reversal(红字发票冲销明细表)】的数据库操作Service实现
* @createDate 2025-11-14 13:08:21
*/
@Service
public class StacFormCreditInvoiceReversalServiceImpl extends ServiceImpl<StacFormCreditInvoiceReversalMapper, StacFormCreditInvoiceReversal>
    implements IStacFormCreditInvoiceReversalService {

    @Override
    public void handleItemNum(String businessId) {
        this.baseMapper.handleItemNum(businessId);
    }

    @Override
    public Boolean updateCreditInvoice(List<BillingResultDto> hanleData) {
        return this.baseMapper.updateCreditInvoice(hanleData) >= 0;
    }
}




