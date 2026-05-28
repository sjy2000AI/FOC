package cn.wilmar.system.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.Date;

/**
 * 项目运行记录对象 project_record
 * 
 * @author KongJie
 * @date 2023-09-15
 */
public class ProjectRecord extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 项目运行记录ID */
    private int projectRecordId;

    /** 项目信息ID */
    @Excel(name = "项目信息ID")
    private String projectId;

    /** 项目名称 */
    @Excel(name = "项目名称")
    private String projectName;

    /** 运行机器 */
    @Excel(name = "运行机器")
    private String runMachine;

    /** 开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "开始时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    /** 结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "结束时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /** 删除标志 */
    @Excel(name = "删除标志")
    private Integer delFlg;

    /** 创建人员 */
    @Excel(name = "创建人员")
    private String createPerson;

    /** 更新人员 */
    @Excel(name = "更新人员")
    private String updatePerson;

    public void setProjectRecordId(int projectRecordId)
    {
        this.projectRecordId = projectRecordId;
    }

    public int getProjectRecordId()
    {
        return projectRecordId;
    }
    public void setProjectId(String projectId)
    {
        this.projectId = projectId;
    }

    public String getProjectId()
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
    public void setRunMachine(String runMachine) 
    {
        this.runMachine = runMachine;
    }

    public String getRunMachine() 
    {
        return runMachine;
    }
    public void setStartTime(Date startTime) 
    {
        this.startTime = startTime;
    }

    public Date getStartTime() 
    {
        return startTime;
    }
    public void setEndTime(Date endTime) 
    {
        this.endTime = endTime;
    }

    public Date getEndTime() 
    {
        return endTime;
    }
    public void setDelFlg(Integer delFlg) 
    {
        this.delFlg = delFlg;
    }

    public Integer getDelFlg() 
    {
        return delFlg;
    }
    public void setCreatePerson(String createPerson) 
    {
        this.createPerson = createPerson;
    }

    public String getCreatePerson() 
    {
        return createPerson;
    }
    public void setUpdatePerson(String updatePerson) 
    {
        this.updatePerson = updatePerson;
    }

    public String getUpdatePerson() 
    {
        return updatePerson;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("projectRecordId", getProjectRecordId())
            .append("projectId", getProjectId())
            .append("projectName", getProjectName())
            .append("runMachine", getRunMachine())
            .append("startTime", getStartTime())
            .append("endTime", getEndTime())
            .append("delFlg", getDelFlg())
            .append("createPerson", getCreatePerson())
            .append("updatePerson", getUpdatePerson())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
