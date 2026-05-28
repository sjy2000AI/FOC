package cn.wilmar.acrc.api.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.validator.constraints.Length;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.ruoyi.common.core.web.domain.BaseEntity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.api.domain
 * @className: AcrcRuleForm
 * @description:
 * @author: guofeng5
 * @createAt: 2024-01-15 16:21
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-01-15 16:21
 * @comments: 智能对账系统配置封装Bean信息
 * @version: V1.0
 */
@Data
@NoArgsConstructor
@ApiModel(value = "AcrcRuleForm", description = "智能对账系统配置信息")
public class AcrcRuleForm extends BaseEntity implements Serializable {

    /**
     * 与 {@code AcrcRuleConstant#INVOICE_METHOD_01} 等一致，字典 ar_ar01_invoice_method
     */
    //开票方式-直接开票（字典 ar_ar01_invoice_method）
    public static final String INVOICE_METHOD_01 = "01";
    //开票方式-对账开票
    public static final String INVOICE_METHOD_02 = "02";
    //开票方式-贸易勾选
    public static final String INVOICE_METHOD_03 = "03";
    //开票方式-企业开票
    public static final String INVOICE_METHOD_04 = "04";

    /**
     * 主键
     */
    @ApiModelProperty(value = "主键", notes = "主键")
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 单据号
     */
    @ApiModelProperty(value = "业务单号", notes = "业务单号")
    private String businessId;

    /**
     * 流程类型
     */
    @ApiModelProperty(value = "流程类型", notes = "流程类型", required = true)
    private String procType;

    /**
     * 流程类型描述
     */
    @ApiModelProperty(value = "流程类型描述", notes = "流程类型描述", required = true)
    private String procTypeTxt;

    /**
     * 业务类型
     */
    @ApiModelProperty(value = "业务类型", notes = "业务类型", required = true)
    private String businessType;

    /**
     * 业务类型描述
     */
    @ApiModelProperty(value = "业务类型描述", notes = "业务类型描述", required = true)
    private String businessTypeTxt;

    /**
     * 申请人ID
     */
    @ApiModelProperty(value = "申请人ID", notes = "申请人ID", required = true)
    private String applicant;

    /**
     * 申请人姓名
     */
    @ApiModelProperty(value = "申请人姓名", notes = "申请人姓名")
    private String applicantTxt;

    /**
     * 申请人级别
     */
    @ApiModelProperty(value = "申请人级别", notes = "申请人级别")
    private String applicantLevel;

    /**
     * 申请人公司代码
     */
    @ApiModelProperty(value = "申请人公司代码", notes = "申请人公司代码")
    private String applicantBukrs;

    /**
     * 申请人公司名称
     */
    @ApiModelProperty(value = "申请人公司名称", notes = "申请人公司名称")
    private String applicantBukrsTxt;

    /**
     * 申请人部门ID
     */
    @ApiModelProperty(value = "申请人部门ID", notes = "申请人部门ID")
    private String applicantDepartment;

    /**
     * 申请人部门名称
     */
    @ApiModelProperty(value = "申请人部门名称", notes = "申请人部门名称")
    private String applicantDepartmentTxt;

    /**
     * 申请人联系电话
     */
    @ApiModelProperty(value = "申请人联系电话", notes = "申请人联系电话")
    private String applicantTelNum;

    /**
     * 公司代码
     */
    @NotBlank(message = "{bukrs}{canNotEmpty}")
    @ApiModelProperty(value = "公司代码", notes = "公司代码", required = true)
    private String bukrs;

    /**
     * 公司名称
     */
    @ApiModelProperty(value = "公司名称", notes = "公司名称")
    private String bukrsTxt;

    /**
     * 销售组织代码
     */
    @ApiModelProperty(value = "销售组织代码", notes = "销售组织代码", required = true)
    @NotBlank(message = "{salesOrg}{canNotEmpty}")
    private String salesOrg;

    /**
     * 销售组织名称
     */
    @ApiModelProperty(value = "销售组织名称", notes = "销售组织名称")
    private String salesOrgTxt;

    /**
     * 事业部代码
     */
    @ApiModelProperty(value = "事业部代码", notes = "事业部代码", required = true)
    @NotBlank(message = "{bu}{canNotEmpty}")
    private String bu;

    /**
     * 事业部名称
     */
    @ApiModelProperty(value = "事业部名称", notes = "事业部名称")
    private String buTxt;

