package cn.wilmar.acrc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.AcrcFormExpense;
import cn.wilmar.acrc.service.IAcrcFormExpenseService;
import cn.wilmar.acrc.mapper.AcrcFormExpenseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_expense(云砺财务基础数据-费用单)】的数据库操作Service实现
* @createDate 2024-08-20 22:11:31
*/
@Service
public class AcrcFormExpenseServiceImpl extends ServiceImpl<AcrcFormExpenseMapper, AcrcFormExpense>
    implements IAcrcFormExpenseService {

    private final AcrcFormExpenseMapper acrcFormExpenseMapper;

    @Autowired
    public AcrcFormExpenseServiceImpl(AcrcFormExpenseMapper acrcFormExpenseMapper) {
        this.acrcFormExpenseMapper = acrcFormExpenseMapper;
    }

    @Override
    public int coverData(List<AcrcFormExpense> list) {
        return acrcFormExpenseMapper.coverData(list);
    }
}




