package cn.wilmar.work.domain.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

@Data
public class QualitySamplingInfoVo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 任务单号 */
//    @Excel(name = "任务单号")
    private String taskNo;

    /** 抽检单据号 */
    @Excel(name = "抽检单据号")
    private String samplingTaskNo;

    /** 抽检项目名称 */
    @TableField(exist = false)
    @Excel(name = "抽检项目名称")
    private String samplingProjectName;

    /** 任务重点检查项 */
    @TableField(exist = false)
    @Excel(name = "任务重点检查项")
    private String taskKeyCheckitem;

    /** 单据风险等级 */
    @Excel(name = "单据风险等级")
    private String documentRisk;

    /** 业务单据审批日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "业务单据审批日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;

    /** 业务单号 */
    @Excel(name = "业务单据号")
    private String documentNumber;

    /** 单据类型 */
    @Excel(name = "单据类型")
    private String documentType;

    /** 流程类型 */
    @Excel(name = "流程类型")
    private String businessTypeDesc;

    /** 费用小类 */
    @Excel(name = "费用小类")
    private String costTypeDesc;

    /** 单据金额 */
    @Excel(name = "单据金额")
    private BigDecimal totalAmount;

    /** 抽检人员ID */
//    @Excel(name = "*抽检人员ID")
    private String userCode;

    /** 抽检人员姓名 */
//    @Excel(name = "抽检人员姓名")
    private String userName;

    /** 单据状态 */
//    @Excel(name = "单据状态")
    private String ownerFlag;

    /** 到达FOC时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "任务创建日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date focArrTime;

    /** 任务完成时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
//    @Excel(name = "任务完成时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date taskCompletionDate;

    /** 业务单据状态 */
//    @Excel(name = "业务单据状态")
    private String businessDocumentStatus;

    /** 抽检单据状态 */
//    @Excel(name = "抽检单据状态")
    private String billFlag;

    /** 发现瑕疵 */
//    @Excel(name = "发现瑕疵")
    private String isDefectFound;

    /** 确认瑕疵 */
//    @Excel(name = "确认瑕疵")
    private String isDefectComfirmed;

    /** 是否抽检人瑕疵 */
//    @Excel(name = "是否抽检人瑕疵")
    private String isSamplerDefect;

    /** 任务完成截止日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @TableField(exist = false)
    @Excel(name = "任务完成截止日期")
    private LocalDateTime samplingCompletionDeadline;

    /** 乐观锁版本号 */
    private Long version;

    private String businessRemark;

    private String remark;

    /** 是否删除 1表示是 0表示否 */
    @TableLogic
    private String isDeleted;
}
