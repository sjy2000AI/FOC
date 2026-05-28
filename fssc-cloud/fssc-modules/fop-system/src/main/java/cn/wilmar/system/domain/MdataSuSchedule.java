package cn.wilmar.system.domain;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * SU客服排班对象 mdata_su_schedule
 * 
 * @author lujunda
 * @date 2025-09-24
 */
@Data
public class MdataSuSchedule extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 分类 */
    @Excel(name = "分类")
    private String scheduleType;

    /** 姓名 */
    @Excel(name = "姓名")
    private String scheduleName;

    /** 状态 */
    @Excel(name = "状态")
    private String scheduleStates;

    /** 日期 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    @Excel(name = "日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date scheduleDate;

    /** 账号状态（0：下线，1：上线，2：测试，3：试运行） */
    @Excel(name = "岗位职责")
    private String scheduleDesc;

    /** 当前总量 */
    @Excel(name = "当前总量")
    private String currentNum;

    /** 日总量 */
    @Excel(name = "日总量")
    private Long dayNum;

    /** am总量 */
    @Excel(name = "am总量")
    private Long amNum;

    /** pm总量 */
    @Excel(name = "pm总量")
    private Long pmNum;

    /** 乐观锁版本号 */
    @Version
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    @TableLogic
    private String isDeleted;

    /** 日期 开始时间*/
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date scheduleDateStart;

    /** 日期 结束时间*/
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date scheduleDateEnd;
}
