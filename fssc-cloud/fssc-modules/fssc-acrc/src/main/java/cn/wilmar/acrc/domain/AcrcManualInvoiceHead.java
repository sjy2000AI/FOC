package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 人工开票-抬头表
 */
@Data
@ApiModel(description = "人工开票-抬头表")
@TableName("acrc_manual_invoice_head")
public class AcrcManualInvoiceHead implements Serializable {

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
     * 本次开票数据范围
     */
    @ApiModelProperty(value = "本次开票数据范围")
    @TableField("current_invoice_data_scope")
    private String currentInvoiceDataScope;

    /**
     * 本次开票金额
     */
    @ApiModelProperty(value = "本次开票金额")
    @TableField("current_invoice_amount")
    private String currentInvoiceAmount;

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
     * 开票金额
     */
    @ApiModelProperty(value = "开票金额")
    @TableField("invoice_amount")
    private String invoiceAmount;

    /**
     * 结算金额
     */
    @ApiModelProperty(value = "结算金额")
    @TableField("settle_amount")
    private String settleAmount;

    /**
     * 提交金税开票结果
     */
    @ApiModelProperty(value = "提交金税开票结果")
    @TableField("invoice_result")
    private String invoiceResult;

    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人")
    @TableField("create_by")
    private String createBy;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    @TableField("create_time")
    private Date createTime;

    /**
     * 更新人
     */
    @ApiModelProperty(value = "更新人")
    @TableField("update_by")
    private String updateBy;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    @TableField("update_time")
    private Date updateTime;

    /**
     * 人工开票-客户数据
     */
    @TableField(exist = false)
    private List<AcrcManualInvoiceMarketData> acrcManualInvoiceMarketDataList;

    /**
     * 人工开票_我司数据
     */
    @TableField(exist = false)
    private List<AcrcManualInvoiceSapData> acrcManualInvoiceSapDataList;
}
