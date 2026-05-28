package cn.wilmar.flowable.api.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 表单的公共字段
 * @date 2024/4/10 14:25
 */
@ApiModel(value = "我的草稿&我的申请&我的已办等用到的表单信息")
@Data
public class FormCommonData extends BaseEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = -9217482693453166656L;

    /**
     * 域账号
     */
    @ApiModelProperty(value = "域账号")
    private String adAccount;
    /**
     * 申请人工号
     */
    @ApiModelProperty(value = "申请人工号")
    private String applicant;
    /**
     * 申请人姓名
     */
    @ApiModelProperty(value = "申请人姓名")
    private String applicantTxt;
    /**
     * 流程实例ID
     */
    @ApiModelProperty(value = "流程实例ID")
    private String flowInstanceId;
    /**
     * 业务单号
     */
    @ApiModelProperty(value = "业务单号")
    @Excel(name = "单据号", sort = 1)
    private String businessId;

    /**
     * 提单时间
     */
    @ApiModelProperty(value = "提单时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date submitTime;
    /**
     * SAP公司代码
     */
    @ApiModelProperty(value = "SAP公司代码")
    @Excel(name = "公司", sort = 2)
    private String companyCode;
    /**
     * SAP公司名称
     */
    @ApiModelProperty(value = "SAP公司名称")
    @Excel(name = "公司名称", sort = 3)
    private String companyName;
    /**
     * HR部门ID
     */
    @ApiModelProperty(value = "HR部门ID")
    private String department;
    /**
     * HR部门名称
     */
    @ApiModelProperty(value = "HR部门名称")
    private String departmentTxt;
    /**
     * HR公司ID
     */
    @ApiModelProperty(value = "HR公司ID")
    private String hrOrgId;
    /**
     * HR公司名称
     */
    @ApiModelProperty(value = "HR公司名称")
    private String hrOrgTxt;

    @ApiModelProperty(value = "表单ID")
    @Excel(name = "表单ID", sort = 4)
    private Integer formId;

    @ApiModelProperty(value = "表单类型/流程类型")
    @Excel(name = "流程类型", sort = 5)
    private String formCode;

    @ApiModelProperty(value = "表单类型/流程类型描述")
    @Excel(name = "流程类型描述", sort = 5)
    private String formCodeTxt;

    @ApiModelProperty(value = "表单类型/流程类型描述")
    @Excel(name = "流程类型描述", sort = 6)
    private String formName;

    /**
     * 业务类型
     */
    @ApiModelProperty(value = "业务类型")
    @Excel(name = "业务类型", sort = 7)
    private String businessType;
    /**
     * 业务类型名称
     */
    @ApiModelProperty(value = "业务类型名称")
    @Excel(name = "业务类型名称", sort = 8)
    private String businessTypeTxt;
    /**
     * 成本中心
     */
    @ApiModelProperty(value = "成本中心")
    private String costCenter;
    /**
     * 成本中心名称
     */
    @ApiModelProperty(value = "成本中心名称")
    private String costCenterTxt;
    /**
     * 前置单编号(E流程如活动单申请单号)
     */
    @ApiModelProperty(value = "前置单编号(E流程如活动单申请单号)")
    private String preFormNo;

    /**
     * 原单据号(如事前申请单号)
     */
    @ApiModelProperty(value = "原单据号(如事前申请单号)")
    private String advApplyNo;
    /**
     * 总付款金额
     */
    @ApiModelProperty(value = "总付款金额")
    private BigDecimal totalPaymentAmount;
    /**
     * 事由
     */
    @ApiModelProperty(value = "事由")
    private String reason;
    /**
     * 销售组织
     */
    @ApiModelProperty(value = "销售组织")
    private String salesOrgId;
    /**
     * 销售组织名称
     */
    @ApiModelProperty(value = "销售组织名称")
    private String salesOrgTxt;
    /**
     * 集团(对账平台)
     */
    @ApiModelProperty(value = "集团")
    private String groupId;
    /**
     * 系统(对账平台)
     */
    @ApiModelProperty(value = "所属系统")
    private String systemId;
    /**
     * 系统名称(对账平台)
     */
    @ApiModelProperty(value = "所属系统名称")
    private String systemTxt;
    /**
     * 客户编码
     */
    @ApiModelProperty(value = "客户编码")
    private String kunnr;
    /**
     * 客户名称
     */
    @ApiModelProperty(value = "客户名称")
    private String kunnrTxt;

    /**
     * 事业部
     */
    @ApiModelProperty(value = "事业部")
    private String bu;

    /**
     * 事业部描述
     */
    @ApiModelProperty(value = "事业部描述")
    private String buTxt;

    /**
     * 是否需要智能审核
     */
    @ApiModelProperty(value = "是否需要智能审核")
    private String isNeedIta;
    /**
     * 是否需要OCR识别
     */
    @ApiModelProperty(value = "是否需要OCR识别")
    private String isNeedOcr;
    /**
     * 是否需要众包
     */
    @ApiModelProperty(value = "是否需要众包")
    private String isNeedCrowd;

    /**
     * 单据优先级
     */
    @ApiModelProperty(value = "单据优先级")
    private String priority;

    @ApiModelProperty(value = "流程标题")
    private String flowDisplayName;

    /**
     * 付款信息
     */
    private List<PaymentInfo> paymentInfo;
    /**
     * 费用投入类型信息
     */
    private List<CostTypeInfo> costTypeInfo;

    @ApiModelProperty(value = "价差流程：是否需要关联价策，0-false,1-true")
    private int rppiFlag;

    @ApiModelProperty(value = "价差流程：是否都为尾差，0-false,1-true")
    private int allTailFlag;

    @ApiModelProperty(value = "借贷项是否创建完成，0-false,1-true")
    private int loanStatus;

    @ApiModelProperty(value = "价差流程：差异总金额")
    private BigDecimal totalDiff;

    @ApiModelProperty(value = "价差流程：低验总金额")
    private BigDecimal totalDiffLow;

    @ApiModelProperty(value = "价差流程：尾差外低验总金额")
    private BigDecimal totalDiffLowNotail;

    @ApiModelProperty(value = "价差流程：特价时间差总金额")
    private BigDecimal totalDiffSotime;

    @ApiModelProperty(value = "价差流程：退货差异总金额")
    private BigDecimal totalDiffReturn;

    @ApiModelProperty(value = "价差流程：做单有误总金额")
    private BigDecimal totalDiffErrOrder;

    @ApiModelProperty(value = "价差流程：价格有误总金额")
    private BigDecimal totalDiffErrPrice;

    @ApiModelProperty(value = "价差流程：真实错扣总金额")
    private BigDecimal totalDiffRealError;

    @ApiModelProperty(value = "价差流程：客户结算总金额")
    private BigDecimal totalMatchAmount;

    @ApiModelProperty(value = "价差流程：结算尾差金额")
    private BigDecimal totalSettlementTail;

    @ApiModelProperty(value = "盘盈亏类型，0-批量触发,1-系统触发")
    private String attr1;

    @ApiModelProperty(value = "对账批次号")
    @Excel(name = "对账批次号")
    private String batchNo;

    @ApiModelProperty(value = "开票方式")
    private String invoiceMethod;

    @ApiModelProperty(value = "开票方式描述")
    private String invoiceMethodTxt;

}

