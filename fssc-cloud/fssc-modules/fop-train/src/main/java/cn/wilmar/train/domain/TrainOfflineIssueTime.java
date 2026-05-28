package cn.wilmar.train.domain;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 培训场次信息对象 train_offline_issue_time
 *
 * @author shijunyi
 * @date 2026-03-25
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("train_offline_issue_time")
public class TrainOfflineIssueTime extends BaseEntity
{
    /** $column.columnComment */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 关联主表id */
    private String relatedId;

    /** 培训通知单号 */
    @Excel(name = "培训通知单号")
    private String trainId;

    /** 培训主题 */
    @Excel(name = "培训主题")
    private String subject;

    /** 开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "培训开始时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date happenTime;

    /** 结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "培训结束时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /** 培训讲师 */
    @Excel(name = "培训讲师")
    private String lecturer;

    /** 子标题 */
//    @Excel(name = "子标题")
    private String trainRemark;


    /** 受训部门 */
    @Excel(name = "培训部门")
    private String attendDept;

    /** 培训地点 */
//    @Excel(name = "培训地点")
    private String trainPlace;

    /** 总培训时长 */
    @Excel(name = "总培训时长")
    private BigDecimal totalHours;

    /** 计划人数 */
    @Excel(name = "计划人数")
    private Integer attendNumber;

    /** 出勤人数 */
    @Excel(name = "出勤人数")
    private Integer trueNumber;

    /** 签到率 */
    @Excel(name = "出勤率")
    private BigDecimal attendPercent;

    /** 考核人数 */
    @Excel(name = "考核人数")
    private Integer testNumber;

    /** 合格人数 */
    @Excel(name = "合格人数")
    private Integer testRightNumber;

    /** 合格率 */
    @Excel(name = "合格率")
    private BigDecimal testRightPercent;

    /** 培训课件 */
    @Excel(name = "培训课件")
    private String trainSubject;

    @TableField(exist = false)
    private String beginDatetime;
    @TableField(exist = false)
    private String endDatetime;


    @TableField(exist = false)
    private String beginTrueTime;
    @TableField(exist = false)
    private String endTrueTime;



    /** 实际培训时间 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
//    @Excel(name = "实际培训时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date trueTime;

    /** 状态 */
//    @Excel(name = "状态")
    private String state;


    /** 平均成绩 */
//    @Excel(name = "平均成绩")
    private BigDecimal averScore;

    @TableField(exist = false)
    private List<TrainParticipant> requiredUsers;

    @TableField(exist = false)
    private List<TrainParticipant> optionalUsers;

    /**
     * 通知内容（前端回传，仅用于发送系统消息/任务表，不落库）
     */
    @TableField(exist = false)
    private String content;

    /**
     * 提醒类型：SEND(立即发送)、BEFORE_10_MIN(提前10分钟)
     */
    @TableField(exist = false)
    private String remindTime;

    /**
     * 计划发送时间（通常等于场次开始时间，由前端回传）
     */
    @TableField(exist = false)
    private Date planSendTime;

    /**
     * 渠道（如 SYSTEM_MSG），用于任务表 notice_type
     */
    @TableField(exist = false)
    private String channels;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    /** 乐观锁版本号 */
    private Integer version;

    @TableField(exist = false)
    private List<FileInfo> lessons;

    @TableField(exist = false)
    private List<PhotoInfo> photos;

    @TableField(exist = false)
    private String keyword;
}
