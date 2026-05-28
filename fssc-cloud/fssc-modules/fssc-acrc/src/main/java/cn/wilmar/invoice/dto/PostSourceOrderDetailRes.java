package cn.wilmar.invoice.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 业务订单明细类
 */
@Data
public class PostSourceOrderDetailRes {

    /**
     * 单据明细id
     */
    private String bizOrderDetailId;

    /**
     * 单据明细号（行项目号）
     */
    private String bizOrderDetailNo;

    /**
     * 贴原单号（系统发票号）
     */
    private String bizOrderNo;

    /**
     * 明细项特殊处理字段
     * 空字符串 空字符串 通用单
     * SI SI 销项
     * RI RI 退项
     * PA PA 正调整单
     * MA MA 负调整单
     * PG PG 赠品
     */
    private String detailCategory;

    /**
     * 含税单价
     */
    private String unitPriceWithTax;

    /**
     * 单价
     */
    private String unitPrice;

    /**
     * 数量
     */
    private String quantity;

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
     * 扣除额
     */
    private String deduction;

    /**
     * 项目代码
     */
    private String itemCode;

    /**
     * 项目名称
     */
    private String itemName;

    /**
     * 规格型号
     */
    private String specifications;

    /**
     * 数量单位
     */
    private String unit;

    /**
     * 简称
     */
    private String itemShortName;

    /**
     * 价外不含税折扣
     */
    private String outerDiscountWithoutTax;

    /**
     * 价外折扣税额
     */
    private String outerDiscountTax;

    /**
     * 价外含税折扣
     */
    private String outerDiscountWithTax;

    /**
     * 价内含税折扣
     */
    private String innerDiscountWithTax;

    /**
     * 价内不含税折扣
     */
    private String innerDiscountWithoutTax;

    /**
     * 价内折扣税额
     */
    private String innerDiscountTax;

    /**
     * 可生成业务单的原始数量
     */
    private String availableOriginQuantity;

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
     * 税收分类编码
     */
    private String goodsTaxNo;

    /**
     * 税收转换代码
     */
    private String taxConvertCode;

    /**
     * 是否享受税收优惠政策
     */
    private String taxPre;

    /**
     * 享受税收优惠政策内容
     */
    private String taxPreCon;

    /**
     * 零税率标志
     */
    private String zeroTax;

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
     * 更新人
     */
    private String status;

    /**
     * sap发票类型
     */
    private String sapInvoiceType;

    /**
     * 明细附加信息
     */
    private DetailBusinessAttrs detailBusinessAttrs;

    /**
     * 明细扩展信息
     */
    private DetailExtendedAttrs detailExtendedAttrs;

    /**
     * 发票类型
     */
    private String invoiceType;

    /**
     * 采购订单号
     */
    @ApiModelProperty(value = "采购订单号")
    private String poNo;

    /**
     * 销售订单
     */
    @ApiModelProperty(value = "销售订单")
    private String salesOrder;

    /**
     * 提单
     */
    @ApiModelProperty(value = "提单")
    private String bolNo;

    /**
     * 送达方名称
     */
    @ApiModelProperty(value = "送达方名称")
    private String sendToTxt;

    /**
     * 会计凭证号码
     */
    @ApiModelProperty(value = "会计凭证号码")
    private String belnr;


    /**
     * 销售组织对应公司代码
     */
    @ApiModelProperty(value = "销售组织对应公司代码")
    private String bukrsTaxNo;

    /**
     * 销售组织代码
     */
    @ApiModelProperty(value = "销售组织代码")
    private String salesOrg;

    /**
     * 事业部代码
     */
    @ApiModelProperty(value = "事业部代码")
    private String bu;

    /**
     * 事业部代码
     */
    @ApiModelProperty(value = "事业部代码")
    private String applicant;

    /**
     * 客户业务订单类别
     */
    @ApiModelProperty("客户业务订单类别")
    private String customerBizOrderCategory;

    /**
     * 系统发票日期
     */
    @ApiModelProperty("系统发票日期")
    private String sysInvoiceDate;

    /**
     * 明细附加信息
     */
    @Data
    public static class DetailBusinessAttrs {
        /**
         * 开票/不开票标识
         * 0 - 不开票
         * 1 - 开票
         */
        private Integer nonIssueFlag;
    }

    /**
     * 明细扩展信息类
     */
    @Data
    public static class DetailExtendedAttrs {

        /**
         * 参考单据的单据编号
         */
        private String ext1;

        /**
         * 参考项目的项目号
         */
        private String ext2;

        /**
         * 销售凭证
         */
        private String ext3;

        /**
         * 销售凭证项目
         */
        private String ext4;

        /**
         * 客户采购订单编号
         */
        private String ext5;

        /**
         * 客户所用的物料描述
         */
        private String ext6;

        /**
         * 物料组
         */
        private String ext7;

        /**
         * 大类编号
         */
        private String ext8;

        /**
         * 中类编号
         */
        private String ext9;

        /**
         * 小类编号
         */
        private String ext10;

        /**
         * 一级编号
         */
        private String ext11;

        /**
         * 销售凭证项目类别
         */
        private String ext12;
        /**
         * 物料产线代码
         */
        private String ext16;
        /**
         * 物料产线名称
         */
        private String ext17;
    }
}
