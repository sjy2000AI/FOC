package cn.wilmar.invoice.dto;

import lombok.Data;

/**
 * 红字发票确认单信息
 */
@Data
public class RedConfirmOrderReqCallback {

    /**
     * 操作类型
     * 查看枚举定义
     */
    private String actionType;

    /**
     * 账户类型
     * AR 或 AP
     */
    private String accountType;

    /**
     * 红字确认单编号
     * actionType = apply 时，通过 customerSerialNo 来区分是申请确认单;
     * actionType 为其他类型时，通过 redLetterNumber 来区分红字确认单;
     */
    private String redLetterNumber;

    /**
     * 原始数电发票号码
     * 数电电票的发票号码
     */
    private String originalInvoiceNo;

    /**
     * 原始纸质发票代码
     * 数电纸票的发票代码
     */
    private String originalPaperInvoiceCode;

    /**
     * 原始纸质发票号码
     * 数电纸票的发票号码
     */
    private String originalPaperInvoiceNo;

    /**
     * 流水号
     */
    private String customerSerialNo;

    /**
     * 申请状态
     * 01-无需确认
     * 02-销方录入待购方确认
     * 03-购方录入待销方确认
     * 04-购销双方已确认
     * 05-作废（销方录入购方否认）
     * 06-作废（购方录入销方否认）
     * 07-作废（超72小时未确认）
     * 08-作废（发起方已撤销）
     * 09-作废（确认后撤销）
     * 10-作废（异常凭证）
     */
    private String applyStatus;
}
