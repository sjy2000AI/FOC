package cn.wilmar.acrc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.AcrcFormSettlementReceiptReturnItem;
import cn.wilmar.acrc.service.IAcrcFormSettlementReceiptReturnItemService;
import cn.wilmar.acrc.mapper.AcrcFormSettlementReceiptReturnItemMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_settlement_receipt_return_item(云砺财务基础数据-结算单--收退货单据明细)】的数据库操作Service实现
* @createDate 2024-08-20 22:12:04
*/
@Service
public class AcrcFormSettlementReceiptReturnItemServiceImpl extends ServiceImpl<AcrcFormSettlementReceiptReturnItemMapper, AcrcFormSettlementReceiptReturnItem>
    implements IAcrcFormSettlementReceiptReturnItemService {

    private final AcrcFormSettlementReceiptReturnItemMapper acrcFormSettlementReceiptReturnItemMapper;

    @Autowired
    public AcrcFormSettlementReceiptReturnItemServiceImpl(AcrcFormSettlementReceiptReturnItemMapper acrcFormSettlementReceiptReturnItemMapper) {
        this.acrcFormSettlementReceiptReturnItemMapper = acrcFormSettlementReceiptReturnItemMapper;
    }

    @Override
    public int coverData(List<AcrcFormSettlementReceiptReturnItem> list) {
        return acrcFormSettlementReceiptReturnItemMapper.coverData(list);
    }
}




