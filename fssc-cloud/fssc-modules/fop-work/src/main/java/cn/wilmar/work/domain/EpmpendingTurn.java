package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 任务池派单对象 work_epmpending
 *
 * @author kongjie
 * @date 2024-01-14
 */
@Data
public class EpmpendingTurn extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    @Excel(name = "公司代码")
    private String companyCode;

    @Excel(name = "公司描述")
    private String companyDesc;


    /** 单据号 */
    @Excel(name = "单据号")
    private String documentNumber;

    /** 单据号 */
    @Excel(name = "前置单据号")
    private String preFormNo;

    /** 单据类型 */
    @Excel(name = "单据类型")
    private String documentType;

    /** 流程类型 */
    @Excel(name = "流程类型")
    private String processType;

    /** 流程类型描述 */
    @Excel(name = "流程类型描述")
    private String peocessTypeDesc;

    /** 业务类型 */
    @Excel(name = "业务类型")
    private String businessType;

    /** 业务类型描述 */
    @Excel(name = "业务类型描述")
    private String businessTypeDesc;

    /** 费用（投入）小类描述 */
    @Excel(name = "费用（投入）小类")
    private String costTypeDesc;

    /** 事由 */
    @Excel(name = "事由")
    private String reason;

    @Excel(name="提单人")
    private String submitterDesc;

    /** 申请日期【提单】 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "提单时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date applyDate;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "到达任务池时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 收款方名称 */
    @Excel(name = "收款方名称")
    private String payee;

    /** 金额 */
    @Excel(name = "金额")
    private BigDecimal totalAmout;

    /** 单据匹配规则分数 */
    private BigDecimal documentScore;

    /** 单据匹配规则 */
    private String documentRuleEngine;

    /** 单据类型代码 */
    private String documentTypeCode;

    /** 推送轮次 */
    private Integer pushTimes;

    // 对应flow表的id
    @TableField(exist = false)
    private String flowId;

    /** 源单据号 */
//    @Excel(name = "源单据号")
    private String sourceDocumentNumber;

    /** 优先级 */
    private Integer documentLevel;

    /** 单据风险等级 */
    private String documentRisk;

    /** 代办天数 */
    private BigDecimal pendingDay;

    /** 费用【投入】小类 */
    private String costType;

    /** 申请人 */
    private String applicant;

    private String applicantDesc;

    private String submitter;

    /** 到达任务池时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date taskDate;

    @TableField(exist = false)
    private List<Date> taskDateRange;

    @TableField(exist = false)
    private Date taskDateStart;

    @TableField(exist = false)
    private Date taskDateEnd;


    /** 当前节点 */
    private String currentNode;

    @TableField(exist = false)
    private String currentNodeDesc;

    private String currentNodeId;

    /** 一审 */
    private String instanceFirst;

    @TableField(exist = false)
    private String instanceFirstDesc;

    /** 二审 */
    private String instanceSecond;

    @TableField(exist = false)
    private String instanceSecondDesc;

    private String instanceReject;

    @TableField(exist = false)
    private String instanceRejectDesc;

    @TableField(exist = false)
    private String instanceFirstApprover;

    @TableField(exist = false)
    private String instanceSecondApprover;

    @TableField(exist = false)
    private String instanceBackApprover;

    /** 销售组织 */
    private String sellOrg;

    /** 集团 */
    private String groupName;

    /** 事业部 */
    private String businessDept;

    /** 客户名称 */
    private String clientName;

    /** 系统 */
    private String systemCode;

    private String serLineCode;

    /** 来源系统 */
    private String source;

    /** 任务名称 */
    private String taskName;

    /** 任务类型 1 epm作业 */
    private String taskType;

    /** 认领者id */
    private String ownerId;

    @TableField(exist = false)
    private String ownerName;

    /** 认领状态：0待认领 1 已认领 */
    private String ownerFlag;

    /** 单据状态 0是接口10进入任务池，1是已通知智能审核，2是智能审核结果回传成功。3是被认领 */
    private String billFlag;

    /** 申请人信用等级 */
    private Long applicantLevel;

    /** 是否走CVM1 */
    private Long isCvm1;

    /** 是否走cvm2 */
    private Long isCvm2;

    /** CVM1审核结果 */
    private String resultCvm1;

    private String resultCvm2;

    // 是否重提
    private Boolean isResubmit;

    // 是否epm任务池
    private Boolean isEpmTaskPool;

    // 原始附件下载url列表
    private String originAttachmentUrl;

    // 原始影像下载url列表
    private String originImageUrl;

    // 是否需要人工审核
    private Boolean auditIsPerson;

    // 匹配的分单规则id
    private String documentSpilitId;

    // 是否强制重走审批
    private Boolean isAgainApproval;

    private Integer formId;

    private String taskNodeId;

    // 尝试推送EPM次数
    private Integer commitepmTryTimes;

    // 流出任务池时间
    private Date approveTime;

    //规则ID
    private String activityRuleId;

    //营销活动主题编码
    private String activityPlanCode;

    //规则状态
    private String activityStatus;

    //规则类型
    private String activityType;

    /** 乐观锁版本号 */
    @Version
    private Integer version;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private Integer isDeleted;

    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date dateaa;

    @TableField(exist = false)
    private String remarkf;

    private String remark;
}
