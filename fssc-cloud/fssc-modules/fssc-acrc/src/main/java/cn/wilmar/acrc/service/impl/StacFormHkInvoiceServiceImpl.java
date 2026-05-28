package cn.wilmar.acrc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.StacFormHkInvoice;
import cn.wilmar.acrc.service.IStacFormHkInvoiceService;
import cn.wilmar.acrc.mapper.StacFormHkInvoiceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author guofeng5
* @description 针对表【stac_form_hk_invoice(卖场对账数据—回款发票)】的数据库操作Service实现
* @createDate 2024-01-30 11:14:52
*/
@Service
public class StacFormHkInvoiceServiceImpl extends ServiceImpl<StacFormHkInvoiceMapper, StacFormHkInvoice>
    implements IStacFormHkInvoiceService {

    @Autowired
    StacFormHkInvoiceMapper hkInvoiceMapper;

    @Override
    public int updateBatch(List<StacFormHkInvoice> list) {
        return hkInvoiceMapper.updateBatch(list);
    }

    @Override
    public int updateInvoiceBatch(List<StacFormHkInvoice> list) {
        return hkInvoiceMapper.updateInvoiceBatch(list);
    }

    @Override
    public List<StacFormHkInvoice> queryHkInvoiceForStac(String vkorg, String kunnr) {
        return hkInvoiceMapper.queryHkInvoiceForStac(vkorg, kunnr);
    }


}




