package cn.wilmar.acrc.constant;

import java.math.BigDecimal;

/**
 * @Description: 价差常量类
 * @Author: xinpu
 * @Date: 2024-01-23 15:17
 * @Version: v1.0
 **/
public class SpreadConstant {
    private SpreadConstant() {

    }

    /**
     * 配置通配符
     */
    public static final String CFG_WILMAR = "*";

    /**
     * 是否前置流程文本：1.0-非前置
     */
    public static final String STR_NO_ADVANCE = "1.0";

    /**
     * 是否前置流程文本：2.0-前置
     */
    public static final String STR_ADVANCE = "2.0";

    /**
     * SAP的是字符
     */
    public static final String SAP_STR_TRUE = "X";

    /**
     * 流程类型编码
     */
    public static final String PROC_TYPE = "AR04";

    /**
     * 流程类型描述
     */
    public static final String PROC_TYPE_TXT = "价差流程";

    /**
     * 业务类型编码
     */
    public static final String BUSINESS_TYPE_ADVANCE = "AR0401";

    /**
     * 业务类型描述
     */
    public static final String BUSINESS_TYPE_ADVANCE_TXT = "前置";

    /**
     * 业务类型编码
     */
    public static final String BUSINESS_TYPE_NORMAL = "AR0402";

    /**
     * 业务类型描述
     */
    public static final String BUSINESS_TYPE_NORMAL_TXT = "非前置";

    /**
     * 前置流程标识：0-非前置流程，1-前置流程
     */
    public static final int ADVANCE_FLAG = 1;

    /**贷项标识60：差异金额负数，贷项*/
    public static final String LOAN_60 = "60";

    /**借项标识61：差异金额正数，借项*/
    public static final String LOAN_61 = "61";

    /**厂编类型-贸易*/
    public static final String CSTYPE_02 = "X";

    /**尾差标记：尾差*/
    public static final int YES_TAIL = 1;

    /**尾差标记：非尾差*/
    public static final int NOT_TAIL = 0;

    /**是否强制价策：强制关联*/
    public static final int YES_RPPI = 1;

    /**是否强制价策：不强制关联*/
    public static final int NOT_RPPI = 0;

    /**回写对账平台标记：1-已回写，0-未回写*/
    public static final int WRITE_BACK_BATCH_FLAG = 1;

    /**回写对账批次标识：0-不回写,1-准备回写，2-已回写,3-回写失败*/
    public static final int BACK_BATCH_FLAG_NO = 0;
    public static final int BACK_BATCH_FLAG_PREPARE = 1;
    public static final int BACK_BATCH_FLAG_YES = 2;
    public static final int BACK_BATCH_FLAG_FAILED = 3;

    /**物料中类：挂面*/
    public static final String MRTL_MIDDLE_CLASS_10003 = "10003";

