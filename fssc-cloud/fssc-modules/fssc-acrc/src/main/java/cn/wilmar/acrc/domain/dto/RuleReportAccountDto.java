package cn.wilmar.acrc.domain.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.core.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description: 客户结算规则报表-对账数据
 * @Author: xinpu
 * @Date: 2024-08-02 15:59
 * @Version: v1.0
 **/
@ApiModel(value = "RuleReportAccountDto", description = "客户结算规则报表-对账数据")
@Data
@ExcelIgnoreUnannotated
public class RuleReportAccountDto {
    @ApiModelProperty(value = "唯一key", notes = "业务单号+行项目数据库id")
    @ExcelIgnore
    private String ruleFormId;

    @ApiModelProperty(value = "业务单号")
    @ExcelIgnore
    private String businessId;

    //配置维度
    @ApiModelProperty(value = "销售组织", notes = "编码-描述")
    @ExcelProperty(value = "销售组织*")
    private String salesOrg;

    @ApiModelProperty(value = "事业部", notes = "编码-描述")
    @ExcelProperty(value = "事业部*")
    private String bu;

    @ApiModelProperty(value = "客户", notes = "编码-描述")
    @ExcelProperty(value = "客户*")
    private String customer;

    //基本信息
    @ApiModelProperty(value = "公司代码")
    @ExcelProperty(value = "公司代码")
    private String bukrs;

    @ApiModelProperty(value = "所属集团")
    @ExcelProperty(value = "所属集团*")
    private String grpDesc;

    @ApiModelProperty(value = "标准系统", notes = "编码-描述")
    @ExcelProperty(value = "标准系统*")
    private String sysCode;

    @ApiModelProperty(value = "成本中心")
    @ExcelProperty("成本中心*")
    private String costCenter;

    @ApiModelProperty(value = "销售办事处")
    @ExcelProperty("销售办事处")
    private String saleDepartment;

    //#592 对账规则添加订单渠道 2025-2-20 15:58:00-ymr
    @ApiModelProperty(value = "订单渠道")
    @ExcelIgnore
    private String orderChannel;

    @ApiModelProperty(value = "订单渠道描述")
    @ExcelProperty(value = "订单渠道")
    private String orderChannelTxt;

    @ApiModelProperty(value = "开票前置", notes = "编码转描述")
    @ExcelProperty(value = "开票前置")
    private String preInvoice;

    //数据获取（客户）
    @ApiModelProperty(value = "对账信息来源", notes = "编码转描述")
    @ExcelProperty(value = "对账信息来源*")
    private String balanceAccountSource;

    @ApiModelProperty(value = "对账信息是否至共享，1为是，0为否")
    private Integer acctInfoShare;

    @ApiModelProperty(value = "推送时间")
    @ExcelProperty(value = "推送时间")
    private String pustTime;

    @ApiModelProperty(value = "网址&账号")
    @ExcelProperty(value = "网址&账号")
    private String siteAccount;

    @ApiModelProperty(value = "邮箱")
    @ExcelProperty(value = "邮箱")
    private String email;

    @ApiModelProperty(value = "通讯工具")
    @ExcelProperty(value = "通讯工具")
    private String communicateTools;

    @ApiModelProperty(value = "对账信息是否至共享描述，1为是，0为否")
    @ExcelProperty(value = "对账信息是否至共享*")
    private String acctInfoShareTxt;

    //生成对账批次
    @ApiModelProperty(value = "账单时间")
    @ExcelProperty(value = "账单时间*")
    private String billTime;

    //结算区间
    @ApiModelProperty(value = "结算数据区间")
    @ExcelProperty(value = "结算数据区间*")
    private String settlementPeriod;

    @ApiModelProperty(value = "对账类型")
    @ExcelProperty(value = "对账类型*")
    private String balanceAccountType;

    @ApiModelProperty(value = "业务勾选原因")
    @ExcelProperty(value = "业务勾选原因")
    private String businessReasons;

    @ApiModelProperty(value = "对账规则")
    @ExcelProperty(value = "对账规则*")
    private String ruleItem;

    @ApiModelProperty(value = "对账数量比较")
    @ExcelProperty(value = "对账数量比较*")
    private String balanceCompareNumberType;

    @ApiModelProperty(value = "对账金额比较")
    @ExcelProperty(value = "对账金额比较*")
    private String balanceCompareAmountType;

    //量差
    @ApiModelProperty(value = "PGI日期")
    @ExcelProperty(value = "PGI日期*")
    private String pgiDay;

    @ApiModelProperty("是否包含数量容差，1为是，0为否")
    private Integer quantityTolerance;

    @ApiModelProperty("数量容差金额起")
    @ExcelProperty(value = "数量容差金额起")
    private BigDecimal quantityToleranceL;

    @ApiModelProperty("数量容差金额止")
    @ExcelProperty(value = "数量容差金额止")
    private BigDecimal quantityToleranceH;

    //价差
    @ApiModelProperty(value = "收票容差金额起")
    @ExcelProperty(value = "收票容差金额起")
    private BigDecimal ticketToleranceL;

    @ApiModelProperty(value = "收票容差金额止")
    @ExcelProperty(value = "收票容差金额止")
    private BigDecimal ticketToleranceH;

    @ApiModelProperty(value = "收票容差类型")
    @ExcelProperty(value = "收票容差类型")
    private String ticketToleranceType;

    @ApiModelProperty(value = "收票容差维度")
    @ExcelProperty(value = "收票容差维度")
    private String ticketToleranceCondition;

    // 票折
    @ApiModelProperty(value = "票折费用分摊要求配置ID")
    private Long billDiscountShare;

    @ApiModelProperty(value = "票折费用分摊要求名称")
    @ExcelProperty(value = "票折费用分摊要求")
    private String billDiscountShareTxt;

    @ApiModelProperty(value = "是否有票折费用，1为是，0为否")
    private Integer haveBillDiscount;

    @ApiModelProperty(value = "是否有票折费用描述，1为是，0为否")
    @ExcelProperty(value = "是否有票折费用*")
    private String haveBillDiscountTxt;

    @ApiModelProperty(value = "是否显示发票折扣，1为是，0为否")
    private Integer displayDiscount;

    @ApiModelProperty(value = "是否显示发票折扣描述，1为是，0为否")
    @ExcelProperty(value = "是否显示发票折扣")
    private String displayDiscountTxt;

    // 交票时间 USER STORY 137645 TASK 138420
    @ApiModelProperty(value = "交票时间", notes = "编码转描述")
    @ExcelProperty(value = "交票时间*")
    private String submitInvoiceTime;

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

    @ApiModelProperty(value = "是否存在账扣", notes = "0:否;1:是")
    private Integer existAccountDeduction;

    @ApiModelProperty(value = "是否存在账扣", notes = "0:否;1:是")
    @Excel(name = "是否存在账扣", cellType = Excel.ColumnType.STRING)
    private String existAccountDeductionTxt;

    @ApiModelProperty(value = "对账")
    @ExcelProperty(value = "对账")
    private String acctRemarks;

    @ApiModelProperty(value = "开票")
    @ExcelProperty(value = "开票")
    private String billRemarks;

    @ApiModelProperty(value = "清账")
    @ExcelProperty(value = "清账")
    private String stacRemarks;

}
