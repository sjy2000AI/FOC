package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 清账流程信息
 */
@ApiModel(value = "StacFormProc",description = "清账流程信息")
@TableName(value ="stac_form_proc")
@Data
public class StacFormProc  extends BaseEntity implements Serializable {
    @ApiModelProperty(value = "主键")
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 单据号;单据号 */
    @ApiModelProperty(value = "单据号",notes = "单据号")
    private String businessId ;
    /** 单据类型,AR09;单据类型,AR09 */
    @ApiModelProperty(value = "单据类型,AR09",notes = "单据类型,AR09")
    private String procType ;
    /** 流程类型描述;流程类型描述 */
    @ApiModelProperty(value = "流程类型描述",notes = "流程类型描述")
    private String procTypeTxt ;
    /** 业务类型;业务类型 */
    @ApiModelProperty(value = "业务类型",notes = "业务类型")
    private String businessType ;
    /** 业务类型描述;业务类型描述 */
    @ApiModelProperty(value = "业务类型描述",notes = "业务类型描述")
    private String businessTypeTxt ;
    /** 申请人ID;申请人ID */
    @ApiModelProperty(value = "申请人ID",notes = "申请人ID")
    private String applicant ;
    /** 申请人姓名;申请人姓名 */
    @ApiModelProperty(value = "申请人姓名",notes = "申请人姓名")
    private String applicantTxt ;
    /** 申请人级别;申请人级别 */
    @ApiModelProperty(value = "申请人级别",notes = "申请人级别")
    private String applicantLevel ;
    /** 申请人公司代码;申请人公司代码 */
    @ApiModelProperty(value = "申请人公司代码",notes = "申请人公司代码")
    private String applicantBukrs ;
    /** 申请人公司名称;申请人公司名称 */
    @ApiModelProperty(value = "申请人公司名称",notes = "申请人公司名称")
    private String applicantBukrsTxt ;
    /** 申请人部门ID;申请人部门ID */
    @ApiModelProperty(value = "申请人部门ID",notes = "申请人部门ID")
    private String applicantDepartment ;
    /** 申请人部门名称;申请人部门名称 */
    @ApiModelProperty(value = "申请人部门名称",notes = "申请人部门名称")
    private String applicantDepartmentTxt ;
    /** 申请人联系电话;申请人联系电话 */
    @ApiModelProperty(value = "申请人联系电话",notes = "申请人联系电话")
    private String applicantTelNum ;
    /** 公司代码;公司代码 */
    @ApiModelProperty(value = "公司代码",notes = "公司代码")
    private String bukrs ;
    /** 公司代码;公司代码 */
    @ApiModelProperty(value = "公司名称")
    private String bukrsTxt;
    /** 销售组织;销售组织 */
    @ApiModelProperty(value = "销售组织",notes = "销售组织")
    private String vkorg ;
    /** 客户;客户 */
    @ApiModelProperty(value = "客户",notes = "客户")
    private String kunnr ;
    /** 事业部;事业部 */
    @ApiModelProperty(value = "事业部",notes = "事业部")
    private String bu ;
    /** 信贷范围;信贷范围 */
    @ApiModelProperty(value = "信贷范围",notes = "信贷范围")
    private String kkber ;
    /** 集团;集团 */
    @ApiModelProperty(value = "集团",notes = "集团")
    private String konzs ;
    /** 系统;系统 */
    @ApiModelProperty(value = "系统",notes = "系统")
    private String kdgrp ;
    /** 系统描述;系统描述 */
    @ApiModelProperty(value = "系统描述",notes = "系统描述")
    private String kdgrpTxt ;
    /** 客户组3;客户组3 */
    @ApiModelProperty(value = "客户中类",notes = "客户中类")
    private String kvgr3 ;
    /** 销售地区;销售地区 */
    @ApiModelProperty(value = "销售地区",notes = "销售地区")
    private String bzirk ;
    @ApiModelProperty(value = "银行流水号",notes = "银行流水号")
    private String bankrefid ;
    @ApiModelProperty(value = "记账日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date budat;
    /** 是否子流程，1是，0否;是否子流程，1是，0否 */
    @ApiModelProperty(value = "是否子流程，1是，0否",notes = "是否子流程，1是，0否")
    private Integer isSubProc ;
    /** 共享对账组;共享对账组 */
    @ApiModelProperty(value = "共享对账组",notes = "共享对账组")
    private String fsscGroupId ;
    /** RV单未清金额合计;RV单未清金额合计 */
    @ApiModelProperty(value = "RV单未清金额合计",notes = "RV单未清金额合计")
    private BigDecimal rvTotalAmount ;
    /** 付款明细金额合计;付款明细金额合计 */
    @ApiModelProperty(value = "付款明细金额合计",notes = "付款明细金额合计")
    private BigDecimal payTotalAmount ;
    /** 是否RV单触发流程，1是，0否;是否RV单触发流程，1是，0否 */
    @ApiModelProperty(value = "是否RV单触发流程，1是，0否",notes = "是否RV单触发流程，1是，0否")
    private Integer isRvTrigger;
    @ApiModelProperty(value = "清账状态",notes = "清账状态1已清账，0未清账")
    private String stacStatus ;
    @ApiModelProperty(value = "附件数量", notes = "附件数量")
    private Integer attachmentNum;
    @ApiModelProperty(value = "是否部分清账，Y部分清账，N非部分清账")
    private String partStac;
    @ApiModelProperty(value = "客户小类")
    private String zkhxldm;
    @ApiModelProperty(value = "处理等待节点，N未处理，Y已处理，默认N")
    private String handleWaitTask;
    @ApiModelProperty(value = "业务员域账号")
    private String saleEmployees;
    @ApiModelProperty(value = "是否需要清账",notes = "1-是，0-否")
    private Integer needStac;
    @ApiModelProperty(value = "是否自动清账",notes = "1-是，0-否")
    private Integer autoStac;
    @ApiModelProperty(value = "是否需要等待匹配",notes = "1-是，0-否")
    private Integer needWait;
    @ApiModelProperty(value = "是否等待节点",notes = "1-是，0-否")
    private Integer waitNodeFlag;

    @ApiModelProperty(value = "客户名称")
    @TableField(exist = false)
    private String kunnrTxt;
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}