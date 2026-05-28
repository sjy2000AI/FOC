package cn.wilmar.system.domain;

import cn.wilmar.system.domain.vo.UploadFileVo;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.Date;
import java.util.List;

/**
 * RPA机器人监控平台对象 project_info
 * 
 * @author KongJie
 * @date 2023-09-15
 */
@Data
public class ProjectInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 项目信息ID */
    private Long projectId;

    /** RPA当前状态 */
    private Integer status;

    /** 项目名称 */
    @Excel(name = "项目名称")
    private String projectName;

    @Excel(name = "项目代码")
    private String projectCode;

    /** RPA名称 */
    @Excel(name = "RPA名称")
    private String rpaName;

    /** 部门 */
    @Excel(name = "部门")
    private String department;

    /** 业务 */
    @Excel(name = "业务")
    private String business;

    /** 运行机器 */
    @Excel(name = "运行机器")
    private String useMachine;

    /** 系统 */
    @Excel(name = "系统")
    private String projectSystem;

    /** 处理类型 */
    @Excel(name = "处理类型")
    private Integer dealType;

    /** 正式运行环境标识 */
    @Excel(name = "正式运行环境标识")
    private Integer formalFlg;

    /** 输出路径 */
    @Excel(name = "输出路径")
    private String outputPan;

    /** $column.columnComment */
    @Excel(name = "${comment}", readConverterExp = "$column.readConverterExp()")
    private String transactionDtName;

    /** $column.columnComment */
    @Excel(name = "${comment}", readConverterExp = "$column.readConverterExp()")
    private String transactionIdName;

    /** $column.columnComment */
    @Excel(name = "${comment}", readConverterExp = "$column.readConverterExp()")
    private String recordName;

    /** 删除标志 */
    private Integer delFlg;

    /** 创建时间 */
    private Date createTime;
    /** 创建人员 */
    private String createBy;

    /** 更新时间 */
    private Date updateTime;
    /** 更新人员 */
    private String updateBy;

    /** 项目运行记录信息 */
    private List<ProjectRecord> projectRecordList;

    /**
     * RPA对应的文档列表
     */
    private List<UploadFileVo> fileVoList;


    public void setProjectId(Long projectId) 
    {
        this.projectId = projectId;
    }

    public Long getProjectId() 
    {
        return projectId;
    }
    public void setProjectName(String projectName) 
    {
        this.projectName = projectName;
    }

    public String getProjectName() 
    {
        return projectName;
    }
    public void setRpaName(String rpaName) 
    {
        this.rpaName = rpaName;
    }

    public String getRpaName() 
    {
        return rpaName;
    }
    public void setDepartment(String department) 
    {
        this.department = department;
    }

    public String getDepartment() 
    {
        return department;
    }
    public void setBusiness(String business) 
    {
        this.business = business;
    }

    public String getBusiness() 
    {
        return business;
    }
    public void setUseMachine(String useMachine) 
    {
        this.useMachine = useMachine;
    }

    public String getUseMachine() 
    {
        return useMachine;
    }
    public void setProjectSystem(String projectSystem) 
    {
        this.projectSystem = projectSystem;
    }

    public String getProjectSystem() 
    {
        return projectSystem;
    }
    public void setDealType(Integer dealType) 
    {
        this.dealType = dealType;
    }

    public Integer getDealType() 
    {
        return dealType;
    }
    public void setFormalFlg(Integer formalFlg) 
    {
        this.formalFlg = formalFlg;
    }

    public Integer getFormalFlg() 
    {
        return formalFlg;
    }
    public void setOutputPan(String outputPan) 
    {
        this.outputPan = outputPan;
    }

    public String getOutputPan() 
    {
        return outputPan;
    }
    public void setTransactionDtName(String transactionDtName) 
    {
        this.transactionDtName = transactionDtName;
    }

    public String getTransactionDtName() 
    {
        return transactionDtName;
    }
    public void setTransactionIdName(String transactionIdName) 
    {
        this.transactionIdName = transactionIdName;
    }

    public String getTransactionIdName() 
    {
        return transactionIdName;
    }
    public void setRecordName(String recordName) 
    {
        this.recordName = recordName;
    }

    public String getRecordName() 
    {
        return recordName;
    }
    public void setDelFlg(Integer delFlg) 
    {
        this.delFlg = delFlg;
    }

    public Integer getDelFlg() 
    {
        return delFlg;
    }
    public void setCreateBy(String createBy)
    {
        this.createBy = createBy;
    }

    public String getCreateBy()
    {
        return createBy;
    }
    public void setUpdateBy(String updateBy)
    {
        this.updateBy = updateBy;
    }

    public String getUpdateBy()
    {
        return updateBy;
    }

    public List<ProjectRecord> getProjectRecordList()
    {
        return projectRecordList;
    }

    public void setProjectRecordList(List<ProjectRecord> projectRecordList)
    {
        this.projectRecordList = projectRecordList;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("projectId", getProjectId())
            .append("projectName", getProjectName())
            .append("rpaName", getRpaName())
            .append("department", getDepartment())
            .append("business", getBusiness())
            .append("useMachine", getUseMachine())
            .append("projectSystem", getProjectSystem())
            .append("dealType", getDealType())
            .append("formalFlg", getFormalFlg())
            .append("outputPan", getOutputPan())
            .append("transactionDtName", getTransactionDtName())
            .append("transactionIdName", getTransactionIdName())
            .append("recordName", getRecordName())
            .append("remark", getRemark())
            .append("delFlg", getDelFlg())
            .append("createPerson", getCreateBy())
            .append("updatePerson", getUpdateBy())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .append("projectRecordList", getProjectRecordList())
            .toString();
    }
}
