package cn.wilmar.acrc.api.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;
import java.util.Map;


/**
 * @Description: CCP流程抬头表
 * @Author: xinpu
 * @Date: 2023-12-26 09:11
 * @Version: v1.0
 **/
@ApiModel(value = "CommCcpHead", description = "CCP流程抬头表")
@TableName(value = "comm_ccp_head")
@Data
public class CommCcpHead extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "序号", notes = "主键")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "业务单号", notes = "业务主键")
    @Excel(name = "业务单号")
    @TableField(fill = FieldFill.INSERT)
    private String businessId;

    @ApiModelProperty(value = "流程号")
    private String flowInstanceId;

    @ApiModelProperty(value = "流程类型")
    @Excel(name = "流程类型")
    private String procType;

    @ApiModelProperty(value = "流程类型描述")
    @Excel(name = "流程类型描述")
    private String procTypeTxt;

    @ApiModelProperty(value = "业务类型")
    @Excel(name = "业务类型")
    private String businessType;

    @ApiModelProperty(value = "业务类型描述")
    @Excel(name = "业务类型描述")
    private String businessTypeTxt;

    @ApiModelProperty(value = "前置流程标识", notes = "0-非前置流程，1-前置流程")
    private int advance;

    @ApiModelProperty(value = "申请人id")
    @Excel(name = "申请人id")
    private String applicant;

    @ApiModelProperty(value = "申请人姓名")
    @Excel(name = "申请人姓名")
    private String applicantTxt;

    @ApiModelProperty(value = "申请人级别")
    @Excel(name = "申请人级别")
    private String applicantLevel;

    @ApiModelProperty(value = "申请人级别描述")
    @Excel(name = "申请人级别描述")
    private String applicantLevelTxt;

    @ApiModelProperty(value = "申请人公司代码")
    @Excel(name = "申请人公司代码")
    private String company;

    @ApiModelProperty(value = "申请人公司名称")
    @Excel(name = "申请人公司名称")
    private String companyTxt;

    @ApiModelProperty(value = "申请人部门id")
    @Excel(name = "申请人部门id")
    private String department;

    @ApiModelProperty(value = "申请人部门名称")
    @Excel(name = "申请人部门名称")
    private String departmentTxt;

    @ApiModelProperty(value = "申请人联系电话")
    @Excel(name = "申请人联系电话")
    private String telNum;

    @ApiModelProperty(value = "附件数量")
    @Excel(name = "附件数量")
    private Integer attachNum;

    @ApiModelProperty(value = "附件id")
    @Excel(name = "附件id")
    private String attachmentId;

    @ApiModelProperty(value = "对账批次号")
    @Excel(name = "对账批次号")
    private String batchNo;

    @ApiModelProperty(value = "父流程单据号")
    @Excel(name = "父流程单据号")
    private String parentBusinessId;

    @ApiModelProperty(value = "父流程流程编号")
    @Excel(name = "父流程流程编号")
    private String parentProcessId;

    @ApiModelProperty(value = "销售组织代码")
    @Excel(name = "销售组织代码")
    private String salesOrg;

    @ApiModelProperty(value = "销售组织名称", notes = "业务主键")
    @Excel(name = "销售组织名称")
    private String salesOrgTxt;

    @ApiModelProperty(value = "公司性质（1营销公司）")
    @Excel(name = "公司性质（1营销公司）")
    private int gstype;

    @ApiModelProperty(value = "HR组织编码")
    @Excel(name = "HR组织编码")
    private String orgId;

    @ApiModelProperty(value = "HR组织描述")
    @Excel(name = "HR组织描述")
    private String orgTxt;

    @ApiModelProperty(value = "集团")
    @Excel(name = "集团")
    private String grpDesc;

    @ApiModelProperty(value = "系统代码")
    @Excel(name = "系统代码")
    private String sysCode;

    @ApiModelProperty(value = "系统名称")
    @Excel(name = "系统名称")
    private String sysTxt;

    @ApiModelProperty(value = "事业部代码")
    @Excel(name = "事业部代码")
    private String bu;

    @ApiModelProperty(value = "事业部名称")
    @Excel(name = "事业部名称")
    private String buTxt;

    @ApiModelProperty(value = "客户代码")
    @Excel(name = "客户代码")
    private String customer;

    @ApiModelProperty(value = "客户名称")
    @Excel(name = "客户名称")
    private String customerTxt;

    @ApiModelProperty(value = "客户组3编码")
    @Excel(name = "客户组3编码")
    private String kvgr3;

    @ApiModelProperty(value = "客户小类")
    private String zkhxldm;

    @ApiModelProperty(value = "销售地区编码")
    @Excel(name = "销售地区编码")
    private String bzirk;

    @ApiModelProperty(value = "流程状态")
    @Excel(name = "流程状态")
    private Integer procStatus;

    @ApiModelProperty(value = "备注")
    @Excel(name = "备注")
    private String remarks;

    @ApiModelProperty(value = "表单id")
    @TableField(exist = false)
    private Integer formId;

    @ApiModelProperty(value = "销售组织对应公司代码", notes = "业务主键")
    @Excel(name = "销售组织对应公司代码")
    @NotBlank(message = "{sapCompany}{canNotEmpty}")
    private String bukrs;

    @ApiModelProperty(value = "销售组织对应公司名称")
    @Excel(name = "销售组织对应公司名称")
    private String bukrsTxt;

    @ApiModelProperty(value = "提单人")
    @TableField(exist = false)
    private String createByTxt;

    @ApiModelProperty(value = "备用字段1")
    private String attr1;

    @ApiModelProperty(value = "是否部分清账，Y部分清账，N非部分清账")
    private String partStac;

    @ApiModelProperty(value = "盘盈亏是否完成：1-是 0-否")
    private Integer inventoryCompleted;

    @ApiModelProperty(value = "业务员域账号")
    private String saleEmployees;

    @ApiModelProperty(value = "开票方式")
    private String invoiceMethod;

    @ApiModelProperty(value = "开票方式描述")
    private String invoiceMethodTxt;

    @TableField(exist = false)
    @ApiModelProperty(value = "是否存在账扣", notes = "0:否;1:是")
    private Integer existAccountDeduction;

    @TableField(exist = false)
    @ApiModelProperty(value = "对账差异表头数据")
    private DiffFormBatchHead diffFormBatchHead;

    @TableField(exist = false)
    @ApiModelProperty(value = "流程参数Map")
    private transient Map<String, Object> flowParams;
}
