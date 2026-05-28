package cn.wilmar.invoice.dto;

import cn.wilmar.invoice.dto.base.BaseReq;
import lombok.Data;

import java.util.List;

/**
 * 红字确认单申请请求类
 */
@Data
public class RedConfirmOrderApplyReq extends BaseReq {
    /**
     * 开票人
     * 为空时，接口会基于红字确认单编号的购销方税号进行查找补全。
     */
    private String issuer;

    /**
     * 红字确认单申请集合
     */
    private List<InputRedLetterConfirmationSheetDTO> redLetters;

    /**
     * 账户类型
     * AR 或 AP
     */
    private String accountType;

    /**
     * 是否允许重试
     * 默认：false。为 true 时，当流水号和已有的重复时，会以已有的红字确认单申请内容继续申请
     */
    private Boolean retryFlag = false;

    /**
     * 红字确认单信息DTO
     */
    @Data
    public static class InputRedLetterConfirmationSheetDTO {
        /**
         * 流水号
         * String（36）
         */
        private String customerSerialNo;

        /**
         * 销方名称
         * String（100）
         */
        private String sellerName;

        /**
         * 销方税号
         * String（30）
         */
        private String sellerTaxNo;

        /**
         * 购方名称
         * String（100）
         */
        private String buyerName;

        /**
         * 购方税号
         * String（30）
         * 专电为必填项
         */
        private String buyerTaxNo;

        /**
         * 含税金额
         * String（12,2）
         */
        private String amountWithTax;

        /**
         * 不含税金额
         * String（12,2）
         */
        private String amountWithoutTax;

        /**
         * 税额
         * String（12,2）
         */
        private String taxAmount;

        /**
         * 价格方式
         * String（2）
         * (1-含税,0-不含税，默认: 不含税)
         */
        private String pricingMethod;

        /**
         * 原全电发票号码
         * String（20）
         */
        private String originalAllElectricInvoiceNo;

        /**
         * 原全电纸票发票代码
         * String（12）
         */
        private String originalInvoiceCode;

        /**
         * 原全电纸票发票号码
         * String（20）
         * 可支持税控票，前提是税控已注销。
         */
        private String originalInvoiceNo;

        /**
         * 是否使用传入的原发票信息
         * 默认为false，会根据原全电发票号码或纸票发票号码代码查询原蓝字发票，然后补全相应字段
         * 传入true时，则相应字段以传入为准，不会补全
         */
        private Boolean useOriginalInvoiceInfo = false;

        /**
         * 原发票开票日期
         * String（14）
         * 格式：yyyyMMddHHmmss
         * useOriginalInvoiceInfo=true时必填
         */
        private String originalDateIssued;

        /**
         * 原发票发票类型
         * String（2）
         * useOriginalInvoiceInfo=true时必填
         * 查看枚举定义
         */
        private String originalInvoiceType;

        /**
         * 原发票税额
         * 字符串金额
         * useOriginalInvoiceInfo=true时必填
         */
        private String originalTaxAmount;

        /**
         * 原发票不含税金额
         * 字符串金额
         * useOriginalInvoiceInfo=true时必填
         */
        private String originalAmountWithoutTax;

        /**
         * 原发票含税金额
         * 字符串金额
         * useOriginalInvoiceInfo=true时必填
         */
        private String originalAmountWithTax;

        /**
         * 特殊发票标识
         * String（2）
         * useOriginalInvoiceInfo=true时必填
         * 查看枚举定义
         */
        private String invoiceStyleType;

        /**
         * 客户编号
         * String（64）
         * useOriginalInvoiceInfo=true时会使用
         */
        private String customerNo;

        /**
         * 来源系统
         * String（20）
         * useOriginalInvoiceInfo=true时会使用
         */
        private String source;

        /**
         * 申请原因
         * String（36）
         * sales_return 销货退回
         * making_error 开票有误
         * taxable_service_end 应税服务终止
         * sales_allowance 发生销售折让
         */
        private String applyReason;

        /**
         * 机动车信息
         */
        private PostSourceOrderUploadReq.PostSourceOrderUpload.PostSourceOrderUploadDetail.VehicleObj vehicle;

        /**
         * 明细列表
         */
        private List<InputRedLetterConfirmationDetail> details;

        /**
         * 红字确认单明细信息
         */
        @Data
        public static class InputRedLetterConfirmationDetail {
            /**
             * 项目名称
             * String（64）
             * 货物&应税劳务、服务名称
             */
            private String itemName;

            /**
             * 原发票明细行
             * 数值
             * 原蓝票明细序号
             */
            private Integer originalInvoiceRowNum;

            /**
             * 项目代码
             * String（64）
             */
            private String itemCode;

            /**
             * 规格型号
             * String（32）
             */
            private String specifications;

            /**
             * 数量单位
             * String（16）
             */
            private String unit;

            /**
             * 数量
             * 字符串数量
             */
            private String quantity;

            /**
             * 不含税单价
             * 字符串单价
             */
            private String unitPrice;

            /**
             * 含税单价
             * 字符串单价
             */
            private String unitPriceWithTax;

            /**
             * 税率
             */
            private String taxRate;

            /**
             * 不含税金额
             * 字符串金额
             */
            private String amountWithoutTax;

            /**
             * 税额
             * 字符串金额
             */
            private String taxAmount;

            /**
             * 含税金额
             * 字符串金额
             */
            private String amountWithTax;

            /**
             * 税收分类编码
             * String（20）
             */
            private String goodsTaxNo;
        }
    }
}
