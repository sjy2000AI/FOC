package cn.wilmar.acrc.domain;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author: liuliwen
 * @Date: 2025-05-15 10:14
 * @Description: 我司未开票明细(智能对账批次汇总)
 * @Version: 1.0
 */
@Data
@ApiModel(value = "AcrcInvcngOurcmpnySumItem", description = "我司未开票明细汇总")
public class AcrcInvcngOurcmpnySumItem implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("ID")
    @ExcelIgnore
    private long id;

    @ApiModelProperty("序号")
    @ExcelProperty(value = "序号")
    private long serialNo;

    @ApiModelProperty("是否超期")
    @ExcelProperty(value = "是否超期")
    private String isOverdue;

    @ApiModelProperty("距固定交票日天数")
    @ExcelProperty(value = "距固定交票日天数")
    private Integer arrivalRegularInvoicingDateNumDays;

    @ApiModelProperty("是否系统异常")
    @ExcelProperty(value = "是否系统异常")
    private String isSystemException;

    @ApiModelProperty("系统异常提示")
    @ExcelProperty(value = "系统异常提示")
    private String systemExceptionPrompt;

    @ApiModelProperty("状态")
    @ExcelProperty(value = "状态")
    private String status;

    @ApiModelProperty("公司代码")
    @ExcelProperty(value = "公司代码")
    private String orderInvoiceIssuanceToCompanyCode;

    @ApiModelProperty("公司名称")
    @ExcelProperty(value = "公司名称")
    private String orderInvoiceIssuanceToCompanyDescription;

    @ApiModelProperty("销售组织代码")
    @ExcelProperty(value = "销售组织代码")
    private String orderSalesOrganizationCode;

    @ApiModelProperty("销售组织描述")
    @ExcelProperty(value = "销售组织描述")
    private String orderSalesOrganizationDescription;

    @ApiModelProperty("事业部代码")
    @ExcelProperty(value = "事业部代码")
    private String managementBusinessUnitCode;

    @ApiModelProperty("事业部描述")
    @ExcelProperty(value = "事业部描述")
    private String managementBusinessUnitDescription;

    @ApiModelProperty("所属集团")
    @ExcelProperty(value = "所属集团")
    private String mainCustomerBillingGroupDescription;

    @ApiModelProperty("系统代码")
    @ExcelProperty(value = "系统代码")
    private String orderBillingSystemCode;

    @ApiModelProperty("系统描述")
    @ExcelProperty(value = "系统描述")
    private String orderBillingSystemDescription;

    @ApiModelProperty("客户编码")
    @ExcelProperty(value = "客户编码")
    private String deliverySoldToCode;

    @ApiModelProperty("客户名称")
    @ExcelProperty(value = "客户名称")
    private String deliverySoldToName;

    @ApiModelProperty("客户中类代码")
    @ExcelProperty(value = "客户中类代码")
    private String customerMiddleCategoryCode;

    @ApiModelProperty("客户中类")
    @ExcelProperty(value = "客户中类")
    private String customerMiddleCategoryDescription;

    @ApiModelProperty("客户小类代码")
    @ExcelProperty(value = "客户小类代码")
    private String customerSubCategoryCode;

    @ApiModelProperty("客户小类")
    @ExcelProperty(value = "客户小类")
    private String customerSubCategoryDescription;

    @ApiModelProperty("对账信息来源")
    @ExcelProperty(value = "对账信息来源")
    private String accountReconciliationSource;

    @ApiModelProperty("赊销期限")
    @ExcelProperty(value = "赊销期限")
    private String paymentConditionCode;

    @ApiModelProperty("是否开票前置")
    @ExcelProperty(value = "是否开票前置")
    private String invoicingPreset;

    @ApiModelProperty("结算单号")
    @ExcelProperty(value = "结算单号")
    private String settlementOrderNumber;

    @ApiModelProperty("对账类型")
    @ExcelProperty(value = "对账类型")
    private String reconciliationType;

    @ApiModelProperty("送达方代码")
    @ExcelProperty(value = "送达方代码")
    private String deliveryShipToCode;

    @ApiModelProperty("送达方名称")
    @ExcelProperty(value = "送达方名称")
    private String deliveryShipToName;

    @ApiModelProperty("是否贸易订单")
    @ExcelProperty(value = "是否贸易订单")
    private String orderOverallStatus;

    @ApiModelProperty("厂编编码")
    @ExcelProperty(value = "厂编编码")
    private String materialManufacturerCode;

    @ApiModelProperty("厂编描述")
    @ExcelProperty(value = "厂编描述")
    private String materialManufacturerDescription;

    @ApiModelProperty("生产线编码")
    @ExcelProperty(value = "生产线编码")
    private String orderProductionLineCode;

    @ApiModelProperty("生产线描述")
    @ExcelProperty(value = "生产线描述")
    private String orderProductionLineDescription;

    @ApiModelProperty("欠款总额汇总")
    @ExcelProperty(value = "欠款总额汇总")
    private BigDecimal chargebackAmountSummary;

    @ApiModelProperty("应对账日期")
    @ExcelProperty(value = "应对账日期")
    @DateTimeFormat("yyyy/MM/dd")
    @JsonFormat(pattern = "yyyy/MM/dd")
    private Date responseAccountReconciliationDate;

    @ApiModelProperty("对账批次号")
    @ExcelProperty(value = "对账批次号")
    private String accountReconciliationBatchNumber;

    @ApiModelProperty("对账批次生成日期")
    @ExcelProperty(value = "对账批次生成日期")
    @DateTimeFormat("yyyy/MM/dd")
    @JsonFormat(pattern = "yyyy/MM/dd")
    private Date accountReconciliationBatchGenerationDate;

    @ApiModelProperty("流程号")
    @ExcelProperty(value = "流程号")
    private String processTypeCode;

    @ApiModelProperty("流程描述")
    @ExcelProperty(value = "流程描述")
    private String processTypeDescription;

    @ApiModelProperty("流程发起日期")
    @ExcelProperty(value = "流程发起日期")
    @DateTimeFormat("yyyy/MM/dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss")
    private Date procStartDate;

    @ApiModelProperty("流程耗时")
    @ExcelProperty(value = "流程耗时")
    private BigDecimal approvalTimeEffectiveness;

    @ApiModelProperty("流程目前所在节点")
    @ExcelProperty(value = "流程目前所在节点")
    private String processNodeDescription;

    @ApiModelProperty("对账完成日期")
    @ExcelProperty(value = "对账完成日期")
    private Date accountReconciliationCompletionDate;


    @ApiModelProperty("超期未完成对账天数")
    @ExcelProperty(value = "超期未完成对账天数")
    private Integer overdueUnExecutedAccountReconciliationBatchDate;

    @ApiModelProperty("业务员")
    @ExcelProperty(value = "业务员")
    private String salesman;

    @ApiModelProperty("固定交票日")
    @ExcelProperty(value = "固定交票日")
    @DateTimeFormat("yyyy/MM/dd")
    @JsonFormat(pattern = "yyyy/MM/dd")
    private Date invoicingDate;

}
