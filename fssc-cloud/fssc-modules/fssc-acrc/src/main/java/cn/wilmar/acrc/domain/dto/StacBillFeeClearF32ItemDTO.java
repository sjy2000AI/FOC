package cn.wilmar.acrc.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 账扣费用-错扣/暂扣款返还清账接口行项目 DTO
 *
 * @author xinpu
 * @since 1.0.0
 */
@ApiModel(value = "StacBillFeeClearF32ItemDTO", description = "错扣/暂扣款返还清账接口行项目")
@Data
public class StacBillFeeClearF32ItemDTO {

    @ApiModelProperty("客户代码")
    @JsonProperty("KUNNR")
    private String kunnr;

    @ApiModelProperty("会计凭证号")
    @JsonProperty("BELNR")
    private String belnr;

    @ApiModelProperty("凭证行项目")
    @JsonProperty("BUZEI")
    private String buzei;

    @ApiModelProperty("会计年度")
    @JsonProperty("GJAHR")
    private String gjahr;

    @ApiModelProperty("待清账金额（SAP未清金额）")
    @JsonProperty("WRBTR")
    private BigDecimal wrbtr;
}