    // 尾差3个比较金额默认值
    /**非贸易挂面尾差金额*/
    public static final BigDecimal NON_TRADE_GM_AMOUNT = BigDecimal.valueOf(0.24);
    /**非贸易非挂面尾差金额*/
    public static final BigDecimal NON_TRADE_AMOUNT = BigDecimal.valueOf(0.21);
    /**贸易尾差金额*/
    public static final BigDecimal TRADE_AMOUNT = BigDecimal.valueOf(0.12);
    /**家乐氏销售组织*/
    public static final String VKORG_YJSO = "YJSO";
    /**借贷项保留金额*/
    public static final BigDecimal LOAD_RETENTION_AMOUNT = BigDecimal.valueOf(0.01);
    /**差异承担方：我司承担*/
    public static final String BEARER_OUR = "our";
    /** 差异承担方：客户承担-不改结算（我方为准） */
    public static final String BEARER_CUSTOM_NOT_MODIFY = "custom_not_modify";
    /** 差异承担方：客户承担-修改结算 */
    public static final String BEARER_CUSTOM_MODIFY = "custom_modify";
    /** 差异承担方：客户承担-重出结算 */
    public static final String BEARER_CUSTOM_RESETTLEMENT = "custom_resettlement";
    /**差异原因：我司做单有误*/
    public static final String DIFF_REASON_OUR_ORDER_ERROR = "our_order_error";
    public static final String DIFF_REASON_OUR_ORDER_ERROR_TXT = "我司做单有误";
    /**差异原因：特价时间差*/
    public static final String DIFF_REASON_SPECIAL_OFFER_TIME_DIFF = "special_offer_time_difference";
    /**差异原因：退货差异*/
    public static final String DIFF_REASON_RETURN_DIFF = "return_discrepancy";
    /**差异原因：真实错扣*/
    public static final String DIFF_REASON_REAL_ERROR = "real_error_deduction";
    /**差异原因：卖场价格错误*/
    public static final String DIFF_REASON_STORE_PRICE_ERROR = "store_price_error";
    public static final String DIFF_REASON_STORE_PRICE_ERROR_TXT = "卖场价格错误";
    /**差异原因：结算尾差*/
    public static final String DIFF_REASON_SETTLEMENT_TAIL = "settlement_tail";
    public static final String DIFF_REASON_SETTLEMENT_TAIL_TXT = "结算尾差";
    /**差异原因：客诉*/
    public static final String DIFF_REASON_CUSTOM_COMPLAINT = "custom_complaint";
    public static final String DIFF_REASON_CUSTOM_COMPLAINT_TXT = "客诉";
    /**默认借贷项订单原因-发票折扣不显示*/
    public static final String ORDER_TYPE_013 = "013";
    public static final String ORDER_TYPE_013_TXT = "借贷项改价-发票折扣不显示";
    /**默认借贷项订单原因-发票折扣显示*/
    public static final String ORDER_TYPE_019 = "019";
    public static final String ORDER_TYPE_019_TXT = "借贷项改价-发票折扣显示";
    /**业务原因：因结算单位不同或保留小数位数不同产生的开票金额尾差-发票折扣不显示*/
    public static final String BUSI_REASON_YW0039 = "YW0039";
    public static final String BUSI_REASON_YW0039_TXT = "因结算单位不同或保留小数位数不同产生的开票金额尾差-发票折扣不显示";
    /**业务原因：因结算单位不同或保留小数位数不同产生的开票金额尾差-发票折扣显示*/
    public static final String BUSI_REASON_YW0075 = "YW0075";
    public static final String BUSI_REASON_YW0075_TXT = "因结算单位不同或保留小数位数不同产生的开票金额尾差-发票折扣显示";

    /**差异类型：单价差超20%数据*/
    public static final String PROC_TYPE_DIFF_PRICE_20 = "diffPrice20";

    public static final BigDecimal DIFF_PRICE_20 = new BigDecimal("20");

    /**差异类型：错扣*/
    public static final String PROC_TYPE_CK = "ck";

    /**差异类型：异常数据*/
    public static final String PROC_TYPE_EXCEPTION = "exception";

    /**差异类型：异常数据*/
    public static final String DISABLED_FIELD_BEARER = "bearer";

    /**差异类型：异常数据*/
    public static final String DISABLED_FIELD_BUSI_REASON = "busiReason";

    /**尾差配置：贸易类型-正常*/
    public static final String CFG_TAIL_MYDD_01 = "01";

    /**尾差配置：贸易类型-贸易*/
    public static final String CFG_TAIL_MYDD_02 = "02";

    /**价策数据：未删除标记*/
    public static final int RPPI_NO_DELETE_FLAG = 0;
    /**价策数据：删除标记*/
    public static final int RPPI_DELETE_FLAG = 1;
    /**开票状态：已开票*/
    public static final String INVOICE_STATE_OK = "C";
    /**厂编类型：01-正常厂编*/
    public static final String CS_TYPE_01 = "01";
    /**厂编类型：02-贸易厂编*/
    public static final String CS_TYPE_02 = "02";
}