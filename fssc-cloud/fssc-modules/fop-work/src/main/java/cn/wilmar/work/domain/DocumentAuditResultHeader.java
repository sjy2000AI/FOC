package cn.wilmar.work.domain;

import java.math.BigDecimal;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 审核结果-单据头信息对象 work_document_audit_result_header
 * 
 * @author kongjie
 * @date 2023-12-28
 */
@Data
public class DocumentAuditResultHeader extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 单据号 */
    @Excel(name = "单据号")
    private String documentId;

    // 推送次数
    private Integer pushTimes;

    @Excel(name = "整本是否通过")
    private Boolean allPass;

    /** 公司 */
    @Excel(name = "公司")
    private String companyCode;

    /** 部门 */
    @Excel(name = "部门")
    private String department;

    /** 业务类型 */
    @Excel(name = "业务类型")
    private String businessType;

    /** 成本中心 */
    @Excel(name = "成本中心")
    private String costCenter;

    /** 单据日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "单据日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createAt;

    /** 单据编号 */
    @Excel(name = "单据编号")
    private String businessId;

    /** 提单人 */
    @Excel(name = "提单人")
    private String createByAudit;

    /** 申请人 */
    @Excel(name = "申请人")
    private String applicant;

    /** 申请人级别 */
    @Excel(name = "申请人级别")
    private String applicantLevel;

    /** 提单人联系方式 */
    @Excel(name = "提单人联系方式")
    private String createByContact;

    /** 本次核销金额总额 */
    @Excel(name = "本次核销金额总额")
    private BigDecimal verificationAmount;

    /** 是由 */
    @Excel(name = "是由")
    private String documentDesc;

    /** 本次付款金额 */
    @Excel(name = "本次付款金额")
    private BigDecimal paymentAmount;

    /** 币种 */
    @Excel(name = "币种")
    private String currency;

    /** 实物页数 */
    @Excel(name = "实物页数")
    private String attachmentPages;

    /** 发票含税金额总额 */
    @Excel(name = "发票含税金额总额")
    private BigDecimal invoiceAmount;

    /** 扣款金额 */
    @Excel(name = "扣款金额")
    private BigDecimal deductionAmount;

    /** 挂账金额 */
    @Excel(name = "挂账金额")
    private BigDecimal suspenseAmount;

    /** 付款方式 */
    @Excel(name = "付款方式")
    private String paymentMethod;

    /** 期望付款日 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "期望付款日", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date expectPayDate;

    /** 预留质保金 */
    @Excel(name = "预留质保金")
    private BigDecimal reservedDeposit;

    /** 质保金到期日 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "质保金到期日", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date depositDueDate;

    /** 扣个税金额 */
    @Excel(name = "扣个税金额")
    private BigDecimal deductGsAmount;

    /** 合同编号 */
    @Excel(name = "合同编号")
    private String contractNo;

    /** OA单据号 */
    @Excel(name = "OA单据号")
    private String businessIdOa;

    /** 业务线 */
    @Excel(name = "业务线")
    private String businessLine;

    /** 是否超期 */
    @Excel(name = "是否超期")
    private String overDue;

    /** 预付款额度 */
    @Excel(name = "预付款额度")
    private BigDecimal advLimit;

    /** 邮箱地址 */
    @Excel(name = "邮箱地址")
    private String createByEmail;

    /** 对账年度 */
    @Excel(name = "对账年度")
    private String reconYear;

    /** 对账月度 */
    @Excel(name = "对账月度")
    private String reconMonth;

    /** 总金额 */
    @Excel(name = "总金额")
    private BigDecimal amount;

    /** 付款单位个数 */
    @Excel(name = "付款单位个数")
    private BigDecimal payComNum;

    /** 收款人 */
    @Excel(name = "收款人")
    private String vendorTxt;

    /** 开户行 */
    @Excel(name = "开户行")
    private String bank;

    /** 联行号 */
    @Excel(name = "联行号")
    private String cnaps;

    /** 账户名 */
    @Excel(name = "账户名")
    private String accountName;

    /** 账号 */
    @Excel(name = "账号")
    private String account;

    /** 账户组 */
    @Excel(name = "账户组")
    private String accountGroup;

    /** 银行备注 */
    @Excel(name = "银行备注")
    private String bankComments;

    /** 活动单编号 */
    @Excel(name = "活动单编号")
    private String actvApplyNo;

    /** 纠偏金额 */
    @Excel(name = "纠偏金额")
    private BigDecimal actvRectAmount;

    /** 预算总金额 */
    @Excel(name = "预算总金额")
    private BigDecimal actvBudgetAmount;

    /** 纠偏申请单号 */
    @Excel(name = "纠偏申请单号")
    private String rectApplyNo;

    /** 本次报销金额 */
    @Excel(name = "本次报销金额")
    private BigDecimal reimbAmount;

    /** 是否取得合规发票 */
    @Excel(name = "是否取得合规发票")
    private String hasComplianceInvoice;

    /** 票税金额 */
    @Excel(name = "票税金额")
    private BigDecimal virtualInvoiceTaxAmount;

    /** 活动摘要 */
    @Excel(name = "活动摘要")
    private String actvSummary;

    /** 是否资源置换 */
    @Excel(name = "是否资源置换")
    private String resourceRepFlag;

    /** 付款说明 */
    @Excel(name = "付款说明")
    private String paymentTxt;

    /** 传播执行计划申请单号 */
    @Excel(name = "传播执行计划申请单号")
    private String propPlanApplyNo;

    /** 预付款总金额 */
    @Excel(name = "预付款总金额")
    private BigDecimal prepayAmount;

    /** 预付核销总金额 */
    @Excel(name = "预付核销总金额")
    private BigDecimal prepayReimbAmount;

    /** 本次冲销预付金额 */
    @Excel(name = "本次冲销预付金额")
    private BigDecimal verAmount;

    /** 个人所得税金额合计 */
    @Excel(name = "个人所得税金额合计")
    private BigDecimal personalIncomeTaxAmount;

    /** 是否直销年度合同费用 */
    @Excel(name = "是否直销年度合同费用")
    private String isContractExpe;

    /** 扣减金额 */
    @Excel(name = "扣减金额")
    private BigDecimal deductAmount;

    /** 实际支付金额 */
    @Excel(name = "实际支付金额")
    private BigDecimal payAmount;

    /** 费用申请单类型 */
    @Excel(name = "费用申请单类型")
    private String expenseType;

    /** 费用申请单编号 */
    @Excel(name = "费用申请单编号")
    private BigDecimal applyPayAmt;

    /** 已预付金额 */
    @Excel(name = "已预付金额")
    private BigDecimal alreadyAmt;

    /** 本次预付金额 */
    @Excel(name = "本次预付金额")
    private BigDecimal currentPayAmt;

    /** 是否服务已发生 */
    @Excel(name = "是否服务已发生")
    private String isUsedFw;

    /** 促销目录类别 */
    @Excel(name = "促销目录类别")
    private String salesCategoryId;

    /** 费用核准金额 */
    @Excel(name = "费用核准金额")
    private BigDecimal checkAmount;

    /** 费用可支付金额 */
    @Excel(name = "费用可支付金额")
    private BigDecimal canpayAmount;

    /** 本次冲销预付总金额 */
    @Excel(name = "本次冲销预付总金额")
    private BigDecimal woPrepayAmount;

    /** 本次报销营销公司承担金额 */
    @Excel(name = "本次报销营销公司承担金额")
    private BigDecimal undtkAmountA;

    /** 本次报销直销部承担金额 */
    @Excel(name = "本次报销直销部承担金额")
    private BigDecimal undtkAmountB;

    /** 营销公司承担票税金额 */
    @Excel(name = "营销公司承担票税金额")
    private BigDecimal undtkTaxAmountA;

    /** 费用预算大/中/小类 */
    @Excel(name = "费用预算大/中/小类")
    private String budgetCost;

    /** 年度 */
    @Excel(name = "年度")
    private String year;

    /** 月份 */
    @Excel(name = "月份")
    private String month;

    /** 本月发放金额 */
    @Excel(name = "本月发放金额")
    private BigDecimal thisMInssueAmount;

    /** KMIS预付款单编号 */
    @Excel(name = "KMIS预付款单编号")
    private String kmisPrePayNo;

    /** 费用项目 */
    @Excel(name = "费用项目")
    private String kschl;

    /** 供应商号 */
    @Excel(name = "供应商号")
    private String vendor;

    /** 待支付金额合计 */
    @Excel(name = "待支付金额合计")
    private BigDecimal expectPayAmount;

    /** 供应商未清预付款 */
    @Excel(name = "供应商未清预付款")
    private BigDecimal outstandAmount;

    /** 采购性质 */
    @Excel(name = "采购性质")
    private String poPropertyTxt;

    /** 贸易性质 */
    @Excel(name = "贸易性质")
    private String tradePropertyTxt;

    /** 费用类型 */
    @Excel(name = "费用类型")
    private String costType;

    /** 供应商联系方式 */
    @Excel(name = "供应商联系方式")
    private String invoiceVendorContact;

    /** 记账日期 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    @Excel(name = "记账日期", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date acctdate;

    /** 应付含税总额 */
    @Excel(name = "应付含税总额")
    private BigDecimal payTotalAmount;

    /** 劳务系统单号 */
    @Excel(name = "劳务系统单号")
    private String laborSysId;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    @Version
    private String version;

    /**
     * 涉及费用投入小类
     */
    @TableField(exist = false)
    private String totalCostType;

    /**
     * header原始json
     * @author kongjie
     */
    private String rawJson;

    // 提交人描述
    @TableField(exist = false)
    private String submitterDesc;

    // 申请人描述
    @TableField(exist = false)
    private String applicantDesc;
}
