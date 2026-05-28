package cn.wilmar.work.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 推进计划子对象 pending_plan
 *
 * @author shijunyi
 * @date 2023-12-07
 */
public class PendingPlan extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private Long id;

    /** 工单编号 */
    private Long workId;

    /** 推进进度 */
    @Excel(name = "推进进度")
    private String worklistAdvance;

    /** 填写时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "填写时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date filldate;

    /** 是否删除 */
    private String isDeleted;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }
    public void setWorkId(Long workId)
    {
        this.workId = workId;
    }

    public Long getWorkId()
    {
        return workId;
    }
    public void setWorklistAdvance(String worklistAdvance)
    {
        this.worklistAdvance = worklistAdvance;
    }

    public String getWorklistAdvance()
    {
        return worklistAdvance;
    }
    public void setFilldate(Date filldate)
    {
        this.filldate = filldate;
    }

    public Date getFilldate()
    {
        return filldate;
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
            .append("workId", getWorkId())
            .append("worklistAdvance", getWorklistAdvance())
            .append("filldate", getFilldate())
            .append("createTime", getCreateTime())
            .append("createBy", getCreateBy())
            .append("updateTime", getUpdateTime())
            .append("updateBy", getUpdateBy())
            .append("remark", getRemark())
            .append("isDeleted", getIsDeleted())
            .toString();
    }
}
