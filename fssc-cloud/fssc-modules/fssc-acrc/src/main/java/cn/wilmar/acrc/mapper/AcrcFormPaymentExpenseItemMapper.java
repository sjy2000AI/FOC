package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.AcrcFormPaymentExpenseItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_payment_expense_item(云砺财务基础数据-付款单费用行项目)】的数据库操作Mapper
 * @createDate 2024-08-20 22:12:24
 * @Entity cn.wilmar.acrc.domain.AcrcFormPaymentExpenseItem
 */
public interface AcrcFormPaymentExpenseItemMapper extends BaseMapper<AcrcFormPaymentExpenseItem> {

    /**
     * @MethodName: coverData
     * @Description: 覆盖数据
     * @Author: yangmingrui
     * @Date: 2024/8/21 15:21
     * @param: list
     * @return: int
     */
    int coverData(List<AcrcFormPaymentExpenseItem> list);

}