    /**
     * 客户代码
     */
    @ApiModelProperty(value = "客户代码", required = true)
    @NotBlank(message = "{customer}{canNotEmpty}")
    private String customer;

    /**
     * 客户名称
     */
    @ApiModelProperty(value = "客户名称", notes = "客户名称")
    private String customerTxt;

    /**
     * 集团
     */
    @ApiModelProperty(value = "集团", notes = "集团", required = true)
    @NotBlank(message = "{konzs}{canNotEmpty}")
    private String grpDesc;

    /**
     * 系统代码
     */
    @ApiModelProperty(value = "系统代码", notes = "系统代码")
    private String sysCode;

    /**
     * 系统名称
     */
    @ApiModelProperty(value = "系统名称", notes = "系统名称")
    private String sysTxt;

    /**
     * 成本中心
     */
    @ApiModelProperty(value = "成本中心")
    private String costCenter;

    /**
     * 成本中心描述
     */
    @ApiModelProperty(value = "成本中心描述")
    private String costCenterTxt;

    /**
     * 销售办事处
     */
    @ApiModelProperty(value = "销售办事处")
    private String saleDepartment;

    /**
     * 销售办事处描述
     */
    @ApiModelProperty(value = "销售办事处描述")
    private String saleDepartmentTxt;

    /**
     * 信贷范围
     */
    @ApiModelProperty(value = "信贷范围", notes = "信贷范围")
    private String kkber;

    /**
     * 分销渠道
     */
    @ApiModelProperty(value = "分销渠道", notes = "分销渠道")
    private String vtweg;

    /**
     * 产品组
     */
    @ApiModelProperty(value = "产品组", notes = "产品组")
    private String spart;

    /**
     * 开票前置，1为是，0为否
     */
    @ApiModelProperty(value = "开票前置", notes = "开票前置", required = true)
    @NotNull(message = "{konzs}{canNotEmpty}")
    private Integer preInvoice;

    // 业务员不能为空
    @ApiModelProperty(value = "业务员", notes = "业务员", required = true)
    @NotEmpty(message = "{salesMan}{canNotEmpty}")
    @Valid
    private List<AcrcFormRuleContacts> salesMan;
    // 业务联系人
    @ApiModelProperty(value = "业务联系人", notes = "联系人", required = true)
    @NotEmpty(message = "{customContactors}{canNotEmpty}")
    @Valid
    private List<AcrcFormRuleContacts> customContactors;
    /**
     * 对账信息来源
     */
    @ApiModelProperty(value = "对账信息来源", notes = "开票方式非直接开票/贸易勾选/企业开票时必填")
    private String balanceAccountSource;

    @ApiModelProperty(value = "对账信息来源描述")
    @TableField(exist = false)
    private String balanceAccountSourceTxt;

    // 推送时间
    @ApiModelProperty(value = "推送时间", notes = "推送时间")
    private List<AcrcFormRuleTime> pushTimes;
    /**
     * 网址账号
     */
    @ApiModelProperty(value = "网址账号", notes = "网址账号")
    private String siteAccount;

    /**
     * 邮箱
     */
    @ApiModelProperty(value = "邮箱", notes = "邮箱")
    private String email;

    @ApiModelProperty(value = "邮箱列表", notes = "邮箱列表")
    private List<String> emailList;

    /**
     * 通讯工具
     */
    @ApiModelProperty(value = "通讯工具", notes = "通讯工具")
    private String communicateTools;

    // 账单时间
    @ApiModelProperty(value = "账单时间", notes = "开票方式非直接开票/贸易勾选/企业开票时必填")
    private List<AcrcFormRuleTime> billTimes;

    @ApiModelProperty(value = "交票时间", notes = "开票方式非直接开票/贸易勾选/企业开票时必填")
    private List<AcrcFormRuleTime> submitInvoiceTimes;

    /**
     * 对账类型
     */
    @ApiModelProperty(value = "对账类型", notes = "开票方式非直接开票/贸易勾选/企业开票时必填")
    private String balanceAccountType;

    /**
     * 业务勾选原因
     */
    @ApiModelProperty(value = "业务勾选原因", notes = "业务勾选原因")
    @Length(max = 500, message = "{businessReasons}{length500}")
    private String businessReasons;

    // 对账规则
    @ApiModelProperty(value = "对账规则", notes = "开票方式非直接开票/贸易勾选/企业开票时必填")
    private List<AcrcFormRuleItem> ruleItemList;

