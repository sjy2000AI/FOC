package cn.wilmar.acrc.domain;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: TBpmContractTermHead
 * @Description: 合同调整冲销计提流程表头
 * @Author: yangmingrui
 * @CreateAt: 2025-07-17 21:02
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-07-17 21:02
 * @Comments: 合同调整冲销计提流程表头
 * @version: V1.0
 */
@Data
@ApiModel(value = "合同调整冲销计提流程表头", description = "专属结构")
public class TBpmContractTermHead implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "业务编号")
    private String businessId;

    @ApiModelProperty(value = "流程类型")
    private String procType;

    @ApiModelProperty(value = "流程类型描述")
    private String procTypeTxt;

    @ApiModelProperty(value = "流程编号")
    private String processId;

    @ApiModelProperty(value = "申请人ID")
    private String applicant;

    @ApiModelProperty(value = "申请人")
    private String applicantTxt;

    @ApiModelProperty(value = "申请人级别")
    private String applicantLevel;

    @ApiModelProperty(value = "申请人级别描述")
    private String applicantLevelTxt;

    @ApiModelProperty(value = "所属公司编号")
    private String company;

    @ApiModelProperty(value = "所属公司名称")
    private String companyTxt;

    @ApiModelProperty(value = "所属部门ID")
    private String department;

    @ApiModelProperty(value = "所属部门")
    private String departmentTxt;

    @ApiModelProperty(value = "销售组织")
    private String vkorg;

    @ApiModelProperty(value = "销售组织名称")
    private String vkorgTxt;

    @ApiModelProperty(value = "公司代码")
    private String bukrs;

    @ApiModelProperty(value = "公司描述")
    private String buktx;

    @ApiModelProperty(value = "记账日期")
    private java.sql.Date bldat;

    @ApiModelProperty(value = "内部审批单号")
    private String orderid;

    @ApiModelProperty(value = "提交日期")
    private Date createAt;

    @ApiModelProperty(value = "提交人ID")
    private String createBy;

    @ApiModelProperty(value = "提交人")
    private String createByTxt;

    @ApiModelProperty(value = "最后修改日期")
    private Date lastModified;

    @ApiModelProperty(value = "最后修改人ID")
    private String lastModifiedBy;

    @ApiModelProperty(value = "最后修改人")
    private String lastModifiedByTxt;

    @ApiModelProperty(value = "附件数量")
    private BigDecimal attachNum;

    @ApiModelProperty(value = "附件编号")
    private String attachmentId;

    @ApiModelProperty(value = "业务类型")
    private String businessType;

    @ApiModelProperty(value = "业务类型描述")
    private String businessTypeTxt;

    @ApiModelProperty(value = "是否创建SAP凭证，01是，02否")
    private String createSapVoucher;

    @ApiModelProperty(value = "所属系统代码")
    private String kdgrp;

    @ApiModelProperty(value = "所属系统名称")
    private String ktext;

    @ApiModelProperty(value = "数据类型")
    private String dataType;

    @ApiModelProperty(value = "联系电话")
    private String telNum;

    @ApiModelProperty(value = "父流程流程实例号")
    private String parentProcessId;

    @ApiModelProperty(value = "父流程业务单号")
    private String parentBusinessId;

    @ApiModelProperty(value = "起始月份")
    private String startMonth;

    @ApiModelProperty(value = "终止月份")
    private String endMonth;

    @ApiModelProperty(value = "原因")
    private String optRsn;

    @ApiModelProperty(value = "原因描述")
    private String optRsnTxt;

    @ApiModelProperty(value = "备注")
    private String remarkTxt;

    @ApiModelProperty(value = "触发模式,01直接发起，02或空，其他流程发起")
    private String trigMode;

    @ApiModelProperty(value = "记账操作人")
    private String approver;

    @ApiModelProperty(value = "组织代码")
    private String orgId;

    @ApiModelProperty(value = "组织描述")
    private String orgTxt;

}
