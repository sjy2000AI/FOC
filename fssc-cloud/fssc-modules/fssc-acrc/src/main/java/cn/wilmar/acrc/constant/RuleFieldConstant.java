package cn.wilmar.acrc.constant;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.constant
 * @className: RuleFieldConstant
 * @description: 智能对账系统配置字段常量
 * @author: guofeng5
 * @createAt: 2024-02-27 15:35
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-02-27 15:35
 * @comments: 智能对账系统配置字段常量
 * @version: V1.0
 */
public class RuleFieldConstant {
    //对账信息来源
    public static final String BALANCE_ACCOUNT_SOURCE = "balanceAccountSource";
    //对账类型
    public static final String BALANCE_ACCOUNT_TYPE = "balanceAccountType";
    //开票前置
    public static final String PRE_INVOICE = "preInvoice";
    //对账规则
    public static final String RULE_ITEM = "ruleItem";
    //对账数量比较
    public static final String BALANCE_COMPARE_NUMBER = "balanceCompareNumber";
    //对账金额比较
    public static final String BALANCE_COMPARE_AMOUNT = "balanceCompareAmount";
    //pgi日期
    public static final String PGI_DAY = "pgiDay";

    //开票方式
    public static final String INVOICE_METHOD = "invoiceMethod";
    //开票类型
    public static final String INVOICE_TYPE = "invoiceType";
    //单张发票合并规则
    public static final String SINGLE_INVOICE_MERGE = "singleInvoiceMerge";
    //借项单独开票
    public static final String SEPAR_INVOICE = "separInvoice";
    //是否显示折扣行
    public static final String DISPLAY_DISCOUNT_LINE = "displayDiscountLine";
    //发票行项目合并规则
    public static final String ITEMS_INVOICE_MERGE = "itemsInvoiceMerge";
    //单张发票拆分规则
    public static final String SINGLE_INVOICE_SPLIT = "singleInvoiceSplit";

    //单张发票拆分规则按金额拆分时
    public static final String SINGLE_INVOICE_SPLIT_AMOUNT = "singleInvoiceSplitAmount";
    //单张发票拆分规则按数量拆分时
    public static final String SINGLE_INVOICE_SPLIT_QUANTITY = "singleInvoiceSplitQuantity";
    public static final String CUSTOMER_INVOICING_LIMIT_QUANTITY = "customerInvoicingLimitQuantity";
    //客户开票限额
    public static final String CUSTOMER_INVOICING_LIMIT_AMOUNT = "customerInvoicingLimitAmount";

    //客户开票限量单位
    public static final String LIMIT_UNIT = "customerInvoicingLimitQuantityUnit";
    //是否需要交票附件
    public static final String IS_TICKET_SUBMIT_ATTACHMENT = "isTicketSubmitAttachment";
    //客户是否反馈收票证明
    public static final String TICKET_ATTACHMENT_FEEDBACK = "ticketAttachmentFeedback";
    //是否需录票
    public static final String IS_NEED_TICKET_RECORDING = "isNeedTicketRecording";
    //通讯工具
    public static final String COMMUNICATE_TOOLS = "communicateTools";
    //通讯工具
    public static final String EMAIL = "email";

    //清账方式
    public static final String CAM = "cam";
    public static final String CAM_DESC = "清账方式";
    //回款明细信息来源
    public static final String INFOR_SOURCES = "inforSources";
    public static final String INFOR_SOURCES_DESC = "回款明细信息来源";
    //信贷范围
    public static final String KKBER = "kkber";
    public static final String KKBER_DESC = "信贷范围";
    //pushTimes=对账信息来源为商联推送时，推送时间
    public static final String PUSH_TIMES = "pushTimes";

    public static final String SUBMIT_INVOICE_TIMES = "submitInvoiceTimes";

    //siteAccount=对账信息来源为非直连-网站时，网址&账号
    public static final String SITE_ACCOUNT = "siteAccount";
    //包含收票容差时
    public static final String HAS_TICKET_TOLERANCE = "hasTicketTolerance";
    //收票容差起
    public static final String TICKET_TOLERANCE_START = "ticketToleranceL";
    //收票容差止
    public static final String TICKET_TOLERANCE_END = "ticketToleranceH";

    public static final String TICKET_TOLERANCE_START_END = "ticketToleranceStartEnd";
    public static final String GREATER_THAN_ZERO = "greaterThanZero";
    public static final String LESS_THAN_ZERO = "lessThanZero";
    public static final String CAN_NOT_EQUAL = "canNotEqual";
    //收票容差类型
    public static final String TICKET_TOLERANCE_TYPE = "ticketToleranceType";
    //收票容差维度
    public static final String TICKET_TOLERANCE_CONDITION = "ticketToleranceCondition";
    //借项单独开票为是时
    public static final String SEPAR_INVOICE_TRUE = "separInvoiceTrue";
    //
    public static final String SEPAR_INVOICE_REMARK = "separInvoiceRemark";
    //是否需要交票附件为是时
    public static final String IS_TICKET_SUBMIT_ATTACHMENT_TRUE = "isTicketSubmitAttachmentTrue";
    //交票附件盖章要求不能为空；
    public static final String TICKET_ATTACHMENT_REQUIREMENT = "ticketAttachmentRequirement";
    //交票附件盖章类型不能为空；
    public static final String TICKET_ATTACHMENT_TYPE = "ticketAttachmentType";
    //否需录票，为2是-企业时，
    public static final String IS_NEED_TICKET_RECORDING_TRUE = "isNeedTicketRecordingTrue";
    //企业录票原因不能为空
    public static final String TICKET_RECORDING_REMARK = "ticketRecordingRemark";
    //账单时间
    public static final String BILL_TIMES = "billTimes";
    //对账类型
    public static final String ACCOUNT_TYPE_BUS_SELECT = "account_type_bus_select";
    //业务单号
    public static final String BUSINESS_ID = "business_id";
    public static final String CUSTOMER = "customer";
    //事业部
    public static final String BU = "bu";
    public static final String CUSTOMER_TXT = "customer_txt";
    //所属系统
    public static final String SYS_CODE = "sys_code";
    //所属系统描述
    public static final String SYS_TXT = "sys_txt";
    //集团
    public static final String GRP_DESC = "grp_desc";
    //智能对账系统配置状态
    public static final String RULE_STATUS = "rule_status";
    //销售组织
    public static final String SALES_ORG = "sales_org";
    public static final String SALESORG = "salesOrg";
    public static final String GRPDESC = "grpDesc";

    public static final String ACCOUNT_REMARKS = "acctRemarks";
    public static final String BILL_REMARKS = "billRemarks";
    public static final String STAC_REMARKS = "stacRemarks";


    private RuleFieldConstant(){}
}