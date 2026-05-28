package cn.wilmar.acrc.domain.marketing;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author codex
 * @date 2026/03/31
 */
@Data
@ApiModel(value = "MarketingCallbackConditionDTO", description = "营销回调报表查询条件")
public class MarketingCallbackConditionDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "字段名")
    private String field;

    @ApiModelProperty(value = "操作符(eq/ne/gt/lt/like/in)")
    private String op;

    @ApiModelProperty(value = "字段值")
    private String value;
}

