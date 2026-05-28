package cn.wilmar.system.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.ruoyi.common.core.xss.Xss;
import lombok.Getter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;

/**
 * 通知公告表 sys_notice
 *
 * @author ruoyi
 */
public class SysNotice extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 公告ID */
    private Long noticeId;

    /** 公告标题 */
    private String noticeTitle;

    /** 公告类型（1通知 2公告） */
    private String noticeType;

    /** 公告内容 */
    private String noticeContent;

    /** 公告状态（0正常 1关闭） */
    private String status;
    private String userCode;

    public void setNumber(String number) {
        this.number = number;
    }

    @Getter
    private String number;

    @Getter
    @TableField("user_name")
    private String username;
    private String noticeState;

    /**
     * 提醒类型（线下培训用）：SEND / BEFORE_10_MIN
     */
    private String remindType;

    /** 公司 */
    @Getter
    private String company;

    @Getter
    private String dept;

    @Getter
    private String team;

    @Getter
    private String tag;
    @Getter
    private Long deptId;

    @Getter
    private String top;

    @Getter
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date topTime;

    @Getter
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date topEnd;

    @Getter
    private String isDeleted;

    @Getter
    @TableField(exist = false)
    private List<SysNoticeInfo> noticeInfos;

    public void setNoticeInfos(List<SysNoticeInfo> noticeInfos) {
        this.noticeInfos = noticeInfos;
    }

    @Getter
    @TableField(exist = false)
    private List<String> fileList;

    @Getter
    @TableField(exist = false)
    private String nums;


    @Getter
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date beginCreateTime;


    @Getter
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date endCreateTime;


    @Getter
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date beginTop;



    @Getter
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date endTop;


    @Getter
    private String topStatus;

    public void setTopStatus(String topStatus) {
        this.topStatus = topStatus;
    }


    public void setNums(String nums) {
        this.nums = nums;
    }

    public void setFileList(List<String> fileList) {
        this.fileList = fileList;
    }

    /**
     * 排序类
     */
    @Getter
    private String createTimeSort;
    public String getUserCode() {
        return userCode;
    }

    public void setUserCode(String userCode) {
        this.userCode = userCode;
    }

    @Getter
    @TableField(exist = false)
    private String isRead;

    public void setIsRead(String isRead) {
        this.isRead = isRead;
    }

    public String getNoticeState() {
        return noticeState;
    }

    public void setNoticeState(String noticeState) {
        this.noticeState = noticeState;
    }

    public String getRemindType() {
        return remindType;
    }

    public void setRemindType(String remindType) {
        this.remindType = remindType;
    }

    public Long getNoticeId()
    {
        return noticeId;
    }

    public void setNoticeId(Long noticeId)
    {
        this.noticeId = noticeId;
    }

    public void setNoticeTitle(String noticeTitle)
    {
        this.noticeTitle = noticeTitle;
    }

    @Xss(message = "公告标题不能包含脚本字符")
    @NotBlank(message = "公告标题不能为空")
    @Size(min = 0, max = 50, message = "公告标题不能超过50个字符")
    public String getNoticeTitle()
    {
        return noticeTitle;
    }

    public void setNoticeType(String noticeType)
    {
        this.noticeType = noticeType;
    }

    public String getNoticeType()
    {
        return noticeType;
    }

    public void setNoticeContent(String noticeContent)
    {
        this.noticeContent = noticeContent;
    }

    public String getNoticeContent()
    {
        return noticeContent;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getStatus()
    {
        return status;
    }

    public void setCreateTimeSort(String createTimeSort) {
        this.createTimeSort = createTimeSort;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setDept(String dept) {
        this.dept = dept;
    }

    public void setDeptId(Long deptId) {
        this.deptId = deptId;
    }

    public void setTeam(String team) {
        this.team = team;
    }

    public void setTop(String top) {
        this.top = top;
    }

    public void setTopTime(Date topTime) {
        this.topTime = topTime;
    }

    public void setIsDeleted(String isDeleted) {
        this.isDeleted = isDeleted;
    }

    public void setTopEnd(Date topEnd) {
        this.topEnd = topEnd;
    }

    public void setBeginCreateTime(Date beginCreateTime) {
        this.beginCreateTime = beginCreateTime;
    }

    public void setEndCreateTime(Date endCreateTime) {
        this.endCreateTime = endCreateTime;
    }

    public void setBeginTop(Date beginTop) {
        this.beginTop = beginTop;
    }

    public void setEndTop(Date endTop) {
        this.endTop = endTop;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
                .append("noticeId", getNoticeId())
                .append("noticeTitle", getNoticeTitle())
                .append("noticeType", getNoticeType())
                .append("noticeContent", getNoticeContent())
                .append("status", getStatus())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .append("userCode", getUserCode())
                .append("noticeState", getNoticeState())
                .append("remindType", getRemindType())
                .toString();
    }

}
