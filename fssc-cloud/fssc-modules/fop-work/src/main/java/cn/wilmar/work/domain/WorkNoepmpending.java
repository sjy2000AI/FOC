package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.Version;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.util.Date;

/**
 * 非作业代办对象 work_noepmpending
 * 
 * @author KongJie
 * @date 2023-09-12
 */
@Data
public class WorkNoepmpending extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 单据号 */
    @Excel(name = "单据号")
    private Long billno;

    /** 代办天数 */
    @Excel(name = "代办天数")
    private Long pendingday;

    /** 优先级 */
    @Excel(name = "优先级")
    private String level;

    /** 流程类型 */
    @Excel(name = "流程类型")
    private String flowtype;

    /** 业务类型 */
    @Excel(name = "业务类型")
    private String businesstype;

    /** 公司代码 */
    @Excel(name = "公司代码")
    private String compayid;

    /** 提单人 */
    @Excel(name = "提单人")
    private String biller;

    /** 申请日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "申请日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date applydate;

    /** 任务创建日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "任务创建日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date taskdate;

    /** 任务名称 */
    @Excel(name = "任务名称")
    private String taskname;

    /** 任务类型 2 非epm作业 */
    @Excel(name = "任务类型 2 非epm作业")
    private String tasktype;

    /** 认领者id */
    @Excel(name = "认领者id")
    private String ownerid;

    /** 认领状态：0待认领 1 已认领 */
    @Excel(name = "认领状态：0待认领 1 已认领")
    private String ownerflag;

    /** 项目主题 */
    @Excel(name = "项目主题")
    private String project;

    /** 项目开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "项目开始时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date pstartime;

    /** 项目结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "项目结束时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date pendtime;

    /** 收款方名称 */
    @Excel(name = "收款方名称")
    private String payee;

    /** 标准名称 */
    @Excel(name = "标准名称")
    private String standard;

    /** 待办类型 */
    @Excel(name = "待办类型")
    private String pendingType;


    /** 是否删除【1是 0否】 */
    @Excel(name = "是否删除【1是 0否】")
    private Integer isDeleted;

    @Version
    private String version;
}
