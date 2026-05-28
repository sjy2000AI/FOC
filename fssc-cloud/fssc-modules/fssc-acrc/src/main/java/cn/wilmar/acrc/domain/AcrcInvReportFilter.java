package cn.wilmar.acrc.domain;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author: liuliwen
 * @Date: 2025-05-15 10:14
 * @Description: 开票跟踪报表查询条件
 * @Version: 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AcrcInvReportFilter", description = "用于查询开票跟踪报表信息")
public class AcrcInvReportFilter {

    @ApiModelProperty(value = "当前页码")
    private Integer pageNo;

    @ApiModelProperty(value = "每页数量")
    private Integer pageSize;

    @ApiModelProperty("是否超期")
    private String isOverdue;

    @ApiModelProperty("距固定交票日天数")
    private Integer daysToFixedInvoiceDate;

    @ApiModelProperty("是否系统异常")
    private String isSystemException;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("销售组织")
    private String salesOrgCode;

    @ApiModelProperty("销售组织描述")
    private String salesOrgDescription;

    @ApiModelProperty("事业部")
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

    @ApiModelProperty("对账信息来源")
    private String accountReconciliationSource;

    @ApiModelProperty("是否开票前置")
    private String isInvoicePreIssued;

    @ApiModelProperty("结算单号")
    private String settlementOrderNumber;

    @ApiModelProperty("客户采购订单号")
    private String cstmrPrchseOrdnum;

    @ApiModelProperty("销售订单")
    private String salesOrderNo;

    @ApiModelProperty("销售提单")
    private String deliveryNoteNo;

    @ApiModelProperty("对账批次号")
    private String acctrecnclBatchnum;

    @ApiModelProperty("应对账日期")
    private List<String> responseReconciliationDate;

    @ApiModelProperty("固定交票日")
    private List<String> invoiceDate;

}
