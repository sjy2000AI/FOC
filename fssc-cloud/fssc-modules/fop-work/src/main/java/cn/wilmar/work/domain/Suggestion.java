package cn.wilmar.work.domain;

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
 * 我的申请对象 work_suggestion
 * 
 * @author shijunyi
 * @date 2025-09-18
 */
@Data
public class Suggestion extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 建议单号 */
    @Excel(name = "建议单号")
    private String suggestionNumber;

    /** 查询待办参数 */
    @TableField(exist = false)
    private List<String> businessIds;

    /** 申请人ID */
    private String ownerId;

    /** 申请人 */
    private String applicant;

    /** 申请人部门 */
    private String applicantDept;

    @TableField(exist = false)
    private List deptList;

    /** 申请人部门ID */
    private String applicantDeptId;

    /** 申请人组别 */
    private String applicantGroup;

    /** 申请人usercode */
    private String applicantUsercode;

    /** 业务板块 */
    private String demandCode;

    /** 关联建议单号 */
    @Excel(name = "关联建议单号")
    private String relateSuggestionNumber;

    /** 现状 */
    @Excel(name = "现状")
    private String situationDesc;

    /** 建议方案 */
    @Excel(name = "建议方案")
    private String proposal;

    /** 提单日期 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    @Excel(name = "提单日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date proposalDate;

    /** 提单日期开始 */
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    private Date proposalDateStart;

    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    private Date proposalDateEnd;

    /** 抽检单据号 */
    private String samplingTaskNo;

    /** 瑕疵单据号 */
    private String processNumber;

    /** 单据号 */
    private String documentNumber;

    /** 循环名称 */
    @Excel(name = "循环名称")
    private String loopName;

    /** 建议类型 */
    @Excel(name = "建议类型")
    private String proposalType;

    /** 业务类型 */
    private String proposalTypeCode;

    /** 业务类型 */
    @TableField(exist = false)
    private String proposalTypeDesc;

    // 流程类型
    @TableField(exist = false)
    private String processTypeDesc;

    /**
     * 建议类型集合
     */
    @TableField(exist = false)
    private List proposalTypeList;

    /** 单据类型集合 */
    @TableField(exist = false)
    private List documentTypeList;

    /** 单据类型 */
    @TableField(exist = false)
    private String documentType;

    /** 标准文件名称 */
    private String stdFileName;

    @TableField(exist = false) // 关键注解：告诉MyBatis-Plus该字段非数据库列
    private String[] stdFileNames;

    /** 内部版本 0为否，1为是 */
    private Integer isInterVersion;

    /** 变更类型 */
    private String changeType;

    /** 涉及系统 */
    private String systemRelated;

    /** 其它系统名称 */
    private String exterSysname;

    /** 课件名称 */
    private String coursewareName;

    /** 评估人 */
    @Excel(name = "评估人")
    private String evaluator;

    /** 评估日期 */
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    @Excel(name = "评估日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date evaluateDate;

    /** 评估日期开始 */
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    private Date evaluateDateStart;

    /** 评估日期结束 */
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd",timezone="GMT+8")
    private Date evaluateDateEnd;

    /** 评估结果 */
    @Excel(name = "评估结果")
    private String evaluatorResult;

    /**
     * 评估结果集合
     */
    @TableField(exist = false)
    private List evaluatorResultList;

    /** 建议流程状态 */
    private String billFlag;

    /**
     * 建议流程集合
     */
    @TableField(exist = false)
    private List billFlagList;

    /** 驳回原因 */
    private String rejectionReason;

    /** 驳回原因第二节点 */
    private String rejectionReasonSecond;

    /** 作废原因 */
    private String deletedReason;

    /** 背景 */
    private String background;

    /** 需求方案总结 */
    private String requireSummary;

    /** 预期收益 */
    private String expectProfit;

    /** 收益类型 */
    private String profitType;

    /** JIRA单号 */
    private String jiraNo;

    /** 经理意见 1表示同意 0表示驳回 */
    private Integer isManagerApproved;


    /** 乐观锁版本号 */
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    @TableLogic
    private Integer isDeleted;

    /** 任务主题 */
    private String taskTitle;

    /** 流程号 */
    private String flowInstanceId;

    /** 流程号 */
    private String procType;

    /** 备注 */
    private String remark;

    /** 变更内容总结 */
    private String changeSummary;

    /** 相关方评估结果 */
    private String relatedResult;

    /** 回填标志 */
    private String sign;


    private String focDays;

    private String companyDays;

    @TableField(exist = false)
    private List<SuggestionInfo> suggestions;


    @TableField(exist = false)
    private Integer pageNum;

    @TableField(exist = false)
    private Integer pageSize;

    @TableField(exist = false)
    private String taskId;

    @TableField(exist = false)
    private String taskNodeId;

    @TableField(exist = false)
    private String taskNodeName;

    @TableField(exist = false)
    private String createByOa;

    @TableField(exist = false)
    private String createByTxt;

    @TableField(exist = false)
    private String createTimeOa;

    /** 表单号*/
    @TableField(exist = false)
    private Integer formId;

    /** 查询参数 */
    @TableField(exist = false)
    private transient Map<String, Object> flowParams;

    @TableField(exist = false)
    private String rwfpr;


}
