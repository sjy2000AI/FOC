package cn.wilmar.acrc.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 账扣费用-预提凭证/退货红字凭证清账接口行项目 DTO (ZSAR0060)
 * <p>
 * 对应 RFC: ZRFC_EPM3_POST_CLEAR，参数表: IT_CLEARDATA_ITEM
 * </p>
 *
 * @author xinpu
 * @since 1.0.0
 */
@ApiModel(value = "StacBillFeeProvisionClearItemDTO", description = "账扣费用-预提/退货红字凭证清账行项目 (ZSAR0060)")
@Data
public class StacBillFeeProvisionClearItemDTO {

    @ApiModelProperty("每笔凭证的唯一ID（与表头 INTID 关联）")
    @JsonProperty("INTID")
    private String intid;

    @ApiModelProperty("公司代码")
    @JsonProperty("BUKRS")
    private String bukrs;

    @ApiModelProperty("财年")
    @JsonProperty("GJAHR")
    private String gjahr;

    @ApiModelProperty("会计凭证号码")
    @JsonProperty("BELNR")
    private String belnr;

    @ApiModelProperty("会计凭证中的行项目数")
    @JsonProperty("BUZEI")
    private String buzei;

    @ApiModelProperty("特别总账标识")
    @JsonProperty("UMSKZ")
    private String umskz;
}
