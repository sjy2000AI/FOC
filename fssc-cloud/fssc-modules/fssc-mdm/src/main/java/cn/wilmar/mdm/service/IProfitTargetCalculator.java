package cn.wilmar.mdm.service;

import cn.wilmar.mdm.domain.CapacityUtilization;
import cn.wilmar.mdm.domain.ProfitBudgetEnterprise;
import cn.wilmar.mdm.domain.ProfitBudgetGroup;

import java.util.List;

/**
 * 利润目标达成上传 - 计算字段填充。
 * 根据《利润目标达成.xlsx》数据资产定义，由上传数据计算得出字段（如同比、达成率等），在落库前填充到实体。
 * D2 占位实现；具体公式与数据资产文档逐项对齐后补充。
 */
public interface IProfitTargetCalculator {

    /**
     * 对集团财务上传解析结果填充计算字段（占位可无操作）
     */
    void fillCalculatedFields(List<ProfitBudgetGroup> list);

    /**
     * 对企业利润上传解析结果填充计算字段（占位可无操作）
     */
    void fillCalculatedFieldsEnterprise(List<ProfitBudgetEnterprise> list);

    /**
     * 对产能利用率解析结果填充计算字段（占位可无操作）
     */
    void fillCalculatedFieldsCapacity(List<CapacityUtilization> list);
}
