package com.ruoyi.common.log.enums;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 外部系统接口分类
 * @date 2024/4/21 16:35
 */
public enum InterfaceType {
    SAP_MDM("SAP_MDM", "SAP主数据"),
    MARKET_DATA("MARKET_DATA", "卖场数据"),
    STAC_RV_DATA("STAC_RV_DATA", "RV单数据"),
    SAP_STATUS("SAP_STATUS", "SAP异步状态返回"),
    KMIS_MDM("KMIS_MDM", "KMIS主数据"),
    OA_WORKFLOW("OA_WORKFLOW", "OA工作流"),
    FSSC2_SERVICE("FSSC2_SERVICE", "FSSC2接口"),
    ITPORTAL_SERVICE("ITPORTAL_SERVICE", "ITPORTAL接口"),
    OUTER_WORKFLOW("OUTER_WORKFLOW", "外部流程"),
    OTHER("OTHER", "其他"),
    SAP_VOUCHER("SAP_VOUCHER", "创建SAP凭证"),
    SYN_ACRC_RULE("SYN_ACRC_RULE", "同步ACRC规则至SAP"),
    SYN_DATA_CCP2("SYN_DATA_CCP2.0", "同步CCP2.0数据至SAP"),
    SAP_MDM_BUKRS("SAP_MDM_BUKRS", "SAP公司主数据"),
    SAP_MDM_COST_CENTER("SAP_MDM_COST_CENTER", "SAP成本中心主数据"),
    SAP_MDM_ACCOUNT_ITEM("SAP_MDM_ACCOUNT_ITEM", "SAP总账科目主数据"),
    SAP_MDM_WBS("SAP_MDM_WBS", "SAP WBS主数据"),
    SAP_MDM_KKBER("SAP_MDM_KKBER", "SAP信贷范围主数据"),
    SAP_MDM_SALES_LINE("SAP_MDM_SALES_LINE", "SAP销售业务线信贷范围产品组主数据"),
    SAP_MDM_VENDOR_BUKRS("SAP_MDM_VENDOR_BUKRS", "关联方客户主数据"),
    SAP_MDM_YWS("SAP_MDM_YWS", "记账用业务线"),
    IAM_USER("IAM_USER", "IAM员工数据"),
    FOC_IAM_USER("FOC_IAM_USER", "FOCIAM员工数据"),
    SAP_SO("SAP_SO", "SAP借贷项"),
    SAP_VF01_INVOICE("SAP_VF01_INVOICE", "SAP VF01发票"),
    SURVEY("SURVEY", "问卷调查"),
    WX_SERVICE("WX_SERVICE", "企业微信接口"),
    CFCA_SERVICE("CFCA_SERVICE", "支付安全接口"),
    DP_MDM("DP_MDM", "数仓数据"),

    TONGYI_AI("TONGYI_AI", "阿里大模型接口"),
    XIAOYU_AI("XIAOYU_AI", "小鱼大模型接口"),

    ESIGN_SERVICE("ESIGN_SERVICE", "电子签章接口"),
    VOUCHER_PUSH_SAP("VOUCHER_PUSH_SAP", "凭证推送SAP"),
    SAP_CALLBACK_VOUCHER("SAP_CALLBACK_VOUCHER", "SAP推送记账结果给记账引擎"),
    VOUCHER_SEND_BACK_BUSS("VOUCHER_SEND_BACK_BUSS", "凭证推送回业务系统"),
    POST_SOURCE_ORDER_BATCH_QUERY("POST_SOURCE_ORDER_BATCH_QUERY", "贴源单批量主信息查询"),
    POST_SOURCE_ORDER_SINGLE_QUERY("POST_SOURCE_ORDER_SINGLE_QUERY", "贴源单单张查询"),
    POST_SOURCE_ORDER_DETAIL_BATCH_QUERY("POST_SOURCE_ORDER_DETAIL_BATCH_QUERY", "贴源单明细批量查询"),
    POST_SOURCE_ORDER_UPLOAD("POST_SOURCE_ORDER_UPLOAD", "贴源单上传"),
    POST_SOURCE_ORDER_UPDATE("POST_SOURCE_ORDER_UPDATE", "贴源单主信息修改"),
    BIZ_ORDER_UPDATE("BIZ_ORDER_UPDATE", "业务单主信息修改"),
    BIZ_ORDER_REL_RED_CONFIRM_ORDER("BIZ_ORDER_REL_RED_CONFIRM_ORDER", "业务单关联红字确认单"),
    BIZ_ORDER_BATCH_QUERY("BIZ_ORDER_BATCH_QUERY", "业务单批量主信息查询"),
    BIZ_ORDER_SINGLE_QUERY("BIZ_ORDER_SINGLE_QUERY", "业务单单张查询"),
    GET_INVOICE_TOKEN("GET_INVOICE_TOKEN", "获取人员token-sso"),
    CONFIRM_ORDER_APPLY("CONFIRM_ORDER_APPLY", "红字确认单申请"),
    CONFIRM_ORDER_OP("CONFIRM_ORDER_OP", "红字确认单操作"),
    CONFIRM_ORDER_BATCH_QUERY("CONFIRM_ORDER_BATCH_QUERY", "红字确认单批量查询"),
    INVOICE_INSTRUCTION_APPLY("INVOICE_INSTRUCTION_APPLY", "开票指令申请"),
    INTEGRATION_INVOICE_INSTRUCTION_APPLY("INTEGRATION_INVOICE_INSTRUCTION_APPLY", "集成开票指令申请"),
    RED_LETTER_PDF("RED_LETTER_PDF", "红字信息表生成PDF"),
    CREATE_INVOICE_RULE("CREATE_INVOICE_RULE", "开票规则新增"),
    QUERY_SELLER_UNIFIED_RULE("queryTaxRule", "销项统一规则查询"),
    CHANGE_SELLER_UNIFIED_RULE_STATUS("processTaxRule", "销项统一规则启用/停用变更"),
    BIZ_ORDER_UPLOAD("BIZ_ORDER_UPLOAD", "业务单上传"),
    YL_PYT_SEARCH("YL_PYT_SEARCH", "票易通业务单批量查询"),
    YL_PYT_CANCEL("YL_PYT_CANCEL", "票易通业务单作废"),
    BIZ_ORDER_CANCEL("BIZ_ORDER_CANCEL", "业务单作废"),
    RED_REVERSAL("RED_REVERSAL", "发票红冲"),
    SDIS2("SDIS2", "票易通系统接口"),
    ;

    private final String code;

    private final String name;

    InterfaceType(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
