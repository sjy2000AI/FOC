package cn.wilmar.invoice.dto;

import cn.wilmar.invoice.dto.base.ExtendedAttrs;
import lombok.Data;

import java.util.List;

/**
 * 业务订单响应类
 */
@Data
public class BizOrderRes {

    /**
     * 业务单ID
     */
    private String bizOrderId;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 业务单号（系统发票号）
     * 租户内唯一
     */
    private String bizOrderNo;

    /**
     * 业务单账户类型
     */
    private String accountType;

    /**
     * 业务单分类
     */
    private String customerBizOrderCategory;

    /**
     * 系统来源
     */
    private String source;

    /**
     * 国税发票来源
     * qd 全电
     * sk 税控
     */
    private String taxInvoiceSource;

    /**
     * 发票类型
     */
    private String invoiceType;

    /**
     * 计价方式
     * 0 不含税价
     * 1 含税价
     */
    private String pricingMethod;

    /**
     * 销方编号
     * 销方编号和公司信息二选一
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
     * 销方公司id
     */
    private String sellerId;

    /**
     * 购方编号
     * 购方编号和公司信息二选一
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
     * 购方公司id
     */
    private String buyerId;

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
     * 已开含税金额
     */
    private String alreadyMakeAmountWithTax;

    /**
     * 已开不含税金额
     */
    private String alreadyMakeAmountWithoutTax;

    /**
     * 已开税额
     */
    private String alreadyMakeAmountTaxAmount;

    /**
     * 主信息修改标记
     * 0 未被修改过
     * 1 被修改过
     */
    private String modifyMark;

    /**
     * 开票状态
     * 0 未开票
     * 1 部分开票
     * 2 完全开具
     * 3 已完全生成预支发票
     * 4 部分待提交部分生成预制发票
     * 5 部分待提交部分已开票
     * 6 部分生成预制发票部分已开票
     * 7 部分待提交部分生成预制发票部分已开票
     * 9 虚拟驳回
     */
    private String issuedStatus;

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
     * 价外预付卡含税折扣
     */
    private String outerPrepayAmountWithTax;

    /**
     * 价外预付卡不含税折扣
     */
    private String outerPrepayAmountWithoutTax;

    /**
     * 价内预付卡含税折扣
     */
    private String innerPrepayAmountWithTax;

    /**
     * 价内预付卡不含税折扣
     */
    private String innerPrepayAmountWithoutTax;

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
     * 原蓝票开票日期
     */
    private String originalDateIssued;

    /**
     * 原发票类型
     */
    private String originalInvoiceType;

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
     * 业务单业务状态
     * 1 正常
     * 2 开票已提交
     * 0 作废
     * 9 删除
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
    private List<BizOrderDetailRes> details;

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
         * 使用状态
         * 0 - 不可开票单据
         * 1 - 可开票单据
         */
        private String usingStatus;
    }
}
