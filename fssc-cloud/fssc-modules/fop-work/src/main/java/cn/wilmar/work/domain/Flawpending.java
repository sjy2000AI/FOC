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
 * 瑕疵代办对象 work_flawpending
 *
 * @author lujunda
 * @date 2025-05-13
 */
@Data
public class Flawpending extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 瑕疵人工号 */
    @Excel(name = "瑕疵人工号")
    private String ownerId;

    /** 当前节点（old版） */
    private String currentNodeId;

    /** 当前节点（new版）可多选版本 */
    @Excel(name = "当前节点")
    private String xcNodeDesc;

    /** 审核岗审核结果 */
    @Excel(name = "审核岗审核结果")
    private String approveRes;

    /** 审核岗审批意见 */
    @Excel(name = "审核岗审批意见")
    private String approveComment;

    /** 循环名称 */
    @Excel(name = "循环名称")
    private String loopName;

    /** 循环明细 */
    @Excel(name = "循环明细")
    private String loopDetail;

    /** 循环时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "循环时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date loopTime;

    /** 业务板块 */
    @Excel(name = "业务板块")
    private String businessSegment;

    /** 所属部门 */
    @Excel(name = "所属部门")
    private String myDept;

    /** 所属组别 */
    @Excel(name = "所属组别")
    private String myTeam;

    /** 循环发生日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "循环发生日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date loopOccurDate;

    /** 循环登记人 */
    @Excel(name = "循环登记人")
    private String loopRecorder;

    /** 循环来源 */
    @Excel(name = "循环来源")
    private String loopSource;

    /** 业务单号 */
    @Excel(name = "业务单号")
    private String documentNumber;

    /** 作业日期/发生时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "发生日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;

    /** 作业环节 */
    @Excel(name = "作业环节")
    private String operationStep;

    /** 作业动作 */
    @Excel(name = "作业动作")
    private String operationAction;

    /** 单据类型 */
    @Excel(name = "单据类型")
    private String documentType;

    /** 瑕疵单据号 */
    @Excel(name = "瑕疵单据号")
    private String processNumber;

    /** 流程类型描述 */
    @Excel(name = "流程类型描述")
    private String processType;

    /** 流程类型描述 */
    @Excel(name = "流程类型编码")
    private String processTypeCode;

    /** 业务类型 */
    @Excel(name = "业务类型")
    private String businessType;

    /** 费用(投入)小类 */
    @Excel(name = "费用(投入)小类")
    private String costClass;

    /** 风险等级 */
    @Excel(name = "风险等级")
    private String documentRisk;

    /** 问题类型 */
    @Excel(name = "错误类型")
    private String issueType;

    /** 问题描述 */
    @Excel(name = "退单原因/问题描述'")
    private String issueDesc;

    /** 单据金额 */
    @Excel(name = "单据金额")
    private String involvedAmount;

    /** 客户名称 */
    @Excel(name = "客户名称")
    private String payee;

    /** 作业岗1 */
    @Excel(name = "作业岗1")
    private String operationPostFirst;

    /** 作业岗2 */
    @Excel(name = "作业岗2")
    private String operationPostSecond;

    /** 作业岗3 */
    @Excel(name = "作业岗3")
    private String operationPostThird;

    /** 作业岗组别1 */
    @Excel(name = "作业岗组别1")
    private String operationPostGroupFirst;

    /** 作业岗组别2 */
    @Excel(name = "作业岗组别2")
    private String operationPostGroupSecond;

    /** 作业岗组别3 */
    @Excel(name = "作业岗组别3")
    private String operationPostGroupThird;

    /**  作业岗是否申诉 */
    @Excel(name = " 作业岗是否申诉")
    private String isOperationPostAppeal;

    /** 申诉理由 */
    @Excel(name = "申诉理由")
    private String appealReason;

    /** 二次申诉理由 */
    @Excel(name = "二次申诉理由")
    private String secAppealReason;

    /**  主任是否同意申诉 */
    @Excel(name = " 主任是否同意申诉")
    private String isDirectorApproveAppeal;

    /** 主任意见 */
    @Excel(name = "主任意见")
    private String directorOpinion;

    /** 最终是否同意申诉 */
    @Excel(name = "最终是否同意申诉")
    private String isFinalApproveAppeal;

    /** 最终意见 */
    @Excel(name = "最终意见")
    private String finalOpinion;

    /** 是否为作业瑕疵 */
    @Excel(name = "是否为作业瑕疵")
    private String isOperationLoop;

    /** 瑕疵问题大类 */
    @Excel(name = "瑕疵问题大类")
    private String loopIssueMajorType;

    /** 瑕疵问题中类 */
    @Excel(name = "瑕疵问题中类")
    private String loopIssueMidType;

    /** 瑕疵问题小类 */
    @Excel(name = "瑕疵问题小类")
    private String loopIssueMinorType;

    /** 是否纳入绩效考核 */
    @Excel(name = "是否纳入绩效考核")
    private String isPerfAssess;

    /** 纳入绩效月份 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "纳入绩效月份", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date incPerfMonth;

    /** 是否为质量事故 */
    @Excel(name = "是否为质量事故")
    private String isQualityAccident;

    /** 质量事故报告编号 */
    @Excel(name = "质量事故报告编号")
    private String qualityAccidentReportNo;

    /** 损失金额 */
    @Excel(name = "损失金额")
    private String lossAmount;

    /** 是否首次整改后重复发生 */
    @Excel(name = "是否首次整改后重复发生")
    private String isFirstCorrectRecur;

    /** 是否首次整改后重复发生 */
    @Excel(name = "是否需要影响消除")
    private String isMitigationNeeded;

    /** 影响消除措施 */
    @Excel(name = "影响消除措施")
    private String impactElimMeasures;

    /** 影响消除措施完成日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "影响消除措施完成日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date impactElimCompleteDate;

    /** 改善类型 */
    @Excel(name = "改善类型")
    private String improveType;

    /** 部门改善措施 */
    @Excel(name = "部门改善措施")
    private String improveMeasures;

    /** 落地动作 */
    @Excel(name = "落地动作")
    private String implementationAction;

    /** 落地责任人 */
    @Excel(name = "落地责任人")
    private String ameliorationResp;

    /** 计划完成时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "计划完成时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date estFinishDate;

    /** 状态分类 */
    @Excel(name = "状态分类")
    private String statusCategory;

    /**  是否培训 */
    @Excel(name = " 是否培训")
    private String isTrained;

    /** 涉及的培训教材 */
    @Excel(name = "涉及的培训教材")
    private String trainMaterials;

    /** 培训时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "培训时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date trainDate;

    /** 培训教材归档路径 */
    @Excel(name = "培训教材归档路径")
    private String trainRefPath;

    /**  是否标准优化 */
    @Excel(name = " 是否标准优化")
    private String isOptStd;

    /** 审核/作业标准发版号 */
    @Excel(name = "审核/作业标准发版号")
    private String auditStdReleaseNo;

    /** 标准变更内容 */
    @Excel(name = "标准变更内容")
    private String stdChangeContent;

    /** 标准发版培训教材 */
    @Excel(name = "标准发版培训教材")
    private String stdRelTraMaterial;

    /**  是否系统优化 */
    @Excel(name = " 是否系统优化")
    private String isSysOptim;

    /** 系统优化JIRA号 */
    @Excel(name = "系统优化JIRA号")
    private String sysOptimJiraNo;

    /**  是否管理建议 */
    @Excel(name = " 是否管理建议")
    private String isMgtSuggestion;

    /** 管理建议落地情况 */
    @Excel(name = "管理建议落地情况")
    private String mgtSuggestionStatus;

    /** 管理建议落地情况 */
    @Excel(name = "关联分析/申诉单号")
    private String appealId;

    /** 实际完成日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "实际完成日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date actualDoneDate;

    /** 任务单号 */
    @Excel(name = "抽检任务单号")
    private String samplingTaskNo;

    /** 质量检核人 */
    @Excel(name = "质量检核人")
    private String qualityInspector;

    /** 检核日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "检核日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date inspectionDate;

    /** 检核结果 */
    @Excel(name = "检核结果")
    private String inspectionOutcome;

    /** 退单大类 */
    @Excel(name = "退单大类")
    private String backBigType;

    /** 退单小类 */
    @Excel(name = "退单小类")
    private String backSmallType;

    /** 退单原因 */
    @Excel(name = "退单原因/问题描述")
    private String backComm;

    /** 乐观锁版本号 */
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    @TableLogic
    private String isDeleted;

    /** 瑕疵单据状态 */
    @Excel(name = "瑕疵单据状态")
    private String billFlag;

    /** 申诉类型 */
    @Excel(name = "申诉类型")
    private String appealType;

    /** 二次申诉类型 */
    @Excel(name = "二次申诉类型")
    private String secAppealType;

    /** 是否二次申诉 */
    @Excel(name = "是否二次申诉")
    private String isSecondAppeal;

    /** 二次申诉审批结果 */
    @Excel(name = "二次申诉审批结果")
    private String appealReconResult;

    /** 二次申诉审批结果 */
    @Excel(name = "二次申诉审批意见")
    private String appealReconComments;

    @TableField(exist = false)
    private List<FlawpendingInfo> flawAnalysisList;

    @TableField(exist = false)
    private List<FlawpendingImprove> improvementMeasuresList;

    @Excel(name = "是否瑕疵")
    private String isXcFlag;

    // 是否生成培训通知
    private String isCreateNotice;

    @Excel(name = "上一节点名称")
    private String preNodeName;

    @Excel(name = "当前节点名称")
    private String currentNodeName;

    @Excel(name = "下次节点名称")
    private String nextNodeName;

    @Excel(name = "申诉次数 0 是无，1是1次，2是2次")
    private String appealTime;

    /** 表单号*/
    @TableField(exist = false)
    private Integer formId;

    /** 流程号 */
    @Excel(name = "流程号")
    private String flowInstanceId;

    /** 流程类型OA */
    @Excel(name = "流程类型OA")
    private String procType;

    /** 提单组织 */
    @Excel(name = "提单组织")
    private String currentDept;

    /** 推送轮次 */
    @Excel(name = "推送轮次")
    private String pushTimes;

    /** 查询参数 */
    @TableField(exist = false)
    private transient Map<String, Object> flowParams;

    /** 查询待办参数 */
    @TableField(exist = false)
    private List<String> businessIds;

    /** 提交参数 */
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

    /**  校验点  假的，是work_flawpending_info校验点的集合*/
    @TableField(exist = false)
    @Excel(name = "校验点")
    private String cheakPoint;

    /** 主任改善措施 即work_flawpending_improve中improve_measures的集合*/
    @Excel(name = "主任改善措施")
    private String leaderImproveMeasures;

    @TableField(exist = false)
    private Integer pageNum;

    @TableField(exist = false)
    private Integer pageSize;

    private String isContainReject;

    /** 业务类型列表 */
    @TableField(exist = false)
    private List<String> businessTypes;

    /** 发生时间开始时间 */
    @TableField(exist = false)
    private String startDate;

    /** 发生时间结束时间 */
    @TableField(exist = false)
    private String endDate;

    /** 流程编号列表 */
    @TableField(exist = false)
    private List<String> processNumbers;

    /** 申诉结果 */
    @TableField(exist = false)
    private String appealOutcome;

    /** 计划完成时间开始时间 */
    @TableField(exist = false)
    private String estFinishDateStartTime;

    /** 计划完成时间结束时间 */
    @TableField(exist = false)
    private String estFinishDateEndTime;

    /** 瑕疵推送轮次 */
    private String flawPushTimes;

    /** 瑕疵原因 */
    private String loopReason;

    /** 瑕疵人姓名 */
    private String ownerName;

    /** 单据部门 */
    private String documentDept;

    /** 单据组别 */
    private String documentTeam;

    /** 退单岗员工ID */
    private String instanceRejectId;

    /** 退单岗员工姓名 */
    private String instanceRejectName;

    /** 瑕疵提交组别 */
    private String myTeamXc;

    // 是否申诉 （虚拟字段）
    @TableField(exist = false)
    private String isAppeal;

    // 申诉结果 （虚拟字段）
    @TableField(exist = false)
    private String appealResult;
}
