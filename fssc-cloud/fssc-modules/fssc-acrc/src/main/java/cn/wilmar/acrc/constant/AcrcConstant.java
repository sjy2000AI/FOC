package cn.wilmar.acrc.constant;

import java.math.RoundingMode;

/**
 * @Project: fssc
 * @Package: cn.wilmar.acrc.util
 * @ClassName: AcrcConstant
 * @Description: 对账相关的
 * @Author: guofeng5
 * @CreateAt: 2023-12-28 9:37
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2023-12-28 9:37
 * @Comments: 对账平台常量信息
 * @version: V1.0
 */
public class AcrcConstant {

    //表单操作类型-保存
    public static final String OP_TYPE_SAVE = "SAVE";
    //表单操作类型-提交
    public static final String OP_TYPE_SUBMIT = "SUBMIT";
    //表单操作类型-删除
    public static final String OP_TYPE_DELE = "DELE";
    //表单操作类型-展示
    public static final String OP_TYPE_SHOW = "SHOW";
    //表单操作类型-新增
    public static final String OP_TYPE_ADD = "ADD";
    /**
     * Description: 对账数据页签来源：已匹配。
     */
    public static final String ACCT_DATA_SOURCE_MATCHED = "M";

    // 对账数据页签来源
    /**
     * Description: 对账数据页签来源：未匹配。
     */
    public static final String ACCT_DATA_SOURCE_UNMATCH = "U";
    /**
     * Description: 对账数据页签来源：已取消。
     */
    public static final String ACCT_DATA_SOURCE_CANCEL = "C";
    /**
     * Description: 对账数据页签来源：已删除。
     */
    public static final String ACCT_DATA_SOURCE_DELETED = "D";
    /**
     * Description: 客户数据类型:SETTLEMENT-收退货结算单
     */
    public static final String CUST_DATA_TBTYPE_ST = "SETTLEMENT";
    /**
     * Description: 客户数据类型:DISCOUNTFEE-折让费用
     */
    public static final String CUST_DATA_TBTYPE_DF = "DISCOUNTFEE";
    /**
     * Description: 客户数据返回消息类型:000000-成功
     */
    public static final String CUST_DATA_MSG_TYPE_SUCCESS = "000000";
    /**
     * Description: 客户数据返回消息类型:111111-失败
     */
    public static final String CUST_DATA_MSG_TYPE_FAILED = "111111";
    /**
     * Description: 对账平台数据类型：SAP数据。
     */
    public static final String ACCT_DATA_TYPE_SAP = "S";

    // 对账平台数据类型
    /**
     * Description: 对账平台数据类型：卖场数据。
     */
    public static final String ACCT_DATA_TYPE_MARKET = "M";
    /**
     * Description: 对账平台数据类型：所有数据。
     */
    public static final String ACCT_DATA_TYPE_ALL = "ALL";
    /**
     * Description: 对账平台数据类型：已匹配SAP明细数据。
     */
    public static final String ACCT_DATA_TYPE_MD_SAP = "SAPDTL";
    /**
     * Description: 对账平台数据类型：已匹配卖场明细数据。
     */
    public static final String ACCT_DATA_TYPE_MD_MARKET = "MKTDTL";
    /**
     * Description: 客户数据类型：收退货结算单
     */
    public static final String CUST_DATA_TYPE_SETTLEMENT = "S";
    /**
     * Description: 客户数据类型：折让费用
     */
    public static final String CUST_DATA_TYPE_DISCOUNT = "Z";
    /**
     * Description: 连接符：&
     */
    public static final String STR_CONNECTOR = "&";
    /**
     * Description: 空字符串：""
     */
    public static final String EMPTY_STRING = "";
    /**
     * Description: 日期格式：yyyy-MM-dd HH:mm:ss
     */
    public static final String DATE_FORMAT_ALL1 = "yyyy-MM-dd HH:mm:ss";
    /**
     * Description: 日期格式：yyyyMMdd HH:mm:ss
     */
    public static final String DATE_FORMAT_ALL2 = "yyyyMMdd HH:mm:ss";
    /**
     * Description: 日期格式：yyyyMMddHHmmss
     */
    public static final String DATE_FORMAT_ALL3 = "yyyyMMddHHmmss";
    /**
     * Description: 日期格式：yyyy-MM-dd
     */
    public static final String DATE_FORMAT_PART1 = "yyyy-MM-dd";
    /**
     * Description: 日期格式：yyyyMMdd
     */
    public static final String DATE_FORMAT_PART2 = "yyyyMMdd";
    /**
     * Description: 日期格式：yyyy-M-d
     */
    public static final String DATE_FORMAT_PART3 = "yyyy-M-d";
    /**
     * Description: 日期格式：yyyy-MM
     */
    public static final String DATE_FORMAT_PART4 = "yyyy-MM";
    /**
     * Description: 日期格式：dd
     */
    public static final String DATE_FORMAT_PART5 = "dd";
    /**
     * Description: 日期格式：dd
     */
    public static final String DATE_FORMAT_PART6 = "HHmmssSSS";
    /**
     * Description: 销售订单价格过滤条件：PRYX
     */
    public static final String ZPRYX_FILTER = "PRYX";
    /**
     * Description: 销售订单税率过滤条件：MWSI
     */
    public static final String TAX_FILTER = "MWSI";
    /**
     * Description: 抬头文本过滤条件：YBZH
     */
    public static final String HEAD_TEXT_FILTER = "YBZH";

