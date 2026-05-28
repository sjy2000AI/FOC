package cn.wilmar.invoice.dto;

import lombok.Data;

import java.util.List;

/**
 * 红字发票确认单信息
 */
@Data
public class RedConfirmOrderInfo {

    /**
     * 账户类型
     * AR 或 AP
     */
    private String accountType;

    /**
     * 发票类型
     * 参考: https://xforceplus.yuque.com/fm3k2f/gcmdat/xzp4og#rR23G
     */
    private String originalInvoiceType;

    /**
     * 原蓝票数电发票号码
     */
    private String originalInvoiceNo;

    /**
     * 原蓝票纸质发票号码
     * 包括：原数电纸质发票号码、原税控发票号码
     */
    private String originalPaperInvoiceNo;

    /**
     * 原蓝票纸质发票代码
     * 包括：原数电纸质发票代码、原税控发票代码
     */
    private String originalPaperInvoiceCode;

    /**
     * 原始含税金额
     */
    private String originalAmountWithTax;

    /**
     * 原始不含税金额
     */
    private String originalAmountWithoutTax;

    /**
     * 原始税额
     */
    private String originalTaxAmount;

    /**
     * 申请时间
     * 申请成功的时间
     */
    private Long applyDate;

    /**
     * 申请状态
     * 00 待申请
     * 01 无需确认
     * 02 销方录入待购方确认
     * 03 购方录入待销方确认
     * 04 购销双方已确认
     * 05 作废（销方录入购方否认）
     * 06 作废（购方录入销方否认）
     * 07 作废（超72小时未确认）
     * 08 发起方撤销
     * 09 作废（确认后撤销）
     * 10 作废（异常凭证）
     */
    private String applyStatus;

    /**
     * 申请原因
     * making_error 开票有误
     * taxable_service_end 应税服务中止
     * sales_allowance 销售折让
     * sales_return 销售退回
     */
    private String applyReason;

    /**
     * 申请人
     */
    private String applyUser;

    /**
     * 红字确认单编号
     */
    private String redLetterNumber;

    /**
     * 开票状态
     * 0-未开票 1-已开票
     */
    private Integer issueStatus;

    /**
     * 销方租户id
     */
    private String sellerGroupId;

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
     * 购方名称
     */
    private String buyerName;

    /**
     * 购方编号
     */
    private String buyerNo;

    /**
     * 购方税号
     * 专票时必填
     */
    private String buyerTaxNo;

    /**
     * 购方租户id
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
     * 扣除额
     */
    private String deduction;

    /**
     * 税率
     */
    private String taxRate;

    /**
     * 是否销货清单
     * 0 - 不是 1 - 是
     */
    private Integer saleListFileFlag;

    /**
     * 价格方式
     * 0 - 不含税价 1 - 含税价
     */
    private Integer pricingMethod;

    /**
     * 流水号
     */
    private String customerSerialNo;

    /**
     * 数据来源
     */
    private Integer redLetterOrigin;

    /**
     * 数据平台
     */
    private Integer redLetterFrom;

    /**
     * 创建时间
     */
    private Long createTime;

    /**
     * 创建人Id
     */
    private String createUserId;

    /**
     * 修改时间
     */
    private Long updateTime;

    /**
     * 修改人Id
     */
    private String updateUserId;

    /**
     * 明细
     */
    private List<RedConfirmationItem> details;

    /**
     * 业务单号
     */
    private String bizOrderNo;

    /**
     * 业务单类型
     * 游离态红字确认单时，没有该值
     */
    private String customerBizOrderCategory;

    /**
     * 处理状态
     * 1-处理中 2-处理成功 3-处理失败
     */
    private Integer processStatus;

    /**
     * 原业务单号
     */
    private List<String> originalBizOrderNos;


    /**
     * 红字确认单明细项
     */
    @Data
    public static class RedConfirmationItem {

        /**
         * 项目代码
         */
        private String itemCode;

        /**
         * 项目名称
         */
        private String itemName;

        /**
         * 扣除额
         */
        private String deduction;

        /**
         * 规格型号
         */
        private String specifications;

        /**
         * 税收分类编码
         */
        private String goodsTaxNo;

        /**
         * 数量
         */
        private String quantity;

        /**
         * 单位
         */
        private String unit;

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
         * 税率
         */
        private String taxRate;

        /**
         * 单价
         */
        private String unitPrice;

        /**
         * 含税单价
         */
        private String unitPriceWithTax;

        /**
         * 创建时间
         */
        private Long createTime;

        /**
         * 创建人Id
         */
        private String createUserId;

        /**
         * 修改时间
         */
        private Long updateTime;

        /**
         * 修改人Id
         */
        private String updateUserId;
    }
}
