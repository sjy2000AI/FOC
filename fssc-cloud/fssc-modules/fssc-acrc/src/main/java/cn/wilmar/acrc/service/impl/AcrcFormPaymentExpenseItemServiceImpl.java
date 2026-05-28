package cn.wilmar.acrc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.acrc.domain.AcrcFormPaymentExpenseItem;
import cn.wilmar.acrc.service.IAcrcFormPaymentExpenseItemService;
import cn.wilmar.acrc.mapper.AcrcFormPaymentExpenseItemMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_payment_expense_item(云砺财务基础数据-付款单费用行项目)】的数据库操作Service实现
* @createDate 2024-08-20 22:12:24
*/
@Service
public class AcrcFormPaymentExpenseItemServiceImpl extends ServiceImpl<AcrcFormPaymentExpenseItemMapper, AcrcFormPaymentExpenseItem>
    implements IAcrcFormPaymentExpenseItemService {

    private final AcrcFormPaymentExpenseItemMapper acrcFormPaymentExpenseItemMapper;

    @Autowired
    public AcrcFormPaymentExpenseItemServiceImpl(AcrcFormPaymentExpenseItemMapper acrcFormPaymentExpenseItemMapper) {
        this.acrcFormPaymentExpenseItemMapper = acrcFormPaymentExpenseItemMapper;
    }

    @Override
    public int coverData(List<AcrcFormPaymentExpenseItem> list) {
        return acrcFormPaymentExpenseItemMapper.coverData(list);
    }
}




