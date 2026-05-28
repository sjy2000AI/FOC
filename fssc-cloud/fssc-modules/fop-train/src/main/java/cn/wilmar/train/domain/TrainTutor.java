package cn.wilmar.train.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 带教管理对象 train_tutor
 *
 * @author shijunyi
 * @date 2024-02-03
 */
@Data
public class TrainTutor extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private Long id;

    /** 乐观锁版本号 */
    private Long version;

    /** 是否删除 */
    private String isDeleted;

    /** 员工姓名 */
    @Excel(name = "员工姓名")
    private String nickName;

    /** 员工编号 */
    @Excel(name = "员工编号")
    private String userCode;

    /** 所属公司 */
    @Excel(name = "所属公司")
    private String myCompany;

    /** 所属部门 */
    @Excel(name = "所属部门")
    private String myDept;

    /** 所属组别 */
    @Excel(name = "所属组别")
    private String myTeam;

    /** 所属岗位 */
    @Excel(name = "所属岗位")
    private String myPost;

    /** 入职日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "入职日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date entryDay;

    /** 转正日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "转正日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date convertionDay;

    /** 员工状态 */
    @Excel(name = "员工状态")
    private String status;

    /** 指导人id */
    private Long mentorId;

    /** 指导人姓名 */
    @Excel(name = "指导人姓名")
    private String mentorName;

    /** 指导人部门 */
    @Excel(name = "指导人部门")
    private String mentorDept;

    /** 指导人组别 */
    @Excel(name = "指导人组别")
    private String mentorTeam;

    /** 指导人是否在职 */
    @Excel(name = "指导人是否在职")
    private String mentorStatus;

    /** 带教起始 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "带教起始", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date beginTime;

    /** 带教截止 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "带教截止", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /** 指导天数 */
    @Excel(name = "指导天数")
    private Long days;

    /** 带教计划 */
    private String tutorSchedule;

    /** 绩效跟踪 */
    private String tutorPerformance;



}
