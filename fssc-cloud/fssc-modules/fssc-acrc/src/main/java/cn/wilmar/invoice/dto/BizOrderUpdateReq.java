package cn.wilmar.invoice.dto;

import cn.wilmar.invoice.dto.base.BaseReq;
import cn.wilmar.invoice.dto.base.ExtendedAttrs;
import cn.wilmar.invoice.dto.base.WhereCondition;
import lombok.Data;

import java.util.List;

/**
 * 业务订单更新请求类
 */
@Data
public class BizOrderUpdateReq extends BaseReq {

    /**
     * 修改条件
     */
    private WhereCondition conditions;

    /**
     * 修改字段
     */
    private UpdateFields fields;

    /**
     * 更新字段实体类
     */
    @Data
    public static class UpdateFields {

        /**
         * 发票类型
         */
        private String invoiceType;

        /**
         * 渠道
         */
        private String channel;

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
         * 销方银行名称
         */
        private String sellerBankName;

        /**
         * 销方银行账号
         */
        private String sellerBankAccount;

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
         * 购方银行名称
         */
        private String buyerBankName;

        /**
         * 购方银行账号
         */
        private String buyerBankAccount;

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
         * 备注
         */
        private String remark;

        /**
         * 业务属性
         */
        private BusinessAttrs businessAttrs;

        /**
         * 扩展信息
         */
        private ExtendedAttrs extendedAttrs;

        /**
         * 可用状态
         * 0 不可开票单据
         * 1 可开票单据
         */
        private String usingStatus;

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
             * 客户数据编号
             */
            private String customerNo;
        }
    }
}
