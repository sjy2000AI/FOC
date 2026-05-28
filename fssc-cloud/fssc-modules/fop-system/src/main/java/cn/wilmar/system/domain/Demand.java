package cn.wilmar.system.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.math.BigDecimal;
import java.util.Date;

/**
 * rpa业务需求平台对象 project_demand
 * 
 * @author shijunyi
 * @date 2023-10-20
 */
@Data
public class Demand extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 项目信息ID */
    private Long id;

    /** 需求来源 */
    @Excel(name = "需求来源")
    private String demandSource;

    /** 关键字 */
    @Excel(name = "关键字")
    private String demandKeyword;

    /** 业务分类 */
    @Excel(name = "业务分类")
    private String demandType;

    /** 需求概要 */
    @Excel(name = "需求概要")
    private String demandName;

    /** 需求描述 */
    @Excel(name = "需求描述")
    private String demandDesc;

    /** 请求人 */
    @Excel(name = "请求人")
    private String requestor;

    /** 业务部门 */
    @Excel(name = "业务部门")
    private String department;

    /** 目的 */
    @Excel(name = "目的")
    private String demandObjective;

    /** 范围 */
    @Excel(name = "范围")
    private String demandScope;

    /** 需求备注 */
    @Excel(name = "需求备注")
    private String demandRemark;

    /** 需求提出时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "需求提出时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date demandTime;

    /** 期望上线时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "期望上线时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date expectTime;

    /** 解决方案 */
    @Excel(name = "解决方案")
    private String output;

    /** 需求文档地址 */
    @Excel(name = "需求文档地址")
    private String fileUrl;

    /** 需求状态  */
    @Excel(name = "需求状态 ")
    private Integer demandFlg;

    /** 收益人天 */
    @Excel(name = "收益人天")
    private BigDecimal incomeDays;

    /** 输出路径 */
    @Excel(name = "输出路径")
    private String outputPan;

    /** 开发人天 */
    @Excel(name = "开发人天")
    private BigDecimal developDays;

    /** 开发对接 */
    @Excel(name = "开发对接")
    private String developName;

    /** 优先级 */
    @Excel(name = "优先级")
    private String level;

    /** 项目类型 */
    @Excel(name = "项目类型")
    private String projectType;

    /** 计划开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "计划开始时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date planStart;

    /** 计划结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "计划结束时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date planEnd;

    /** 实际结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "实际结束时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date actualEnd;

    /** 项目code  */
    @Excel(name = "项目code ")
    private String projectCode;

    /** 项目备注 */
    @Excel(name = "项目备注")
    private String projectRemark;

    /** 是否删除【1是 0否】 */
    private String isDeleted;

    /** 创建时间 */
    private Date createTime;
    /** 创建人员 */
    private String createBy;

    /** 更新时间 */
    private Date updateTime;
    /** 更新人员 */
    private String updateBy;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }
    public void setDemandSource(String demandSource) 
    {
        this.demandSource = demandSource;
    }

    public String getDemandSource() 
    {
        return demandSource;
    }
    public void setDemandKeyword(String demandKeyword) 
    {
        this.demandKeyword = demandKeyword;
    }

    public String getDemandKeyword() 
    {
        return demandKeyword;
    }
    public void setDemandType(String demandType) 
    {
        this.demandType = demandType;
    }

    public String getDemandType() 
    {
        return demandType;
    }
    public void setDemandName(String demandName) 
    {
        this.demandName = demandName;
    }

    public String getDemandName() 
    {
        return demandName;
    }
    public void setDemandDesc(String demandDesc) 
    {
        this.demandDesc = demandDesc;
    }

    public String getDemandDesc() 
    {
        return demandDesc;
    }
    public void setRequestor(String requestor) 
    {
        this.requestor = requestor;
    }

    public String getRequestor() 
    {
        return requestor;
    }
    public void setDepartment(String department) 
    {
        this.department = department;
    }

    public String getDepartment() 
    {
        return department;
    }
    public void setDemandObjective(String demandObjective) 
    {
        this.demandObjective = demandObjective;
    }

    public String getDemandObjective() 
    {
        return demandObjective;
    }
    public void setDemandScope(String demandScope) 
    {
        this.demandScope = demandScope;
    }

    public String getDemandScope() 
    {
        return demandScope;
    }
    public void setDemandRemark(String demandRemark) 
    {
        this.demandRemark = demandRemark;
    }

    public String getDemandRemark() 
    {
        return demandRemark;
    }
    public void setDemandTime(Date demandTime) 
    {
        this.demandTime = demandTime;
    }

    public Date getDemandTime() 
    {
        return demandTime;
    }
    public void setExpectTime(Date expectTime) 
    {
        this.expectTime = expectTime;
    }

    public Date getExpectTime() 
    {
        return expectTime;
    }
    public void setOutput(String output) 
    {
        this.output = output;
    }

    public String getOutput() 
    {
        return output;
    }
    public void setFileUrl(String fileUrl) 
    {
        this.fileUrl = fileUrl;
    }

    public String getFileUrl() 
    {
        return fileUrl;
    }
    public void setDemandFlg(Integer demandFlg) 
    {
        this.demandFlg = demandFlg;
    }

    public Integer getDemandFlg() 
    {
        return demandFlg;
    }
    public void setIncomeDays(BigDecimal incomeDays) 
    {
        this.incomeDays = incomeDays;
    }

    public BigDecimal getIncomeDays() 
    {
        return incomeDays;
    }
    public void setOutputPan(String outputPan) 
    {
        this.outputPan = outputPan;
    }

    public String getOutputPan() 
    {
        return outputPan;
    }
    public void setDevelopDays(BigDecimal developDays) 
    {
        this.developDays = developDays;
    }

    public BigDecimal getDevelopDays() 
    {
        return developDays;
    }
    public void setDevelopName(String developName) 
    {
        this.developName = developName;
    }

    public String getDevelopName() 
    {
        return developName;
    }
    public void setLevel(String level) 
    {
        this.level = level;
    }

    public String getLevel() 
    {
        return level;
    }
    public void setProjectType(String projectType) 
    {
        this.projectType = projectType;
    }

    public String getProjectType() 
    {
        return projectType;
    }
    public void setPlanStart(Date planStart) 
    {
        this.planStart = planStart;
    }

    public Date getPlanStart() 
    {
        return planStart;
    }
    public void setPlanEnd(Date planEnd) 
    {
        this.planEnd = planEnd;
    }

    public Date getPlanEnd() 
    {
        return planEnd;
    }
    public void setActualEnd(Date actualEnd) 
    {
        this.actualEnd = actualEnd;
    }

    public Date getActualEnd() 
    {
        return actualEnd;
    }
    public void setProjectCode(String projectCode) 
    {
        this.projectCode = projectCode;
    }

    public String getProjectCode() 
    {
        return projectCode;
    }
    public void setProjectRemark(String projectRemark) 
    {
        this.projectRemark = projectRemark;
    }

    public String getProjectRemark() 
    {
        return projectRemark;
    }
    public void setIsDeleted(String isDeleted) 
    {
        this.isDeleted = isDeleted;
    }

    public String getIsDeleted() 
    {
        return isDeleted;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("demandSource", getDemandSource())
            .append("demandKeyword", getDemandKeyword())
            .append("demandType", getDemandType())
            .append("demandName", getDemandName())
            .append("demandDesc", getDemandDesc())
            .append("requestor", getRequestor())
            .append("department", getDepartment())
            .append("demandObjective", getDemandObjective())
            .append("demandScope", getDemandScope())
            .append("demandRemark", getDemandRemark())
            .append("demandTime", getDemandTime())
            .append("expectTime", getExpectTime())
            .append("output", getOutput())
            .append("fileUrl", getFileUrl())
            .append("demandFlg", getDemandFlg())
            .append("incomeDays", getIncomeDays())
            .append("outputPan", getOutputPan())
            .append("developDays", getDevelopDays())
            .append("developName", getDevelopName())
            .append("level", getLevel())
            .append("projectType", getProjectType())
            .append("planStart", getPlanStart())
            .append("planEnd", getPlanEnd())
            .append("actualEnd", getActualEnd())
            .append("projectCode", getProjectCode())
            .append("projectRemark", getProjectRemark())
            .append("createBy", getCreateBy())
            .append("updateBy", getUpdateBy())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .append("isDeleted", getIsDeleted())
            .toString();
    }
}