    /**
     * Description: 抬头备注过滤条件：YDZH
     */
    public static final String HEAD_REMARK_FILTER = "YDZH";
    /**
     * Description: 新采购订单号抬头文本过滤条件：Z010
     */
    public static final String NEW_PO_FILTER = "Z010";
    /**
     * Description: 售达方过滤条件：AG
     */
    public static final String SALES_TO_FILTER = "AG";
    /**
     * Description: 验收单号（收货号）过滤条件：ZACL
     */
    public static final String MR_NO_FILTER = "ZACL";
    /**
     * Description: 送达方过滤条件：WE
     */
    public static final String SEND_TO_FILTER = "WE";
    /**
     * Description: 折扣金额过滤条件：Y605
     */
    public static final String DISC_AMT_Y605_FILTER = "Y605";
    /**
     * Description: 折扣金额过滤条件：K605
     */
    public static final String DISC_AMT_K605_FILTER = "K605";

    /**
     * Description: 送货地址过滤条件：ZW
     */
    public static final String SHIPPING_ADDRESS_FILTER = "ZW";

    /**
     * Description: 折后金额（含税）需要乘-1的发票类型后两位字典码：ar_ar99_neg_num_flag
     */
    public static final String NEG_NUM_FLAG = "ar_ar99_neg_num_flag";
    /**
     * Description: SAP基础数据临时表前缀：TMP_SAP
     */
    public static final String SAP_TMP_TABLE_PREFIX = "TMP_SAP";
    /**
     * Description: 提交/撤销金税开票操作类型-提交：MOD
     */
    public static final String INVOICE_OPERATION_TYPE_MOD = "MOD";
    /**
     * Description: 提交/撤销金税开票操作类型-撤销：DEL
     */
    public static final String INVOICE_OPERATION_TYPE_DEL = "DEL";
    /**
     * Description: 客户数据源系统标识-通威：TWS
     */
    public static final String SOURCE_SYS_ID_TWS = "TWS";
    //是否已提交金税开票:1-是;0-否
    public static final int IS_SUBMIT_Y = 1;
    /**
     * Description:对账平台—系统发票未清状态：1-未处理
     */
    public static final String UNCLEAR_STATUS_UNHANDLE = "1";

    //对账平台—系统发票未清状态
    /**
     * Description:对账平台—系统发票未清状态：1-未处理
     */
    public static final String UNCLEAR_STATUS_UNHANDLE_TXT = "未处理";
    /**
     * Description:对账平台—系统发票未清状态：2-已处理无需对账
     */
    public static final String UNCLEAR_STATUS_HANDLED = "2";
    /**
     * Description:对账平台—系统发票未清状态：2-已处理无需对账
     */
    public static final String UNCLEAR_STATUS_HANDLED_TXT = "已处理无需对账";
    /**
     * Description:对账平台—对账数量比较单位：BOX-箱
     */
    public static final String COMPARE_UNIT_BOX = "BOX";
    /**
     * Description:对账平台—对账数量比较单位：MT-吨
     */
    public static final String COMPARE_UNIT_MT = "MT";

