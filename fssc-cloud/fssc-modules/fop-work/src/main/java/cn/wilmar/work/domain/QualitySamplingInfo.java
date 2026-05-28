package cn.wilmar.work.domain;

import java.math.BigDecimal;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 质量抽检子表对象 work_quality_sampling_info
 * 
 * @author lujunda
 * @date 2026-01-05
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class QualitySamplingInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 任务单号 */
//    @Excel(name = "任务单号")
    private String taskNo;

    /** 抽检人员ID */
    @Excel(name = "*抽检人员ID", type = Excel.Type.IMPORT)
    private String userCode;

    /** 抽检人员姓名 */
    @Excel(name = "抽检人员姓名", type = Excel.Type.IMPORT)
    private String userName;

    /** 抽检项目名称 */
    @Excel(name = "抽检项目名称",type = Excel.Type.EXPORT)
    @TableField(exist = false)
    private String samplingProjectName;

    /** 项目分类 */
    @TableField(exist = false)
    private String projectCategory;

    /** 业务板块 */
    @TableField(exist = false)
    private String businessSegment;

    /** 任务重点检查项 */
    @Excel(name = "任务重点检查项",type = Excel.Type.EXPORT)
    @TableField(exist = false)
    private String taskKeyCheckitem;

    /** 单据风险等级 */
    @Excel(name = "单据风险等级", type = Excel.Type.EXPORT)
    private String documentRisk;

    /** 业务单号 */
    @Excel(name = "*业务单号", type = Excel.Type.IMPORT)
    private String documentNumber;

    /** 抽检单据号 */
    @Excel(name = "抽检单据号",type = Excel.Type.EXPORT)
    private String samplingTaskNo;

    /** 单据类型 */
    @Excel(name = "单据类型",type = Excel.Type.EXPORT)
    private String documentType;

    /** 流程类型 */
    @Excel(name = "流程类型",type = Excel.Type.EXPORT)
    private String businessTypeDesc;

    /** 费用小类 */
    @Excel(name = "费用小类",type = Excel.Type.EXPORT)
    private String costTypeDesc;

    /** 单据金额 */
    @Excel(name = "单据金额",type = Excel.Type.EXPORT)
    private BigDecimal totalAmount;

    /** 单据审批日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "单据审批日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss",type = Excel.Type.EXPORT)
    private Date approveTime;

    /** 任务创建日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "任务创建日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss",type = Excel.Type.EXPORT)
    private Date createTime;

    /** 任务完成日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "任务完成日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss",type = Excel.Type.EXPORT)
    private Date taskCompletionDate;

    /** 抽检完成截止时间 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    @TableField(exist = false)
    private Date samplingCompletionDeadline;

    /** 抽检完成截止时间开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    @TableField(exist = false)
    private Date samplingCompletionDeadlineStartTime;

    /** 抽检完成截止时间结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    @TableField(exist = false)
    private Date samplingCompletionDeadlineEndTime;

    /** 任务完成日期开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @TableField(exist = false)
    private Date taskCompletionDateStartTime;

    /** 任务完成日期结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @TableField(exist = false)
    private Date taskCompletionDateEndTime;

    /** 抽检单据状态 */
    @Excel(name = "抽检单据状态",type = Excel.Type.EXPORT)
    private String billFlag;

    /** 单据状态 */
    private String ownerFlag;

    /** 单据审批日期开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @TableField(exist = false)
    private Date approveTimeStartTime;

    /** 单据审批日期结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @TableField(exist = false)
    private Date approveTimeEndTime;

    /** 任务创建日期开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @TableField(exist = false)
    private Date createTimeStartTime;

    /** 任务创建日期结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @TableField(exist = false)
    private Date createTimeEndTime;

    /** 到达FOC时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
//    @Excel(name = "到达FOC时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date focArrTime;

    /** 业务单据状态 */
    @Excel(name = "业务单据状态")
    private String businessDocumentStatus;

    /** 发现瑕疵 */
    @Excel(name = "发现瑕疵",type = Excel.Type.EXPORT)
    private String isDefectFound;

    /** 确认瑕疵 */
    @Excel(name = "瑕疵确认结果",type = Excel.Type.EXPORT)
    private String isDefectComfirmed;

    /** 是否抽检人瑕疵 */
    @Excel(name = "是否抽检人瑕疵",type = Excel.Type.EXPORT)
    private String isSamplerDefect;

    /** 是否瑕疵  0否1是 */
    private String isXcFlag;

    /** 是否质量事故 */
    private String isQualityAccident;

    /** 质量事故涉及金额 */
    private String involvedAmount;

    /** 乐观锁版本号 */
    private Long version;

    private String businessRemark;

    private String remark;

    /** 是否删除 1表示是 0表示否 */
    @TableLogic
    private String isDeleted;

    @TableField(exist = false)
    public int pageNum;

    @TableField(exist = false)
    public int pageSize;
}
