package cn.wilmar.acrc.constant;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.constant
 * @ClassName: DictConstant
 * @Description: 字典码常量
 * @Author: guofeng5
 * @CreateAt: 2024-01-12 13:53
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2024-01-12 13:53
 * @Comments: 字典码常量
 * @version: V1.0
 */
public class DictConstant {
    //正常
    public static final String NORMAL = "0";
    public static final String ACRC_YES_NO = "acrc_yes_no";//ACRC是否
    public static final String BALANCE_ACCOUNT_SOURCE = "ar_ar01_balance_account_source";//ACRC对账信息来源
    public static final String BALANCE_ACCOUNT_TYPE = "ar_ar01_balance_account_type";//ACRC对账类型
    public static final String BALANCE_COMPARE_NUMBER_TYPE = "ar_ar01_balance_compare_number_type";//ACRC对账数量比较
    public static final String BALANCE_COMPARE_AMOUNT_TYPE = "ar_ar01_balance_compare_amount_type";//ACRC对账金额比较
    public static final String PGI_DAY = "ar_ar01_pgi_day";//ACRC-PDI日期
    public static final String TICKET_TOLERANCE_TYPE = "ar_ar01_ticket_tolerance_type";//ACRC收票容差类型
    public static final String TICKET_TOLERANCE_CONDITION = "ar_ar01_ticket_tolerance_condition";//ACRC收票容差维度
    public static final String INVOICE_METHOD = "ar_ar01_invoice_method";//ACRC开票方式
    public static final String LIMIT_UNIT = "ar_ar01_limit_unit";//ACRC限量单位
    public static final String IS_NEED_TICKET_RECORDING = "ar_ar01_is_need_ticket_recording";//ACRC是否需录票
    public static final String INFOR_SOURCES = "ar_ar01_infor_sources";//ACRC回款明细信息来源
    public static final String INFOR_SOURCES_FSSC = "ar_ar01_infor_sources_fssc";//ACRC回款明细信息来源至共享
    public static final String INFOR_SOURCES_BUS = "ar_ar01_infor_sources_bus";//ACRC回款明细信息来源至企业
    public static final String TRIGG_ERPROCESS = "ar_ar01_trigger_process";//ACRC是否触发回款流程
    public static final String CAM = "ar_ar01_cam";//ACRC清账方式
    /**
     * 红旗数据范围分类
     */
    public static final String HONGQI_DATA_RANGE_CATEGORY = "acrc_hongqi_data_range_category";//ACRC清账方式
    /**
     * Description: 折后金额（含税）需要乘-1的发票类型后两位字典码：ar_ar99_neg_num_flag
     */
    public static final String BACKEND_ACCOUNT = "ar_ar99_backend_account";
    //自动清账
    public static final String AUTO_CAM = "ar_ar01_auto_cam";
    //手动清账
    public static final String HANDLE_CAM = "ar_ar01_handle_cam";
    public static final String INVOICE_TYPE = "ar_ar01_invoice_type";//ACRC开票类型
    public static final String KVERM_TO_INVOICE_TYPE = "ar_ar01_kverm_to_invoice_type";//客户备注映射开票类型
    public static final String BALANCE_ACCOUNT_RULE = "ar_ar01_balance_account_rule";//ACRC对账规则
    //ACRC导入模板对账规则
    public static final String BALANCE_ACCOUNT_RULE_IMPORT = "ar_ar01_balance_account_rule_import";
    public static final String SINGLE_INVOICE_MERGE = "ar_ar01_single_invoice_merge";//单张发票合并规则
    public static final String ITEMS_INVOICE_MERGE = "ar_ar01_items_invoice_merge";//发票行项目合并规则
    public static final String SINGLE_INVOICE_SPLIT = "ar_ar01_single_invoice_split";//单张发票拆分规则
    //交票附件类型
    public static final String TICKET_ATTACHMENT_TYPE = "ar_ar01_ticket_attachment_type";
    //客户账户备注转换成开票类型
    public static final String CONVERT_INVOICE_TYPE = "ar_ar01_convert_invoice_type";
    //发票备注
    public static final String INVOICE_NOTES = "ar_ar01_invoice_notes";
    //赊销清账单据类型
    public static final String DOC_TYP = "ar_qz01_doctyp";
    public static final String QZ01_ENTERPRISE_BUSINESS_TYPE = "ar_qz01_enterprise_bustype";
    public static final String QZ01_FSSC_BUSINESS_TYPE = "ar_qz01_fssc_bustype";
    //对账平台更新开票状态需要排除的vatStatus
    public static final String AR99_EXCLUED_VAT_STATUS = "ar_ar99_exclued_vat_status";
    //客户账期控制类型
    public static final String AR01_KUNNR_ATTR = "ar_ar01_kunnr_attr";
    /**
     * 配置通配符号
     */
    public static final String CFG_WILDCARD_CHARACTERS = "*";
    /**
     * ACRC是否
     */
    public static final String ARCR_YES_NO = "acrc_yes_no";
    /**
     * 理货状态
     */
    public static final String TALLY_STATUS = "ar_dz24_tally_status";
    /**
     * 匹配原因
     */
    public static final String MATCHING_REASON = "ar_dz16_match_reason";
    /**
     * 价差：差异承担方
     */
    public static final String SPREAD_DIFF_BEARER = "ar_dz08_diff_bearer";
    /**
     * 价差：匹配原因
     */
    public static final String SPREAD_DIFF_REASONS = "ar_dz08_diff_reasons";
    /**
     * 价差：强制关联价策配置表
     */
    public static final String SPREAD_CFG_RPPI = "ar_dz08_rppi_cfg";
    /**
     * 价差：强制关联价策配置表
     */
    public static final String SPREAD_CFG_TAIL = "ar_dz08_tail_cfg";
    /**
     * MULE接口地址：创建SAP借贷项订单
     */
    public static final String URL_CREATE_YH_SO = "diff.mule.url.create.so";
    /**
     * MULE接口地址：CCP2借贷项订单接口
     */
    public static final String URL_CREATE_LOANORDER = "diff.mule.url.create.loanorder";
    /**
     * MULE接口地址：创建SAP发票
     */
    public static final String URL_CREATE_YH_INVOICE = "diff.mule.url.create.invoice";
    /**
     * MULE接口地址：ZDF理货
     */
    public static final String URL_CREATE_ZDF_TALLY = "diff.mule.url.zdf.tally";
    /**
     * MULE接口地址：盘盈亏接口URL
     */
    public static final String URL_INVENTORY = "diff.mule.url.inventory";
    /*清账状态*/
    public static final String STAC_STATUS = "ar_qz01_stac_status";
    /*清账流程最大行项目数据控制*/
    public static final String STAC_MAX_ITEMS = "ar_qz01_stac_max_items";
    /*AR表单ID*/
    public static final String AR_FORM_ID = "ar_form_id";
    /*对账匹配状态*/
    public static final String ACCT_DATA_SOURCE = "acct_data_source";
    /*同步CCP2已开金税卖场数据uuid接口地址*/
    public static final String CCP2_SYNC_INVOICED_MARKET_DATA = "ccp2_synch_invoiced_market_data";
    /*同步CCP2已开金税我司数据uuid接口地址*/
    public static final String CCP2_SYNC_INVOICED_SAP_DATA = "ccp2_sync_invoiced_sap_data";
    /*同步CCP2的合同条款报表数据*/
    public static final String CCP2_SYNC_TERMS_REPORT_DATA = "ccp2_sync_terms_report_data";
    //字典管理-单据类型
    public static final String FORM_TYPE = "form_type";
    /**
     * 票折物料分摊类型
     */
    public static final String BILL_DISCOUNT_MRTL_SHARE_TYPE = "ar_ar01_bill_discount_mrtl_share_type";
    /**
     * 票折物料分摊维度
     */
    public static final String BILL_DISCOUNT_MRTL_SHARE_DIMENSION = "ar_ar01_bill_discount_mrtl_share_dimension";
    /**
     * 票折物料分摊限制类型
     */
    public static final String BILL_DISCOUNT_MRTL_SHARE_LIMIT_TYPE = "ar_ar01_bill_discount_mrtl_share_limit_type";
    /**
     * 票折物料分摊限制值类型
     */
    public static final String BILL_DISCOUNT_MRTL_SHARE_LIMIT_VALUE_TYPE = "ar_ar01_bill_discount_mrtl_share_limit_value_type";

