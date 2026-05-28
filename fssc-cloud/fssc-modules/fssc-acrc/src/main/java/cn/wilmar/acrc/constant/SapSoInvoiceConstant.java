package cn.wilmar.acrc.constant;

import cn.hutool.core.date.DatePattern;

import java.time.format.DateTimeFormatter;

/**
 * @Description: SAP借贷项和系统发票常量
 * @Author: xinpu
 * @Date: 2024-03-19 10:12
 * @Version: v1.0
 **/
public class SapSoInvoiceConstant {
    private SapSoInvoiceConstant() {
    }
    /**创建销售订单的服务名*/
    public static final String SERVICE_NAME_SO = "CREATE_SO";
    /**创建借贷项的服务名*/
    public static final String SERVICE_NAME_LOANORDER = "CREATE_LOANORDER";
    /**创建系统发票的事件名*/
    public static final String SERVICE_NAME_INVOICE = "createInvoice";
    /**创建销售订单的事件名*/
    public static final String BIZ_EVENT_SO = "CREATE_SO";
    /**创建借贷项的事件名*/
    public static final String BIZ_EVENT_LOANORDER  = "CREATE_LOANORDER";
    /**创建系统发票的事件名*/
    public static final String BIZ_EVENT_INVOICE = "createInvoice";
    /**服务返回的状态码字段*/
    public static final String CALLBACK_STATUS_FIELD = "STATUS";
    /**服务返回的状态码字段*/
    public static final String CALLBACK_RETURN_FIELD = "RETURN";
    /**推送销售订单接收成功*/
    public static final String CALLBACK_STATUS_SO_SUCCESS = "5";
    /**推送借贷项数据接收成功*/
    public static final String CALLBACK_STATUS_SO_LOANORDER = "S";

    /**推送系统发票数据接收成功*/
    public static final String CALLBACK_STATUS_INVOICE_SUCCESS = "S";
    /**唯一标识服务ID*/
    public static final String INTID_SERVICE_NAME = "CCP3";
    /**唯一标识序号规则表达式：6位数字不足补0*/
    public static final String INTID_INDEX_REGEX = "F%06d";
    /**唯一标识序号规则表达式：6位数字不足补0*/
    public static final String SAP_ITM_NUMBER_REGEX = "%06d";
    /**SAP日期文本格式：yyyyMMdd*/
    public static final DateTimeFormatter STR_DATE_FORMATTER = DateTimeFormatter.ofPattern(DatePattern.PURE_DATE_PATTERN);
    /**借贷项-抬头：定金条款，P000-无定金*/
    public static final String SO_HEAD_NO_DEPOSIT = "P000";
    /**借贷项-行项目：销售单位目标数量默认1*/
    public static final double SO_ITEM_TARGETQTY = 1.0;
    /**借贷项-合作伙伴：行项目编码，000000-表头抬头*/
    public static final String SO_PARTNER_ITM_NUMBER = "000000";
    /**借贷项-合作伙伴：角色,AG-客户编码*/
    public static final String SO_PARTNER_ROLE_CUSTOM = "AG";
    /**借贷项-合作伙伴：角色，WE-送达方*/
    public static final String SO_PARTNER_ROLE_SENDTO = "WE";
    /**借贷项-计划行：交货计划行号默认值0010*/
    public static final String SO_SCHDL_LINE = "0010";
    /**借贷项-计划行：订单数量，默认1*/
    public static final double SO_SCHDL_REQ_QTY = 1.0;
    /**借贷项-价格数据：条件类型，PR01*/
    public static final String SO_COND_TYPE = "PR01";
    /**借贷项-价格数据：定价单位默认1*/
    public static final int SO_COND_PUNT = 1;

    /**借贷项-价格数据：条件计算类型固定：C*/
    public static final String SO_COND_CALCTYPCON = "C";
    /**借贷项-文本信息：销售凭证项目固定：000000*/
    public static final String SO_TEXT_ITMNUMBER = "000000";
    /**借贷项-文本信息：应用程序对象固定：VBBK*/
    public static final String SO_TEXT_TDOBJECT = "VBBK";
    /**借贷项-文本信息：ID固定：YBZH*/
    public static final String SO_TEXT_TDID = "YBZH";
    /**SAP行项目乘数*/
    public static final int SAP_ITEM_NUMBER_MULTIPLIER = 10;
    /**推送标识*/
    public static final int SEND_TO_FLAG= 1;
    /**创建系统发票tcode*/
    public static final String CREATE_SYS_INVOICE_TCODE_VF01 = "VF01";

    /**借贷项intId分隔符：-*/
    public static final String LOANORDER_INTID_SPLIT = "-";

}