    /**
     * Description:对账平台—对账数量比较单位：KG-千克
     */
    public static final String COMPARE_UNIT_KG = "KG";

    /**
     * Description:对账平台—对账数量比较单位：PACK-外包装单位
     */
    public static final String COMPARE_UNIT_PACK = "PACK";

    /**
     * Description:对账平台—对账数量比较单位：MIN-最小单位
     */
    public static final String COMPARE_UNIT_MIN = "MIN";

    /**
     * Description:对账平台—对账批次功能代码：AR99
     */
    public static final String ACRC_ACCT_FUNC_TYPE = "AR99";
    /**
     * Description:对账平台—对账批次功能代码描述：开票前对账
     */
    public static final String ACRC_ACCT_FUNC_TYPE_TXT = "开票前对账";
    /**
     * Description:对账平台—匹配单号前缀：MN
     */
    public static final String MATCH_NO_PREFIX = "MN";
    /**
     * Description:SAP提单PGI状态：A-尚未完成
     */
    public static final String DELVO_PGI_STATE_UNCOMPLETED = "A";
    /**
     * Description:SAP提单PGI状态：C-已完成
     */
    public static final String DELVO_PGI_STATE_COMPLETED = "C";
    /**
     * Description:SAP系统发票未冲销状态：-1：未冲销
     */
    public static final String SAP_INVOICE_STATE_UNREVOKE = "-1";
    /**
     * Description: 扣点比例过滤条件：Y602
     */
    public static final String DISC_POINT_FILTER_Y602 = "Y602";
    /**
     * Description: 扣点比例过滤条件：K602
     */
    public static final String DISC_POINT_FILTER_K602 = "K602";
    /**
     * Description: 扣点比例过滤条件：Y603
     */
    public static final String DISC_POINT_FILTER_Y603 = "Y603";
    /**
     * Description: 扣点比例过滤条件：K603
     */
    public static final String DISC_POINT_FILTER_K603 = "K603";
    /**
     * 是否前置流程：0-非前置，1-前置
     */
    public static final int ADVANCE_NO_PROCESS = 0;

    // 子流程相关常量
    /**
     * 是否前置流程文本：1.0-非前置
     */
    public static final String ADVANCE_NO_PROCESS_STR = "1.0";
    public static final String PROC_TYPE_NOTIFY_ACCT = "AR02";
    public static final String PROC_TYPE_NOTIFY_ACCT_TXT = "通知对账流程";
    /**
     * 流程类型编码
     */
    public static final String PROC_TYPE_MATCH = "AR03";
    /**
     * 流程类型描述
     */
    public static final String PROC_TYPE_MATCH_TXT = "量差流程";
    /**
     * 业务类型编码-未理货数据跟进
     */
    public static final String BUSINESS_TYPE_UNTALLY = "AR0301";
    /**
     * 业务类型编码-无法匹配数据跟进
     */
    public static final String BUSINESS_TYPE_MATCH = "AR0302";
    /**
     * 业务类型编码-盘盈亏
     */
    public static final String BUSINESS_TYPE_INVENTORY = "AR0303";

    /**
     * 业务类型编码-票折费用流程-前置
     */
    public static final String BUSINESS_TYPE_BILL_PRE = "AR0501";

    /**
     * 业务类型编码-票折费用流程-非前置
     */
    public static final String BUSINESS_TYPE_BILL = "AR0502";

    /**
     * 业务类型描述-未理货数据跟进
     */
    public static final String BUSINESS_TYPE_UNTALLY_TXT = "未理货数据跟进";
    /**
     * 业务类型描述-无法匹配数据跟进
     */
    public static final String BUSINESS_TYPE_MATCH_TXT = "无法匹配数据跟进";
    /**
     * 业务类型描述-盘盈亏
     */
    public static final String BUSINESS_TYPE_INVENTORY_TXT = "盘盈亏";
    /**
     * 是否前置流程：0-非前置，1-前置
     */
    public static final int ADVANCE_PROCESS = 1;
    /**
     * 是否前置流程文本：2.0-前置
     */
    public static final String ADVANCE_PROCESS_STR = "2.0";
    /**
     * 对账规则分隔符
     */
    public static final String BALANCE_RULE_DELIMITER = ",";
    /**
     * 分组号转换正则表达式
     */
    public static final String REGEX_GROUP_ID = "F%07d";
    /**
     * 厂编财年配置月
     */
    public static final String KMIS_CS_MONTH = "kmis_cs_month";
    /**
     * 数据类型：0-我方数据，1-卖方数据
     */
    public static final int DATA_TYPE_SAP = 0;
    /**
     * 数据类型：0-我方数据，1-卖方数据
     */
    public static final int DATA_TYPE_MARKET = 1;
    /**
     * 数据分类（S:我方数据；M:卖场数据）
     */
    public static final String DATA_CATEGORIZE_SAP = "S";
    /**
     * 数据分类（S:我方数据；M:卖场数据）
     */
    public static final String DATA_CATEGORIZE_MARKET = "M";
    /**
     * 对账字段：送达方
     */
    public static final String RULE_SEND_TO = "sendTo";

