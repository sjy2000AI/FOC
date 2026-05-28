package cn.wilmar.mdm.service.impl;

import cn.wilmar.mdm.constant.LineCategoryDictConstants;
import cn.wilmar.mdm.domain.CapacityUtilization;
import cn.wilmar.mdm.domain.ProfitBudgetEnterprise;
import cn.wilmar.mdm.domain.ProfitBudgetGroup;
import cn.wilmar.mdm.service.ILineCategoryDictService;
import cn.wilmar.mdm.service.IProfitTargetCalculator;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 利润目标达成 - 计算字段填充实现。
 * 产线类别英文词根：由字典标签/键值解析为字典键值写入 line_category_code（不体现在上传模板）。
 */
@Service
public class ProfitTargetCalculatorImpl implements IProfitTargetCalculator {

    private final ILineCategoryDictService lineCategoryDictService;

    public ProfitTargetCalculatorImpl(ILineCategoryDictService lineCategoryDictService) {
        this.lineCategoryDictService = lineCategoryDictService;
    }

    @Override
    public void fillCalculatedFields(List<ProfitBudgetGroup> list) {
        // 占位：后续按数据资产定义补充计算字段（如同比等）
        if (list == null) {
            return;
        }
        for (ProfitBudgetGroup e : list) {
            // 示例：若实体增加 yoyRate 字段，可在此计算 (ytdCurrent - ytdLastYear) / ytdLastYear 等
        }
    }

    @Override
    public void fillCalculatedFieldsEnterprise(List<ProfitBudgetEnterprise> list) {
        if (list == null) {
            return;
        }
        for (ProfitBudgetEnterprise e : list) {
            if (e.getLineCategory() != null && !e.getLineCategory().trim().isEmpty()) {
                e.setLineCategoryCode(lineCategoryDictService.getDictValueByLabelOrValue(
                        LineCategoryDictConstants.DICT_TYPE_PROFIT_BUDGET_UPLOAD, e.getLineCategory()));
            }
        }
    }

    @Override
    public void fillCalculatedFieldsCapacity(List<CapacityUtilization> list) {
        if (list == null) {
            return;
        }
        for (CapacityUtilization e : list) {
            if (e.getLineCategory() != null && !e.getLineCategory().trim().isEmpty()) {
                e.setLineCategoryCode(lineCategoryDictService.getDictValueByLabelOrValue(
                        LineCategoryDictConstants.DICT_TYPE_CAPACITY_UTILIZATION, e.getLineCategory()));
            }
        }
    }
}
