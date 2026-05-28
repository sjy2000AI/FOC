package cn.wilmar.acrc.domain.dto.redinvoice;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description: 红字确认单查询条件类
 * @Author: xinpu
 * @Date: 2025-12-24 22:40
 * @Version: v1.0
 **/
@Data
@ApiModel(value = "AcrcRedLetterFilterDto", description = "红字确认单查询条件类")
public class AcrcRedLetterFilterDto {
    @ApiModelProperty(value = "红字确认单编号")
    private String redLetterNumber;

    @ApiModelProperty(value = "红冲原因")
    private String reversalReason;

    @ApiModelProperty(value = "蓝字发票号")
    private String blueInvoiceNumber;

    @ApiModelProperty("销方税号")
    @JsonIgnore
    String sellerTaxNo;

    @ApiModelProperty("购方税号")
    @JsonIgnore
    String buyerTaxNo;

    @ApiModelProperty(value = "开票状态")
    @JsonIgnore
    private String billingStatus;
}