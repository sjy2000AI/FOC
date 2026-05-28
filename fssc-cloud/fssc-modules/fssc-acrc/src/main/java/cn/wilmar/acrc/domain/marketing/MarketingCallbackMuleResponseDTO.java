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
@ApiModel(value = "MarketingCallbackMuleResponseDTO", description = "营销回调Mule返回体")
public class MarketingCallbackMuleResponseDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "页码")
    private Integer pageNo;

    @ApiModelProperty(value = "每页数量")
    private Integer pageSize;

    @ApiModelProperty(value = "总条数")
    private Long total;

    @ApiModelProperty(value = "数据列表")
    private List<MarketingCallbackRecordDTO> data;
}