    // 对账规则对账字段常量：送达方， 客户采购订单号，客户验收单号，我司销售订单号，我司提单号，条码号，商品编码，物料号
    /**
     * 对账字段：采购订单
     */
    public static final String RULE_PO_NO = "poNo";

    /**
     * 送达方采购订单号
     */
    public static final String RECIPIENT_PO = "recipientPo";
    /**
     * 对账字段：验收单号=收货单号
     */
    public static final String RULE_MR_NO = "mrNo";
    /**
     * 对账字段：销售订单号
     */
    public static final String RULE_SALES_ORDER = "salesOrder";
    /**
     * 对账字段：提单号
     */
    public static final String RULE_BOL_NO = "bolNo";
    /**
     * 对账字段：条码号
     */
    public static final String RULE_BAR_CODE = "barCode";
    /**
     * 对账字段：商品编码
     */
    public static final String RULE_GOODS = "goods";
    /**
     * 对账字段：物料
     */
    public static final String RULE_MRTL = "mrtl";
    /**
     * 对账字段：PGI日期
     */
    public static final String RULE_PGI_DATE = "pgiDate";
    /**
     * 对账金额类型：折前含税
     */
    public static final String BALANCE_AMOUNT_TYPE_01 = "priceBefDisc";
    /**
     * 对账金额类型：折前未税
     */
    public static final String BALANCE_AMOUNT_TYPE_02 = "priceBefDiscExtax";
    /**
     * 对账金额类型：折后含税
     */
    public static final String BALANCE_AMOUNT_TYPE_03 = "priceAftDisc";
    /**
     * 对账金额类型：折后未税
     */
    public static final String BALANCE_AMOUNT_TYPE_04 = "priceAftDiscExtax";
    /**
     * 金额小数位数
     */
    public static final int AMOUNT_SCALE = 2;
    /**
     * 金额舍入模式
     */
    public static final RoundingMode AMOUNT_ROUNDING_MODE = RoundingMode.HALF_UP;
    /**
     * 流程类型编码
     */
    public static final String PROC_TYPE = "AR03";
    /**
     * 流程类型描述
     */
    public static final String PROC_TYPE_TXT = "量差流程";
    /**
     * 业务类型编码
     */
    public static final String BUSINESS_TYPE = "AR020302";
    /**
     * 业务类型描述
     */
    public static final String BUSINESS_TYPE_TXT = "无法匹配数据跟进";
    /**
     * 数据分类（S:我方数据；M:卖场数据）
     */
    public static final String DATA_CATG_SAP = "S";
    /**
     * 数据分类（S:我方数据；M:卖场数据）
     */
    public static final String DATA_CATG_MARKET = "M";
    /**
     * 匹配类型：0-自动匹配，1-手工匹配
     */
    public static final int MATCH_TYPE_SYS = 0;
    /**
     * 匹配类型：0-自动匹配，1-手工匹配
     */
    public static final int MATCH_TYPE_HAND = 1;
    /**
     * 冻结标识：0-正常，1-冻结
     */
    public static final int FREEZE_FLAG_NORMAL = 0;
    /**
     * 冻结标识：0-正常，1-冻结
     */
    public static final int FREEZE_FLAG_FREEZED = 1;
    /**
     * 对账字段描述：送达方
     */
    public static final String DESC_RULE_SEND_TO = "送达方";


