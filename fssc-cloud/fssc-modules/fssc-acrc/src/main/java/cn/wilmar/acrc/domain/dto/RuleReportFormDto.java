package cn.wilmar.acrc.domain.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.ruoyi.common.core.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description: 客户结算规则报表数据类
 * @Author: xinpu
 * @Date: 2024-08-02 8:42
 * @Version: v1.0
 **/
@ApiModel(value = "RuleReportFormDto", description = "客户结算规则报表数据类")
@Data
public class RuleReportFormDto {
    @ApiModelProperty(value = "唯一key", notes = "合并各分类数据的唯一key")
    private String ruleFormId;
    @ApiModelProperty(value = "业务单号")
    private String businessId;
    //配置维度
    @ApiModelProperty(value = "销售组织", notes = "编码-描述")
    @Excel(name = "销售组织", cellType = Excel.ColumnType.STRING)
    private String salesOrg;
    @ApiModelProperty(value = "事业部", notes = "编码-描述")
    @Excel(name = "事业部", cellType = Excel.ColumnType.STRING)
    private String bu;
    @ApiModelProperty(value = "客户", notes = "编码-描述")
    @Excel(name = "客户", cellType = Excel.ColumnType.STRING)
    private String customer;

    //基本信息
    @ApiModelProperty(value = "公司代码", notes = "编码-描述")
    @Excel(name = "公司代码", cellType = Excel.ColumnType.STRING)
    private String bukrs;
    @ApiModelProperty(value = "所属集团")
    @Excel(name = "所属集团", cellType = Excel.ColumnType.STRING)
    private String grpDesc;
    @ApiModelProperty(value = "标准系统", notes = "编码-描述")
    @Excel(name = "标准系统", cellType = Excel.ColumnType.STRING)
    private String sysCode;
    @ApiModelProperty(value = "成本中心")
    @Excel(name = "成本中心", cellType = Excel.ColumnType.STRING)
    private String costCenter;
    @ApiModelProperty(value = "销售办事处")
    @Excel(name = "销售办事处", cellType = Excel.ColumnType.STRING, type = Excel.Type.EXPORT)
    private String saleDepartment;
    @ApiModelProperty(value = "开票前置", notes = "编码转描述")
    @Excel(name = "开票前置", cellType = Excel.ColumnType.STRING)
    private String preInvoice;

    //联系人信息
    @ApiModelProperty(value = "业务员姓名", notes = "contacts_type=1表示业务员")
    @Excel(name = "业务员姓名", cellType = Excel.ColumnType.STRING)
    private String salesManName;
    @ApiModelProperty(value = "业务员电话")
    @Excel(name = "业务员电话", cellType = Excel.ColumnType.STRING)
    private String salesManPhone;
    @ApiModelProperty(value = "客户联系人姓名", notes = "contacts_type=2表示客户联系人")
    @Excel(name = "客户联系人姓名", cellType = Excel.ColumnType.STRING)
    private String contactsName;
    @ApiModelProperty(value = "客户联系人电话")
    @Excel(name = "客户联系人电话", cellType = Excel.ColumnType.STRING)
    private String contactsPhone;
    @ApiModelProperty(value = "客户联系人邮箱")
    @Excel(name = "客户联系人邮箱", cellType = Excel.ColumnType.STRING)
    private String contactsEmail;
    @ApiModelProperty(value = "接收税票/接收询证", notes = "客户联系人才有该属性，二选一，编码转描述")
    @Excel(name = "接收税票/接收询证", cellType = Excel.ColumnType.STRING)
    private String taxOrInquirer;

