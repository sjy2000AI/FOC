package cn.wilmar.acrc.constant;

import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * @Project: fssc
 * @Package: cn.wilmar.acrc.constant
 * @ClassName: AcrcRuleConstant
 * @Description: 智能对账系统配置常量
 * @Author: guofeng5
 * @CreateAt: 2023-12-29 9:43
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2023-12-29 9:43
 * @Comments: 智能对账系统配置常量
 * @version: V1.0
 */
public class AcrcRuleConstant {
    //智能对账系统配置流程类型
    public static final String PROC_TYPE = "AR01";
    public static final String PROC_TYPE_TXT = "客户结算规则维护流程";
    //业务类型-新增
    public static final String BUS_TYPE_NEW = "AR0101";
    public static final String BUS_TYPE_NEW_TXT = "新增";
    //业务类型-修改
    public static final String BUS_TYPE_MODIFY = "AR0102";
    public static final String BUS_TYPE_MODIFY_TXT = "修改";
    //审批状态-生效
    public static final String RULE_STATUS_A = "A";
    //审批状态-删除
    public static final String RULE_STATUS_D = "D";
    //审批状态-标记删除
    public static final String RULE_STATUS_MD = "MD";
    //默认流程状态为C，草稿，审批完成时，状态更新为A，如果是删除，更新为D
    public static final String RULE_STATUS_C = "C";

    //是否开票前置
    public static final int ACRC_RULE_PRE_INVOICE = 1;
    //业务员
    public static final int RULE_CONTACTS_TYPE_SALESMAN = 1;
    //税票接收人、询征人
    public static final int RULE_CONTACTS_TYPE_TAX_INQUIRER = 2;
    //通用是
    public static final int ACRC_COMMON_YES = 1;
    //通用否
    public static final int ACRC_COMMON_NO = 0;
    //商联推送
    public static final String ACRC_ACCOUNT_SOURCE_E2E_PUSH = "1";
    //双方直连
    public static final String ACRC_ACCOUNT_SOURCE_DIRECT = "2";
    //网站抓取
    public static final String ACRC_ACCOUNT_SOURCE_WEBSITE = "3";
    //邮件
    public static final String ACRC_ACCOUNT_SOURCE_EMAIL = "4";
    //其他
    public static final String ACRC_ACCOUNT_SOURCE_OTHER = "5";
    //推送时间
    public static final int ACRC_RULE_PUSH_TIME = 1;
    //账单时间
    public static final int ACRC_RULE_BILL_TIME = 0;
    public static final String ACRC_RULE_BILL_TIME_STR = "不固定";
    //交票时间
    public static final int ACRC_RULE_SUBMIT_INVOICE_TIME = 2;

    public static final String ACRC_RULE_SUBMIT_INVOICE_TIME_CODE_ANYTIME = "anytime";
    public static final String ACRC_RULE_SUBMIT_INVOICE_TIME_STR = "实时";
    public static final String ACRC_RULE_SUBMIT_INVOICE_TIME_CODE_ONDEMAND = "ondemand";
    public static final String ACRC_RULE_SUBMIT_INVOICE_TIME_STR_ONDEMAND = "按需";
    public static final String TONGWEI = "通威";

    //对账类型：直接账单
    public static final String ACRC_ACCOUNT_TYPE_ZJZD = "1";
    //对账类型：直挂直对
    public static final String ACRC_ACCOUNT_TYPE_ZGZD = "2";
    //对账类型：勾选账单-共享勾选
    public static final String ACRC_ACCOUNT_TYPE_GXGX = "3";
    //对账类型：勾选账单-业务勾选
    public static final String ACRC_ACCOUNT_TYPE = "4";

    //借项单独开票-是
    public static final int ACRC_SEPAR_INVOICE = 1;

