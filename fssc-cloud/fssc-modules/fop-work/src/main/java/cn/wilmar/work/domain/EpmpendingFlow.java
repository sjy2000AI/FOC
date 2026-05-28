package cn.wilmar.work.domain;

import java.math.BigDecimal;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * EPM作业待办业务流转对象 work_epmpending_flow
 * 
 * @author kongjie
 * @date 2024-01-10
 */
@Data
public class EpmpendingFlow extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    private String documentId;

    private Long billno;

    private String biller;

    /** 单据号 */
    @Excel(name = "单据号")
    private String documentNumber;

    @Excel(name = "单据类型编码")
    private String documentTypeCode;

    /** 单据类型 */
    @Excel(name = "单据类型描述")
    private String documentType;

    /** $column.columnComment */
    @Excel(name = "推送轮次")
    private Integer pushTimes;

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

    /** 超期天数 */
    @TableField(exist = false)
    private BigDecimal overdueDay;

    /** 费用【投入】小类 */
    @Excel(name = "费用【投入】小类")
    private String costType;

    /** 事由 */
    @Excel(name = "事由")
    private String reason;

    /** 申请人 */
    @Excel(name = "申请人")
    private String applicant;

    @Excel(name = "申请人")
    @TableField(exist = false)
    private String applicantDesc;

    @Excel(name = "提单人")
    @TableField(exist = false)
    private String submitter;

    @Excel(name = "提单人")
    @TableField(exist = false)
    private String submitterDesc;

    /** 申请日期【提单】 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "申请日期【提单】", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date applyDate;

    /** 到达任务池时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "到达任务池时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date taskDate;

    /** 当前节点 */
    @Excel(name = "当前节点")
    private String currentNode;

    @Excel(name = "当前节点ID")
    private String currentNodeId;

    /** 一审 */
    @Excel(name = "一审")
    private String instanceFirst;

    /** 二审 */
    @Excel(name = "二审")
    private String instanceSecond;

    @Excel(name = "退单")
    private String instanceReject;

    /** 单据所属公司代码 */
    @Excel(name = "单据所属公司代码")
    private String companyCode;

    @Excel(name = "单据所属公司代码")
    private String companyDesc;

    /** 集团 */
    @Excel(name = "集团")
    private String groupName;

    /** 事业部 */
    @Excel(name = "事业部")
    private String businessDept;

    /** 客户名称 */
    @Excel(name = "客户名称")
    private String clientName;

    /** 系统 */
    @Excel(name = "系统")
    private String systemCode;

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
    @Excel(name = "任务类型 1 epm作业")
    private String taskType;

    /** 认领岗位描述 */
    @Excel(name = "认领岗位描述")
    private String postDesc;

    /** 认领者id */
    @Excel(name = "认领者id")
    private String ownerId;

    /** 认领状态：0待认领 1 已认领 */
    @Excel(name = "认领状态：0待认领 1 已认领")
    private String ownerFlag;

    /** 单据状态 0是接口10进入任务池，1是已通知智能审核，2是智能审核结果回传成功。3是被认领，9是退单 */
    @Excel(name = "单据状态 0是接口10进入任务池，1是已通知智能审核，2是智能审核结果回传成功。3是被认领，9是退单")
    private String billFlag;

    @Excel(name = "流程类型")
    private String peocessTypeDesc;

    @Excel(name = "流程类型")
    private String businessTypeDesc;

    private String costTypeDesc;

    private String applicantLevel;

    private String isCvm1;

    private String isCvm2;

    private String resultCvm1;

    private String resultCvm2;

    // 是否重提
    private Boolean isResubmit;

    // 是否重提
    private Boolean isEpmTaskPool;

    // 原始附件下载url列表
    private String originAttachmentUrl;

    // 原始影像下载url列表
    private String originImageUrl;

    // 打开时间
    private String startTime;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private Integer isDeleted;

    @Version
    private Integer version;

    @Excel(name = "备注")
    private String remark;

    // foc自有报错信息
    private String focErrorMsg;

    //是否为瑕疵
    private String isXcFlag;

    //单据瑕疵分析标志
    private String billXcFlag;
}
