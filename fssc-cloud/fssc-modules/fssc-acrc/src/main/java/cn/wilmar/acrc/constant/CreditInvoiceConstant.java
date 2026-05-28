package cn.wilmar.acrc.constant;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.constant
 * @ClassName: CreditInvoiceConstant
 * @Description: 红字发票确认特殊流程常量类
 * @Author: yangmingrui
 * @CreateAt: 2025-11-07 10:11
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-11-07 10:11
 * @Comments: 红字发票确认特殊流程常量类
 * @version: V1.0
 */
public class CreditInvoiceConstant {

    private CreditInvoiceConstant() {
    }

    /**
     * Description:红字发票确认特殊流程：分摊预留
     */
    public static final String DICT_ALLOCATION_REVERSE = "ar_ar11_allocation_reverse";

    /**
     * Description:红字发票确认特殊流程：可选发票时间范围
     */
    public static final String DICT_INVOICE_TIME_RANGE = "ar_ar11_invoice_time_range";

    /**
     * Description:红字发票确认特殊流程：物料可选范围
     */
    public static final String DICT_MRTL_RANGE = "ar_ar11_mrtl_range";

    /**
     * Description:红字发票确认特殊流程：产线
     */
    public static final String DICT_PRODUCTION_LINE = "ar_ar11_production_line";

    /**
     * Description:红字发票确认特殊流程：分摊预留 01-百分比
     */
    public static final String ALLOCATION_REVERSE_01 = "01";

    /**
     * Description:红字发票确认特殊流程：分摊预留 02-数值
     */
    public static final String ALLOCATION_REVERSE_02 = "02";

    /**
     * Description:红字发票确认特殊流程：可选发票时间范围 exclude-排除
     */
    public static final String INVOICE_TIME_RANGE_EXCLUDE = "exclude";

    /**
     * Description:红字发票确认特殊流程：可选发票时间范围 include-仅包含
     */
    public static final String INVOICE_TIME_RANGE_INCLUDE = "include";

    /**
     * Description:红字发票确认特殊流程：物料可选范围 01-同物料
     */
    public static final String MRTL_RANGE_01 = "01";

    /**
     * Description:红字发票确认特殊流程：物料可选范围 02-同厂编
     */
    public static final String MRTL_RANGE_02 = "02";

    /**
     * Description:红字发票确认特殊流程：物料可选范围 03-同产线 多选
     */
    public static final String MRTL_RANGE_03 = "03";

}
