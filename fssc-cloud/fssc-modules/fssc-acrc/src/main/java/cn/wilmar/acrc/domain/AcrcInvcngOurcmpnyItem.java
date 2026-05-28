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
 * @Description: 我司未开票明细
 * @Version: 1.0
 */
@Data
@ApiModel(value = "AcrcInvcngOurcmpnyItem", description = "我司未开票明细")
public class AcrcInvcngOurcmpnyItem implements Serializable {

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
    private String daysToFixedInvoiceDate;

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
    private String companyCode;

    @ApiModelProperty("公司名称")
    @ExcelProperty(value = "公司名称")
    private String companyName;

    @ApiModelProperty("销售组织代码")
    @ExcelProperty(value = "销售组织代码")
    private String salesOrgCode;

    @ApiModelProperty("销售组织描述")
    @ExcelProperty(value = "销售组织描述")
    private String salesOrgDescription;

    @ApiModelProperty("事业部代码")
    @ExcelProperty(value = "事业部代码")
    private String businessUnitCode;

    @ApiModelProperty("事业部描述")
    @ExcelProperty(value = "事业部描述")
    private String businessUnitDescription;

    @ApiModelProperty("所属集团")
    @ExcelProperty(value = "所属集团")
    private String groupName;

    @ApiModelProperty("系统代码")
    @ExcelProperty(value = "系统代码")
    private String systemCode;

    @ApiModelProperty("系统描述")
    @ExcelProperty(value = "系统描述")
    private String systemDescription;

    @ApiModelProperty("客户编码")
    @ExcelProperty(value = "客户编码")
    private String customerCode;

    @ApiModelProperty("客户名称")
    @ExcelProperty(value = "客户名称")
    private String customerName;

    @ApiModelProperty("客户中类代码")
    @ExcelProperty(value = "客户中类代码")
    private String customerMidCategoryCode;

    @ApiModelProperty("客户中类")
    @ExcelProperty(value = "客户中类")
    private String customerMidCategory;

    @ApiModelProperty("客户小类代码")
    @ExcelProperty(value = "客户小类代码")
    private String customerSubCategoryCode;

    @ApiModelProperty("客户小类")
    @ExcelProperty(value = "客户小类")
    private String customerSubCategory;

    @ApiModelProperty("对账信息来源")
    @ExcelProperty(value = "对账信息来源")
    private String accountReconciliationSource;

    @ApiModelProperty("赊销期限")
    @ExcelProperty(value = "赊销期限")
    private String paymentTermCode;

    @ApiModelProperty("是否开票前置")
    @ExcelProperty(value = "是否开票前置")
    private String isInvoicePreIssued;

    @ApiModelProperty("对账类型")
    @ExcelProperty(value = "对账类型")
    private String reconciliationType;

    @ApiModelProperty("送达方代码")
    @ExcelProperty(value = "送达方代码")
    private String shipToCode;

    @ApiModelProperty("送达方名称")
    @ExcelProperty(value = "送达方名称")
    private String shipToName;

    @ApiModelProperty("是否贸易订单")
    @ExcelProperty(value = "是否贸易订单")
    private String overallOrderStatus;

    @ApiModelProperty("厂编编码")
    @ExcelProperty(value = "厂编编码")
    private String plantCode;

    @ApiModelProperty("厂编描述")
    @ExcelProperty(value = "厂编描述")
    private String plantDescription;

    @ApiModelProperty("生产线编码")
    @ExcelProperty(value = "生产线编码")
    private String productionLineCode;

    @ApiModelProperty("生产线描述")
    @ExcelProperty(value = "生产线描述")
    private String productionLineDescription;

    @ApiModelProperty("销售订单")
    @ExcelProperty(value = "销售订单")
    private String salesOrderNo;

    @ApiModelProperty("销售提单")
    @ExcelProperty(value = "销售提单")
    private String deliveryNoteNo;

    @ApiModelProperty("提单行项目号")
    @ExcelProperty(value = "提单行项目号")
    private String deliveryLineItemNo;

    @ApiModelProperty("提单行项目金额")
    @ExcelProperty(value = "提单行项目金额")
    private BigDecimal deliveryAmount;

    @ApiModelProperty("PGI日期")
    @ExcelProperty(value = "PGI日期")
    @DateTimeFormat("yyyy/MM/dd")
    @JsonFormat(pattern = "yyyy/MM/dd")
    private Date pgiDate;

