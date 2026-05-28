package cn.wilmar.work.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 绩效改进子表-阶段考核指标对象 work_performance_improve_info
 * 
 * @author lujunda
 * @date 2025-11-05
 */
@Data
public class PerformanceImproveInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private String id;

    /** 改进计划单号 */
    @Excel(name = "改进计划单号")
    private String performanceImproveNumber;

    /** 绩效改进阶段 */
    @Excel(name = "绩效改进阶段")
    private String performanceImprovePhase;

    /** 目标值 */
    @Excel(name = "目标值")
    private BigDecimal phaseDocumentStandCountTarget;

    /** 当前值 */
    @Excel(name = "当前值")
    private BigDecimal phaseDocumentStandCountFinished;

    /** 改进维度 */
    @Excel(name = "改进维度")
    private String improveDimension;

    /** 绩效改进阶段达成情况 */
    @Excel(name = "阶段达成情况")
    private String phaseGoalCompletion;

    /** 改进结果 */
    @Excel(name = "改进结果")
    private String phaseResult;

    /** 阶段考核指标开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    @Excel(name = "阶段考核指标开始时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date stageStartTime;

    /** 阶段考核指标结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    @Excel(name = "阶段考核指标结束时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date stageEndTime;

    /** 单据流转状态 */
    @Excel(name = "单据流转状态")
    private String billFlag;

    /** 是否删除【1是 0否】 */
    private String isDeleted;

    /** 乐观锁版本号 */
    private Long version;



}
