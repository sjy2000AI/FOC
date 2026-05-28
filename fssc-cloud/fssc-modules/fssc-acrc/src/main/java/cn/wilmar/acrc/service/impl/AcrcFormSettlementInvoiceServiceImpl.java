package cn.wilmar.acrc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.AcrcFormSettlementInvoice;
import cn.wilmar.acrc.service.IAcrcFormSettlementInvoiceService;
import cn.wilmar.acrc.mapper.AcrcFormSettlementInvoiceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_settlement_invoice(云砺财务基础数据-结算单发票清单)】的数据库操作Service实现
* @createDate 2024-08-20 22:12:04
*/
@Service
public class AcrcFormSettlementInvoiceServiceImpl extends ServiceImpl<AcrcFormSettlementInvoiceMapper, AcrcFormSettlementInvoice>
    implements IAcrcFormSettlementInvoiceService {

    private final AcrcFormSettlementInvoiceMapper acrcFormSettlementInvoiceMapper;

    @Autowired
    public AcrcFormSettlementInvoiceServiceImpl(AcrcFormSettlementInvoiceMapper acrcFormSettlementInvoiceMapper) {
        this.acrcFormSettlementInvoiceMapper = acrcFormSettlementInvoiceMapper;
    }

    @Override
    public int coverData(List<AcrcFormSettlementInvoice> list) {
        return acrcFormSettlementInvoiceMapper.coverData(list);
    }
}