    // 对账规则对账字段常量：送达方， 客户采购订单号，客户验收单号，我司销售订单号，我司提单号，条码号，商品编码，物料号
    /**
     * 对账字段描述：客户采购订单号
     */
    public static final String DESC_RULE_PO_NO = "采购订单";
    /**
     * 对账字段描述：验收单号=收货单号
     */
    public static final String DESC_RULE_MR_NO = "验收单";
    /**
     * 对账字段描述：销售订单号
     */
    public static final String DESC_RULE_SALES_ORDER = "销售订单号";
    /**
     * 对账字段描述：提单号
     */
    public static final String DESC_RULE_BOL_NO = "提单号";
    /**
     * 对账字段描述：条码号
     */
    public static final String DESC_RULE_BAR_CODE = "条码号";
    /**
     * 对账字段描述：商品编码
     */
    public static final String DESC_RULE_GOODS = "商品编码";
    /**
     * 对账字段描述：物料
     */
    public static final String DESC_RULE_MRTL = "物料";
    /**
     * 工厂调整单提单类型后缀
     */
    public static final String ZDF_DELVO_SUFFIX_PLANT = "32";
    /**
     * 营销公司调整单提单类型后缀
     */
    public static final String ZDF_DELVO_SUFFIX_COMPANY = "33";

    /**
     * 调整单提单类型后缀
     */
    public static final String ZDF_DELVO_SO_TYPE_SUFFIX = "31";

    /**
     * 超量发货订单类型后缀
     */
    public static final String OVER_DELIVERY_SO_TYPE_SUFFIX = "21";

    /**
     * 公司类型：0-工厂
     */
    public static final int COMPANY_TYPE_PLANT = 0;
    /**
     * 公司类型：1-营销公司
     */
    public static final int COMPANY_TYPE_COMPANY = 1;
    /**
     * 退货提单类型后缀
     */
    public static final String SALES_RETURN_DELVO_SUFFIX = "30";
    /**
     * 对账批次操作锁：尝试获取锁的最长等待时间
     */
    public static final long LOCK_WAIT_TIME = 1L;
    /**
     * 对账批次操作锁：锁的有效期或持有锁的时间限制
     */
    public static final long LOCK_LEASE_TIME = 300L;
    /**
     * 无法匹配流程前端锁：锁的有效期或持有锁的时间限制：4小时
     */
    public static final long LOCK_WEB_KEY_LEASE_TIME = 14400L;
    /**
     * 分布式锁前缀：WEB-前端
     */
    public static final String LOCK_PREFIX_WEB = "WEB:";
    /**
     * 分布式锁前缀：JOB
     */
    public static final String LOCK_PREFIX_JOB = "JOB:";
    /**
     * 匹配单号转换正则表达式
     */
    public static final String REGEX_MATCH_NO = "MN%012d";
    /**
     * 对账批次存在价差借贷项后允许的容差
     */
    public static final String PRICE_LOAN_TOLERANCE = "acrc.price.loan.tolerance";
    /**
     * 日志操作记录：自动对账job
     */
    public static final String LOG_OP_TYPE_AUTO_ACCT_JOB = "AUTO_ACCT_JOB";
    /**
     * 日志操作记录：生成对账批次
     */
    public static final String LOG_OP_TYPE_GEN_BATCH = "GEN_BATCH";
    /**
     * 日志操作记录：提交开票
     */
    public static final String LOG_OP_TYPE_SUBMIT_INVOICE = "SUBMIT_INVOICE";
    /**
     * 日志操作记录：撤销提交开票
     */
    public static final String LOG_OP_TYPE_REVOKE_INVOICE = "REVOKE_INVOICE";
    /**
     * 日志操作记录：更新开票状态
     */
    public static final String LOG_OP_TYPE_UPDATE_INVOICE_STATE = "UPDATE_INVOICE_STATE";
    /**
     * 日志操作记录：更新未清状态
     */
    public static final String LOG_OP_TYPE_UPDATE_UNCLEAR_STATE = "UPDATE_UNCLEAR_STATE";
    /**
     * 日志操作记录：我司数据反向冲销场景
     */
    public static final String LOG_OP_TYPE_WRITE_OFF_SAP = "WRITE_OFF_SAP";
    /**
     * 日志操作记录：客户数据反向冲销场景
     */
    public static final String LOG_OP_TYPE_WRITE_OFF_CUST = "WRITE_OFF_UST";
    /**
     * 日志操作记录：删除对账批次
     */
    public static final String LOG_OP_TYPE_DELE_BATCH = "DELE_BATCH";
    /**
     * 日志操作记录：触发未理货流程
     */
    public static final String LOG_OP_TYPE_PROC_UNTALLY = "UNTALLY";
    /**
     * 日志操作记录：触发量差流程
     */
    public static final String LOG_OP_TYPE_PROC_UNMATCH = "UNMATCH";
    /**
     * 日志操作记录：触发价差流程
     */
    public static final String LOG_OP_TYPE_PROC_PRICE_DIFF = "PRICE_DIFF";
    /**
     * 日志操作记录：触发票折流程
     */
    public static final String LOG_OP_TYPE_PROC_INVOICE_DISC = "INVOICE_DISC";
    /**
     * 日志操作记录：触发通知开票流程
     */
    public static final String LOG_OP_TYPE_PROC_NOTICE_INVOICE = "NOTICE_INVOICE";
    /**
     * 日志操作记录：保存对账记录
     */
    public static final String LOG_OP_TYPE_SAVE_ACCT_RECORD = "SAVE_ACCT_RECORD";
    /**
     * 日志操作记录：删除对账记录
     */
    public static final String LOG_OP_TYPE_DELE_ACCT_RECORD = "DELE_ACCT_RECORD";
    /**
     * 日志操作记录：自动匹配
     */
    public static final String LOG_OP_TYPE_AUTO_MATCH = "AUTO_MATCH";
    /**
     * 日志操作记录：删除草稿
     */
    public static final String LOG_OP_TYPE_DELE_DRAFT = "DELE_DRAFT";
    /**
     * 日志操作记录：作废单据
     */
    public static final String LOG_OP_TYPE_CANCEL_PROC = "CANCEL_PROC";
    /**
     * 日志操作记录：刷新匹配
     */
    public static final String LOG_OP_TYPE_REFRESH_MATCH = "REFRESH_MATCH";
    /**
     * 日志操作记录：刷新我司数据
     */
    public static final String LOG_OP_TYPE_REFRESH_SAP = "REFRESH_SAP";
    /**
     * 日志操作记录：对账批次匹配
     */
    public static final String LOG_OP_TYPE_BATCH_MATCH = "BATCH_MATCH";

