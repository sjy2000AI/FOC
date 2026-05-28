package cn.wilmar.acrc.api.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 报销单-账扣凭证信息类 
 * @Author: xinpu
 * @Date: 2026-03-16 14:06
 * @Version: v1.0
 **/
@Data
public class Fssc2StacDeductionVoucher implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @ApiModelProperty("公司编码")
    private String companyCode;
    
    @ApiModelProperty("供应商/客户编码")
    private String vendor;
    
    @ApiModelProperty("凭证号")
    private String voucherNo;
    
    @ApiModelProperty("凭证行项目号")
    private String voucherItemNo;
    
    @ApiModelProperty("财年")
    private String voucherYear;
    
    @ApiModelProperty("本次核销金额")
    private BigDecimal verAmount;
}