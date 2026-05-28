package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.AcrcFormExpense;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_expense(云砺财务基础数据-费用单)】的数据库操作Mapper
* @createDate 2024-08-20 22:11:31
* @Entity cn.wilmar.acrc.domain.AcrcFormExpense
*/
public interface AcrcFormExpenseMapper extends BaseMapper<AcrcFormExpense> {

    /**
     * @MethodName: coverData
     * @Description: 覆盖数据
     * @Author: yangmingrui
     * @Date: 2024/8/21 14:02
     * @param: list
     * @return: int
     */
    int coverData(List<AcrcFormExpense> list);

}




