package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.sql.Time;
import java.util.Date;

/**
 * 培训记录对象 train_offline_upload
 * 
 * @author shijunyi
 * @date 2024-07-25
 */
@Data
@TableName("train_offline_upload")
public class TrainOfflineUpload extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private String id;

    /** 培训编码 */
    @Excel(name = "培训编码")
    private String trainId;

    /** 培训日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "培训日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date trainDate;

    @TableField(exist = false)
    private String trainDateSort;

    /** 培训地点 */
    @Excel(name = "培训地点")
    private String trainPlace;

    /** 开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "开始时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date happenTime;

    /** 结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "结束时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /** 课程时长 */
    @Excel(name = "课程时长")
    private Long trainTime;

    /** 培训主题 */
    @Excel(name = "培训主题")
    private String subject;

    /** 培训性质 */
    @Excel(name = "培训性质")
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
    @Excel(name = "培训对象")
    private String object;

    /** 考核形式 */
    @Excel(name = "考核形式")
    private String testForm;

    /** 状态1已归档 2未归档 */
    @Excel(name = "状态1已归档 2未归档")
    private String state;

    /** 培训备注 */
    private String trainRemark;

    /** 培训范围 */
    private String trainLevel;

    /** 培训人数 */
    private Long trainNumber;

    /** 满意度均分 */
    private Long markAverage;

    /** 是否删除 */
    @TableLogic
    private Integer isDeleted;



}
