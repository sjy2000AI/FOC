package cn.wilmar.invoice.dto;

import cn.wilmar.invoice.dto.base.BaseReq;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 开票指令申请请求类
 */
@Data
public class InvoicingInstructionApplyReq extends BaseReq {

    /**
     * 批次号
     * applyType 为2/3 时，非必填，为 1 时必填
     */
    private String instructionNo;

    /**
     * 任务号
     * applyType 为2/3 时，非必填，为 1 时必填
     */
    private String taskId;

    /**
     * 申请类型
     * 1 - 接口发起 （8.6 先支持 1）
     * 2 - 页面发起
     * 3 - 定时任务发起
     */
    private Integer applyType;

    /**
     * 系统来源
     */
    private String customerNo;

    /**
     * 3.0业务单号
     */
    private String sapBatchNo;

    /**
     * 业务单分类
     */
    private String customerBizOrderCategory;
    /**
     * 销方税号
     */
    private String sellerTaxNo;
    /**
     * 购方税号
     */
    private String buyerTaxNo;
    /**
     * 销售组织代码
     */
    private String sellerOrgCode;
    /**
     * 事业部代码
     */
    private String divisionCode;

    /**
     * 会计凭证号
     */
    private String accountingDocumentNumber;

    /**
     * 送达方名称
     */
    private String shipToName;
    /**
     * 贴源单
     */
    private List<InvoicingInstructionSourceBill> sourceBills;


    /**
     * 贴源单实体类
     */
    @Data
    public static class InvoicingInstructionSourceBill {

        /**
         * 单据号
         */
        private String sourceBillNo;

        /**
         * 拆分类型
         * 1-原始数量 3-不含税金额 4-含税金额
         * 8.6 号先支持 1。 明天调整成支持其他的。
         */
        private Integer splitType;

        /**
         * 是否全额申请
         * 默认为 false。当填 true 时，贴源单里的数量和金额不用填写，会自动忽略，采用贴源单的原始金额进行申请。
         */
        private Boolean fullAmountApply;

        /**
         * 贴源单明细
         */
        private List<InvoicingInstructionSourceBillDetail> details;


        /**
         * 贴源单明细实体类
         */
        @Data
        public static class InvoicingInstructionSourceBillDetail {

            /**
             * 贴源单明细号
             */
            private String sourceBillDetailNo;

            /**
             * 数量
             * quantity 和 金额不能同时为空
             */
            private BigDecimal quantity;

            /**
             * 单位
             */
            private String unit;

            /**
             * 不含税金额
             */
            private BigDecimal amountWithoutTax;

            /**
             * 含税金额
             */
            private BigDecimal amountWithTax;
        }
    }
}
