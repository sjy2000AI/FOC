package cn.wilmar.acrc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.AcrcFormSettlementBilling;
import cn.wilmar.acrc.service.IAcrcFormSettlementBillingService;
import cn.wilmar.acrc.mapper.AcrcFormSettlementBillingMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_settlement_billing(云砺财务基础数据-结算单开票明细)】的数据库操作Service实现
* @createDate 2024-08-20 22:12:04
*/
@Service
public class AcrcFormSettlementBillingServiceImpl extends ServiceImpl<AcrcFormSettlementBillingMapper, AcrcFormSettlementBilling>
    implements IAcrcFormSettlementBillingService {

    private final AcrcFormSettlementBillingMapper acrcFormSettlementBillingMapper;

    @Autowired
    public AcrcFormSettlementBillingServiceImpl(AcrcFormSettlementBillingMapper acrcFormSettlementBillingMapper) {
        this.acrcFormSettlementBillingMapper = acrcFormSettlementBillingMapper;
    }

    @Override
    public int coverData(List<AcrcFormSettlementBilling> list) {
        return acrcFormSettlementBillingMapper.coverData(list);
    }
}




