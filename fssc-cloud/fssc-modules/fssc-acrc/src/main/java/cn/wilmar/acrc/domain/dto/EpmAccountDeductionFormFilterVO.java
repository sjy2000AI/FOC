package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

/**
 * @Description: 查询EPM可关联报销单请求VO
 * @Author: xinpu
 * @Date: 2026-03-25
 * @Version: v1.0
 **/
@Data
@Builder
@ApiModel("查询EPM可关联报销单请求VO")
public class EpmAccountDeductionFormFilterVO {

    @ApiModelProperty(value = "来源系统", required = true)
    private String sourceSystem;

    @ApiModelProperty(value = "公司编码", required = true)
    private String companyCode;

    @ApiModelProperty(value = "凭证号", required = true)
    private String voucherNo;

    @ApiModelProperty(value = "凭证行项目号", required = true)
    private String voucherItemNo;

    @ApiModelProperty(value = "财年", required = true)
    private String voucherYear;
}
