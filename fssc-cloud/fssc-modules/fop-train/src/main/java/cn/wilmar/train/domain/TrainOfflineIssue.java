package cn.wilmar.train.domain;

import cn.hutool.core.date.DateTime;
import cn.wilmar.train.domain.vo.TrainSessionNotify;
import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;
import lombok.Getter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.sql.Time;
import java.util.Date;
import java.util.List;

/**
 * 线下培训发布查询对象 train_offline_issue
 *
 * @author ruoyi
 * @date 2023-10-10
 */
@TableName("train_offline_issue")
@Data
public class TrainOfflineIssue extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private String id;

    /** 是否删除 */
    @Getter
    @TableLogic
    private Integer isDeleted;

    /** 培训编码 */
    @Excel(name = "培训编码")
    private String trainId;

    /** 培训日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "培训日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date trainDate;

    @TableField(exist = false)
    private String trainDateSort;

    @TableField(exist = false)
    private String beginDatetime;
    @TableField(exist = false)
    private String endDatetime;

    /** 培训地点 */
    @Excel(name = "培训地点")
    private String trainPlace;

    /** 开始时间 */
    @Excel(name = "开始时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date happenTime;

    /** 结束时间 */
    @Excel(name = "结束时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /** 课程时长 */
    @Excel(name = "课程时长")
    private Long trainTime;

    /** 培训主题 */
    @Excel(name = "培训主题")
    private String subject;

    /** 培训性质 */
    @Excel(name = "培训性质",readConverterExp = "1=必修,2=选修")
    private String nature;

    /** 培训讲师 */
    @Excel(name = "培训讲师")
    private String lecturer;

    /** 培训公司 */
    @Excel(name = "培训公司")
    private String trainCompany;

    /** 培训部门 */
    @Excel(name = "培训部门")
    private String trainDept;

    /** 培训组别 */
    @Excel(name = "培训组别")
    private String trainGroup;

    /** 培训对象 */
    @Excel(name = "培训对象",readConverterExp = "1=新员工,2=实习生,3=在职员工,4=全体员工")
    private String object;

    /** 考核形式 */
    @Excel(name = "考核形式",readConverterExp = "1=随堂测验,2=实操,3=课堂提问,4=其他,5=暂无")
    private String testForm;

    /** 状态 */
    @Excel(name = "状态",readConverterExp = "1=待发布,2=已发布")
    private String state;

    /** 查看附件 */
    private String trainFile;

    /** 培训备注 */
    @Excel(name = "培训备注")
    private String trainRemark;

    /** 培训范围 */
    @Excel(name = "培训范围",readConverterExp = "1=公司级,2=部门级,3=跨部门,4=组内,5=跨组,6=对外培训")
    private String trainLevel;

    /** 循环来源 */
    private String loopSource;

    /** 流程编号 */
    private String processNumber;

    /** 文档风险等级 */
    private String documentRisk;

    /** 文档类型 */
    private String documentType;

    /** 成本分类 */
    private String costClass;

    /** 问题描述 */
    private String issueDesc;

    /** 循环问题主类型 */
    private String loopIssueMajorType;

    /** 循环问题中类型 */
    private String loopIssueMidType;

    /** 循环问题子类型 */
    private String loopIssueMinorType;

    /** 是否为质量事故（布尔类型） */
    private Boolean isQualityAccident;

    /** 检查点 */
    private String checkPoint;

    /** 计划完成时间 */
    private Date estFinishDate;

    /** 绩效指标配置子信息 */
    @TableField(exist = false)
    @Excel(name = "场次信息")
    private List<TrainOfflineIssueTime> trainSessionList;

    @TableField(exist = false)
    private List<TrainOfflineIssueInfo> trainOfflineIssueInfos;

    @TableField(exist = false)
    private List<TrainSessionNotify> notifyList;

    @TableField(exist = false)
    private String keyword;

    public List<TrainOfflineIssueInfo> getTrainOfflineIssueInfos() {
        return trainOfflineIssueInfos;
    }

    public void setTrainOfflineIssueInfos(List<TrainOfflineIssueInfo> trainOfflineIssueInfos) {
        this.trainOfflineIssueInfos = trainOfflineIssueInfos;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getId()
    {
        return id;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    public void setTrainId(String trainId)
    {
        this.trainId = trainId;
    }

    public String getTrainId()
    {
        return trainId;
    }
    public void setTrainDate(Date trainDate)
    {
        this.trainDate = trainDate;
    }

    public Date getTrainDate()
    {
        return trainDate;
    }
    public void setTrainPlace(String trainPlace)
    {
        this.trainPlace = trainPlace;
    }

    public String getTrainPlace()
    {
        return trainPlace;
    }
    public void setTrainTime(Long trainTime)
    {
        this.trainTime = trainTime;
    }

    public Long getTrainTime()
    {
        return trainTime;
    }
    public void setSubject(String subject)
    {
        this.subject = subject;
    }

    public String getSubject()
    {
        return subject;
    }
    public void setNature(String nature)
    {
        this.nature = nature;
    }

    public String getNature()
    {
        return nature;
    }
    public void setLecturer(String lecturer)
    {
        this.lecturer = lecturer;
    }

    public String getLecturer()
    {
        return lecturer;
    }
    public void setTrainCompany(String trainCompany)
    {
        this.trainCompany = trainCompany;
    }

    public String getTrainCompany()
    {
        return trainCompany;
    }
    public void setTrainDept(String trainDept)
    {
        this.trainDept = trainDept;
    }

    public String getTrainDept()
    {
        return trainDept;
    }
    public void setTrainGroup(String trainGroup)
    {
        this.trainGroup = trainGroup;
    }

    public String getTrainGroup()
    {
        return trainGroup;
    }
    public void setObject(String object)
    {
        this.object = object;
    }

    public String getObject()
    {
        return object;
    }
    public void setTestForm(String testForm)
    {
        this.testForm = testForm;
    }

    public String getTestForm()
    {
        return testForm;
    }
    public void setState(String state)
    {
        this.state = state;
    }

    public String getState()
    {
        return state;
    }
    public void setTrainFile(String trainFile)
    {
        this.trainFile = trainFile;
    }

    public String getTrainFile()
    {
        return trainFile;
    }
    public void setTrainRemark(String trainRemark)
    {
        this.trainRemark = trainRemark;
    }

    public String getTrainRemark()
    {
        return trainRemark;
    }
    public void setTrainLevel(String trainLevel)
    {
        this.trainLevel = trainLevel;
    }

    public String getTrainLevel()
    {
        return trainLevel;
    }

    public String getLoopSource() {
        return loopSource;
    }

    public void setLoopSource(String loopSource) {
        this.loopSource = loopSource;
    }

    public String getProcessNumber() {
        return processNumber;
    }

    public void setProcessNumber(String processNumber) {
        this.processNumber = processNumber;
    }

    public String getDocumentRisk() {
        return documentRisk;
    }

    public void setDocumentRisk(String documentRisk) {
        this.documentRisk = documentRisk;
    }

    public String getDocumentType() {
        return documentType;
    }

    public void setDocumentType(String documentType) {
        this.documentType = documentType;
    }

    public String getCostClass() {
        return costClass;
    }

    public void setCostClass(String costClass) {
        this.costClass = costClass;
    }

    public String getIssueDesc() {
        return issueDesc;
    }

    public void setIssueDesc(String issueDesc) {
        this.issueDesc = issueDesc;
    }

    public String getLoopIssueMajorType() {
        return loopIssueMajorType;
    }

    public void setLoopIssueMajorType(String loopIssueMajorType) {
        this.loopIssueMajorType = loopIssueMajorType;
    }

    public String getLoopIssueMidType() {
        return loopIssueMidType;
    }

    public void setLoopIssueMidType(String loopIssueMidType) {
        this.loopIssueMidType = loopIssueMidType;
    }

    public String getLoopIssueMinorType() {
        return loopIssueMinorType;
    }

    public void setLoopIssueMinorType(String loopIssueMinorType) {
        this.loopIssueMinorType = loopIssueMinorType;
    }

    public Boolean getQualityAccident() {
        return isQualityAccident;
    }

    public void setQualityAccident(Boolean qualityAccident) {
        isQualityAccident = qualityAccident;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
                .append("id", getId())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .append("isDeleted", getIsDeleted())
                .append("trainId", getTrainId())
                .append("trainDate", getTrainDate())
                .append("trainPlace", getTrainPlace())
                .append("happenTime", getHappenTime())
                .append("endTime", getEndTime())
                .append("trainTime", getTrainTime())
                .append("subject", getSubject())
                .append("nature", getNature())
                .append("lecturer", getLecturer())
                .append("trainCompany", getTrainCompany())
                .append("trainDept", getTrainDept())
                .append("trainGroup", getTrainGroup())
                .append("object", getObject())
                .append("testForm", getTestForm())
                .append("state", getState())
                .append("trainFile", getTrainFile())
                .append("trainRemark", getTrainRemark())
                .append("trainLevel", getTrainLevel())
                .toString();
    }
}
