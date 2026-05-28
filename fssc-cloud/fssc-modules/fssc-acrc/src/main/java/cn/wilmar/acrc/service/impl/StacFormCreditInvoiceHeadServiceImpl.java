package cn.wilmar.acrc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.StacFormCreditInvoiceHead;
import cn.wilmar.acrc.service.IStacFormCreditInvoiceHeadService;
import cn.wilmar.acrc.mapper.StacFormCreditInvoiceHeadMapper;
import org.springframework.stereotype.Service;

/**
* @author xinpu
* @description 针对表【stac_form_credit_invoice_head(红字发票特殊流程表头数据)】的数据库操作Service实现
* @createDate 2025-11-19 09:03:41
*/
@Service
public class StacFormCreditInvoiceHeadServiceImpl extends ServiceImpl<StacFormCreditInvoiceHeadMapper, StacFormCreditInvoiceHead>
    implements IStacFormCreditInvoiceHeadService {

    @Override
    public void countBusinessAmount(String businessId) {
        this.baseMapper.countBusinessAmount(businessId);
    }

    @Override
    public StacFormCreditInvoiceHead getBusinessHeadData(String businessId) {
        return getOne(new LambdaQueryWrapper<>(StacFormCreditInvoiceHead.class)
                .eq(StacFormCreditInvoiceHead::getBusinessId, businessId)
                .last("limit 1"));
    }
}




