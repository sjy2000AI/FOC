package cn.wilmar.acrc.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 账扣费用-预提凭证/退货红字凭证清账接口请求报文
 * <p>
 * 对应 RFC: ZRFC_EPM3_POST_CLEAR
 * </p>
 *
 * @author xinpu
 * @since 1.0.0
 */
@ApiModel(value = "StacBillFeeProvisionClearReqDTO", description = "账扣费用-预提凭证/退货红字凭证清账接口请求报文")
@Data
public class StacBillFeeProvisionClearReqDTO {

    @ApiModelProperty("传入类型 (IN_TYPE)")
    @JsonProperty("IN_TYPE")
    private String inType;

    @ApiModelProperty("清账表头列表 (IT_CLEARDATA_HEAD, ZSAR0059)")
    @JsonProperty("IT_CLEARDATA_HEAD")
    private List<StacBillFeeProvisionClearHeadDTO> itCleardataHead;

    @ApiModelProperty("清账行项目列表 (IT_CLEARDATA_ITEM, ZSAR0060)")
    @JsonProperty("IT_CLEARDATA_ITEM")
    private List<StacBillFeeProvisionClearItemDTO> itCleardataItem;
}