    //数据获取（客户）
    @ApiModelProperty(value = "对账信息来源", notes = "编码转描述")
    @Excel(name = "对账信息来源", cellType = Excel.ColumnType.STRING)
    private String balanceAccountSource;
    @ApiModelProperty(value = "推送时间", notes = "需要转换成页面显示格式")
    @Excel(name = "推送时间", cellType = Excel.ColumnType.STRING)
    private String pustTime;
    @ApiModelProperty(value = "网址&账号")
    @Excel(name = "网址&账号", cellType = Excel.ColumnType.STRING)
    private String siteAccount;
    @ApiModelProperty(value = "邮箱")
    @Excel(name = "邮箱", cellType = Excel.ColumnType.STRING)
    private String email;
    @ApiModelProperty(value = "通讯工具")
    @Excel(name = "通讯工具", cellType = Excel.ColumnType.STRING)
    private String communicateTools;

    //生成对账批次
    @ApiModelProperty(value = "账单时间", notes = "需要转换成页面显示格式")
    @Excel(name = "账单时间", cellType = Excel.ColumnType.STRING)
    private String billTime;
    //结算数据区间
    @ApiModelProperty(value = "结算数据区间")
    @Excel(name = "结算数据区间", cellType = Excel.ColumnType.STRING)
    private String settlementPeriod;
    @ApiModelProperty(value = "对账类型", notes = "编码转描述")
    @Excel(name = "对账类型", cellType = Excel.ColumnType.STRING)
    private String balanceAccountType;
    @ApiModelProperty(value = "业务勾选原因")
    @Excel(name = "业务勾选原因", cellType = Excel.ColumnType.STRING)
    private String businessReasons;
    @ApiModelProperty(value = "对账规则", notes = "编码转描述")
    @Excel(name = "对账规则", cellType = Excel.ColumnType.STRING)
    private String ruleItem;
    @ApiModelProperty(value = "对账数量比较", notes = "编码转描述")
    @Excel(name = "对账数量比较", cellType = Excel.ColumnType.STRING)
    private String balanceCompareNumberType;
    @ApiModelProperty(value = "对账金额比较", notes = "编码转描述")
    @Excel(name = "对账金额比较", cellType = Excel.ColumnType.STRING)
    private String balanceCompareAmountType;

    //量差
    @ApiModelProperty(value = "PGI日期", notes = "编码转描述")
    @Excel(name = "PGI日期", cellType = Excel.ColumnType.STRING)
    private String pgiDay;

    @ApiModelProperty("是否包含数量容差，1为是，0为否")
    private Integer quantityTolerance;

