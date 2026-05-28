package cn.wilmar.invoice.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 手动开票回调请求
 */
@Data
@ApiModel(description = "手动开票回调请求")
public class ManualInvoiceCallback implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 账单列表
     */
    @ApiModelProperty(value = "账单列表")
    private List<BillInfo> billList;

    /**
     * 账单信息
     */
    @Data
    @ApiModel(description = "账单信息")
    public static class BillInfo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        /**
         * 客户业务订单类别
         */
        @ApiModelProperty(value = "客户业务订单类别")
        private String customerBizOrderCategory;

        /**
         * 业务订单号
         */
        @ApiModelProperty(value = "业务订单号")
        private List<String> bizOrderNoList;

        /**
         * 购方税号
         */
        @ApiModelProperty(value = "购方税号")
        private String buyerTaxNo;

        /**
         * 销方税号
         */
        @ApiModelProperty(value = "销方税号")
        private String sellerTaxNo;

        /**
         * 销售组织代码
         */
        @ApiModelProperty(value = "销售组织代码")
        private String sellerOrgCode;

        /**
         * 事业部代码
         */
        @ApiModelProperty(value = "事业部代码")
        private String divisionCode;

        /**
         * 会计凭证号
         */
        @ApiModelProperty(value = "会计凭证号")
        private String accountingDocumentNumber;

        /**
         * 送达方名称
         */
        @ApiModelProperty(value = "送达方名称")
        private String shipToName;

        /**
         * 编码1代表成功
         */
        @ApiModelProperty(value = "编码1代表成功")
        private String code;
        /**
         * 消息
         */
        @ApiModelProperty(value = "消息")
        private String message;
        /**
         * 3.0业务单号businessId
         */
        @ApiModelProperty(value = "3.0业务单号businessId")
        private String sourceOrderNos;
    }
}
