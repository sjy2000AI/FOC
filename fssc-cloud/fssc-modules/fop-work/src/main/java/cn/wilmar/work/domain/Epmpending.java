package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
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
public class Epmpending extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 单据匹配规则分数 */
    @Excel(name = "单据匹配规则分数")
    private BigDecimal documentScore;

    /** 单据匹配规则 */
    @Excel(name = "单据匹配规则")
    private String documentRuleEngine;

    /** 单据类型代码 */
    @Excel(name = "单据类型代码")
    private String documentTypeCode;

    /** 单据号 */
    @Excel(name = "单据号")
    private String documentNumber;

    /** 单据类型代码 */
    @Excel(name = "单据抓单系数")
    private String documentDocuParam;

    /** 前置单据号 */
    @Excel(name = "前置单据号")
    private String preFormNo;

    /** 推送轮次 */
    @Excel(name = "推送轮次")
    private Integer pushTimes;

    /** 瑕疵推送轮次 */
    private Integer flawPushTimes;

    // 对应flow表的id
    @TableField(exist = false)
    private String flowId;

    /** 源单据号 */
//    @Excel(name = "源单据号")
    private String sourceDocumentNumber;

    /** 单据类型 */
    @Excel(name = "单据类型")
    private String documentType;

    /** 优先级 */
    @Excel(name = "优先级")
    private Integer documentLevel;

    /** 单据风险等级 */
    @Excel(name = "单据风险等级")
    private String documentRisk;

    /** 业务类型 */
    @Excel(name = "业务类型")
    private String businessType;

    /** 流程类型 */
    @Excel(name = "流程类型")
    private String processType;

    /** 代办天数 */
    @Excel(name = "代办天数")
    private BigDecimal pendingDay;

    /** 费用【投入】小类 */
    @Excel(name = "费用【投入】小类")
    private String costType;

    /** 事由 */
    @Excel(name = "事由")
    private String reason;

    /** 申请人 */
    @Excel(name = "申请人")
    private String applicant;

    @Excel(name = "申请人描述")
    private String applicantDesc;

    @Excel(name="提交人")
    private String submitter;

    @Excel(name="提交人描述")
    private String submitterDesc;

    /** 申请日期【提单】 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "提单日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date applyDate;

    /** 到达任务池时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "到达任务池时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date taskDate;

    @TableField(exist = false)
    private List<Date> taskDateRange;

    @TableField(exist = false)
    private Date taskDateStart;

    @TableField(exist = false)
    private Date taskDateEnd;


    /** 当前节点 */
    @Excel(name = "当前节点岗位")
    private String currentNode;

    @Excel(name = "当前节点岗位描述")
    @TableField(exist = false)
    private String currentNodeDesc;

    @Excel(name = "当前节点号")
    private String currentNodeId;

    /** 一审 */
    @Excel(name = "一审")
    private String instanceFirst;

    @Excel(name = "一审描述")
    @TableField(exist = false)
    private String instanceFirstDesc;

    /** 二审 */
    @Excel(name = "二审")
    private String instanceSecond;

    @Excel(name = "二审描述")
    @TableField(exist = false)
    private String instanceSecondDesc;

    @Excel(name = "退单")
    private String instanceReject;

    @Excel(name = "退单描述")
    @TableField(exist = false)
    private String instanceRejectDesc;

    @Excel(name = "一审处理人")
    @TableField(exist = false)
    private String instanceFirstApprover;

    @Excel(name = "二审处理人")
    @TableField(exist = false)
    private String instanceSecondApprover;

    @Excel(name = "退单处理人")
    @TableField(exist = false)
    private String instanceBackApprover;

    /** 单据所属公司代码 */
    @Excel(name = "单据所属公司代码")
    private String companyCode;

    @Excel(name = "单据所属公司描述")
    private String companyDesc;

    /** 客户 */
    @Excel(name = "客户")
    private String client;

    /** 客户名称 */
    @Excel(name = "客户名称")
    private String clientName;

    /** 集团 */
    @Excel(name = "集团")
    private String groupName;

    /** 销售组织 */
    @Excel(name = "销售组织")
    private String sellOrg;

    /** 销售组织名称 */
    @Excel(name = "销售组织名称")
    private String sellOrgName;

    /** 系统 */
    @Excel(name = "系统")
    private String systemCode;

    /** 系统名称 */
    @Excel(name = "系统名称")
    private String systemName;

    /** 事业部 */
    @Excel(name = "事业部")
    private String businessDept;

    /** 事业部名称 */
    @Excel(name = "事业部名称")
    private String businessDeptName;

    /** 开票方式 */
    @Excel(name = "开票方式")
    private String invoiceMethod;

    @Excel(name = "开票描述")
    private String invoiceMethodTxt;

    @Excel(name = "业务线编码")
    private String serLineCode;

    /** 来源系统 */
    @Excel(name = "来源系统")
    private String source;

    /** 任务名称 */
    @Excel(name = "任务名称")
    private String taskName;

    /** 金额 */
    @Excel(name = "金额")
    private BigDecimal totalAmout;

    /** 收款方名称 */
    @Excel(name = "收款方名称")
    private String payee;

    /** 任务类型 1 epm作业 */
    @Excel(name = "任务类型")
    private String taskType;

    /** 认领者id */
    @Excel(name = "认领者id")
    private String ownerId;

    @Excel(name = "认领人")
    @TableField(exist = false)
    private String ownerName;

    /** 认领状态：0待认领 1 已认领 */
    @Excel(name = "认领状态")
    private String ownerFlag;

    /** 单据状态 0是接口10进入任务池，1是已通知智能审核，2是智能审核结果回传成功。3是被认领 */
    @Excel(name = "节点状态")
    private String billFlag;

    /** 流程类型描述 */
    @Excel(name = "流程类型描述")
    private String peocessTypeDesc;

    /** 业务类型描述 */
    @Excel(name = "业务类型描述")
    private String businessTypeDesc;

    /** 费用（投入）小类描述 */
    @Excel(name = "费用")
    private String costTypeDesc;

    /** 申请人信用等级 */
    @Excel(name = "申请人信用等级")
    private Long applicantLevel;

    /** 是否走CVM1 */
    @Excel(name = "是否走CVM1")
    private Long isCvm1;

    /** 是否走cvm2 */
    @Excel(name = "是否走cvm2")
    private Long isCvm2;

    /** CVM1审核结果 */
    @Excel(name = "CVM1审核结果")
    private String resultCvm1;

    @Excel(name = "CVM2审核结果")
    private String resultCvm2;

    // 是否重提
    @Excel(name = "是否重提")
    private Boolean isResubmit;

    // 是否epm任务池
    @Excel(name = "是否epm任务池")
    private Boolean isEpmTaskPool;

    // 原始合同下载url列表
    @Excel(name = "原始合同下载url")
    private String originContractUrl;

    // 原始附件下载url列表
    @Excel(name = "原始附件下载url")
    private String originAttachmentUrl;

    // 原始影像下载url列表
    @Excel(name = "原始影像下载url")
    private String originImageUrl;

    // 是否需要人工审核
    @Excel(name = "是否需要人工审核")
    private Boolean auditIsPerson;

    // 匹配的分单规则id
    private String documentSpilitId;

    // 是否强制重走审批
    @Excel(name = "是否强制重走审批")
    private Boolean isAgainApproval;

    @Excel(name = "表单ID(FSSC3)")
    private Integer formId;

    @Excel(name = "任务ID(FSSC3)")
    private String taskNodeId;

    // 尝试推送EPM次数
    private Integer commitepmTryTimes;

    // 流出任务池时间
    @Excel(name = "流出任务池时间")
    private Date approveTime;

    //规则ID
    private String activityRuleId;

    //营销活动主题编码
    private String activityPlanCode;

    //规则状态
    private String activityStatus;

    //规则类型
    private String activityType;

    //规则来源
    private String activitySource;

    //规则来源
    private String documentBatchNo;

    /** 乐观锁版本号 */
    @Version
    private Integer version;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private Integer isDeleted;

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "单据认领时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date dateaa;

    @TableField(exist = false)
    @Excel(name = "备注")
    private String remarkf;

    @Excel(name = "备注")
    private String remark;

    private BigDecimal levelActualScore;


    /**
     * 开票要求
     */
    @TableField("invoice_require")
    private String invoiceRequire;

    /**
     * 票易通业务单号列表
     */
    @TableField("invoice_platform_biz_order_list")
    private String invoicePlatformBizOrderList;

    /**
     * 销项开票流程参数
     */
    @TableField("invoice_proc_param")
    private String invoiceProcParam;

    /**
     * 销项开票流程参数
     */
    @TableField("customer_biz_order_category")
    private String customerBizOrderCategory;
}