    @ApiModelProperty("数量容差金额起")
    @Excel(name = "数量容差金额起", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal quantityToleranceL;

    @ApiModelProperty("数量容差金额止")
    @Excel(name = "数量容差金额止", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal quantityToleranceH;

    //价差
    @ApiModelProperty(value = "收票容差金额起")
    @Excel(name = "收票容差金额起", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal ticketToleranceL;
    @ApiModelProperty(value = "收票容差金额止")
    @Excel(name = "收票容差金额止", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal ticketToleranceH;
    @ApiModelProperty(value = "收票容差类型", notes = "编码转描述")
    @Excel(name = "收票容差类型", cellType = Excel.ColumnType.STRING)
    private String ticketToleranceType;
    @ApiModelProperty(value = "收票容差维度", notes = "编码转描述")
    @Excel(name = "收票容差维度", cellType = Excel.ColumnType.STRING)
    private String ticketToleranceCondition;

    // 票折
    @ApiModelProperty(value = "票折费用分摊要求配置ID")
    private Long billDiscountShare;

    @ApiModelProperty(value = "票折费用分摊要求名称")
    @Excel(name = "票折费用分摊要求", cellType = Excel.ColumnType.STRING)
    private String billDiscountShareTxt;

    @ApiModelProperty(value = "是否有票折费用，1为是，0为否")
    private Integer haveBillDiscount;

    @ApiModelProperty(value = "是否有票折费用描述，1为是，0为否")
    @Excel(name = "是否有票折费用", cellType = Excel.ColumnType.STRING)
    private String haveBillDiscountTxt;

    @ApiModelProperty(value = "是否显示发票折扣，1为是，0为否")
    private Integer displayDiscount;

    @ApiModelProperty(value = "是否显示发票折扣描述，1为是，0为否")
    @Excel(name = "是否显示发票折扣", cellType = Excel.ColumnType.STRING)
    private String displayDiscountTxt;

    // 交票时间 USER STORY 137645 TASK 138420
    @ApiModelProperty(value = "交票时间", notes = "编码转描述")
    @Excel(name = "交票时间", cellType = Excel.ColumnType.STRING)
    private String submitInvoiceTime;

    //开票前置条件
    @ApiModelProperty(value = "开票方式", notes = "编码转描述")
    @Excel(name = "开票方式", cellType = Excel.ColumnType.STRING)
    private String invoiceMethod;
    @ApiModelProperty(value = "开票类型", notes = "编码转描述")
    @Excel(name = "开票类型", cellType = Excel.ColumnType.STRING)
    private String invoiceType;

    //票面要求
    // 对账时效
    @ApiModelProperty(value = "单张发票合并规则", notes = "编码转描述")
    @Excel(name = "单张发票合并规则", cellType = Excel.ColumnType.STRING)
    private String singleInvoiceMerge;
    @ApiModelProperty(value = "借项单独开票", notes = "编码转描述")
    @Excel(name = "借项单独开票", cellType = Excel.ColumnType.STRING)
    private String separInvoice;
    @ApiModelProperty(value = "原因")
    @Excel(name = "原因", cellType = Excel.ColumnType.STRING)
    private String separInvoiceRemark;

    @ApiModelProperty(value = "是否人工修改开票，1为是，0为否")
    private Integer manualModifyInvoice;

    @ApiModelProperty(value = "是否人工修改开票描述，1为是，0为否")
    @Excel(name = "是否人工修改开票", cellType = Excel.ColumnType.STRING)
    private String manualModifyInvoiceTxt;

    @ApiModelProperty(value = "人工开票要求")
    @Excel(name = "人工开票要求", cellType = Excel.ColumnType.STRING)
    private String manualInvoiceRequirement;

    @ApiModelProperty(value = "发票行项目合并规则", notes = "编码转描述")
    @Excel(name = "发票行项目合并规则", cellType = Excel.ColumnType.STRING)
    private String itemsInvoiceMerge;
    @ApiModelProperty(value = "单张发票拆分规则", notes = "编码转描述")
    @Excel(name = "单张发票拆分规则", cellType = Excel.ColumnType.STRING)
    private String singleInvoiceSplit;
    @ApiModelProperty(value = "客户开票限额")
    @Excel(name = "客户开票限额", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal invoiceLimit;
    @ApiModelProperty(value = "客户开票限量")
    @Excel(name = "客户开票限量", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal limitNum;
    @ApiModelProperty(value = "限量单位", notes = "编码转描述")
    @Excel(name = "限量单位", cellType = Excel.ColumnType.STRING)
    private String limitUnit;

    //发票备注
    @ApiModelProperty(value = "发票备注内容")
    @Excel(name = "发票备注内容", cellType = Excel.ColumnType.STRING)
    private String invoiceRemark;

    //交票要求
    @ApiModelProperty(value = "是否需要交票附件", notes = "编码转描述")
    @Excel(name = "是否需要交票附件", cellType = Excel.ColumnType.STRING)
    private String isTicketSubmitAttachment;
    @ApiModelProperty(value = "交票附件数量")
    private Integer ticketAttachmentNum;
    @ApiModelProperty(value = "交票附件盖章类型", notes = "编码转描述")
    @Excel(name = "交票附件盖章类型", cellType = Excel.ColumnType.STRING)
    private String ticketAttachmentType;
    @ApiModelProperty(value = "具体要求")
    @Excel(name = "具体要求", cellType = Excel.ColumnType.STRING)
    private String ticketAttachmentRequirement;
    @ApiModelProperty(value = "客户是否反馈收票证明", notes = "编码转描述")
    @Excel(name = "客户是否反馈收票证明", cellType = Excel.ColumnType.STRING)
    private String ticketAttachmentFeedback;
    @ApiModelProperty(value = "是否需录票", notes = "编码转描述")
    @Excel(name = "是否需录票", cellType = Excel.ColumnType.STRING)
    private String isNeedTicketRecording;
    @ApiModelProperty(value = "企业录票原因")
    @Excel(name = "企业录票原因", cellType = Excel.ColumnType.STRING)
    private String ticketRecordingRemark;

    //清账规则
    @ApiModelProperty(value = "信贷范围", notes = "编码-描述")
    @Excel(name = "信贷范围", cellType = Excel.ColumnType.STRING)
    private String kkber;
    @ApiModelProperty(value = "账期控制类型")
    @Excel(name = "*账期控制类型", cellType = Excel.ColumnType.STRING)
    private String avCredit;
    @ApiModelProperty(value = "回款明细信息来源")
    @Excel(name = "*回款明细信息来源", cellType = Excel.ColumnType.STRING)
    private String inforSources;
    @ApiModelProperty(value = "清账方式")
    @Excel(name = "*清账方式", cellType = Excel.ColumnType.STRING)
    private String cam;
    @ApiModelProperty(value = "清账附件数量")
    @Excel(name = "清账附件数量", cellType = Excel.ColumnType.NUMERIC)
    private Integer camAttachmentNum;

    //#592 对账规则添加订单渠道 2025-2-20 15:58:00-ymr
    @ApiModelProperty(value = "订单渠道")
    @Excel(name = "订单渠道", cellType = Excel.ColumnType.STRING)
    private String orderChannel;

    @ApiModelProperty(value = "订单渠道描述")
    @Excel(name = "订单渠道描述", cellType = Excel.ColumnType.STRING)
    private String orderChannelTxt;

    @ApiModelProperty(value = "对账信息是否至共享，1为是，0为否")
    private Integer acctInfoShare;

    @ApiModelProperty(value = "对账信息是否至共享描述，1为是，0为否")
    @TableField(exist = false)
    private String acctInfoShareTxt;

    @ApiModelProperty(value = "对账信息是否至共享描述，1为是，0为否")
    @Excel(name = "录款后等待匹配时长（h）", cellType = Excel.ColumnType.NUMERIC)
    private BigDecimal stacWaitTime;

    @ApiModelProperty(value = "是否存在账扣费用开红票")
    private Integer existCreditInvoice;

    @ApiModelProperty(value = "是否存在账扣费用开红票")
    @Excel(name = "是否存在账扣费用开红票", cellType = Excel.ColumnType.STRING)
    private String existCreditInvoiceTxt;

    @ApiModelProperty(value = "是否销方申请红字确认单")
    private Integer sellerApplyCreditInvoice;

    @ApiModelProperty(value = "是否销方申请红字确认单")
    @Excel(name = "是否销方申请红字确认单", cellType = Excel.ColumnType.STRING)
    private String sellerApplyCreditInvoiceTxt;

    @ApiModelProperty(value = "红票物料选择要求Id")
    private Long creditInvoiceMrtlRequest;

    @ApiModelProperty(value = "红票物料选择要求Id")
    @Excel(name = "红票物料选择要求", cellType = Excel.ColumnType.STRING)
    private String creditInvoiceMrtlRequestTxt;

    @ApiModelProperty(value = "是否存在账扣", notes = "0:否;1:是")
    private Integer existAccountDeduction;

    @ApiModelProperty(value = "是否存在账扣", notes = "0:否;1:是")
    @Excel(name = "是否存在账扣", cellType = Excel.ColumnType.STRING)
    private String existAccountDeductionTxt;

    @ApiModelProperty(value = "对账")
    @Excel(name = "对账", cellType = Excel.ColumnType.STRING)
    private String acctRemarks;

    @ApiModelProperty(value = "开票")
    @Excel(name = "开票", cellType = Excel.ColumnType.STRING)
    private String billRemarks;

    @ApiModelProperty(value = "清账")
    @Excel(name = "清账", cellType = Excel.ColumnType.STRING)
    private String stacRemarks;
}
