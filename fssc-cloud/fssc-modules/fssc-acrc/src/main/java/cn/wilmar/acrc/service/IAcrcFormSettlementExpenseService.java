package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcFormSettlementExpense;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_settlement_expense(云砺财务基础数据-结算单费用明细)】的数据库操作Service
* @createDate 2024-08-20 22:12:04
*/
public interface IAcrcFormSettlementExpenseService extends IService<AcrcFormSettlementExpense> {

    /**
     * @MethodName: coverData
     * @Description: 覆盖数据
     * @Author: yangmingrui
     * @Date: 2024/8/21 14:14
     * @param: list
     * @return: int
     */
    int coverData(List<AcrcFormSettlementExpense> list);

}
