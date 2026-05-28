package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 一次性开票明细表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(description = "一次性开票明细表数据")
@TableName("acrc_onetime_invoice_item")
public class AcrcOnetimeInvoiceItem extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 抬头 id
     */
    @ApiModelProperty(value = "抬头 id")
    @TableField("head_id")
    private Long headId;

    /**
     * 系统发票
     */
    @ApiModelProperty(value = "系统发票")
    @TableField("sys_invoice")
    private String sysInvoice;

    /**
     * 提单
     */
    @ApiModelProperty(value = "提单")
    @TableField("bol_no")
    private String bolNo;

    /**
     * 销售订单
     */
    @ApiModelProperty(value = "销售订单")
    @TableField("sales_order")
    private String salesOrder;

    /**
     * 发票行项目
     */
    @ApiModelProperty(value = "发票行项目")
    @TableField("invoice_item")
    private String invoiceItem;

    /**
     * 物料编码
     */
    @ApiModelProperty(value = "物料编码")
    @TableField("material_code")
    private String materialCode;

    /**
     * 物料描述
     */
    @ApiModelProperty(value = "物料描述")
    @TableField("material_desc")
    private String materialDesc;

    /**
     * 系统发票日期
     */
    @ApiModelProperty(value = "系统发票日期")
    @TableField("sys_invoice_date")
    private String sysInvoiceDate;

    /**
     * 含税单价
     */
    @ApiModelProperty(value = "含税单价")
    @TableField("tax_included_unit_price")
    private String taxIncludedUnitPrice;

    /**
     * 发票数量
     */
    @ApiModelProperty(value = "发票数量")
    @TableField("invoice_quantity")
    private String invoiceQuantity;

    /**
     * 发票金额
     */
    @ApiModelProperty(value = "发票金额")
    @TableField("invoice_amount")
    private String invoiceAmount;

    /**
     * 规格
     */
    @ApiModelProperty(value = "规格")
    @TableField("specification")
    private String specification;

    /**
     * 税率
     */
    @ApiModelProperty(value = "税率")
    @TableField("tax_rate")
    private String taxRate;

    /**
     * 金税发票号
     */
    @ApiModelProperty(value = "金税发票号")
    @TableField("vat_num")
    private String vatNum;

    /**
     * 金税返回消息
     */
    @ApiModelProperty(value = "金税返回消息")
    @TableField("vat_res")
    private String vatRes;

    /**
     * 是否开票（Y 是 N 否）
     */
    @ApiModelProperty(value = "是否开票")
    @TableField("is_invoice")
    private String isInvoice;

    @TableField(exist = false)
    private Integer seqId;
}