    //开票前置-是
    public static final int ACRC_PER_INVOICE = 1;
    //单张发票拆分规则-按金额拆分
    public static final String ACRC_SINGLE_INVOICE_SPLIT_AMOUNT = "1";
    //单张发票拆分规则-按数量拆分
    public static final String ACRC_SINGLE_INVOICE_SPLIT_NUM = "2";
    //是否需要交票附件
    public static final int ACRC_NEED_ENTERPRISE_TICKET_RECORDING = 2;

    //企业联系人数据
    public static final String RULE_CONSTANT_DATA = "RULE_CONTACTS";

    //清账方式数据
    public static final String RULE_CA_DATA = "RULE_CA";
    //账单时间、推送时间数据
    public static final String RULE_TIME_DATA = "RULE_TIME";
    //对账规则数据
    public static final String RULE_ITEM_DATA = "RULE_ITEM";

    /**
     * 账期控制类型：05-控账期，控AV单有效期
     */
    public static final String AV_CREDIT_05 = "05";

    //客户回款明细至共享（直连）
    public static final String ACRC_INFO_SOURCE_DIRECT = "01";
    //客户回款明细至共享（网站）
    public static final String ACRC_INFO_SOURCE_SITE = "02";
    //客户回款明细至共享（网银）
    public static final String ACRC_INFO_SOURCE_E_BANK = "03";
    // 客户回款明细至共享（邮件）
    public static final String ACRC_INFO_SOURCE_E_MAIL = "04";
    // 客户回款明细至共享（通讯工具）
    public static final String ACRC_INFO_SOURCE_COMMUNICATE_TOOLS = "05";
    //客户回款明细至业务&贸易
    public static final String ACRC_INFO_SOURCE_DETAIL_BUSINESS_TRADE = "07";
    //客户无明细
    public static final String ACRC_INFO_SOURCE_NO_DETAIL = "08";

    //清账方式：按时间先后-发货日（PGI）-自动
    public static final String ACRC_CAM_TIME_SEQ_PGI_AUTO = "01";
    //清账方式：按客户明细-手工
    public static final String ACRC_CAM_DETAIL_MANUAL = "02";
    //清账方式：贸易勾选-手工
    public static final String ACRC_CAM_TRADE_CHECK_MANUAL = "03";
    //清账方式：按时间先后-赊销到期日-自动
    public static final String ACRC_CAM_TIME_SEQ_CREDIT_SALES_AUTO = "06";
    //清账方式：按开具金税发票金额-自动
    public static final String ACRC_CAM_TIME_SEQ_INVOICE_DATE_AUTO_TEPM = "07";
    //清账方式：按时间先后-开具金税发票日期-自动
    public static final String ACRC_CAM_TIME_SEQ_INVOICE_DATE_AUTO = "08";
    //清账方式：按客户明细-RPA/手工
    public static final String ACRC_CAM_DETAIL_RPA = "09";

    //WTPW客户
    public static final String CUSTOMER_WTPL = "0111000001";

    //合作伙伴，WE
    public static final String PARVW_WE = "WE";

    //对账数量比较-BOX 箱
    public static final String BALANCE_COMPARE_NUMBER_TYPE_BOX = "1";
    //对账数量比较-TON吨
    public static final String BALANCE_COMPARE_NUMBER_TYPE_TON = "2";
    //对账数量比较-最小单位
    public static final String BALANCE_COMPARE_NUMBER_TYPE_MIN_UNIT = "3";
    //对账数量比较-账单单位
    public static final String BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT = "4";
    //对账数量比较-外包装单位
    public static final String BALANCE_COMPARE_NUMBER_TYPE_PACK_UNIT = "5";
    //对账类型-直挂直对
    public static final String BALANCE_ACCOUNT_TYPE_2 = "2";

