package cn.wilmar.work.domain;

import java.util.Date;
import java.util.List;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 质量抽检管理对象 work_quality_sampling
 * 
 * @author lujunda
 * @date 2025-12-24
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class QualitySampling extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 抽检任务单号 */
    @Excel(name = "抽检任务单号")
    private String taskNo;

    /** 抽检单据号 */
    @Excel(name = "抽检单据号",type = Excel.Type.EXPORT)
    @TableField(exist = false)
    private String samplingTaskNo;

    /** 项目级别 */
    @Excel(name = "项目级别",type = Excel.Type.IMPORT)
    private String projectLevel;

    /** 项目分类 */
    @Excel(name = "项目分类")
    private String projectCategory;

    /** 抽检项目名称 */
    @Excel(name = "抽检项目名称")
    private String samplingProjectName;

    /** 子项目名称 */
    @Excel(name = "子项目名称",type = Excel.Type.IMPORT)
    private String subprojectName;

    /** 业务板块 */
    @Excel(name = "业务板块",type = Excel.Type.IMPORT)
    private String businessSegment;

    /** 抽检频率 */
    @Excel(name = "抽检频率",type = Excel.Type.IMPORT)
    private String samplingFrequency;

    /** 任务重点检查项 */
    @Excel(name = "任务重点检查项",type = Excel.Type.IMPORT)
    private String taskKeyCheckitem;

    /** 抽检完成截止时间 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    @Excel(name = "抽检完成截止时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date samplingCompletionDeadline;

    /** 抽检完成截止时间开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    @TableField(exist = false)
    private Date samplingCompletionDeadlineStartTime;

    /** 抽检完成截止时间结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    @TableField(exist = false)
    private Date samplingCompletionDeadlineEndTime;

    /** 抽检人员组别 */
    @Excel(name = "抽检人员组别",type = Excel.Type.EXPORT)
    @TableField(exist = false)
    private String userTeam;

    /** 抽检人员 */
    @Excel(name = "抽检人员",type = Excel.Type.EXPORT)
    @TableField(exist = false)
    private String userName;

    /** 抽检人员ID */
    @TableField(exist = false)
    private String userCode;

    /** 已完成 */
    @Excel(name = "是否已完成",type = Excel.Type.EXPORT)
    @TableField(exist = false)
    private String isCompleted;

    /** 分配方式 */
    @Excel(name = "分配方式",type = Excel.Type.IMPORT)
    private String assignmentMethod;

    /** 单据量 */
    @TableField(exist = false)
//    @Excel(name = "单据量")
    private String documentCount;

    /** 已完成抽检量 */
    @TableField(exist = false)
    private String completedSamplingCount;

    /** 抽检完成率 */
    @TableField(exist = false)
    private String samplingCompletionRate;

    /** 抽检发现瑕疵率 */
    @TableField(exist = false)
    private String samplingDetectedDefectRate;

    /** 抽检人瑕疵率 */
    @TableField(exist = false)
    private String samplerDefectRate;

    /** 发现瑕疵 */
    @Excel(name = "是否发现瑕疵",type = Excel.Type.EXPORT)
    @TableField(exist = false)
    private String isDefectFound;

    /** 是否抽检人瑕疵 */
    @Excel(name = "是否抽检人瑕疵",type = Excel.Type.EXPORT)
    @TableField(exist = false)
    private String isSamplerDefect;

    @TableField(exist = false)
    private List<String> userCodeList;

    /** 任务单状态 */
    @Excel(name = "任务单状态")
    private String billFlag;

    /** 乐观锁版本号 */
    private Long version;

    private String businessRemark;

    private String remark;

    /** 是否删除 1表示是 0表示否 */
    private String isDeleted;

    /** 任务创建日期开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @TableField(exist = false)
    private Date createTimeStartTime;

    /** 任务创建日期结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @TableField(exist = false)
    private Date createTimeEndTime;

}
