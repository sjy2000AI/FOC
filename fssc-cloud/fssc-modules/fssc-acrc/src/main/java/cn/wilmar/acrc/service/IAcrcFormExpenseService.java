package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcFormExpense;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_expense(云砺财务基础数据-费用单)】的数据库操作Service
* @createDate 2024-08-20 22:11:31
*/
public interface IAcrcFormExpenseService extends IService<AcrcFormExpense> {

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
