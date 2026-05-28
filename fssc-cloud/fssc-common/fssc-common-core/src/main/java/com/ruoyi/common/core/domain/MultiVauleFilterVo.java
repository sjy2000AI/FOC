package com.ruoyi.common.core.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Description: Vue前端过滤值类
 * @Author: xinpu
 * @Date: 2024-02-26 12:17
 * @Version: v1.0
 **/
@ApiModel(value = "VueFilterVo", description = "Vue前端过滤值类")
@Data
public class MultiVauleFilterVo {
    @ApiModelProperty(value = "过滤类型：equal-等于，include-包含，exclude-排除")
    private String filterType;
    @ApiModelProperty(value = "过滤值")
    @JsonProperty(value = "list")
    private List<Object> filterValues;
}
