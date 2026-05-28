package cn.wilmar.system.domain;

import cn.hutool.core.date.DateTime;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Getter;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;
import java.util.List;

/**
 * 机器人监控平台对象 project_info
 *
 * @author lujunda
 * @date 2024-12-02
 */
@TableName("project_info")
@Data
public class ProInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 项目信息ID */
    private String projectId;

    /** 项目名称 */
    @Excel(name = "项目名称")
    private String projectName;

    /** 项目code */
    @Excel(name = "项目code")
    private String projectCode;

    /** RPA名称 */
    @Excel(name = "RPA名称")
    private String rpaName;

    /** 部门 */
    @Excel(name = "部门")
    private String department;

    /** 业务 */
    @Excel(name = "业务")
    private String business;

    /** 运行机器 */
    @Excel(name = "运行机器")
    private String useMachine;

    /** bat文件路径 */
    @Excel(name = "bat文件路径")
    private String batPath;

    /** 系统 */
    @Excel(name = "系统")
    private String projectSystem;

    /** 处理类型（1：邮件处理；2：EPM处理） */
    @Excel(name = "处理类型", readConverterExp = "1=：邮件处理；2：EPM处理")
    private Long dealType;

    /** 正式运行环境标识 */
    @Excel(name = "正式运行环境标识")
    private Integer formalFlg;

    /** 输出路径 */
    @Excel(name = "输出路径")
    private String outputPan;

    /** 跟进事务表名称 */
    @Excel(name = "跟进事务表名称")
    private String transactionDtName;

    /** 跟进事务表运行ID列名 */
    @Excel(name = "跟进事务表运行ID列名")
    private String transactionIdName;

    /** 删除标志 */
    @Excel(name = "删除标志")
    private Integer delFlg;

    /** 是否删除 1表示是 0表示否 */
    private String isDeleted;

    /** RPA文档地址 */
    @Excel(name = "RPA文档地址")
    private String fileUrl;

    /** 项目运行记录信息 */
    @TableField(exist = false)
    private List<ProjectRecord> projectRecordList;

    @Excel(name = "数字员工")
    private String digitalEmployees;

    @Excel(name = "开发者")
    private String projectDevolep;

    /** 项目proInfoFile存储记录 */
    @Getter
    @TableField(exist = false)
    public List<ProjectInfoFile> ProInfos;

    @Excel(name = "项目最高运行时长")
    private double projectHighTime;

    @Excel(name = "班次类型")
    private String classType;

    @Excel(name = "循环次数")
    private int cycleTime ;

    @Excel(name = "当前轮次")
    private int currentCycle ;

    @Excel(name = "间隔时间，单位：分钟")
    private int cycleTimePart ;

    /** 上班开始时间 */
    @JsonFormat(pattern = "HH:mm:ss",timezone="GMT+8")
    @Excel(name = "上班开始时间", width = 30, dateFormat = "HH:mm:ss")
    private LocalTime dayStartTime;

    /** 本轮次的开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "本轮次的开始时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime workStartTime;

    /** 本轮次的结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "本轮次的结束时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime workEndTime;

    /** 下次运行时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "下次运行时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime nextRunTime;

    /** 上线时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "上线时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime onlineTime;

    /** 是否上框架 1表示是 0表示否 */
    @Excel(name = "是否上框架")
    private int isFramework;

    /** 运行批次（按周运行1_2_3） */
    @Excel(name = "运行批次（按周运行1_2_3）")
    private String runBatch;
}