    /**
     * 日志操作记录：合并对账
     */
    public static final String LOG_OP_TYPE_MERGE_ACCT = "MERGE_ACCT";

    /**
     * 日志操作记录：检查借贷项信息
     */
    public static final String LOG_OP_TYPE_CHECK_LOAN_DATA = "CHECK_LOAN_DATA";

    /**
     * 借贷项开票类型结尾：贷项
     */
    public static final String INVOICE_TYPE_SUFFIX_CREDIT = "20";
    /**
     * 借贷项开票类型结尾：借项
     */
    public static final String INVOICE_TYPE_SUFFIX_DEBIT = "21";
    /**
     * 传输OA是和否：0-false,1-true
     */
    public static final int OA_TRANSFER_YES = 1;
    /**
     * 传输OA是和否：0-false,1-true
     */
    public static final int OA_TRANSFER_NO = 0;
    /**
     * 公共字段是的数字形式:"1"
     */
    public static final String COMM_YES_NUMBER = "1";
    /**
     * 公共字段否的数字形式:"0"
     */
    public static final String COMM_NO_NUMBER = "0";
    /**
     * 标记删除原因文本：系统自动删除
     */
    public static final String DELE_RESON_TXT_SYS = "客户数据已删除";
    /**
     * 云砺财务基础数据单据类型代码:"01-收货单"
     */
    public static final String XFORCE_FI_DOC_TYPE_GR = "01";
    /**
     * 云砺财务基础数据单据类型代码:"02-退货单"
     */
    public static final String XFORCE_FI_DOC_TYPE_RO = "02";
    /**
     * 云砺财务基础数据单据类型代码:"03-结算单"
     */
    public static final String XFORCE_FI_DOC_TYPE_ST = "03";
    /**
     * 云砺财务基础数据单据类型代码:"04-付款单"
     */
    public static final String XFORCE_FI_DOC_TYPE_PO = "04";
    /**
     * 云砺财务基础数据单据类型代码:"05-费用单"
     */
    public static final String XFORCE_FI_DOC_TYPE_EP = "05";
    /**
     * Description: 反斜杠：/
     */
    public static final String STR_BACKSLASH = "/";
    /**
     * Description: 空格
     */
    public static final String STR_BLANK_SPACE = " ";
    /**
     * Description: 云砺连接符：#
     */
    public static final String XFORCE_STR_CONNECTOR = "#";
    /**
     * Description: 未理货提单类型后2位：02
     */
    public static final String UNTALLY_DELVO_SUFFIX = "02";
    /**
     * 退货销售订单类型后缀
     */
    public static final String SALES_RETURN_SO_SUFFIX = "30";
    /**
     * Description: 我司数据-数据类型标识：TZ-调整提单
     */
    public static final String DATA_TYPE_FLAG_TZ = "TZ";
    /**
     * Description: 我司数据-数据类型标识：TH-有参照的退货单
     */
    public static final String DATA_TYPE_FLAG_TH = "TH";