    //对账金额比较-折前未税金额
    public static final String BALANCE_COMPARE_AMOUNT_TYPE_PBDET = "1";
    //对账金额比较-折前含税金额
    public static final String BALANCE_COMPARE_AMOUNT_TYPE_PBD = "2";
    //对账金额比较-折后未税金额
    public static final String BALANCE_COMPARE_AMOUNT_TYPE_PADET = "3";
    //对账金额比较-折后含税金额
    public static final String BALANCE_COMPARE_AMOUNT_TYPE_PAD = "4";
    //是收票容差类型
    public static final int TICKET_TOLERANCE_TRUE = 1;
    public static final int TICKET_TOLERANCE_FALSE = 0;

    //收票容差类型-折前未税金额
    public static final String TICKET_TOLERANCE_TYPE_PBDET = "1";
    //收票容差类型-折前含税金额
    public static final String TICKET_TOLERANCE_TYPE_PBD = "2";
    //收票容差类型-折后未税金额
    public static final String TICKET_TOLERANCE_TYPE_PADET = "3";
    //收票容差类型-折后含税金额
    public static final String TICKET_TOLERANCE_TYPE_PAD = "4";
    //开票方式-直接开票（字典 ar_ar01_invoice_method）
    public static final String INVOICE_METHOD_01 = "01";
    //开票方式-对账开票
    public static final String INVOICE_METHOD_02 = "02";
    //开票方式-贸易勾选
    public static final String INVOICE_METHOD_03 = "03";
    //开票方式-企业开票
    public static final String INVOICE_METHOD_04 = "04";

    /**
     * 开票方式为直接开票 / 贸易勾选 / 企业开票时，对账信息来源、账单时间、交票时间、是否显示折扣行等结算对账区块可不填。
     * <p>字典 {@code ar_ar01_invoice_method}，对应 {@link #INVOICE_METHOD_01}、{@link #INVOICE_METHOD_03}、{@link #INVOICE_METHOD_04}。</p>
     */
    public static boolean isInvoiceMethodExemptFromSettlementBalanceFields(String invoiceMethod) {
        String code = normalizeInvoiceMethodCode(invoiceMethod);
        return INVOICE_METHOD_01.equals(code) || INVOICE_METHOD_03.equals(code) || INVOICE_METHOD_04.equals(code);
    }

    /**
     * 与导入/接口侧补零规则对齐：单字符数字补为两位（例如 {@code 1} -> {@code 01}）。
     */
    public static String normalizeInvoiceMethodCode(String invoiceMethod) {
        if (StringUtils.isBlank(invoiceMethod)) {
            return invoiceMethod;
        }
        String trimmed = invoiceMethod.trim();
        if (trimmed.length() == 1 && Character.isDigit(trimmed.charAt(0))) {
            return "0" + trimmed;
        }
        return trimmed;
    }

    //收票容差维度-按对账批次
    public static final String TICKET_TOLERANCE_CONDITION_BATCH = "1";
    //收票容差维度-按税率
    public static final String TICKET_TOLERANCE_CONDITION_TAX = "2";
    //收票容差维度-按采购订单号
    public static final String TICKET_TOLERANCE_CONDITION_PO = "3";

    //共享中心公司代码
    public static final String FSSC_BUKRS = "WX";
    //业务员
    public static final String SALES_MAN = "salesMan";
    //员工域账号
    public static final String EMPAD_ID = "empAdId";
    //过滤标记，包含
    public static final String FILTER_TYPE_INCLUDE = "include";

    //不在配置的主数据范围内
    public static final String NOT_IN_CFG_DATA = "notInCfgData";
    //不能为空
    public static final String CAN_NOT_EMPTY = "canNotEmpty";
    //未查询到数据
    public static final String NOT_FOUND = "notFound";
    public static final String NOT_EXISTS = "notExits";
    public static final String EXIST_BATCH = "existBatch";
    /**
     * 返回消息code：重新加载数据
     */
    public static final String RULE_CODE_RE_GET_DATA = "reGetData";
    //格式不正确
    public static final String INCORRECT_FORMAT = "incorrectFormat";
    //导入数据异常
    public static final String IMPORT_EXCEL_EXCETIPON = "importExcelException";
    //导入数据成功
    public static final String IMPORT_EXCEL_SUCCESS = "importExcelSuccess";
    //导入客户结算规则成功
    public static final String IMPORT_RULE_SUCCESS = "importRuleSuccess";
    //已存在数据
    public static final String EXIST_DATA = "rule.exist.data";

