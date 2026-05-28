package cn.wilmar.acrc.domain.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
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
@ExcelIgnoreUnannotated
@NoArgsConstructor
public class RuleBasisTemplateDTO extends BaseEntity implements Serializable {

    @ExcelProperty(value = "*销售组织")
    private String salesOrg;

    @ExcelProperty(value = "*事业部")
    private String bu;

    @ExcelProperty(value = "*客户")
    private String customer;

    @ExcelIgnore
    private String customerTxt;

    @ExcelIgnore
    private String bukrs;

    @ExcelProperty(value = "所属集团")
    private String grpDesc;

    @ExcelProperty(value = "标准系统")
    private String sysCode;

    @ExcelProperty("成本中心*")
    private String costCenter;

    @ExcelProperty(value = "开票前置")
    private String preInvoice;

    @ExcelProperty(value = "*对账信息来源")
    private String balanceAccountSource;

    @ExcelProperty(value = "推送时间")
    private String pustTime;

    @ExcelProperty(value = "网址&账号")
    private String siteAccount;

    @ExcelProperty(value = "邮箱")
    private String email;

    @ExcelProperty(value = "通讯工具")
    private String communicateTools;

    @ExcelProperty(value = "*账单时间")
    private String billTime;

    @ExcelProperty(value = "*对账类型")
    private String balanceAccountType;

    @ExcelProperty(value = "业务勾选原因")
    private String businessReasons;

    @ExcelProperty(value = "*对账规则")
    private String ruleItem;

    @ExcelProperty(value = "*对账数量比较")
    private String balanceCompareNumberType;

    @ExcelProperty(value = "*对账金额比较")
    private String balanceCompareAmountType;

    @ExcelProperty(value = "*PGI日期")
    private String pgiDay;
    
    @ApiModelProperty("是否包含数量容差，1为是，0为否")
    private Integer quantityTolerance;

    @ApiModelProperty("数量容差金额起")
    private BigDecimal quantityToleranceL;

    @ApiModelProperty("数量容差金额止")
    private BigDecimal quantityToleranceH;

    @ExcelProperty(value = "收票容差金额起")
    private BigDecimal ticketToleranceL;

    @ExcelProperty(value = "收票容差金额止")
    private BigDecimal ticketToleranceH;

    @ExcelProperty(value = "收票容差类型")
    private String ticketToleranceType;

    @ExcelProperty(value = "收票容差维度")
    private String ticketToleranceCondition;

    // 票折费用 TASK 143074 20241216
    @ApiModelProperty(value = "是否有票折费用，1为是，0为否")
    @ExcelProperty(value = "*是否有票折费用")
    private String haveBillDiscount;

    @ApiModelProperty(value = "是否显示发票折扣，1为是，0为否")
    @ExcelProperty(value = "是否显示发票折扣")
    private String displayDiscount;

    @ApiModelProperty(value = "票折费用分摊要求配置ID")
    @ExcelIgnore
    private Long billDiscountShare;

    @ApiModelProperty(value = "票折费用分摊要求名称")
    @ExcelProperty(value = "票折费用分摊要求")
    private String billDiscountShareTxt;

    // 增加交票时间 USER STORY 137645 TASK 138420
    @ApiModelProperty(value = "交票时间", notes = "交票时间", required = true)
    @ExcelProperty(value = "*交票时间")
    private String submitInvoiceTimes;

    @ApiModelProperty(value = "对账信息是否至共享")
    @ExcelProperty(value = "*对账信息是否至共享")
    private Integer acctInfoShare;

    @ApiModelProperty(value = "结算区间")
    @ExcelProperty(value = "结算区间")
    private String settlementPeriod;

    @ApiModelProperty(value = "是否存在账扣", notes = "0:否;1:是")
    private Integer existAccountDeduction;

    @ApiModelProperty(value = "是否存在账扣", notes = "0:否;1:是")
    @Excel(name = "是否存在账扣", cellType = Excel.ColumnType.STRING)
    private String existAccountDeductionTxt;

    @ApiModelProperty(value = "是否存在账扣费用开红票")
    private Integer existCreditInvoice;

    @ApiModelProperty(value = "是否存在账扣费用开红票")
    @ExcelProperty(value = "是否存在账扣费用开红票")
    private String existCreditInvoiceTxt;

    @ApiModelProperty(value = "是否销方申请红字确认单")
    private Integer sellerApplyCreditInvoice;

    @ApiModelProperty(value = "是否销方申请红字确认单")
    @ExcelProperty(value = "是否销方申请红字确认单")
    private String sellerApplyCreditInvoiceTxt;

    @ApiModelProperty(value = "红票物料选择要求Id")
    private Long creditInvoiceMrtlRequest;

    @ApiModelProperty(value = "红票物料选择要求Id")
    @ExcelProperty(value = "红票物料选择要求")
    private String creditInvoiceMrtlRequestTxt;

    @ApiModelProperty(value = "对账")
    @ExcelProperty(value = "对账")
    private String acctRemarks;

    @ApiModelProperty(value = "开票")
    @ExcelProperty(value = "开票")
    private String billRemarks;

    @ExcelProperty(value = "清账")
    @ApiModelProperty(value = "清账")
    private String stacRemarks;
}
