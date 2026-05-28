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
import java.util.List;

/**
 * 一次性开票 - 抬头表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(description = "一次性开票 - 抬头表数据")
@TableName("acrc_onetime_invoice_head")
public class AcrcOnetimeInvoiceHead extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 单据号
     */
    @ApiModelProperty(value = "单据号")
    @TableField("business_id")
    private String businessId;

    /**
     * 销售组织对应公司代码
     */
    @ApiModelProperty(value = "销售组织对应公司代码")
    @TableField("bukrs")
    private String bukrs;

    /**
     * 销售组织对应公司名称
     */
    @ApiModelProperty(value = "销售组织对应公司名称")
    @TableField("bukrs_txt")
    private String bukrsTxt;

    /**
     * 销售组织代码
     */
    @ApiModelProperty(value = "销售组织代码")
    @TableField("sales_org")
    private String salesOrg;

    /**
     * 销售组织名称
     */
    @ApiModelProperty(value = "销售组织名称")
    @TableField("sales_org_txt")
    private String salesOrgTxt;

    /**
     * 事业部代码
     */
    @ApiModelProperty(value = "事业部代码")
    @TableField("bu")
    private String bu;

    /**
     * 事业部名称
     */
    @ApiModelProperty(value = "事业部名称")
    @TableField("bu_txt")
    private String buTxt;

    /**
     * 客户代码
     */
    @ApiModelProperty(value = "客户代码")
    @TableField("customer")
    private String customer;

    /**
     * 客户名称
     */
    @ApiModelProperty(value = "客户名称")
    @TableField("customer_txt")
    private String customerTxt;

    /**
     * 集团
     */
    @ApiModelProperty(value = "集团")
    @TableField("grp_desc")
    private String grpDesc;

    /**
     * 系统代码
     */
    @ApiModelProperty(value = "系统代码")
    @TableField("sys_code")
    private String sysCode;

    /**
     * 系统名称
     */
    @ApiModelProperty(value = "系统名称")
    @TableField("sys_txt")
    private String sysTxt;

    /**
     * 本次开票合计金额
     */
    @ApiModelProperty(value = "本次开票合计金额")
    @TableField("invoice_total_amount")
    private String invoiceTotalAmount;

    /**
     * 采购订单号
     */
    @ApiModelProperty(value = "采购订单号")
    @TableField("po_no")
    private String poNo;

    /**
     * 送达方名称
     */
    @ApiModelProperty(value = "送达方名称")
    @TableField("send_to_txt")
    private String sendToTxt;

    /**
     * 会计凭证号码
     */
    @ApiModelProperty(value = "会计凭证号码")
    @TableField("belnr")
    private String belnr;

    /**
     * 购方名称
     */
    @ApiModelProperty(value = "购方名称")
    @TableField("purchaser_name")
    private String purchaserName;

    /**
     * 购方税号
     */
    @ApiModelProperty(value = "购方税号")
    @TableField("purchaser_tax_number")
    private String purchaserTaxNumber;

    /**
     * 发票类型
     */
    @ApiModelProperty(value = "发票类型")
    @TableField("invoice_type")
    private String invoiceType;

    /**
     * 开票要求
     */
    @ApiModelProperty(value = "开票要求")
    @TableField("invoice_require")
    private String invoiceRequire;

    /**
     * 票易通业务单号列表
     */
    @ApiModelProperty(value = "票易通业务单号")
    @TableField("invoice_platform_biz_order")
    private String invoicePlatformBizOrder;

    /**
     * 开票状态
     */
    @ApiModelProperty("开票状态 E-开票失败，S-开票成功，Y-开票停留成功，N-开票停留失败")
    @TableField("invoice_proc_param")
    private String invoiceProcParam;

    /**
     * 客户业务订单类别
     */
    @ApiModelProperty("客户业务订单类别")
    @TableField("customer_biz_order_category")
    private String customerBizOrderCategory;

    /**
     * 是否开票（Y 是 N 否）
     */
    @ApiModelProperty(value = "是否开票")
    @TableField("is_invoice")
    private String isInvoice;

    /**
     * 开票行项目
     */
    @TableField(exist = false)
    private List<AcrcOnetimeInvoiceItem> invoiceItemList;
}