    /**
     * 通知对账流程：是否结算
     */
    public static final String NOTIFY_ACCT_SETTLEMENT_FLAG = "settlement_flag";

    /**
     * 流程状态
     */
    public static final String FLOW_STATUS = "flow_status";

    /**
     * 对账明细查询报表字典码：删除原因
     */
    public static final String ACRC_RPT_DELE_REASON = "acrc_rpt_dele_reason";

    /**
     * 是否超期
     */
    public static final String ACRC_BILL_RPT_OVERDUE = "acrc_bill_rpt_overdue";

    /**
     * 状态
     */
    public static final String ACRC_BILL_RPT_STATUS = "acrc_bill_rpt_status";

    /**
     * 合同扣费方式
     */
    public static final String ACRC_CONTRACT_COST_TYPE = "acrc_contract_cost_type";
    
    /**
     * 账扣费用-扣款类型
     */
    public static final String STAC_FEE_TYPE = "ar_stac_fee_deduction_type";

    /**
     * 账扣费用-处理方式
     */
    public static final String STAC_FEE_HAND_METHOD = "ar_stac_fee_hand_method";

    /**
     * 账扣费用-原因分类
     */
    public static final String STAC_FEE_REASON_CATEGORY = "ar_stac_fee_reason_category";

    /**
     * 账扣费用-费用类型
     */
    public static final String STAC_FEE_COST_CATEGORY = "ar_stac_fee_cost_category";

    private DictConstant() {
    }

}
