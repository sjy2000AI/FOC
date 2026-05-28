package cn.wilmar.acrc.domain.dto.redinvoice;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description: 开票返回结果Dto
 * @Author: xinpu
 * @Date: 2025-12-18 5:57
 * @Version: v1.0
 **/
@Data
public class BillingResultDto {
    
    @ApiModelProperty("SAP系统发票号")
    private String sysInvoice;

    @ApiModelProperty("SAP系统发票行项目")
    private String invoiceItem;
    
    @ApiModelProperty("开票平台发票号")
    private String invoiceNo;
}