    /**
     * 对账数量比较
     */
    @ApiModelProperty(value = "对账数量比较", notes = "开票方式非直接开票/贸易勾选/企业开票时必填")
    private String balanceCompareNumberType;

    /**
     * 对账金额比较
     */
    @ApiModelProperty(value = "对账金额比较", notes = "开票方式非直接开票/贸易勾选/企业开票时必填")
    private String balanceCompareAmountType;

    /**
     * pgi日期
     */
    @ApiModelProperty(value = "pgi日期", notes = "开票方式非直接开票/贸易勾选/企业开票时必填")
    private String pgiDay;

    @ApiModelProperty("是否包含数量容差，1为是，0为否")
    private Integer quantityTolerance;

    @ApiModelProperty("数量容差起")
    private BigDecimal quantityToleranceL;

    @ApiModelProperty("数量容差止")
    private BigDecimal quantityToleranceH;

    /**
     * 是否包含收票容差，1为是，0为否
     */
    @ApiModelProperty(value = "是否包含收票容差", notes = "是否包含收票容差")
    private Integer ticketTolerance;

    /**
     * 收票容差金额起
     */
    @ApiModelProperty(value = "收票容差金额起", notes = "收票容差金额起")
    private BigDecimal ticketToleranceL;

    /**
     * 收票容差金额止
     */
    @ApiModelProperty(value = "收票容差金额止", notes = "收票容差金额止")
    private BigDecimal ticketToleranceH;

    /**
     * 收票容差类型
     */
    @ApiModelProperty(value = "收票容差类型", notes = "收票容差类型")
    private String ticketToleranceType;

    /**
     * 收票容差维度
     */
    @ApiModelProperty(value = "收票容差维度", notes = "收票容差维度")
    private String ticketToleranceCondition;

    /**
     * 开票方式
     */
    @ApiModelProperty(value = "开票方式", notes = "开票方式", required = true)
    @NotBlank(message = "{invoiceMethod}{canNotEmpty}")
    private String invoiceMethod;

    /**
     * 单张发票合并规则(组合)
     */
    @ApiModelProperty(value = "单张发票合并规则", notes = "单张发票合并规则", required = true)
//    @NotBlank(message = "{singleInvoiceMerge}{canNotEmpty}")
    private String singleInvoiceMerge;

    /**
     * 发票行项目合并规则
     */
    @ApiModelProperty(value = "发票行项目合并规则", notes = "发票行项目合并规则")
    private String itemsInvoiceMerge;

    /**
     * 单张发票拆分规则(组合)
     */
    @ApiModelProperty(value = "单张发票拆分规则", notes = "单张发票拆分规则")
    private String singleInvoiceSplit;

    /**
     * 客户开票限额
     */
    @ApiModelProperty(value = "客户开票限额", notes = "客户开票限额")
    private BigDecimal invoiceLimit;

    /**
     * 客户开票数量
     */
    @ApiModelProperty(value = "客户开票数量", notes = "客户开票数量")
    private BigDecimal limitNum;

    /**
     * 限量单位
     */
    @ApiModelProperty(value = "限量单位", notes = "限量单位")
    private String limitUnit;

    /**
     * 发票备注
     */
    @ApiModelProperty(value = "发票备注", notes = "发票备注")
    private String invoiceRemark;

    /**
     * 发票备注内容
     */
    @ApiModelProperty(value = "发票备注内容", notes = "发票备注内容")
    private String invoiceRemarkTxt;

    /**
     * 借项单独开票，1为是，0为否
     */
    @ApiModelProperty(value = "借项单独开票", notes = "借项单独开票", required = true)
    @NotNull(message = "{separInvoice}{canNotEmpty}")
    private Integer separInvoice;

    /**
     * 借项单独开票原因
     */
    @ApiModelProperty(value = "借项单独开票原因", notes = "借项单独开票原因")
    @Length(max = 500, message = "{separInvoiceRemark}{length500}")
    private String separInvoiceRemark;

    /**
     * 是否显示折扣行，1为是，0为否
     */
    @ApiModelProperty(value = "是否显示折扣行", notes = "开票方式非直接开票/贸易勾选/企业开票时必填")
    private Integer displayDiscountLine;

    /**
     * 是否需要交票附件，1为是，0为否
     */
    @ApiModelProperty(value = "是否需要交票附件", notes = "是否需要交票附件", required = true)
    private Integer isTicketSubmitAttachment;

    /**
     * 交票附件类型
     */
    @ApiModelProperty(value = "交票附件类型")
    private String ticketAttachmentType;

