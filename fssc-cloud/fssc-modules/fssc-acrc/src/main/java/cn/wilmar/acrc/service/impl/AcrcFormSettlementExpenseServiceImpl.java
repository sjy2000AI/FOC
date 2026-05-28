package cn.wilmar.acrc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.AcrcFormSettlementExpense;
import cn.wilmar.acrc.service.IAcrcFormSettlementExpenseService;
import cn.wilmar.acrc.mapper.AcrcFormSettlementExpenseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_settlement_expense(云砺财务基础数据-结算单费用明细)】的数据库操作Service实现
* @createDate 2024-08-20 22:12:04
*/
@Service
public class AcrcFormSettlementExpenseServiceImpl extends ServiceImpl<AcrcFormSettlementExpenseMapper, AcrcFormSettlementExpense>
    implements IAcrcFormSettlementExpenseService {

    private final AcrcFormSettlementExpenseMapper acrcFormSettlementExpenseMapper;

    @Autowired
    public AcrcFormSettlementExpenseServiceImpl(AcrcFormSettlementExpenseMapper acrcFormSettlementExpenseMapper) {
        this.acrcFormSettlementExpenseMapper = acrcFormSettlementExpenseMapper;
    }

    @Override
    public int coverData(List<AcrcFormSettlementExpense> list) {
        return acrcFormSettlementExpenseMapper.coverData(list);
    }
}




