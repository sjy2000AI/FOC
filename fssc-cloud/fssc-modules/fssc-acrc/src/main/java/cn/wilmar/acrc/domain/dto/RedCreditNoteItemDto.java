package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Description: 红字确认单清单数据
 * @Author: xinpu
 * @Date: 2025-11-28 5:52
 * @Version: v1.0
 **/
@Data
@ApiModel(value = "RedCreditNoteItemDto", description = "红字确认单清单数据")
public class RedCreditNoteItemDto {
    @ApiModelProperty("行号")
    private Integer itemNo;

    @ApiModelProperty("红字确认单编号")
    private String redCreditNoteNo;

    @ApiModelProperty("红字确认单状态")
    private String status;

    @ApiModelProperty("红字确认单状态描述")
    private String statusTxt;

    @ApiModelProperty("价税合计")
    private BigDecimal totalAmountWithTax;

    @ApiModelProperty("合计不含税金额")
    private BigDecimal totalAmountExclTax;

    @ApiModelProperty("合计税额")
    private BigDecimal totalTaxAmount;

    @ApiModelProperty("红冲原因")
    private String reason;

    @ApiModelProperty("蓝票号码")
    private String blueInvoiceNo;

    @ApiModelProperty("红字确认单编号明细数据")
    private List<RedCreditNoteItemDetailDto> redCreditNoteItemDetailDtos;
}