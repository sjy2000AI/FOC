package cn.wilmar.mdm.prft;

import cn.wilmar.mdm.constant.LineCategoryDictConstants;
import cn.wilmar.mdm.domain.CapacityUtilization;
import cn.wilmar.mdm.domain.ProfitBudgetEnterprise;
import cn.wilmar.mdm.domain.ProfitBudgetGroup;
import cn.wilmar.mdm.domain.dto.ValidationError;
import cn.wilmar.mdm.service.ILineCategoryDictService;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 利润目标达成上传 - 业务校验。产线类别从系统字典校验。
 */
@Component
public class ProfitTargetUploadValidator {

    private static final int MAX_REMARK_LENGTH = 500;

    private final ILineCategoryDictService lineCategoryDictService;

    public ProfitTargetUploadValidator(ILineCategoryDictService lineCategoryDictService) {
        this.lineCategoryDictService = lineCategoryDictService;
    }

    public List<ValidationError> validateGroup(List<ProfitBudgetGroup> list) {
        List<ValidationError> errors = new ArrayList<>();
        if (list == null) return errors;
        for (int i = 0; i < list.size(); i++) {
            int rowIndex = i + 2;
            ProfitBudgetGroup e = list.get(i);
            if (isBlank(e.getCompanyCode())) {
                errors.add(ValidationError.builder().rowIndex(rowIndex).columnName("公司代码").message("公司代码不能为空").build());
            }
            if (e.getYtdCurrent() != null && !isValidDecimal(e.getYtdCurrent())) {
                errors.add(ValidationError.builder().rowIndex(rowIndex).columnName("集团财务上传当年YTD（万元）").message("请填写有效数值").build());
            }
            if (e.getYtdLastYear() != null && !isValidDecimal(e.getYtdLastYear())) {
                errors.add(ValidationError.builder().rowIndex(rowIndex).columnName("集团财务上传上年YTD（万元）").message("请填写有效数值").build());
            }
        }
        return errors;
    }

    public List<ValidationError> validateEnterprise(List<ProfitBudgetEnterprise> list) {
        List<ValidationError> errors = new ArrayList<>();
        if (list == null) return errors;
        for (int i = 0; i < list.size(); i++) {
            int rowIndex = i + 2;
            ProfitBudgetEnterprise e = list.get(i);
            if (isBlank(e.getCompanyCode())) {
                errors.add(ValidationError.builder().rowIndex(rowIndex).columnName("公司代码").message("公司代码不能为空").build());
            }
            if (isBlank(e.getLineCategory())) {
                errors.add(ValidationError.builder().rowIndex(rowIndex).columnName("产线类别").message("产线类别不能为空").build());
            } else if (!lineCategoryDictService.isValueInDict(LineCategoryDictConstants.DICT_TYPE_PROFIT_BUDGET_UPLOAD, e.getLineCategory())) {
                errors.add(ValidationError.builder().rowIndex(rowIndex).columnName("产线类别").message("产线类别不在允许范围内（字典：" + LineCategoryDictConstants.DICT_LABEL_PROFIT_BUDGET + "）").build());
            }
            if (e.getProfitTarget() != null && !isValidDecimal(e.getProfitTarget())) {
                errors.add(ValidationError.builder().rowIndex(rowIndex).columnName("年度目标（万元）").message("请填写有效数值").build());
            }
            if (e.getYtdCurrent() != null && !isValidDecimal(e.getYtdCurrent())) {
                errors.add(ValidationError.builder().rowIndex(rowIndex).columnName("当年YTD（万元）").message("请填写有效数值").build());
            }
            if (e.getYtdLastYear() != null && !isValidDecimal(e.getYtdLastYear())) {
                errors.add(ValidationError.builder().rowIndex(rowIndex).columnName("上年YTD（万元）").message("请填写有效数值").build());
            }
            if (e.getOtherProfitRemark() != null && e.getOtherProfitRemark().length() > MAX_REMARK_LENGTH) {
                errors.add(ValidationError.builder().rowIndex(rowIndex).columnName("其他利润说明").message("长度不能超过" + MAX_REMARK_LENGTH + "字").build());
            }
        }
        return errors;
    }

    public List<ValidationError> validateCapacity(List<CapacityUtilization> list) {
        List<ValidationError> errors = new ArrayList<>();
        if (list == null) return errors;
        for (int i = 0; i < list.size(); i++) {
            int rowIndex = i + 2;
            CapacityUtilization e = list.get(i);
            if (isBlank(e.getCompanyCode())) {
                errors.add(ValidationError.builder().rowIndex(rowIndex).columnName("公司代码").message("公司代码不能为空").build());
            }
            if (isBlank(e.getLineCategory())) {
                errors.add(ValidationError.builder().rowIndex(rowIndex).columnName("产线类别").message("产线类别不能为空").build());
            } else if (!lineCategoryDictService.isValueInDict(LineCategoryDictConstants.DICT_TYPE_CAPACITY_UTILIZATION, e.getLineCategory())) {
                errors.add(ValidationError.builder().rowIndex(rowIndex).columnName("产线类别").message("产线类别不在允许范围内（字典：" + LineCategoryDictConstants.DICT_LABEL_CAPACITY_UTILIZATION + "）").build());
            }
            if (e.getYearTarget() != null && !isValidDecimal(e.getYearTarget())) {
                errors.add(ValidationError.builder().rowIndex(rowIndex).columnName("年度目标").message("请填写有效数值").build());
            }
            if (e.getYtdCurrent() != null && !isValidDecimal(e.getYtdCurrent())) {
                errors.add(ValidationError.builder().rowIndex(rowIndex).columnName("当年YTD").message("请填写有效数值").build());
            }
            if (e.getYtdLastYear() != null && !isValidDecimal(e.getYtdLastYear())) {
                errors.add(ValidationError.builder().rowIndex(rowIndex).columnName("上年YTD").message("请填写有效数值").build());
            }
        }
        return errors;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static boolean isValidDecimal(BigDecimal v) {
        if (v == null) return true;
        try {
            return v.compareTo(new BigDecimal("-999999999.9999")) >= 0 && v.compareTo(new BigDecimal("999999999.9999")) <= 0;
        } catch (Exception e) {
            return false;
        }
    }
}
