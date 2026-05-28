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
 * 勾选开票行项目
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(description = "勾选开票行项目数据")
@TableName("acrc_check_invoice_item")
public class AcrcCheckInvoiceItem extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 抬头id
     */
    @ApiModelProperty(value = "抬头id")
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
     * 本次发票数量
     */
    @ApiModelProperty(value = "本次发票数量")
    @TableField("cur_invoice_quantity")
    private String curInvoiceQuantity;

    /**
     * 发票金额
     */
    @ApiModelProperty(value = "发票金额")
    @TableField("invoice_amount")
    private String invoiceAmount;

    /**
     * 物料产线编码
     */
    @ApiModelProperty(value = "物料产线编码")
    @TableField("material_production_line_code")
    private String materialProdLineCode;

    /**
     * 物料产线描述
     */
    @ApiModelProperty(value = "物料产线描述")
    @TableField("material_production_line_desc")
    private String materialProdLineDesc;

    /**
     * 物料中类
     */
    @ApiModelProperty(value = "物料中类")
    @TableField("material_category")
    private String materialCategory;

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
     * 开票类型
     */
    @ApiModelProperty(value = "开票类型")
    @TableField("billing_type")
    private String billingType;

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
     * 是否借项月底单独开票
     */
    @ApiModelProperty(value = "是否借项月底单独开票")
    @TableField("is_end_month_invoice")
    private String isEndMonthInvoice;

    /**
     * SD凭证类别
     */
    @ApiModelProperty(value = "SD凭证类别")
    @TableField("sd_voucher_type")
    private String sdVoucherType;

    /**
     * sap发票类型
     */
    @ApiModelProperty(value = "sap发票类型")
    @TableField("sap_invoice_type")
    private String sapInvoiceType;

    /**
     * 数量单位
     */
    @ApiModelProperty(value = "数量单位")
    @TableField("unit")
    private String unit;

    @TableField(exist = false)
    private Integer seqId;
}
