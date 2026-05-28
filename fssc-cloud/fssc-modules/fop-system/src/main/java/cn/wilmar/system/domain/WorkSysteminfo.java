package cn.wilmar.system.domain;

import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.List;

/**
 * 外联系统信息维护对象 work_systeminfo
 * 
 * @author KongJie
 * @date 2023-09-07
 */
@Data
public class WorkSysteminfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private Long id;

    /** 父菜单ID */
    private Long parentId;

    /** 系统ID */
    @Excel(name = "系统ID")
    private Long systemId;

    private List<Long> postIds;

    /** 关联系统名称 */
    @Excel(name = "关联系统名称")
    private String sysName;

    /** 是否公共账号 */
    @Excel(name = "是否公共账号")
    private Integer isPublic;

    /** 是否个人域账号登录 */
    @Excel(name = "是否个人域账号登录")
    private Integer isDomain;

    /** 系统网址 */
    @Excel(name = "系统网址")
    private String systemUrl;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setSysName(String sysName) 
    {
        this.sysName = sysName;
    }

    public String getSysName() 
    {
        return sysName;
    }
    public void setIsPublic(Integer isPublic) 
    {
        this.isPublic = isPublic;
    }

    public Integer getIsPublic() 
    {
        return isPublic;
    }
    public void setIsDomain(Integer isDomain) 
    {
        this.isDomain = isDomain;
    }

    public Integer getIsDomain() 
    {
        return isDomain;
    }
    public void setSystemUrl(String systemUrl) 
    {
        this.systemUrl = systemUrl;
    }

    public String getSystemUrl() 
    {
        return systemUrl;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("systemId", getSystemId())
            .append("parentId", getParentId())
            .append("sysName", getSysName())
            .append("isPublic", getIsPublic())
            .append("isDomain", getIsDomain())
            .append("systemUrl", getSystemUrl())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