    /**
     * Description: 我司数据-数据类型标识：OD-超量发货订单 Over-delivery
     */
    public static final String DATA_TYPE_FLAG_OD = "OD";
    /**
     * SAP日期格式
     */
    public static final String SAP_DATE_FORMAT = "yyyyMMdd";
    /**
     * SAP时间格式
     */
    public static final String SAP_TIME_FORMAT = "HH:mm:ss";
    /**
     * Description: 日志消息类型：ERROR
     */
    public static final String MSG_TYPE_ERROR = "ERROR";
    /**
     * Description: 日志消息类型：WARNING
     */
    public static final String MSG_TYPE_WARNING = "WARNING";
    /**
     * Description: 日志消息类型：INFO
     */
    public static final String MSG_TYPE_INFO = "INFO";
    /**
     * Description: 收退货单据类型：实销实补
     */
    public static final String SETTLEMENT_TYPE_ASRC = "实销实补";
    /**
     * Description: 收退货单据类型：收退货
     */
    public static final String SETTLEMENT_TYPE_STH = "收退货";
    /**
     * Description: 收退货单据类型：票折费用
     */
    public static final String SETTLEMENT_TYPE_BILL = "票折费用";
    /**
     * Description: 2.0 查询ACT和CBPA服务接口
     */
    public static final String FSSC2_ACT_CBPA_URL = "fssc2.act.cbpa.url";
    public static final String FSSC2_ACT_DETAIL_URL = "fssc2.act.detail.url";
    /**
     * Description: 客户数据上传模板：Excel名称
     */
    public static final String CUST_DATA_TEMPLATE_EXCEL_NAME = "客户数据上传模板";
    /**
     * Description: 客户数据上传模板：Sheet名称-收退货
     */
    public static final String CUST_DATA_TEMPLATE_SHEET_NAME_ST = "收退货";
    /**
     * Description: 客户数据上传模板：Sheet名称-票折费用
     */
    public static final String CUST_DATA_TEMPLATE_SHEET_NAME_DF = "票折费用";
    /**
     * Description: SAP基础数据条码号前缀：69
     */
    public static final String SAP_BARCODE_PREFIX = "69";
    /**
     * Description: SAP事业部代码：81-消费品事业部
     */
    public static final String SAP_BUSINESS_UNIT_81 = "81";
    /**
     * Description: SAP币种代码代码：CNY-人民币
     */
    public static final String SAP_CURRENCY_RMB = "CNY";

    /**
     * Description: 合并规则表单类型：01-收退货
     */
    public static final String MERGE_RULE_FORM_TYPE_SETTELEMENT = "01";

    /**
     * Description: 合并规则表单类型：02-票折费用
     */
    public static final String MERGE_RULE_FORM_TYPE_DISCOUNT = "02";

    /**
     * Description: 票折合并规则：01-结算单号+单据类型+税率+售达方
     */
    public static final String BILL_DISCOUNT_MERGE_RULE_01 = "01";

    /**
     * Description: 对账明细查询报表未对账客户数据，数据恢复类型 01：生成新的对账批次
     */
    public static final String RPT_RECOVER_TYPE_01 = "01";

    /**
     * Description: 对账明细查询报表未对账客户数据，数据恢复类型 02：加入指定对账批次
     */
    public static final String RPT_RECOVER_TYPE_02 = "02";

