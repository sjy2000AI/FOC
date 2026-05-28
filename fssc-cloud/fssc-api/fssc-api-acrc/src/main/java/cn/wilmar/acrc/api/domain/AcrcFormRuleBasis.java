package cn.wilmar.acrc.api.domain;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 智能对账系统配置基础表
 */
@TableName(value = "acrc_form_rule_basis")
@Data
@ApiModel(value = "AcrcFormRuleBasis", description = "智能对账系统配置基础信息，用于查询参照明细数据返回")
public class AcrcFormRuleBasis extends BaseEntity implements Serializable {
    /**
     * 主键
     */
    @ApiModelProperty(value = "主键")
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 单据号
     */
    @ApiModelProperty(value = "单据号")
    private String businessId;

    /**
     * 流程类型
     */
    @ApiModelProperty(value = "流程类型")
    private String procType;

    /**
     * 流程类型描述
     */
    @ApiModelProperty(value = "流程类型描述")
    private String procTypeTxt;

    /**
     * 业务类型
     */
    @ApiModelProperty(value = "业务类型")
    private String businessType;

    /**
     * 业务类型描述
     */
    @ApiModelProperty(value = "业务类型描述")
    private String businessTypeTxt;

    /**
     * 申请人ID
     */
    @ApiModelProperty(value = "申请人ID")
    private String applicant;

    /**
     * 申请人姓名
     */
    @ApiModelProperty(value = "申请人姓名")
    private String applicantTxt;

    /**
     * 申请人级别
     */
    @ApiModelProperty(value = "申请人级别")
    private String applicantLevel;

    /**
     * 申请人公司代码
     */
    @ApiModelProperty(value = "申请人公司代码")
    private String applicantBukrs;

    /**
     * 申请人公司名称
     */
    @ApiModelProperty(value = "申请人公司名称")
    private String applicantBukrsTxt;

    /**
     * 申请人部门ID
     */
    @ApiModelProperty(value = "申请人部门ID")
    private String applicantDepartment;

    /**
     * 申请人部门名称
     */
    @ApiModelProperty(value = "申请人部门名称")
    private String applicantDepartmentTxt;

    /**
     * 申请人联系电话
     */
    @ApiModelProperty(value = "申请人联系电话")
    private String applicantTelNum;

    /**
     * 公司代码
     */
    @ApiModelProperty(value = "公司代码")
    private String bukrs;

    /**
     * 公司名称
     */
    @ApiModelProperty(value = "公司名称")
    private String bukrsTxt;

    /**
     * 销售组织代码
     */
    @ApiModelProperty(value = "销售组织代码")
    private String salesOrg;

    /**
     * 销售组织名称
     */
    @ApiModelProperty(value = "销售组织名称")
    private String salesOrgTxt;

    /**
     * 事业部代码
     */
    @ApiModelProperty(value = "事业部代码")
    private String bu;

    /**
     * 事业部名称
     */
    @ApiModelProperty(value = "事业部名称")
    private String buTxt;

    /**
     * 客户代码
     */
    @ApiModelProperty(value = "客户代码")
    private String customer;

    /**
     * 客户名称
     */
    @ApiModelProperty(value = "客户名称")
    private String customerTxt;

    /**
     * 集团
     */
    @ApiModelProperty(value = "集团")
    private String grpDesc;

    /**
     * 标准系统
     */
    @ApiModelProperty(value = "标准系统")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String sysCode;

    /**
     * 标准系统描述
     */
    @ApiModelProperty(value = "标准系统描述")
    private String sysTxt;

    /**
     * 信贷范围
     */
    @ApiModelProperty(value = "信贷范围")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String kkber;

    /**
     * 分销渠道
     */
    @ApiModelProperty(value = "分销渠道")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String vtweg;

    /**
     * 产品组
     */
    @ApiModelProperty(value = "产品组")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String spart;

    /**
     * 开票前置，1为是，0为否
     */
    @ApiModelProperty(value = "开票前置")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer preInvoice;

    /**
     * 对账信息来源
     */
    @ApiModelProperty(value = "对账信息来源")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String balanceAccountSource;

