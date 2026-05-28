package cn.wilmar.acrc.constant;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.constant
 * @ClassName: DiscountConstant
 * @Description: 票折流程常量类
 * @Author: yangmingrui
 * @CreateAt: 2024-11-06 16:24
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-11-06 16:24
 * @Comments: 票折流程常量类
 * @version: V1.0
 */
public class DiscountConstant {

    /**
     * 票折行项目数据处理类型：0-已取消
     */
    public static final int BILL_ITEM_DATA_HANDLE_TYPE_CANCEL = 0;
    /**
     * 票折行项目数据处理类型：1-待确认
     */
    public static final int BILL_ITEM_DATA_HANDLE_TYPE_CONFIRM = 1;

    /**
     * 票折行项目数据处理类型：2-已确认
     */
    public static final int BILL_ITEM_DATA_HANDLE_TYPE_CONFIRMED = 2;

    /**
     * 取消数据状态：0-待更新
     */
    public static final int BILL_ITEM_CANCEL_STATUS_PENDING_UPDATE = 0;
    /**
     * 取消数据状态：1-已更新
     */
    public static final int BILL_ITEM_CANCEL_STATUS_UPDATED = 1;
    /**
     * 取消数据状态：2-已删除
     */
    public static final int BILL_ITEM_CANCEL_STATUS_DELETED = 2;
    /**
     * 数据处理类型：0待分摊
     */
    public static final int DATA_HANDLE_TYPE_WAIT_SHARE = 0;
    /**
     * 数据处理类型：1已分摊
     */
    public static final int DATA_HANDLE_TYPE_SHARED = 1;
    /**
     * Description:票折流程字典码：扣款类型
     */
    public static final String DEDUCTION_TYPE = "ar_ar05_deduction_type";
    /**
     * Description:票折流程字典码：原因分类
     */
    public static final String CAUSE_CATEGORY = "ar_ar05_cause_category";

    /**
     * Description:票折流程字典码：原因分类
     */
    public static final String COST_CATEGORY = "ar_ar05_cost_category";

    /**
     * Description:票折流程允许触发合同条款冲销的业务原因字典码：HT02_BUSIREASON
     */
    public static final String HT02_BUSIREASON = "ar_ar05_HT02_BUSIREASON";
    /**
     * 票折差异承担方
     */
    public static final String AR05_DIFF_BEARER = "ar_ar05_diff_bearer";
    /**
     * 票折处理方式
     */
    public static final String AR05_HANDE_MODE = "ar_ar05_hande_mode";

    /**
     * 票折处理方式
     */
    public static final String AR05_COST_TYPE = "ar_ar05_cost_type";

    /**
     * 处理方式：01-合同费用（计提）
     */
    public static final String AR05_HANDE_MODE_CONTRACT_FEE = "01";

    /**
     * 处理方式：02-费用报销
     */
    public static final String AR05_HANDE_MODE_EPM_REIMB = "02";

    /**
     * 处理方式：03-结算单返还
     */
    public static final String AR05_HANDE_MODE_REFUND = "03";

    /**
     * 处理方式：04-关联企业借贷项
     */
    public static final String AR05_HANDE_MODE_JDX = "04";

    /**
     * Description:金额类型：正数
     */
    public static final int AMOUNT_TYPE_POSITIVE = 1;
    /**
     * Description:金额类型：不限制
     */
    public static final int AMOUNT_TYPE_UNRESTRICTED = 0;
    /**
     * Description:金额类型：负数
     */
    public static final int AMOUNT_TYPE_NEGATIVE = -1;
    /**
     * 物料分摊限制值类型：percentage-占比
     */
    public static final String LIMIT_VALUE_TYPE_PERCENTAGE = "percentage";
    /**
     * 物料分摊限制值类型：numeric-金额（按毛利）
     */
    public static final String LIMIT_VALUE_TYPE_GROSS_NUMERIC = "numeric";
    /**
     * 物料分摊逻辑的配置类型：scale-占比
     */
    public static final String SHARE_TYPE_SCALE = "scale";
    /**
     * 物料分摊逻辑的配置类型：gross_profit-金额（按毛利）
     */
    public static final String SHARE_TYPE_GROSS_PROFIT = "gross_profit";
    /**
     * 物料分摊限制类型：upper_limit-占用上限
     */
    public static final String LIMIT_TYPE_UPPER_LIMIT = "upper_limit";
    /**
     * 物料分摊限制类型：lower_limit-预留下限
     */
    public static final String LIMIT_TYPE_LOWER_LIMIT = "lower_limit";
    /**
     * 差异承担方：我司承担
     */
    public static final String AR05_DIFF_BEARER_OUR = "01";
    /**
     * 差异承担方：客户承担-不改结算
     */
    public static final String AR05_DIFF_BEARER_CUSTOMER_02 = "02";
    /**
     * 差异承担方：客户承担-修改结算
     */
    public static final String AR05_DIFF_BEARER_CUSTOMER_03 = "03";
    /**
     * 差异承担方：客户承担-重出结算
     */
    public static final Object AR05_DIFF_BEARER_CUSTOMER_04 = "04";
    /**
     * 物料分摊维度：same_yline-相同产线
     */
    public static final String MRTL_SHARE_DIMENSION_SAME_YLINE = "same_yline";
    /**
     * 物料分摊维度：same_pgroup-相同归属项目组
     */
    public static final String MRTL_SHARE_DIMENSION_SAME_PGROUP = "same_pgroup";
    /**
     * 物料分摊维度：same_mrtl-相同物料号
     */
    public static final String MRTL_SHARE_DIMENSION_SAME_MRTL = "same_mrtl";
    /**
     * 物料分摊维度：same_tax-相同税率
     */
    public static final String MRTL_SHARE_DIMENSION_SAME_TAX = "same_tax";
    /**
     * 物料分摊维度：gross_profit_gt_zero-毛利大于0
     */
    public static final String MRTL_SHARE_DIMENSION_GROSS_PROFIT_GT_ZERO = "gross_profit_gt_zero";
    /**
     * 物料分摊维度：no_requirement-无要求
     */
    public static final String MRTL_SHARE_DIMENSION_NO_REQUIREMENT = "no_requirement";
    /**
     * 物料分摊维度：no_requirement-无税率
     */
    public static final String MRTL_SHARE_DIMENSION_NO_TAX = "no_tax";
    /**
     * 扣款类型：01-错扣
     */
    public static final String DEDUCTION_TYPE_INCORRECT_DEDUCTION = "01";
    /**
     * 扣款类型：03-暂扣款（客户原因）
     */
    public static final String DEDUCTION_TYPE_WITHHELD = "03";
    /**
     * 扣款类型：99-非错扣
     */
    public static final String DEDUCTION_TYPE_PROPER_DEDUCTION = "99";
    /**
     * Description:票折流程字典码：扣款方式：账扣；票折
     */
    public static final String DICT_DEDUCTION_METHOD = "ar_ar05_deduction_method";
    /**
     * Description:票折流程字典码：匹配维度
     */
    public static final String MATCH_DIMENSION = "ar_ar05_match_dimension";

