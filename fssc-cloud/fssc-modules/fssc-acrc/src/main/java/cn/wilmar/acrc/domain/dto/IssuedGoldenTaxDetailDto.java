package cn.wilmar.acrc.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 已开金税数据
 * @Author: xinpu
 * @Date: 2025-11-28 6:13
 * @Version: v1.0
 **/
@Data
@ApiModel(value = "IssuedGoldenTaxDetailDto", description = "已开金税数据")
public class IssuedGoldenTaxDetailDto {
    @ApiModelProperty("行号")
    private Integer itemNo;
    
    @ApiModelProperty("物料号")
    private String mrtl;

    @ApiModelProperty("物料描述")
    private String mrtlTxt;

    @ApiModelProperty("本次红冲金额")
    private BigDecimal currentRedAmount;

    @ApiModelProperty("毛利可用金额")
    private BigDecimal grossMarginAvailable;

    @ApiModelProperty("SAP金税票号")
    private String sapGoldenTaxInvoiceNo;

    @ApiModelProperty("含税金额")
    private BigDecimal totalAmountWithTax;

    @ApiModelProperty("厂商编码描述")
    private String csText;

    @ApiModelProperty("物料产线描述")
    private String mrtlLineTxt;

    @ApiModelProperty("最大可红冲金额")
    private BigDecimal maxRedAmount;

    @ApiModelProperty("已红冲金额")
    private BigDecimal alreadyRedAmount;

    @ApiModelProperty("系统发票")
    private String systemInvoice;

    @ApiModelProperty("系统发票行项目")
    private String invoiceItem;

    @ApiModelProperty("净价值")
    private BigDecimal netValue;

    @ApiModelProperty("税额")
    private BigDecimal taxAmount;

    @ApiModelProperty("提单号")
    private String bolNo;

    @ApiModelProperty("提单行项目")
    private String bolNoItem;

    @ApiModelProperty("销售订单")
    private String salesOrder;

    @ApiModelProperty("系统发票出具日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date sysInvoiceDate;

    @ApiModelProperty("厂商编码")
    private String csCode;

    @ApiModelProperty("送达方代码")
    private String sendTo;

    @ApiModelProperty("送达方描述")
    private String sendToTxt;

    @ApiModelProperty("是否三线（true: 是, false: 否）")
    private Boolean isThreeLine;
}