    //业务单号
    public static final String BUSINESS_ID = "businessId";
    //基本信息
    public static final String BASIS_INFO = "basisInfo";
    //联系人信息
    public static final String CONTACTS_INFO = "contactsInfo";
    //联系人电话
    public static final String CONTACTS_PHONE = "contactsPhone";
    //开票规则信息
    public static final String INVOICE_RULE_INFO = "invoiceRuleInfo";
    public static final String CAM_INFO = "camInfo";
    //数据用途,数据用途，询证人5，税票接收人，1
    public static final String DATA_USAGE_TAX = "1";
    public static final String DATA_USAGE_INQUIRER = "2";
    //基本联系人
    public static final String BASIC_CONTACTS = "1";
    //非基本联系人
    public static final String BASIC_CONTACTS_NO = "2";
    //智能对账系统配置
    public static final String ACRC_RULE = "acrcRule";
    //未维护有效数据
    public static final String NO_VALID_DATA = "noValidData";
    //一次导入数据，销售组织，事业部，客户，结算单号，批次号，需要相同。
    public static final String CUST_DATA_UPLOAD_DIFF_BUS_KEY = "custDataUploadDiffBusKey";
    //数据必填描述
    public static final String CUST_DATE_REQUIRED = "custDateRequired";
    public static final String CUST_DATE_REQUIRED_CHECK = "custDateRequiredCheck";
    //必填标记
    public static final String REQUIRED_FLAG = "1";
    //sheet页名称(客户数据上传模板)
    public static final String CUST_DATA_SHEET_NAME = "sheet1";
    //示例
    public static final String EXAMPLE = "例：";
    //上传数据行项目限制
    public static final String ACCT_LIMIT_SIZE = "acrc.acct_limit_size";
    // 业务员限制只能维护一个
    public static final String ACRC_LIMIT_SALESMAN_SIZE = "acrc.limit_salesman_size";
    //一次上传数据最多{0}行项目
    public static final String CUST_DATA_ACCT_LIMIT_SIZE = "custDataAcctLimitSize";
    //客户数据上传与对账规则字段映射关系-收退货结算单
    public static final String ACRC_RULE_ACCT_MAP = "acrc_rule_acct_map";
    //客户数据上传与对账规则字段映射关系-折让费用
    public static final String ACRC_RULE_ACCT_MAP_DF = "acrc_rule_acct_map_df";
    //对账批次号
    public static final String BATCH_NO = "batchNo";
    //对账批次号：{0}已提交金税开票，不能加入指定批次号
    public static final String CAN_NOT_JOIN_BATCH = "canNotJoinBatch";
    // 修改内容
    public static final String MODIFY_CONTENT = "modifyContent";
    //创建人
    public static final String INT_PORTAL = "INT-PORTAL";

    /**
     * Description: PGI日期 当天：1
     */
    public static final String ACRC_RULE_PGI_DATE_CURRENT = "1";

    /**
     * Description: PGI日期 上月末：2
     */
    public static final String ACRC_RULE_PGI_DATE_LDLM = "2";

    //导出excel第一个sheet页名字
    public static final String EXPORT_EXCEL_SHEET_NAME = "对账规则";
    //CCP3上线标识
    public static final String CCP3_LIVE = "X";
    //触发任务
    public static final String TRIGGER_PROCESS_TASK = "01";
    //不触发任务
    public static final String TRIGGER_PROCESS_NO_TASK = "02";
    //触发通知
    public static final String TRIGGER_PROCESS_NOTICE = "03";
    /*SAP触发回款清账流程*/
    public static final String SAP_TRIGGER_PROCESS = "X";