    /**
     * 合同条款冲销的事件名
     */
    public static final String BIZ_EVENT_CONTRACT_WRITEOFF = "TallyContractCost";

    /**
     * 合同条款费用分类：01-合约内费用
     */
    public static final String SIMPLIFY_CONTRACTUAL_COSTS = "01";

    /**
     * 合同条款费用分类：02-合约内标准
     */
    public static final String SIMPLIFY_CONTRACTUAL_STANDARDS = "02";


    public static final String FSSC2_PROC_TYPE_E02 = "E02";
    public static final String FSSC2_PROC_TYPE_E07 = "E07";
    public static final String FSSC2_PROC_TYPE_E11 = "E11";
    public static final String FSSC2_PROC_TYPE_E17 = "E17";

    /**
     * 票折流程字典码：费用类型：PT-促销费用
     */
    public static final String FSSC2_EXPENSE_TYPE_PT= "PT";
    /**
     * 票折流程字典码：费用类型：DS-促销活动费用
     */
    public static final String FSSC2_EXPENSE_TYPE_DS = "DS";

    /**
     * FSSC2付款方式：O1-账扣
     */
    public static final String PAYMENT_METHOD_O1 = "O1";
    
    /**
     * FSSC2付款方式：O4-促销特价
     */
    public static final String PAYMENT_METHOD_O4 = "O4";
    /**
     * FSSC2付款方式：O5-合同折扣
     */
    public static final String PAYMENT_METHOD_O5 = "O5";

    /**
     * 家乐氏销售组织常量
     */
    public static final String SALES_ORG_KELLOGG = "YJSO";

    /**
     * 单利达成坎级类型：自动
     */
    public static final String REBATE_RATE_TYPE_AUTO = "auto";

    /**
     * 单利达成坎级类型：手动
     */
    public static final String REBATE_RATE_TYPE_MANUAL = "manual";

    /**
     * Description:票折流程字典码：扣款方式：02-票折
     */
    public static final String DEDUCTION_METHOD_PZ = "02";

    /**
     * Description:票折流程字典码：扣款方式：01-账扣
     */
    public static final String DEDUCTION_METHOD_ZK = "01";

    /**
     * Description:票折流程字典码：合同：01-有条件返利
     */
    public static final String CONTRACT_COST_TYPE_01 = "01";

    /**
     * Description:票折流程字典码：合同扣费方式：02-无条件返利
     */
    public static final String CONTRACT_COST_TYPE_02 = "02";

    /**
     * Description:票折流程字典码：合同扣费方式：03-固定单价
     */
    public static final String CONTRACT_COST_TYPE_03 = "03";

    /**
     * Description:票折流程字典码：合同扣费方式：04-固定金额
     */
    public static final String CONTRACT_COST_TYPE_04 = "04";

    /**
     * Description:字典码：2.0合同条款扣款方式：01-账扣
     */
    public static final String DEDUCTION_TYPE_ACCT = "01";

    /**
     * Description:字典码：2.0合同条款扣款方式：02-票扣
     */
    public static final String DEDUCTION_TYPE_TICKET = "02";


    /**
     * Description:显示发票折扣描述
     */
    public static final String DISPLAY_INVOICE_DISCOUNT_DESC_YES = "发票折扣显示";

    /**
     * Description:不显示发票折扣描述
     */
    public static final String DISPLAY_INVOICE_DISCOUNT_DESC_NO = "发票折扣不显示";


    /**
     * Description: 查询2.0扣费记录时间配置
     */
    public static final String CCP2_CONTRACT_DEDUCT_DATE = "acrc.ccp2.contract.deduct.date";

    /**
     * Description: 票折上线时间
     */
    public static final String PROC_AR05_ONLINE_DATE = "acrc.proc.ar05.online.date";

    /**
     * Description: 促销目录类别代码 50230-长陈
     */
    public static final String CXMLL_CODE_CC = "50230";

    /**
     * Description: 促销目录类别描述 长陈-CBPA
     */
    public static final String CXMLL_DESC_CC = "长陈-CBPA";

    /**
     * Description: 节点：处理差异节点
     */
    public static final String NODE_HANDLE_DIFF = "HANDLE_DIFF";

    private DiscountConstant() {

    }
}