    /**
     * 网址账号
     */
    @ApiModelProperty(value = "网址账号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String siteAccount;

    /**
     * 邮箱
     */
    @ApiModelProperty(value = "邮箱")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String email;

    /**
     * 通讯工具
     */
    @ApiModelProperty(value = "通讯工具")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String communicateTools;

    /**
     * 对账类型
     */
    @ApiModelProperty(value = "对账类型")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String balanceAccountType;

    /**
     * 对账备注
     */
    @ApiModelProperty(value = "对账")
    private String acctRemarks;

    /**
     * 业务勾选原因
     */
    @ApiModelProperty(value = "业务勾选原因")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String businessReasons;

    /**
     * 对账数量比较
     */
    @ApiModelProperty(value = "对账数量比较")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String balanceCompareNumberType;

    /**
     * 对账金额比较
     */
    @ApiModelProperty(value = "对账金额比较")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String balanceCompareAmountType;

    /**
     * pgi日期
     */
    @ApiModelProperty(value = "pgi日期")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String pgiDay;

    /**
     * 是否包含收票容差，1为是，0为否
     */
    @ApiModelProperty(value = "是否包含收票容差")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer ticketTolerance;

    /**
     * 收票容差金额起
     */
    @ApiModelProperty(value = "收票容差金额起")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal ticketToleranceL;

    /**
     * 收票容差金额止
     */
    @ApiModelProperty(value = "收票容差金额止")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal ticketToleranceH;

    /**
     * 收票容差类型
     */
    @ApiModelProperty(value = "收票容差类型")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String ticketToleranceType;

    /**
     * 收票容差维度
     */
    @ApiModelProperty(value = "收票容差维度")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String ticketToleranceCondition;

    /**
     * 开票类型
     */
    @ApiModelProperty(value = "开票类型")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String invoiceType;

    /**
     * 开票方式
     */
    @ApiModelProperty(value = "开票方式")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String invoiceMethod;

    /**
     * 人工开票要求
     */
    @ApiModelProperty(value = "人工开票要求")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String manualInvoiceRequirement;

    /**
     * 是否人工修改开票，1为是，0为否
     */
    @ApiModelProperty(value = "是否人工修改开票，1为是，0为否")
    private Integer manualModifyInvoice;

    @ApiModelProperty(value = "是否人工修改开票描述，1为是，0为否")
    @TableField(exist = false)
    private String manualModifyInvoiceTxt;

    /**
     * 单张发票合并规则(组合)
     */
    @ApiModelProperty(value = "单张发票合并规则")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String singleInvoiceMerge;

    /**
     * 发票行项目合并规则
     */
    @ApiModelProperty(value = "发票行项目合并规则")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String itemsInvoiceMerge;

    /**
     * 单张发票拆分规则(组合)
     */
    @ApiModelProperty(value = "单张发票拆分规则")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String singleInvoiceSplit;

    /**
     * 客户开票限额
     */
    @ApiModelProperty(value = "客户开票限额")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal invoiceLimit;

    /**
     * 客户开票数量
     */
    @ApiModelProperty(value = "客户开票数量")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private BigDecimal limitNum;

    /**
     * 限量单位
     */
    @ApiModelProperty(value = "限量单位")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String limitUnit;

    /**
     * 发票备注
     */
    @ApiModelProperty(value = "发票备注")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String invoiceRemark;

    /**
     * 开票备注
     */
    @ApiModelProperty(value = "开票")
    private String billRemarks;

    /**
     * 发票备注内容
     */
    @ApiModelProperty(value = "发票备注内容")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String invoiceRemarkTxt;

    /**
     * 借项单独开票，1为是，0为否
     */
    @ApiModelProperty(value = "借项单独开票")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer separInvoice;

    /**
     * 借项单独开票原因
     */
    @ApiModelProperty(value = "借项单独开票原因")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String separInvoiceRemark;

    /**
     * 是否显示折扣行，1为是，0为否
     */
    @ApiModelProperty(value = "是否显示折扣行")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer displayDiscountLine;

    /**
     * 是否需要交票附件，1为是，0为否
     */
    @ApiModelProperty(value = "是否需要交票附件")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer isTicketSubmitAttachment;

    /**
     * 交票附件盖章要求
     */
    @ApiModelProperty(value = "交票附件盖章要求")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String ticketAttachmentRequirement;

    /**
     * 交票附件类型
     */
    @ApiModelProperty(value = "交票附件类型")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String ticketAttachmentType;

    /**
     * 附件编号
     */
    @ApiModelProperty(value = "附件编号")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String ticketAttachmentId;

    /**
     * 附件数量
     */
    @ApiModelProperty(value = "附件数量")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer ticketAttachmentNum;

    /**
     * 客户是否反馈收票证明，1为是，0为否
     */
    @ApiModelProperty(value = "客户是否反馈收票证明")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer ticketAttachmentFeedback;

    /**
     * 是否需录票，1为是共享，2为是企业，0为否
     */
    @ApiModelProperty(value = "是否需录票，1为是共享，2为是企业，0为否")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer isNeedTicketRecording;

    /**
     * 企业录票原因
     */
    @ApiModelProperty(value = "企业录票原因")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String ticketRecordingRemark;

    /**
     * 状态
     */
    @ApiModelProperty(value = "状态，A已审批，D已删除，MD标记删除")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String ruleStatus;

    @ApiModelProperty(value = "变更的单据号", notes = "备注")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String usedBusId;

    /**
     * 票易通系统规则id
     */
    @ApiModelProperty(value = "票易通系统规则id")
    private String pytRuleId;

    /**
     * 是否修改借项单独开票,0未修改，1已修改
     */
    @ApiModelProperty(value = "是否修改借项单独开票")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer modifySeparInvoice;

    /**
     * 是否共享审批，1共享审批，0不需要共享审批
     */
    @ApiModelProperty(value = "是否共享审批")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer fsscAppr;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String remarks;

    /**
     * 清账备注
     */
    @ApiModelProperty(value = "清账")
    private String stacRemarks;

    /**
     * 票折费用分摊要求
     */
    @ApiModelProperty(value = "票折费用分摊要求配置ID")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Long billDiscountShare;

    @ApiModelProperty(value = "票折费用分摊要求名称")
    @TableField(exist = false)
    private String billDiscountShareTxt;

    @ApiModelProperty(value = "是否有票折费用，1为是，0为否")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer haveBillDiscount;

    @ApiModelProperty(value = "是否有票折费用描述，1为是，0为否")
    @TableField(exist = false)
    private String haveBillDiscountTxt;

    @ApiModelProperty(value = "创建时间（报表查询用）")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Date rptCreateTime;

    @ApiModelProperty(value = "订单渠道")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String orderChannel;

    @ApiModelProperty(value = "订单渠道描述")
    @TableField(exist = false)
    private String orderChannelTxt;

    @ApiModelProperty(value = "对账信息是否至共享，1为是，0为否")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer acctInfoShare;

    @ApiModelProperty(value = "对账信息是否至共享描述，1为是，0为否")
    @TableField(exist = false)
    private String acctInfoShareTxt;

    @ApiModelProperty(value = "是否显示发票折扣，1为是，0为否")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer displayDiscount;

    @ApiModelProperty(value = "是否显示发票折扣描述，1为是，0为否")
    @TableField(exist = false)
    private String displayDiscountTxt;

    @ApiModelProperty(value = "成本中心")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String costCenter;
    @ApiModelProperty(value = "成本中心描述")
    private String costCenterTxt;

    @ApiModelProperty(value = "销售办事处")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String saleDepartment;
    @ApiModelProperty(value = "销售办事处描述")
    private String saleDepartmentTxt;

    @ApiModelProperty(value = "是否存在账扣费用开红票")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer existCreditInvoice;

    @ApiModelProperty(value = "是否存在账扣费用开红票")
    @TableField(exist = false)
    private String existCreditInvoiceTxt;

    @ApiModelProperty(value = "是否销方申请红字确认单")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer sellerApplyCreditInvoice;

    @ApiModelProperty(value = "是否销方申请红字确认单")
    @TableField(exist = false)
    private String sellerApplyCreditInvoiceTxt;

    @ApiModelProperty(value = "红票物料选择要求Id")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Long creditInvoiceMrtlRequest;

    @ApiModelProperty(value = "红票物料选择要求Id")
    @TableField(exist = false)
    private String creditInvoiceMrtlRequestTxt;
    
    @ApiModelProperty("是否包含数量容差，1为是，0为否")
    private Integer quantityTolerance;
    
    @ApiModelProperty("数量容差金额起")
    private BigDecimal quantityToleranceL;
    
    @ApiModelProperty("数量容差金额止")
    private BigDecimal quantityToleranceH;

    @ApiModelProperty(value = "是否存在账扣", notes = "0:否;1:是")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer existAccountDeduction;

    @ApiModelProperty(value = "是否存在账扣描述，1为是，0为否")
    @TableField(exist = false)
    private String existAccountDeductionTxt;

    @ApiModelProperty(value = "是否需要审批，1是，0否")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer ruleNeedApprove;

    @ApiModelProperty(value = "是否修改对账规则，1是，0否")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer modifyAcctRule;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