    public static final String REFER_RULE_DATA_SEARCH = "referRuleDataSearch";
    //该对账批次号属于无效批次，请修改！
    public static final String BATCH_NO_NOT_EXIST = "batchNoNotExist";
    //该对账批次号对应的客户信息（销售组织、事业部、客户号）与上传模板不一致，请修改！
    public static final String BATCH_NO_NOT_MATCH = "batchNoNotMatch";
    //物料号{0}在物料主数据中不存在，请确认！
    public static final String MRTL_INVALID = "mrtlInvalid";
    //上传数据与对账批次的结算单号不一致
    public static final String BATCH_NO_NOT_MATCH_SETTLEMENT_NO = "batchNoNotMatchSettlementNo";
    //是否开票前对账-是
    public static final String KPDZ_YES = "01";
    //是否开票前对账-否
    public static final String KPDZ_NO = "02";
    //逗号分隔
    public static final String DELIMITER = ",";
    //分号分隔
    public static final String SEMICOLON = ";";
    //&分隔
    public static final String SPECIAL_DELIMITER = "&";
    //冒号分隔
    public static final String SPECIAL_COLON = ":";
    //用短横线分隔
    public static final String SPECIAL_SHORT_LINE = "-";
    //中文顿号
    public static final String CAESURA_CN = "、";
    //中文逗号
    public static final String DELIMITER_CN = "，";
    //中文分号
    public static final String SEMICOLON_CN = "；";
    //编码和描述分隔符
    public static final String SPLIT_DELIMITER = "-";
    public static final String SYN_CUST_RULE_TO_SAP_MAX_SIZE = "synCustRuleToSapMaxSize";
    public static final String RULE_START_PROC = "start";
    public static final String RULE_SAVE_PROC = "save";
    public static final String RULE_UPDATE_DATA = "update";
    public static final String RULE_IMPORT_DATA = "importData";
    public static final int FIRST_SHEET = 1;
    public static final int CUSTOMER_LENGTH = 10;
    public static final String REQUIRED = "必填";
    public static final String COMMON_YES = "1";
    public static final int MAX_DAY = 31;
    public static final int MAX_TIME = 23;
    public static final int MAX_WEEK = 7;

    /*导入数据常量*/
    /**
     * 对账信息来源-1直连-商联推送
     */
    public static final String IMPORT_BALANCE_ACCOUNT_SOURCE_1 = "1";
    /**
     * 对账信息来源-2直连-双方直连
     */
    public static final String IMPORT_BALANCE_ACCOUNT_SOURCE_2 = "2";
    /**
     * 对账信息来源-3非直连-网站
     */
    public static final String IMPORT_BALANCE_ACCOUNT_SOURCE_3 = "3";
    /**
     * 对账信息来源-4非直连-邮件
     */
    public static final String IMPORT_BALANCE_ACCOUNT_SOURCE_4 = "4";
    /**
     * 对账信息来源-5非直连-其他
     */
    public static final String IMPORT_BALANCE_ACCOUNT_SOURCE_5 = "5";

    public static final String IMPORT_NEED_TICKET_RECORDING_2 = "2";

    // 客户结算规则报表tab页类型
    /**
     * 客户结算规则报表tab页类型：全部
     */
    public static final String RPT_DATA_TYPE_ALL = "all";
    /**
     * 客户结算规则报表tab页类型：联系人
     */
    public static final String RPT_DATA_TYPE_CONTACTS = "contacts";
    /**
     * 客户结算规则报表tab页类型：对账
     */
    public static final String RPT_DATA_TYPE_ACCOUNT = "account";
    /**
     * 客户结算规则报表tab页类型：开票
     */
    public static final String RPT_DATA_TYPE_INVOICE = "invoice";
    /**
     * 客户结算规则报表tab页类型：清账
     */
    public static final String RPT_DATA_TYPE_CA = "ca";

