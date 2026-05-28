package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;
import lombok.Getter;

import java.util.Date;
import java.util.List;

/**
 * 考勤记录对象 train_oa_check
 *
 * @author shijunyi
 * @date 2024-06-20
 */
@Data
@TableName("train_oa_check")
public class TrainOaCheck extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 序号 */
    private String id;

    /** 用户id */
    private Long userId;

    /** 用户名 */
    @Excel(name = "用户名")
    private String userName;

    /** 域账号 */
    private String systemName;

    /** 部门id */
    private Long deptId;

    /** 部门名 */
    @Excel(name = "部门名")
    private String deptName;

    /**
     * 部门名集合
     */
    @TableField(exist = false)
    private List deptNameList;

    /** 考勤日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "考勤日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date oaDate;


    @TableField(exist = false)
    private String oaDateSort;

    @TableField(exist = false)
    private String beginDatetime;

    @TableField(exist = false)
    private String endDatetime;

    /** 上班打卡 */
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "上班打卡", width = 30, dateFormat = "HH:mm:ss")
    private String morningTime;

    /**
     * 上班打卡集合
     */
    @TableField(exist = false)
    private List isMorningList;

    /** 下班打卡 */
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "下班打卡", width = 30, dateFormat = "HH:mm:ss")
    private String afternoonTime;

    /**
     * 上班打卡集合
     */
    @TableField(exist = false)
    private List isAfternoonList;

    /** 上午打卡情况 */
    @Excel(name = "上午打卡情况",readConverterExp = "1=正常打卡,2=未打卡,3=异常打卡,4=上午打卡迟到,5=下午签退早退,6=下午签到迟到并且签退早退,7=下午签到迟到,8=补卡,219=年假,214=事假,266=调休,216=病假,220=婚假,224=孕检假,223=陪产假,225=产前假,227=哺乳假,222=产假,221=丧假,228=工伤假,267=流产假,268=计生假,226=授乳假,312=其他假,579=育儿假,581=护理假")
    private String isMorning;

    /** 下午打卡情况 */
    @Excel(name = "下午打卡情况",readConverterExp = "1=正常打卡,2=未打卡,3=异常打卡,4=上午打卡迟到,5=下午签退早退,6=下午签到迟到并且签退早退,7=下午签到迟到,8=补卡,219=年假,214=事假,266=调休,216=病假,220=婚假,224=孕检假,223=陪产假,225=产前假,227=哺乳假,222=产假,221=丧假,228=工伤假,267=流产假,268=计生假,226=授乳假,312=其他假,579=育儿假,581=护理假")
    private String isAfternoon;

    @Excel(name="备注")
    private String remark;

    @Getter
    @TableField(exist = false)
    private List<TrainOaCheckInfo> trainOaCheckInfos;

    /** 是否删除 */
    @TableLogic
    private String isDeleted;

    /** 实习生 */
    private String userPost;

    @Excel(name="是否归档")
    private Integer isReportState;

    public void setTrainOaCheckInfos(List<TrainOaCheckInfo> trainOaCheckInfos) {
        this.trainOaCheckInfos = trainOaCheckInfos;
    }
}
