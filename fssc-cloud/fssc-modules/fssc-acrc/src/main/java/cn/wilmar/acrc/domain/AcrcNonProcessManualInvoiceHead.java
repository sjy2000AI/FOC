package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 无流程人工开票 - 抬头表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@TableName("acrc_non_process_manual_invoice_head")
@ApiModel(value = "AcrcNonProcessManualInvoiceHead", description = "无流程人工开票 - 抬头表")
public class AcrcNonProcessManualInvoiceHead extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 单据号
     */
    @ApiModelProperty(value = "单据号")
    private String businessId;

    /**
     * 销售组织对应公司代码
     */
    @ApiModelProperty(value = "销售组织对应公司代码")
    private String bukrs;

    /**
     * 销售组织对应公司名称
     */
    @ApiModelProperty(value = "销售组织对应公司名称")
    private String bukrsTxt;

    /**
     * 销售组织代码
     */
    @ApiModelProperty(value = "销售组织代码")
    private String salesOrg;

    /**
     * 销售组织名称
     */
    @ApiModelProperty(value = "销售组织名称")
    private String salesOrgTxt;

    /**
     * 事业部代码
     */
    @ApiModelProperty(value = "事业部代码")
    private String bu;

    /**
     * 事业部名称
     */
    @ApiModelProperty(value = "事业部名称")
    private String buTxt;

    /**
     * 客户代码
     */
    @ApiModelProperty(value = "客户代码")
    private String customer;

    /**
     * 客户名称
     */
    @ApiModelProperty(value = "客户名称")
    private String customerTxt;

    /**
     * 集团
     */
    @ApiModelProperty(value = "集团")
    private String grpDesc;

    /**
     * 系统代码
     */
    @ApiModelProperty(value = "系统代码")
    private String sysCode;

    /**
     * 系统名称
     */
    @ApiModelProperty(value = "系统名称")
    private String sysTxt;

    /**
     * 人工开票要求
     */
    @ApiModelProperty(value = "人工开票要求")
    private String invoiceRequire;

    /**
     * 票易通业务单号
     */
    @ApiModelProperty(value = "票易通业务单号")
    private String invoicePlatformBizOrder;

    /**
     * 客户业务订单类别
     */
    @ApiModelProperty("客户业务订单类别")
    @TableField("customer_biz_order_category")
    private String customerBizOrderCategory;
}