    /**
     * 附件编号
     */
    @ApiModelProperty(value = "附件编号", notes = "附件编号")
    private String ticketAttachmentId;

    /**
     * 附件数量
     */
    @ApiModelProperty(value = "附件数量", notes = "附件数量")
    private Integer ticketAttachmentNum;

    /**
     * 交票附件盖章要求
     */
    @ApiModelProperty(value = "交票附件盖章要求", notes = "交票附件盖章要求")
    @Length(max = 500, message = "{ticketAttachmentRequirement}{length500}")
    private String ticketAttachmentRequirement;

    /**
     * 客户是否反馈收票证明，1为是，0为否
     */
    @ApiModelProperty(value = "客户是否反馈收票证明", notes = "客户是否反馈收票证明", required = true)
    private Integer ticketAttachmentFeedback;

    /**
     * 是否需录票，1为是共享，2为是企业，0为否
     */
    @ApiModelProperty(value = "是否需录票", notes = "是否需录票", required = true)
    private Integer isNeedTicketRecording;

    /**
     * 企业录票原因
     */
    @ApiModelProperty(value = "企业录票原因", notes = "企业录票原因")
    @Length(max = 500, message = "{ticketRecordingRemark}{length500}")
    private String ticketRecordingRemark;

    /**
     * 开票类型
     */
    @ApiModelProperty(value = "开票类型", notes = "开票类型", required = true)
    @NotBlank(message = "{invoiceType}{canNotEmpty}")
    private String invoiceType;

    /**
     * 开票类型描述
     */
    private String invoiceTypeDesc;

    /**
     * 状态
     */

    @ApiModelProperty(value = "状态，A已审批，D已删除，M主数据标记删除", required = true)
    private String ruleStatus;

    /**
     * 是否修改借项单独开票,0未修改，1已修改
     */
    @ApiModelProperty(value = "是否修改借项单独开票", notes = "是否修改借项单独开票", required = true)
    private Integer modifySeparInvoice;

    // 清账规则
    @ApiModelProperty(value = "清账规则", notes = "清账规则", required = true)
    @NotEmpty(message = "{ruleCa}{canNotEmpty}")
    private List<AcrcFormRuleCa> ruleCaList;

    /**
     * 是否共享审批，1共享审批，0不需要共享审批
     */
    @ApiModelProperty(value = "是否共享审批", notes = "是否共享审批")
    private Integer fsscAppr;

    @ApiModelProperty(value = "是否需要审批，1是，0否")
    private Integer ruleNeedApprove;

    @ApiModelProperty(value = "是否修改对账规则，1是，0否")
    private Integer modifyAcctRule;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注", notes = "备注")
    private String remarks;

    /**
     * 票折费用分摊要求
     */
    @ApiModelProperty(value = "票折费用分摊要求配置ID")
    private Long billDiscountShare;

    @ApiModelProperty(value = "票折费用分摊要求名称")
    private String billDiscountShareTxt;

    @ApiModelProperty(value = "是否有票折费用，1为是，0为否")
    private Integer haveBillDiscount;

    @ApiModelProperty(value = "是否有票折费用描述，1为是，0为否")
    private String haveBillDiscountTxt;

    @ApiModelProperty(value = "变更的单据号", notes = "备注")
    private String usedBusId;

    @ApiModelProperty(value = "验证对账批次数据")
    private boolean checkBatchForm;
    @ApiModelProperty(value = "申请人名称")
    private String createByTxt;
    @ApiModelProperty(value = "修改人名称")
    private String updateByTxt;
    @ApiModelProperty(value = "账期控制类型变更消息")
    private String canRemark;
    @ApiModelProperty(value = "需要删除的行项目ID", notes = "需要删除的行项目")
    // 需要删除的行项目ID
    private List<DeleteItemDto> deleteItems;

    // #592 对账规则添加订单渠道 2025-2-20 15:58:00-ymr
    @ApiModelProperty(value = "订单渠道")
    private String orderChannel;

    @ApiModelProperty(value = "订单渠道描述")
    private String orderChannelTxt;

    @ApiModelProperty(value = "对账信息是否至共享，1为是，0为否")
    private Integer acctInfoShare;

    @ApiModelProperty(value = "对账信息是否至共享描述，1为是，0为否")
    private String acctInfoShareTxt;

    @ApiModelProperty(value = "是否显示发票折扣，1为是，0为否")
    private Integer displayDiscount;

