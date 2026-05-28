package cn.wilmar.work.domain;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 绩效改进对象 work_performance_improve
 * 
 * @author lujunda
 * @date 2025-10-29
 */
@Data
public class PerformanceImprove extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private String id;

    /** 改进计划单号 */
    private String improveNumber;

    /** 员工ID */
    @Excel(name = "*员工ID")
    private String ownerId;

    /** 姓名 */
    @Excel(name = "*姓名")
    private String userName;

    /** 我的组别 */
    private String myTeam;

    /** 我的部门 */
    private String myDept;

    /** 改进人组别id */
    private String evaluationTeam;

    /** 考核周期 */
    @JsonFormat(pattern = "yyyy-MM",timezone="GMT+8")
    @Excel(name = "*考核周期")
    private Date evaluationCycle;

    /** 日均标准单处理量(绩效目标) */
    @Excel(name = "*日均标准单处理量(绩效目标)")
    private BigDecimal dayDocumentStandCountTarget;

    /** 日均标准单处理量(绩效完成) */
    @Excel(name = "*日均标准单处理量(绩效完成)")
    private BigDecimal dayDocumentStandCountFinished;

    /** 单据类型 */
    @Excel(name = "*单据类型")
    private String documentTypeDesc;

    /** 目标错误率 */
    @Excel(name = "*目标错误率")
    private BigDecimal errorPercentTarget;

    /** 实际错误率 */
    @Excel(name = "*实际错误率")
    private BigDecimal errorPercentFinished;

    /** 不达标项目 */
    @Excel(name = "*不达标项目")
    private String nonCompliantItem;

    /** 连续不达标月数 */
    @Excel(name = "*连续不达标月数")
    private BigDecimal nonCompliantMonth;

    /** 连续不达标月数范围搜索参数 */
    @TableField(exist = false)
    private BigDecimal overNonCompliantMonth;

    /** 绩效表现不达标描述 */
    @Excel(name = "*绩效表现不达标描述")
    private String nonCompliantDesc;

    /** 原因分析补充 */
    private String causeAnalysisDesc;

    /** 是否启动改进计划 */
    private Long isCreaedImprove;

    /** 主任是否同意（计划） */
    private String isDirApproved;

    /** 经理是否同意(计划) */
    private String isMgrApproved;

    /** 不启动原因 */
    private String noCauseAnalysisDesc;

    /** 改进措施方法 */
    private String improveMethods;

    /** 绩效改进区间始 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    private Date timeImproveStart;

    /** 绩效改进区间止 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    private Date timeImproveEnd;

    /** 单据流转状态 */
    private String billFlag;

    /** 单据流转状态限制列表 */
    @TableField(exist = false)
    private String[] billFlags;

    /** 绩效改进阶段 */
    @Excel(name = "绩效改进阶段")
    private String performanceImprovementPhase;

    /** 绩效改进阶段达成情况 */
    @Excel(name = "阶段达成情况")
    private String phaseGoalCompletion;

    /** 绩效改进阶段改进结果 */
    @Excel(name = "改进结果")
    private String improvementOutcome;

    /** 触发改进计划时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date timeCreateImprove;

    /** 触发改进计划时间年月(用于搜索) */
    @TableField(exist = false)
    private String timeCreateImproveRange;

    /** 历史改进 */
    private String histImprovement;

    /** 面谈记录文件 */
    private String fileUrl;

    /** 是否达到改进目标 */
    private String isMeetImprovementTarget;

    /** 未达改进目标，差距体现 */
    private String improveGap;

    /** 是否删除【1是 0否】 */
    private String isDeleted;

    /** 乐观锁版本号 */
    private Long version;

    /** OA表单号*/
    @TableField(exist = false)
    private Integer formId;

    /** 流程号 */
    @Excel(name = "流程号")
    private String flowInstanceId;

    /** 流程类型OA */
    @Excel(name = "流程类型OA")
    private String procType;

    /** 查询待办参数 */
    @TableField(exist = false)
    private List<String> businessIds;

    @TableField(exist = false)
    private Integer pageNum;

    @TableField(exist = false)
    private Integer pageSize;

    /** OA提交参数 */
    @TableField(exist = false)
    private String taskId;

    @TableField(exist = false)
    private String taskNodeId;

    @TableField(exist = false)
    private String createByOa;

    @TableField(exist = false)
    private String createByTxt;

    @TableField(exist = false)
    private String createTimeOa;

    @TableField(exist = false)
    private String loopOwnerName;

    /** OA查询参数 */
    @TableField(exist = false)
    private transient Map<String, Object> flowParams;
}
