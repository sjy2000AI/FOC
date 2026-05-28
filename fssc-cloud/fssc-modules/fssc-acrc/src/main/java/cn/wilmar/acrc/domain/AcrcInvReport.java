package cn.wilmar.acrc.domain;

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
 * @Description: 开票跟踪报表明细
 * @Version: 1.0
 */
@Data
@ApiModel(value = "AcrcInvReport", description = "开票跟踪报表")
public class AcrcInvReport implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "序号", notes = "后台编码")
    private long serialNo;

    @ApiModelProperty("ID")
    private long id;

    @ApiModelProperty("是否超期")
    private String isOverdue;

    @ApiModelProperty("距固定交票日天数")
    private String daysToFixedInvoiceDate;

    @ApiModelProperty("是否系统异常")
    private String isSystemException;

    @ApiModelProperty("系统异常提示")
    private String systemExceptionPrompt;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("公司代码")
    private String companyCode;

    @ApiModelProperty("公司名称")
    private String companyName;

    @ApiModelProperty("销售组织代码")
    private String salesOrgCode;

    @ApiModelProperty("销售组织描述")
    private String salesOrgDescription;

    @ApiModelProperty("事业部代码")
    private String businessUnitCode;

    @ApiModelProperty("事业部描述")
    private String businessUnitDescription;

    @ApiModelProperty("所属集团")
    private String groupName;

    @ApiModelProperty("系统代码")
    private String systemCode;

    @ApiModelProperty("系统描述")
    private String systemDescription;

    @ApiModelProperty("客户编码")
    private String customerCode;

    @ApiModelProperty("客户名称")
    private String customerName;

    @ApiModelProperty("客户中类代码")
    private String customerMidCategoryCode;

    @ApiModelProperty("客户中类")
    private String customerMidCategory;

    @ApiModelProperty("客户小类代码")
    private String customerSubCategoryCode;

    @ApiModelProperty("客户小类")
    private String customerSubCategory;

    @ApiModelProperty("对账信息来源")
    private String accountReconciliationSource;

    @ApiModelProperty("赊销期限")
    private String paymentTermCode;

    @ApiModelProperty("是否开票前置")
    private String isInvoicePreIssued;

    @ApiModelProperty("结算单号")
    private String settlementOrderNumber;

    @ApiModelProperty("对账类型")
    private String reconciliationType;

    @ApiModelProperty("送达方")
    private String shipToCode;

    @ApiModelProperty("送达方名称")
    private String shipToName;

    @ApiModelProperty("是否贸易订单")
    private String overallOrderStatus;

    @ApiModelProperty("厂商编码")
    private String plantCode;

    @ApiModelProperty("厂商编码描述")
    private String plantDescription;

    @ApiModelProperty("生产线编码")
    private String productionLineCode;

    @ApiModelProperty("生产线描述")
    private String productionLineDescription;

    @ApiModelProperty("销售订单")
    private String salesOrderNo;

    @ApiModelProperty("销售提单")
    private String deliveryNoteNo;

    @ApiModelProperty("提单行项目号")
    private String deliveryLineItemNo;

    @ApiModelProperty("提单行项目金额")
    private BigDecimal deliveryAmount;

    @ApiModelProperty("PGI日期")
    @JsonFormat(pattern = "yyyy/MM/dd")
    private Date pgiDate;

    @ApiModelProperty("系统发票号")
    private String systemInvoiceNo;

    @ApiModelProperty("系统发票日期")
    @JsonFormat(pattern = "yyyy/MM/dd")
    private Date systemInvoiceDate;

    @ApiModelProperty("固定交票日")
    @JsonFormat(pattern = "yyyy/MM/dd")
    private Date invoiceDate;

    @ApiModelProperty("系统发票金额")
    private BigDecimal systemInvoiceAmount;

    @ApiModelProperty("原提单号")
    private String originalDeliveryNoteNo;

    @ApiModelProperty("原提单行项目")
    private String originalDeliveryLineItemNo;

    @ApiModelProperty("欠款金额汇总")
    private BigDecimal chargebackAmountSummary;

    @ApiModelProperty("是否拆分")
    private String isSplit;

    @ApiModelProperty("应对账日期")
    @JsonFormat(pattern = "yyyy/MM/dd")
    private Date responseReconciliationDate;

    @ApiModelProperty("对账批次号")
    private String reconciliationBatchNo;

    @ApiModelProperty("对账批次生成日期")
    @JsonFormat(pattern = "yyyy/MM/dd")
    private Date reconciliationBatchGenerateDate;

    @ApiModelProperty("流程号")
    private String processTypeCode;

    @ApiModelProperty("流程描述")
    private String processTypeDescription;

    @ApiModelProperty("流程发起日期")
    @JsonFormat(pattern = "yyyy/MM/dd HH/mm/ss")
    private Date procStartDate;

    @ApiModelProperty("流程耗时")
    private BigDecimal approvalTimeEffectiveness;

    @ApiModelProperty("流程目前所在节点")
    private String processNodeDescription;

    @ApiModelProperty("对账完成日期")
    @JsonFormat(pattern = "yyyy/MM/dd")
    private Date reconciliationCompleteDate;

    @ApiModelProperty("超期未生成对账批次天数")
    private Integer overdueUncreatedBatchDays;

    @ApiModelProperty("超期未完成对账天数")
    private Integer overdueUnexecutedBatchDays;

    @ApiModelProperty("业务员")
    private String salesman;


}