    @ApiModelProperty(value = "是否显示发票折扣描述，1为是，0为否")
    private String displayDiscountTxt;

    @ApiModelProperty(value = "是否存在账扣费用开红票")
    private Integer existCreditInvoice;

    @ApiModelProperty(value = "是否销方申请红字确认单")
    private Integer sellerApplyCreditInvoice;

    @ApiModelProperty(value = "红票物料选择要求Id")
    private Long creditInvoiceMrtlRequest;

    @ApiModelProperty(value = "红票物料选择要求描述")
    private String creditInvoiceMrtlRequestTxt;


    @ApiModelProperty(value = "是否存在账扣", notes = "0:否;1:是")
    private Integer existAccountDeduction;

    @ApiModelProperty(value = "是否存在账扣描述", notes = "0:否;1:是")
    private String existAccountDeductionTxt;

    @ApiModelProperty(value = "是否人工修改开票，1为是，0为否")
    @NotNull(message = "{manualModifyInvoice}{canNotEmpty}")
    private Integer manualModifyInvoice;

    @ApiModelProperty(value = "人工开票要求")
    private String manualInvoiceRequirement;

    @ApiModelProperty(value = "对账")
    private String acctRemarks;

    @ApiModelProperty(value = "开票")
    private String billRemarks;

    @ApiModelProperty(value = "清账")
    private String stacRemarks;

    @ApiModelProperty(value = "票易通系统规则id")
    private String pytRuleId;

    @JsonProperty("isFocNode")
    @Alias("isFocNode")
    private boolean isFocNode;

    /**
     * 开票方式为直接开票/贸易勾选/企业开票时，对账信息来源、账单时间、交票时间、是否显示折扣行等对账区块可不填；否则必填。
     * <p>
     * 豁免判断与
     * {@code cn.wilmar.acrc.constant.AcrcRuleConstant#isInvoiceMethodExemptFromSettlementBalanceFields(String)}
     * 保持一致；fssc-api-acrc 不依赖 fssc-modules-acrc，故逻辑在此复制，修改时请同步
     * {@code AcrcRuleConstant}。
     * </p>
     */
    @AssertTrue(message = "{acrc.rule.settlementBalanceFieldsRequired}")
    public boolean isSettlementBalanceFieldsValidWhenNeeded() {
        if (isInvoiceMethodExemptFromSettlementBalanceFieldsForRuleForm(this.invoiceMethod)) {
            return true;
        }
        if (StringUtils.isBlank(balanceAccountSource)) {
            return false;
        }
        if (billTimes == null || billTimes.isEmpty()) {
            return false;
        }
        if (submitInvoiceTimes == null || submitInvoiceTimes.isEmpty()) {
            return false;
        }
        if (StringUtils.isBlank(balanceAccountType)) {
            return false;
        }
        if (ruleItemList == null || ruleItemList.isEmpty()) {
            return false;
        }
        if (StringUtils.isBlank(balanceCompareNumberType)) {
            return false;
        }
        if (StringUtils.isBlank(balanceCompareAmountType)) {
            return false;
        }
        if (isTicketSubmitAttachment == null) {
            return false;
        }
        if (ticketAttachmentFeedback == null) {
            return false;
        }
        if (isNeedTicketRecording == null) {
            return false;
        }
//        if (displayDiscountLine == null) {
//            return false;
//        }
        return StringUtils.isNotBlank(pgiDay);
    }

    /**
     * 与 {@code AcrcRuleConstant#isInvoiceMethodExemptFromSettlementBalanceFields}
     * 同义（使用 INVOICE_METHOD_01/03/04）。
     */
    private static boolean isInvoiceMethodExemptFromSettlementBalanceFieldsForRuleForm(String invoiceMethod) {
        String code = normalizeInvoiceMethodCodeForRuleForm(invoiceMethod);
        return INVOICE_METHOD_01.equals(code) || INVOICE_METHOD_03.equals(code) || INVOICE_METHOD_04.equals(code);
    }

    /**
     * 与 {@code AcrcRuleConstant#normalizeInvoiceMethodCode} 同义。
     */
    private static String normalizeInvoiceMethodCodeForRuleForm(String invoiceMethod) {
        if (StringUtils.isBlank(invoiceMethod)) {
            return invoiceMethod;
        }
        String trimmed = invoiceMethod.trim();
        if (trimmed.length() == 1 && Character.isDigit(trimmed.charAt(0))) {
            return "0" + trimmed;
        }
        return trimmed;
    }

}
