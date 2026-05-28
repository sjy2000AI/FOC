package cn.wilmar.acrc.domain.marketing;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @author codex
 * @date 2026/03/31
 */
@Data
@ApiModel(value = "MarketingCallbackMuleRequestDTO", description = "营销回调Mule请求体")
public class MarketingCallbackMuleRequestDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "条件列表")
    private List<MarketingCallbackConditionDTO> conditions;
}

