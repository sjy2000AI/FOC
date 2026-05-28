package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Getter;

import java.sql.Time;
import java.util.Date;
import java.util.List;

/**
 * 我的培训通知对象 train_offline_issue_sub
 *
 * @author shijunyi
 * @date 2024-07-15
 */
@Data
@TableName("train_offline_issue_sub")
public class TrainOfflineIssueSub extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 培训编码 */
    @Excel(name = "培训编码")
    private String trainId;

    /** 培训日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @TableField(exist = false)
    @Excel(name = "培训日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date trainDate;

    @TableField(exist = false)
    private String trainDateSort;

    /** 培训地点 */
    @TableField(exist = false)
    @Excel(name = "培训地点")
    private String trainPlace;

    /** 开始时间 */
    @TableField(exist = false)
    @Excel(name = "开始时间", width = 30, dateFormat = "HH:mm:ss")
    private Time happenTime;

    /** 结束时间 */
    @TableField(exist = false)
    @Excel(name = "结束时间", width = 30, dateFormat = "HH:mm:ss")
    private Time endTime;

    /** 课程时长 */
    @TableField(exist = false)
    @Excel(name = "课程时长")
    private Long trainTime;

    /** 培训主题 */
    @TableField(exist = false)
    @Excel(name = "培训主题")
    private String subject;

    /** 培训性质 */
    @TableField(exist = false)
    @Excel(name = "培训性质",readConverterExp = "1=必修,2=选修")
    private String nature;

    /** 培训讲师 */
    @TableField(exist = false)
    @Excel(name = "培训讲师")
    private String lecturer;

    /** 培训公司 */
    @TableField(exist = false)
    @Excel(name = "培训公司")
    private String trainCompany;

    /** 培训部门 */
    @TableField(exist = false)
    @Excel(name = "培训部门")
    private String trainDept;

    /** 培训组别 */
    @TableField(exist = false)
    @Excel(name = "培训组别")
    private String trainGroup;


    /** 培训状态 */
    @Excel(name = "状态",readConverterExp = "1=待报名,2=已报名,3=待参训,4=已参训")
    private String subState;

    /** 角色 */
    @Excel(name = "角色")
    private String role;

    /** 接收人usercode */
    private String userCode;

    /** 参训人姓名 */
    @Getter
    private String attendName;

    /** 是否删除 */
    @Getter
    @TableLogic
    private Integer isDeleted;

    @Getter
    @TableField(exist = false)
    private List<TrainOfflineIssueInfo> trainOfflineIssueInfos;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTrainId() {
        return trainId;
    }

    public void setTrainId(String trainId) {
        this.trainId = trainId;
    }

    public String getSubState() {
        return subState;
    }

    public void setSubState(String subState) {
        this.subState = subState;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getUserCode() {
        return userCode;
    }

    public void setUserCode(String userCode) {
        this.userCode = userCode;
    }


    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    public void setAttendName(String attendName) {
        this.attendName = attendName;
    }

    public void setTrainOfflineIssueInfos(List<TrainOfflineIssueInfo> trainOfflineIssueInfos) {
        this.trainOfflineIssueInfos = trainOfflineIssueInfos;
    }
}