    /**
     * Description: 对账明细查询报表未对账客户数据，数据恢复类型 03：暂不生成对账批次
     */
    public static final String RPT_RECOVER_TYPE_03 = "03";

    /**
     * Description: 差异描述编码
     * D01：退货提单XXX、XXX(具体提单号，有多个时用“、”隔开)未开系统票
     * D02：销售提单XXX、XXX(具体提单号，有多个时用“、”隔开)未ZDF
     * D03：标准销售提单XXX、XXX(具体提单号，有多个时用“、”隔开)未开系统票
     * D04：销售数据部分匹配-我司数量比客户数量少X(X为差异数量的绝对值)
     * D05：销售数据部分匹配-我司数量比客户数量多X(X为差异数量的绝对值)
     * D06：退货数据部分匹配-我司数量比客户数量多X(X为差异数量的绝对值)
     * D07：退货数据部分匹配-我司数量比客户数量少X(X为差异数量的绝对值)
     * D08：完全未匹配到我司数据
     * D09：线上盘盈亏进行中
     * D10：分组内存在转换不出对账数量的数据：物料号XXX、XXX（具体物料号，有多个时用“、”隔开）没有物料单位转换系数
     */
    public static final String DIFF_CODE_D01 = "D01";
    public static final String DIFF_CODE_D02 = "D02";
    public static final String DIFF_CODE_D03 = "D03";
    public static final String DIFF_CODE_D04 = "D04";
    public static final String DIFF_CODE_D05 = "D05";
    public static final String DIFF_CODE_D06 = "D06";
    public static final String DIFF_CODE_D07 = "D07";
    public static final String DIFF_CODE_D08 = "D08";
    public static final String DIFF_CODE_D09 = "D09";
    public static final String DIFF_CODE_D10 = "D10";

    /**
     * 开票跟踪报表tab页类型：我司未开票明细表
     */
    public static final String ACRC_BILL_REPORT_TYPE_INVCNG="invcng";
    /**
     * 开票跟踪报表tab页类型：我司未开票明细表汇总
     */
    public static final String ACRC_BILL_REPORT_TYPE_INVCNG_SUM="invcngsum";
    /**
     * 开票跟踪报表tab页类型：客户未对账
     */
    public static final String ACRC_BILL_REPORT_TYPE_ACCT_RECNCL="acctrecncl";
    /**
     * 下划线分隔符
     */
    public static final String DELIMITER_UNDERLINE = "_";

    /** Description: 流程代码:合同条款（计提、调整、冲销）。 */
    public static final String SUB_PROC_CODE_HT02 = "HT02";//合同条款（计提、调整、冲销）

    /** Description: 流程描述:合同条款（计提、调整、冲销）。 */
    public static final String SUB_PROC_DESC_HT02 = "合同条款（计提、调整、冲销）";//合同条款（计提、调整、冲销）

    /** Description: 流程代码:合同条款（计提、调整、冲销）。 */
    public static final String SUB_BUSI_CODE_HT02003 = "HT02003";//合同条款（冲销）

    /** Description: 合同条款（计提、调整、冲销）业务描述:冲销。*/
    public static final String SUB_BUSI_DESC_HT02003 = "冲销";//合同条款（冲销）

    /**
     * 订单类型后缀：借项-61
     */
    public static final String ORDER_TYPE_SUFFIX_DEBIT = "61";

    /**
     * 订单类型后缀：贷项-60
     */
    public static final String ORDER_TYPE_SUFFIX_CREDIT = "60";

    /**
     * 物料管理类型代码：流通型-103401
     */
    public static final String MANAGEMENT_TYPE_CODE_CIRCULATION = "103401";


    /**
     * url类型：待办
     */
    public static final String URL_TYPE_TODO = "TODO";

    /**
     * url类型：已办
     */
    public static final String URL_TYPE_HIS = "HIS";
    
    // 对账批次：已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
    public static final Integer MATCHED_QUANTITY_FLAG_NO = 0;
    public static final Integer MATCHED_QUANTITY_FLAG_YES = 1;
    
    // 单边数据匹配标记，0-否，1-是
    public static final Integer MATCHED_SINGLE_SIDE_FLAG_NO = 0;
    public static final Integer MATCHED_SINGLE_SIDE_FLAG_YES = 1;
    private AcrcConstant() {

    }


}
