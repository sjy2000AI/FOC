package cn.wilmar.invoice.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description: 红字确认单明细Dto
 * @Author: xinpu
 * @Date: 2025-12-09 15:12
 * @Version: v1.0
 **/
@Data
public class RedConfirmOrderDetailDto {
    private BigDecimal amountWithTax;
    
    private BigDecimal amountWithoutTax;
    
    private BigDecimal deduction;
    
    private String goodsTaxNo;
    
    private String itemCode;
    
    private String itemName;
    
    private BigDecimal quantity;
    
    private String rowNum;
    
    private String specifications;
    
    private BigDecimal taxAmount;
    
    private BigDecimal taxRate;
    
    private String unit;
    
    private BigDecimal unitPrice;
    
    private String unitPriceWithTax;
}