package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description: 红字确认单编号明细数据
 * @Author: xinpu
 * @Date: 2025-11-28 5:59
 * @Version: v1.0
 **/
@Data
@ApiModel(value = "RedCreditNoteItemDetailDto", description ="红字确认单编号明细数据")
public class RedCreditNoteItemDetailDto {
    @ApiModelProperty("行号")
    private Integer itemNo;
    
    @ApiModelProperty("项目名称")
    private String itemName;
    
    @ApiModelProperty("规格型号")
    private String specification;
    
    @ApiModelProperty("单位")
    private String unit;
    
    @ApiModelProperty("数量")
    private BigDecimal quantity;
    
    @ApiModelProperty("单价（不含税）")
    private BigDecimal unitPriceExclTax;
    
    @ApiModelProperty("金额（不含税）")
    private BigDecimal amountExclTax;
    
    @ApiModelProperty("税率")
    private BigDecimal taxRate;
    
    @ApiModelProperty("税额")
    private BigDecimal taxAmount;
}