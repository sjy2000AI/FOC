package cn.wilmar.acrc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.AcrcFormSettlementReceiptReturn;
import cn.wilmar.acrc.service.IAcrcFormSettlementReceiptReturnService;
import cn.wilmar.acrc.mapper.AcrcFormSettlementReceiptReturnMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_settlement_receipt_return(云砺财务基础数据-结算单-收退货单据)】的数据库操作Service实现
* @createDate 2024-08-20 22:12:04
*/
@Service
public class AcrcFormSettlementReceiptReturnServiceImpl extends ServiceImpl<AcrcFormSettlementReceiptReturnMapper, AcrcFormSettlementReceiptReturn>
    implements IAcrcFormSettlementReceiptReturnService {

    private final AcrcFormSettlementReceiptReturnMapper acrcFormSettlementReceiptReturnMapper;

    @Autowired
    public AcrcFormSettlementReceiptReturnServiceImpl(AcrcFormSettlementReceiptReturnMapper acrcFormSettlementReceiptReturnMapper) {
        this.acrcFormSettlementReceiptReturnMapper = acrcFormSettlementReceiptReturnMapper;
    }

    @Override
    public int coverData(List<AcrcFormSettlementReceiptReturn> list) {
        return acrcFormSettlementReceiptReturnMapper.coverData(list);
    }
}




