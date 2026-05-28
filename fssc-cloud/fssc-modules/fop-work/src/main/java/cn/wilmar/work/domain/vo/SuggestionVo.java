package cn.wilmar.work.domain.vo;

import cn.wilmar.work.domain.SuggestionInfo;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class SuggestionVo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 建议单号 */
    @Excel(name = "建议单号")
    private String suggestionNumber;

    /** 单据状态 */
    @Excel(name = "单据状态")
    private String evaluatorResult;

    /** 查询待办参数 */
    @TableField(exist = false)
    private List<String> businessIds;

    /** 申请人ID */
    private String ownerId;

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

    /** 关联建议单号 */
    @Excel(name = "关联建议单号")
    private String relateSuggestionNumber;

    /** 循环名称 */
    @Excel(name = "循环名称")
    private String loopName;

    /** 建议类型 */
    @Excel(name = "建议类型")
    private String proposalType;

    /** 标准文件名称 */
    @Excel(name = "标准文件名称")
    private String stdFileName;

    /** 内部版本 0为否，1为是 */
    @Excel(name = "内部版本")
    private String isInterVersion;

    /** 涉及系统 */
    @Excel(name = "涉及系统")
    private String systemRelated;

    /** 其它系统名称 */
    @Excel(name = "其它系统名称")
    private String exterSysname;

    /** 课件名称 */
    @Excel(name = "课件名称")
    private String coursewareName;

    /** 变更类型 */
    @Excel(name = "变更类型")
    private String changeType;

    /** 单据号 */
    @Excel(name = "单据号")
    private String documentNumber;

    /** 现状 */
    @Excel(name = "现状")
    private String situationDesc;

    /** 建议方案 */
    @Excel(name = "建议方案")
    private String proposal;

    /** 单据类型 */
    @TableField(exist = false)
    @Excel(name = "单据类型")
    private String documentType;

    // 流程类型
    @TableField(exist = false)
    @Excel(name = "流程类型")
    private String processTypeDesc;

    /** 业务类型 */
    private String proposalTypeCode;

    /** 业务类型 */
    @TableField(exist = false)
    @Excel(name = "业务类型")
    private String proposalTypeDesc;

    /**
     * 建议类型集合
     */
    @TableField(exist = false)
    private List proposalTypeList;

    /** 任务主题 */
    @Excel(name = "任务主题")
    private String taskTitle;

    /** 业务板块 */
    @Excel(name = "业务板块")
    private String demandCode;

    /** 背景 */
    @Excel(name = "背景")
    private String background;

    /** 变更内容总结 */
    @Excel(name = "变更内容总结")
    private String changeSummary;

    /** 相关方评估结果 */
    @Excel(name = "相关方评估结果")
    private String relatedResult;

    /** 需求方案总结 */
    @Excel(name = "需求方案总结")
    private String requireSummary;

    /** 收益类型 */
    @Excel(name = "收益类型")
    private String profitType;

    @Excel(name = "共享节约人天")
    private String focDays;

    @Excel(name = "企业节约人天")
    private String companyDays;

    /** 预期收益 */
    @Excel(name = "预期收益")
    private String expectProfit;

    /** 驳回原因 */
    @Excel(name = "驳回原因")
    private String rejectionReason;

    /** 驳回原因 */
    @Excel(name = "第二节点驳回原因")
    private String rejectionReasonSecond;

    /** 申请人 */
    @Excel(name = "申请人")
    private String applicant;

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

    /** 单据类型集合 */
    @TableField(exist = false)
    private List documentTypeList;

    @TableField(exist = false) // 关键注解：告诉MyBatis-Plus该字段非数据库列
    private String[] stdFileNames;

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
    private String billFlag;

    /**
     * 评估结果集合
     */
    @TableField(exist = false)
    private List evaluatorResultList;

    /** 作废原因 */
    private String deletedReason;

    /** JIRA单号 */
    private String jiraNo;

    /** 经理意见 1表示同意 0表示驳回 */
    private Integer isManagerApproved;


    /** 乐观锁版本号 */
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    @TableLogic
    private Integer isDeleted;

    /** 流程号 */
    private String flowInstanceId;

    /** 流程号 */
    private String procType;

    /** 备注 */
    private String remark;

    /** 回填标志 */
    private String sign;

    @TableField(exist = false)
    private List<SuggestionInfo> suggestions;
}