    @ApiModelProperty("系统发票")
    @ExcelProperty(value = "系统发票")
    private String systemInvoiceNo;

    @ApiModelProperty("系统发票行项目")
    @ExcelProperty(value = "系统发票行项目")
    private String invoiceLineNo;

    @ApiModelProperty("系统发票日期")
    @ExcelProperty(value = "系统发票日期")
    @DateTimeFormat("yyyy/MM/dd")
    @JsonFormat(pattern = "yyyy/MM/dd")
    private Date systemInvoiceDate;

    @ApiModelProperty("系统发票金额")
    @ExcelProperty(value = "系统发票金额")
    private BigDecimal systemInvoiceAmount;

    @ApiModelProperty("原提单号")
    @ExcelProperty(value = "原提单号")
    private String originalDeliveryNoteNo;

    @ApiModelProperty("原提单行项目")
    @ExcelProperty(value = "原提单行项目")
    private String originalDeliveryLineItemNo;

    @ApiModelProperty("欠款金额汇总")
    @ExcelProperty(value = "欠款金额汇总")
    private BigDecimal chargebackAmountSummary;

    @ApiModelProperty("是否拆分")
    @ExcelProperty(value = "是否拆分")
    private String isSplit;

    @ApiModelProperty("应对账日期")
    @ExcelProperty(value = "应对账日期")
    @DateTimeFormat("yyyy/MM/dd")
    @JsonFormat(pattern = "yyyy/MM/dd")
    private Date responseReconciliationDate;

    @ApiModelProperty("对账批次号")
    @ExcelProperty(value = "对账批次号")
    private String reconciliationBatchNo;

    @ApiModelProperty("对账批次生成日期")
    @ExcelProperty(value = "对账批次生成日期")
    @DateTimeFormat("yyyy/MM/dd")
    @JsonFormat(pattern = "yyyy/MM/dd")
    private Date reconciliationBatchGenerateDate;

    @ApiModelProperty("对账完成日期")
    @ExcelProperty(value = "对账完成日期")
    @DateTimeFormat("yyyy/MM/dd")
    @JsonFormat(pattern = "yyyy/MM/dd")
    private Date reconciliationCompleteDate;

    @ApiModelProperty("超期未生成对账批次天数")
    @ExcelProperty(value = "超期未生成对账批次天数")
    private Integer overdueUncreatedBatchDays;

    @ApiModelProperty("超期未完成对账天数")
    @ExcelProperty(value = "超期未完成对账天数")
    private Integer overdueUnexecutedBatchDays;

    @ApiModelProperty("业务员")
    @ExcelProperty(value = "业务员")
    private String salesman;

    @ApiModelProperty("固定交票日")
    @ExcelProperty(value = "固定交票日")
    @DateTimeFormat("yyyy/MM/dd")
    @JsonFormat(pattern = "yyyy/MM/dd")
    private Date invoiceDate;

    @ApiModelProperty("增量时间戳")
    @ExcelIgnore
    private Date deltaTime;

    @ApiModelProperty("删除标识")
    @ExcelIgnore
    private Integer isPhysicallyDeleted;

    @ApiModelProperty("物料号")
    @ExcelProperty(value = "物料号")
    private String materialCode;

    @ApiModelProperty("物料描述")
    @ExcelProperty(value = "物料描述")
    private String materialName;

    @ApiModelProperty("数量")
    @ExcelProperty(value = "数量")
    private BigDecimal deliveryQty;

    @ApiModelProperty("客户采购订单号")
    @ExcelProperty(value = "客户采购订单号")
    private String customerPurchaseOrderNo;

    @ApiModelProperty("开票状态")
    private String invoiceStatus;

    @ApiModelProperty("提单抬头备注")
    @ExcelProperty(value = "提单抬头备注")
    private String delivHeadRmks;

    @ApiModelProperty("zw送货地址编码")
    @ExcelIgnore
    private String restrtnAddrCode;

    @ApiModelProperty("zw送货地址描述")
    @ExcelIgnore
    private String restrtnAddrDescrptn;

    @ApiModelProperty("zw送货地址")
    @ExcelProperty(value = "zw送货地址")
    private String zwDeliveryAddress;

}
