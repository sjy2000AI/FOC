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
@ApiModel(value = "MarketingCallbackQueryDTO", description = "营销回调报表查询入参")
public class MarketingCallbackQueryDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "页码，查询时必传，导出时可不传")
    private Integer pageNo;

    @ApiModelProperty(value = "每页条数，查询时必传，导出时可不传")
    private Integer pageSize;

    @ApiModelProperty(value = "条件列表（查询与导出均必填，至少一条且 value 非空，防止无筛选全量查询）")
    private List<MarketingCallbackConditionDTO> conditions;
}

