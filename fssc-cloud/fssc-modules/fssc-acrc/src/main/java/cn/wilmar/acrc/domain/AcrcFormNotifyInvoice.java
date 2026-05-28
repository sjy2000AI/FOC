package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 通知开票流程
 */
@ApiModel(value = "通知开票流程", description = "对账完成后（不存在价差量差），系统自动触发通知开票流程至共享任务池")
@TableName(value ="acrc_form_notify_invoice")
@Data
public class AcrcFormNotifyInvoice extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id",  hidden = true)
    private Long id;

    /** 单据号 */
    @ApiModelProperty(value = "单据号")
    private String businessId ;
    /** 流程类型 */
    @ApiModelProperty(value = "流程类型")
    private String procType ;
    /** 流程类型描述 */
    @ApiModelProperty(value = "流程类型描述")
    private String procTypeTxt ;
    /** 业务类型 */
    @ApiModelProperty(value = "业务类型")
    private String businessType ;
    /** 业务类型描述 */
    @ApiModelProperty(value = "业务类型描述")
    private String businessTypeTxt ;
    /** 申请人ID */
    @ApiModelProperty(value = "申请人ID")
    private String applicant ;
    /** 申请人姓名 */
    @ApiModelProperty(value = "申请人姓名")
    private String applicantTxt ;
    /** 申请人级别 */
    @ApiModelProperty(value = "申请人级别")
    private String applicantLevel ;
    /** 申请人级别描述 */
    @ApiModelProperty(value = "申请人级别描述")
    private String applicantLevelTxt ;
    /** 申请人公司代码 */
    @ApiModelProperty(value = "申请人公司代码")
    private String applicantBukrs ;
    /** 申请人公司名称 */
    @ApiModelProperty(value = "申请人公司名称")
    private String applicantBukrsTxt ;
    /** 申请人部门ID */
    @ApiModelProperty(value = "申请人部门ID")
    private String department ;
    /** 申请人部门名称 */
    @ApiModelProperty(value = "申请人部门名称")
    private String departmentTxt ;
    /** 申请人联系电话 */
    @ApiModelProperty(value = "申请人联系电话")
    private String telNum ;
    /** 附件数量 */
    @ApiModelProperty(value = "附件数量")
    private int attachNum;
    /** 附件ID */
    @ApiModelProperty(value = "附件ID")
    private String attachmentId ;
    /** 销售组织代码 */
    @ApiModelProperty(value = "销售组织代码")
    private String vkorg ;
    /** 销售组织名称 */
    @ApiModelProperty(value = "销售组织名称")
    private String vkorgTxt ;
    //销售组织描述
    @TableField(exist = false)
    @ApiModelProperty(value = "销售组织描述")
    private String vkorgDesc;
    /** 销售组织对应公司代码 */
    @ApiModelProperty(value = "销售组织对应公司代码")
    private String bukrs ;
    /** 销售组织对应公司名称 */
    @ApiModelProperty(value = "销售组织对应公司名称")
    private String bukrsTxt ;
    @TableField(exist = false)
    @ApiModelProperty(value = "公司代码描述")
    private String bukrsDesc;
    /** 集团 */
    @ApiModelProperty(value = "集团")
    private String konzs ;
    /** 系统代码 */
    @ApiModelProperty(value = "系统代码")
    private String kdgrp ;
    /** 系统名称 */
    @ApiModelProperty(value = "系统名称")
    private String kdgrpTxt ;
    @TableField(exist = false)
    @ApiModelProperty(value = "系统描述")
    private String kdgrpDesc;
    /** 事业部代码 */
    @ApiModelProperty(value = "事业部代码")
    private String bu ;
    /** 事业部名称 */
    @ApiModelProperty(value = "事业部名称")
    private String buTxt ;
    @TableField(exist = false)
    @ApiModelProperty(value = "事业部描述")
    private String buDesc;
    /** 客户代码 */
    @ApiModelProperty(value = "客户代码")
    private String customer ;
    /** 客户名称 */
    @ApiModelProperty(value = "客户名称")
    private String customerTxt ;
    @TableField(exist = false)
    @ApiModelProperty(value = "客户描述")
    private String customerDesc;
    /** 对账批次号 */
    @ApiModelProperty(value = "对账批次号")
    private String batchNo ;
    /** 开票金额 */
    @ApiModelProperty(value = "开票金额")
    private BigDecimal inviceAmount ;
    /** 客户结算金额 */
    @ApiModelProperty(value = "客户结算金额")
    private BigDecimal marketAmount;
    /** 开票状态 */
    @ApiModelProperty(value = "提交金税开票结果")
    private String invoiceResult;
    /** 备注 */
    @ApiModelProperty(value = "备注")
    private String remarks ;
    /** 是否合并对账 */
    @TableField(exist = false)
    @ApiModelProperty(value = "是否合并对账")
    private String mergeAcct ;

    @TableField(exist = false)
    @ApiModelProperty(value = "是否多批次")
    private boolean multiBatch ;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}