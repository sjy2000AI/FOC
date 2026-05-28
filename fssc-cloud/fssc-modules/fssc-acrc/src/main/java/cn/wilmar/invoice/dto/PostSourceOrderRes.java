package cn.wilmar.invoice.dto;


import cn.wilmar.invoice.dto.base.ExtendedAttrs;
import lombok.Data;

import java.util.List;

/**
 * 业务订单信息类
 */
@Data
public class PostSourceOrderRes {

    /**
     * 贴原单ID
     */
    private String bizOrderId;

    /**
     * 贴源单号（系统发票号）
     * 租户内唯一
     */
    private String bizOrderNo;

    /**
     * 业务单账户类型
     */
    private String accountType;

    /**
     * 业务单类型
     */
    private String customerBizOrderCategory;

    /**
     * 系统来源
     */
    private String source;

    /**
     * 国税发票来源
     * qd 全电 sk 税控
     */
    private String taxInvoiceSource;

    /**
     * 发票类型
     */
    private String invoiceType;

    /**
     * 计价方式
     * 0 不含税价 1 含税价
     */
    private Integer pricingMethod;

    /**
     * 销方编号
     */
    private String sellerNo;

    /**
     * 销方名称
     */
    private String sellerName;

    /**
     * 销方税号
     */
    private String sellerTaxNo;

    /**
     * 销方电话
     */
    private String sellerTel;

    /**
     * 销方地址
     */
    private String sellerAddress;

    /**
     * 销方银行账号
     */
    private String sellerBankAccount;

    /**
     * 销方银行名称
     */
    private String sellerBankName;

    /**
     * 销方集团编码
     */
    private String sellerGroupId;

    /**
     * 购方编号
     */
    private String buyerNo;

    /**
     * 购方名称
     */
    private String buyerName;

    /**
     * 购方税号
     */
    private String buyerTaxNo;

    /**
     * 购方电话
     */
    private String buyerTel;

    /**
     * 购方地址
     */
    private String buyerAddress;

    /**
     * 购方银行账号
     */
    private String buyerBankAccount;

    /**
     * 购方银行名称
     */
    private String buyerBankName;

    /**
     * 购方集团编码
     */
    private String buyerGroupId;

    /**
     * 含税金额
     */
    private String amountWithTax;

    /**
     * 不含税金额
     */
    private String amountWithoutTax;

    /**
     * 税额
     */
    private String taxAmount;

    /**
     * 价外含税折扣
     */
    private String outerDiscountWithTax;

    /**
     * 价外不含税折扣
     */
    private String outerDiscountWithoutTax;

    /**
     * 价内含税折扣
     */
    private String innerDiscountWithTax;

    /**
     * 价内不含税折扣
     */
    private String innerDiscountWithoutTax;

    /**
     * 可生成业务单的含税金额
     */
    private String availableAmountWithTax;

    /**
     * 可生成业务单的不含税金额
     */
    private String availableAmountWithoutTax;

    /**
     * 可生成业务单的税额
     */
    private String availableTaxAmount;

    /**
     * 复核人
     */
    private String reviewer;

    /**
     * 收款人
     */
    private String payee;

    /**
     * 开票人
     */
    private String issuer;

    /**
     * 备注
     */
    private String remark;

    /**
     * 原始发票号码
     */
    private String originalInvoiceNo;

    /**
     * 原始发票代码
     */
    private String originalInvoiceCode;

    /**
     * 原发票类型
     */
    private String originalInvoiceType;

    /**
     * 原蓝票开票日期
     */
    private String originalDateIssued;

    /**
     * 红字信息编号
     */
    private String redLetterNumber;

    /**
     * 附加信息
     */
    private BusinessAttrs businessAttrs;

    /**
     * 主扩展信息
     */
    private ExtendedAttrs extendedAttrs;

    /**
     * 贴原单业务状态
     */
    private String status;

    /**
     * 创建时间
     */
    private String createTime;

    /**
     * 创建人
     */
    private String createUser;

    /**
     * 更新时间
     */
    private String updateTime;

    /**
     * 更新人
     */
    private String updateUser;
    /**
     * 业务单明细
     */
    private List<PostSourceOrderDetailRes> details;

    /**
     * 附加信息
     */
    @Data
    public static class BusinessAttrs {
        /**
         * 接收方邮箱
         */
        private String receiverEmail;
        /**
         * 接收方电话
         */
        private String receiverTel;
        /**
         * 开票/不开票标识
         * 0 - 不开票
         * 1 - 开票
         * 2 - 部分开票，部分不开票
         */
        private Integer nonIssueFlag;
    }
}
