package cn.wilmar.train.domain;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 培训测试成绩对象 train_offline_attend_user_score
 * 
 * @author shijunyi
 * @date 2026-03-30
 */
@Data
@TableName("train_offline_attend_user_score")
public class TrainOfflineAttendUserScore extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 序号 */
    private String id;

    /** 关联场次 */
    private String relatedId;

    /** 员工编号 */
    @Excel(name = "员工号")
    private String userCode;

    /** 员工姓名 */
    @Excel(name = "员工姓名")
    private String nickName;

    /** 所属公司 */
    private String myCompany;

    /** 所属部门 */
    @Excel(name = "部门")
    private String myDept;

    /** 所属组别 */
    private String myTeam;

    /** 提交时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "提交时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date submitTime;

    /** 成绩 */
    @Excel(name = "成绩")
    private Long attendScore;

    /** 是否删除【1是 0否】 */
    @Excel(name = "是否达标")
    private String isOk;


    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;



}
