package cn.wilmar.acrc.domain.dto;

import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @Description: 导入模板封装bean
 * @Author: guofeng5
 * @CreateAt: 2024-01-08 15:36
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2024-01-08 15:36
 * @Comments: 基础信息导入模板封装bean
 * @version: V1.0
 */
@Data
@NoArgsConstructor
public class RuleBasisExcelDTO extends BaseEntity implements Serializable {
    @Excel(name = "salesOrg", cellType = Excel.ColumnType.STRING, prompt = "*销售组织")
    private String salesOrg;
    @Excel(name = "bu", cellType = Excel.ColumnType.STRING, prompt = "*事业部")
    private String bu;
    @Excel(name = "customer", cellType = Excel.ColumnType.STRING, prompt = "*客户")
    private String customer;
    @Excel(name = "customerTxt", cellType = Excel.ColumnType.STRING, prompt = "客户名称")
    private String customerTxt;
    @Excel(name = "bukrs", cellType = Excel.ColumnType.STRING, prompt = "公司代码")
    private String bukrs;
    @Excel(name = "grpDesc", cellType = Excel.ColumnType.STRING, prompt = "所属集团")
    private String grpDesc;
    @Excel(name = "sysCode", cellType = Excel.ColumnType.STRING, prompt = "标准系统")
    private String sysCode;
    @Excel(name = "costCenter", cellType = Excel.ColumnType.STRING, prompt = "成本中心")
    private String costCenter;
    private String costCenterTxt;
    @Excel(name = "preInvoice", cellType = Excel.ColumnType.STRING, prompt = "开票前置")
    private String preInvoice;
    @Excel(name = "balanceAccountSource", cellType = Excel.ColumnType.STRING, prompt = "*对账信息来源")
    private String balanceAccountSource;
    @Excel(name = "pustTime", cellType = Excel.ColumnType.STRING, prompt = "推送时间")
    private String pustTime;
    @Excel(name = "siteAccount", cellType = Excel.ColumnType.STRING, prompt = "网址&账号")
    private String siteAccount;
    @Excel(name = "email", cellType = Excel.ColumnType.STRING, prompt = "邮箱")
    private String email;
    @Excel(name = "communicateTools", cellType = Excel.ColumnType.STRING, prompt = "通讯工具")
    private String communicateTools;
    @Excel(name = "billTime", cellType = Excel.ColumnType.STRING, prompt = "*账单时间")
    private String billTime;
    @Excel(name = "settlementPeriod", cellType = Excel.ColumnType.STRING, prompt = "*结算数据区间")
    private String settlementPeriod;
    @Excel(name = "balanceAccountType", cellType = Excel.ColumnType.STRING, prompt = "*对账类型")
    private String balanceAccountType;
    @Excel(name = "businessReasons", cellType = Excel.ColumnType.STRING, prompt = "业务勾选原因")
    private String businessReasons;
    @Excel(name = "ruleItem", cellType = Excel.ColumnType.STRING, prompt = "*对账规则")
    private String ruleItem;
    @Excel(name = "balanceCompareNumberType", cellType = Excel.ColumnType.STRING, prompt = "*对账数量比较")
    private String balanceCompareNumberType;
    @Excel(name = "balanceCompareAmountType", cellType = Excel.ColumnType.STRING, prompt = "*对账金额比较")
    private String balanceCompareAmountType;
    @Excel(name = "pgiDay", cellType = Excel.ColumnType.STRING, prompt = "*PGI日期")
    private String pgiDay;
    @Excel(name = "ticketToleranceL", cellType = Excel.ColumnType.NUMERIC, prompt = "收票容差金额起")
    private BigDecimal ticketToleranceL;
    @Excel(name = "ticketToleranceH", cellType = Excel.ColumnType.NUMERIC, prompt = "收票容差金额止")
    private BigDecimal ticketToleranceH;
    @Excel(name = "ticketToleranceType", cellType = Excel.ColumnType.STRING, prompt = "收票容差类型")
    private String ticketToleranceType;
    @Excel(name = "ticketToleranceCondition", cellType = Excel.ColumnType.STRING, prompt = "收票容差维度")
    private String ticketToleranceCondition;
    // 票折费用 TASK 143074 20241216
    @ApiModelProperty(value = "是否有票折费用，1为是，0为否")
    @Excel(name = "haveBillDiscount", cellType = Excel.ColumnType.STRING, prompt = "*是否有票折费用")
    private String haveBillDiscount;
    @ApiModelProperty(value = "票折费用分摊要求配置ID")
    private Long billDiscountShare;
    @ApiModelProperty(value = "票折费用分摊要求名称")
    @Excel(name = "billDiscountShareTxt", cellType = Excel.ColumnType.STRING, prompt = "票折费用分摊要求")
    private String billDiscountShareTxt;
    // 增加交票时间 USER STORY 137645 TASK 138420
    @ApiModelProperty(value = "交票时间", notes = "交票时间", required = true)
    @Excel(name = "submitInvoiceTimes", cellType = Excel.ColumnType.STRING, prompt = "*交票时间")
    private String submitInvoiceTimes;
    @ApiModelProperty(value = "状态，A已审批，D已删除，M主数据标记删除")
    @Excel(name = "ruleStatus", cellType = Excel.ColumnType.STRING, prompt = "状态")
    private String ruleStatus;
    @ApiModelProperty(value = "对账信息是否至共享，1为是，0为否")
    @Excel(name = "acctInfoShare", cellType = Excel.ColumnType.STRING, prompt = "*对账信息是否至共享")
    private String acctInfoShare;
    @ApiModelProperty(value = "是否显示发票折扣，1为是，0为否")
    @Excel(name = "displayDiscount", cellType = Excel.ColumnType.STRING, prompt = "是否显示发票折扣")
    private String displayDiscount;

