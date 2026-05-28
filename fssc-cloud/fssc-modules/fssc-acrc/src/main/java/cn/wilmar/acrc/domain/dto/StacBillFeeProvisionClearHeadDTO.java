package cn.wilmar.acrc.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 账扣费用-预提凭证/退货红字凭证清账接口表头 DTO (ZSAR0059)
 * <p>
 * 对应 RFC: ZRFC_EPM3_POST_CLEAR，参数表: IT_CLEARDATA_HEAD
 * </p>
 *
 * @author xinpu
 * @since 1.0.0
 */
@ApiModel(value = "StacBillFeeProvisionClearHeadDTO", description = "账扣费用-预提/退货红字凭证清账表头 (ZSAR0059)")
@Data
public class StacBillFeeProvisionClearHeadDTO {

    @ApiModelProperty("每笔凭证的唯一ID")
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

    @ApiModelProperty("凭证中的过账日期 格式：yyyyMMdd")
    @JsonProperty("BUDAT")
    private String budat;

    @ApiModelProperty("货币码")
    @JsonProperty("WAERS")
    private String waers;
}
