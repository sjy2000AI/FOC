package cn.wilmar.mdm.constant;

/**
 * 产线类别系统字典类型（与系统字典维护的「字典类型」一致）
 * 利润预算达成-企业上传 与 产能利用率 使用不同字典，互不统一。
 */
public final class LineCategoryDictConstants {

    private LineCategoryDictConstants() {
    }

    /** 字典名称：产线类别-利润预算上传；用于「利润预算达成-企业上传」 */
    public static final String DICT_LABEL_PROFIT_BUDGET = "产线类别-利润预算上传";
    /** 字典类型编码：产线类别-利润预算上传 */
    public static final String DICT_TYPE_PROFIT_BUDGET_UPLOAD = "production_line_category_profit_budget_upload";

    /** 字典名称：产线类别-产能利用率；用于「产能利用率」上传 */
    public static final String DICT_LABEL_CAPACITY_UTILIZATION = "产线类别-产能利用率";
    /** 字典类型编码：产线类别-产能利用率 */
    public static final String DICT_TYPE_CAPACITY_UTILIZATION = "production_line_category_capacity_utilization";
}