    /**
     * 客户结算规则报表tab页类型：联系人
     */
    public static final String RPT_DATA_TYPE_CONTACTS_TXT = "联系人信息";
    /**
     * 客户结算规则报表tab页类型：对账
     */
    public static final String RPT_DATA_TYPE_ACCOUNT_TXT = "对账";
    /**
     * 客户结算规则报表tab页类型：开票
     */
    public static final String RPT_DATA_TYPE_INVOICE_TXT = "开票";
    /**
     * 客户结算规则报表tab页类型：清账
     */
    public static final String RPT_DATA_TYPE_CA_TXT = "清账";
    /**
     * REDIS中上传模板KEY
     */
    public static final String REDIS_TEMPLATE_URL_KEY = "customer_rules_upload_template";
    /**
     * 对账规则日期：每天
     */
    public static final List<String> RULE_TIME_EVERY_DAY = List.of("1", "2", "3", "4", "5",
            "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20",
            "21", "22", "23", "24", "25", "26", "27", "28", "29", "30", "31");
    /**
     * 对账规则日期：每周
     */
    public static final List<String> RULE_TIME_EVERY_WEEK = List.of("1", "2", "3", "4", "5", "6", "7");
    /**
     * 对账规则时间：每小时
     */
    public static final List<String> RULE_TIME_EVERY_HOUR = List.of("0", "1", "2", "3", "4", "5",
            "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20",
            "21", "22", "23");
    /**
     * 对账规则日期：每月双数日
     */
    public static final List<String> RULE_TIME_EVEN_DAY = List.of("2", "4", "6", "8", "10", "12",
            "14", "16", "18", "20", "22", "24", "26", "28", "30");
    /**
     * 对账规则日期：每月单数日
     */
    public static final List<String> RULE_TIME_SINGULAR_DAY = List.of("1", "3", "5",
            "7", "9", "11", "13", "15", "17", "19", "21", "23", "25", "27", "29", "31");

    /**
     * 是否修改票面MDTXT，值均为01-是
     */
    public static final String MDTXT_YES = "01";

    /**
     * 对账规则key字段：销售组织编码
     */
    public static final String RULE_KEY_FIELD_SALES_ORG = "salesOrg";
    /**
     * 对账规则key字段：事业部
     */
    public static final String RULE_KEY_FIELD_BU = "bu";
    /**
     * 对账规则key字段：客户编码
     */
    public static final String RULE_KEY_FIELD_CUSTOMER = "customer";

    /**
     * 对账规则key字段：信贷范围
     */
    public static final String RULE_KEY_FIELD_KKBER = "kkber";

    /**
     * 客户结算规则报表导出方式：standard-标准导出
     */
    public static final String REPORT_EXPORT_TYPE_STANDARD = "standard";

    /**
     * 客户结算规则报表导出方式：byCode-按代码导出
     */
    public static final String REPORT_EXPORT_TYPE_CODE = "byCode";

    /**
     * 连接符前缀：天-d:
     */
    public static final String PREFIX_CONNECTOR_DAY = "d:";

    /**
     * 连接符前缀：周-w:
     */
    public static final String PREFIX_CONNECTOR_WEEK = "w:";

    /**
     * 连接符前缀：双周-dw:
     */
    public static final String PREFIX_CONNECTOR_EVEN_WEEK = "dw:";

    /**
     * 连接符前缀：小时-t:
     */
    public static final String PREFIX_CONNECTOR_HOUR = "t:";

    /**
     * 全天24小时
     */
    public static final String WHOLE_DAY_HOUR = "t:0-23";

    /**
     * 客户数据上传读取Excel起始行
     */
    public static final int CUST_DATA_EXCEL_START_ROW = 1;

    private AcrcRuleConstant() {
    }
}