    @ApiModelProperty(value = "是否存在账扣，1为是，0为否")
    @Excel(name = "existAccountDeduction", cellType = Excel.ColumnType.STRING, prompt = "*是否存在账扣")
    private String existAccountDeduction;

    @ApiModelProperty(value = "是否存在账扣费用开红票")
    @Excel(name = "existCreditInvoice", cellType = Excel.ColumnType.STRING, prompt = "是否存在账扣费用开红票")
    private String existCreditInvoice;

    @ApiModelProperty(value = "是否销方申请红字确认单")
    @Excel(name = "sellerApplyCreditInvoice", cellType = Excel.ColumnType.STRING, prompt = "是否销方申请红字确认单")
    private String sellerApplyCreditInvoice;

    @ApiModelProperty(value = "红票物料选择要求")
    @Excel(name = "creditInvoiceMrtlRequestTxt", cellType = Excel.ColumnType.STRING, prompt = "红票物料选择要求")
    private String creditInvoiceMrtlRequestTxt;

    @ApiModelProperty("是否包含数量容差，1为是，0为否")
    private Integer quantityTolerance;

    @ApiModelProperty("数量容差金额起")
    @Excel(name = "quantityToleranceL", cellType = Excel.ColumnType.NUMERIC, prompt = "数量容差金额起")
    private BigDecimal quantityToleranceL;

    @ApiModelProperty("数量容差金额止")
    @Excel(name = "quantityToleranceH", cellType = Excel.ColumnType.NUMERIC, prompt = "数量容差金额止")
    private BigDecimal quantityToleranceH;

    @ApiModelProperty(value = "对账")
    @Excel(name = "acctRemarks", cellType = Excel.ColumnType.STRING, prompt = "对账")
    private String acctRemarks;

    @ApiModelProperty(value = "开票")
    @Excel(name = "billRemarks", cellType = Excel.ColumnType.STRING, prompt = "开票")
    private String billRemarks;

    @Excel(name = "stacRemarks", cellType = Excel.ColumnType.STRING, prompt = "清账")
    @ApiModelProperty(value = "清账")
    private String stacRemarks;

}
