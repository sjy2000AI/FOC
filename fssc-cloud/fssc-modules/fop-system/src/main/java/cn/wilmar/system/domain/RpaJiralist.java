package cn.wilmar.system.domain;

import java.time.LocalDateTime;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 问题分析对象 rpa_jiralist
 *
 * @author kongjie
 * @date 2024-12-17
 */
@Data
public class RpaJiralist extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id序号 */
    private String id;

    /** 模块描述 */
    @Excel(name = "模块描述")
    private String moduleDesc;

    /** 登记月份 */
    @Excel(name = "登记月份")
    private String regMonth;

    /** 问题一类 */
    @Excel(name = "问题一类")
    private String reasonFirst;

    /** 问题二类 */
    @Excel(name = "问题二类")
    private String reasonSecond;

    /** 问题小类 */
    @Excel(name = "问题小类")
    private String reasonThird;

    /** 问题概述 */
    @Excel(name = "问题概述")
    private String reasonOverview;

    /** 项目名称 */
    @Excel(name = "项目名称")
    private String projectName;

    /** 原因 */
    @Excel(name = "原因")
    private String reason;

    /** 原因描述 */
    @Excel(name = "原因描述")
    private String reasonDesc;

    /** 解决方案 */
    @Excel(name = "解决方案")
    private String solutionDesc;

    /** 待办描述 */
    @Excel(name = "待办描述")
    private String pendingDesc;

    /** 方案分析 */
    @Excel(name = "方案分析")
    private String solutionAnalysis;

    /** jira单号 */
    @Excel(name = "jira单号")
    private String jiraNumber;

    /** jira状态 */
    @Excel(name = "jira状态")
    private String jiraState;

    /** 开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "开始时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime jiraStartTime;

    /** 结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "结束时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime jiraEndTime;

    /** 跟进人 */
    @Excel(name = "跟进人")
    private String followUper;

    /** 系统模块 */
    @Excel(name = "系统模块")
    private String systemModule;

    /** 运行机器 */
    @Excel(name = "运行机器")
    private String runMachine;

    /** 原运行名称 */
    @Excel(name = "原运行名称")
    private String runName;

    /** 是否为系统问题 */
    @Excel(name = "是否为系统问题")
    private String isSystemReason;

    /** 是否优化 */
    @Excel(name = "是否优化")
    private String isOptimize;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime jiraCreateTime;

    /** 关闭时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "关闭时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime jiraCloseTime;

    /** 单据状态 0 默认，1 是业务修改 2 是存档 */
    @Excel(name = "单据状态")
    private String jiraFlag;

    /** 标志*/
    private String remark;

    /** (开发)处理人 */
    @Excel(name = "(开发)处理人")
    private String assignee;

    /** (开发)处理人姓名 */
    @Excel(name = "(开发)处理人姓名")
    private String assigneeName;

    /** 问题类型 */
    @Excel(name = "问题类型")
    private String issueType;

    /** 待办描述 */
    @Excel(name = "jira建单人")
    private String jiraCreateBy;

    /** EPM类型 */
    @Excel(name = "EPM类型")
    private String epmCategory;
}
