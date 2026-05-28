package cn.wilmar.acrc.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @Description: 无法匹配流程行项目数据查询类
 * @Author: xinpu
 * @Date: 2024-02-01 14:25
 * @Version: v1.0
 **/
@ApiModel(value = "SearchItemDataVo", description = "无法匹配流程行项目数据查询类")
@Data
public class DiffMatchSearchItemDataVo {
    @ApiModelProperty(value = "业务单号", required = true)
    @NotBlank(message = "{businessid}{canNotEmpty}")
    String businessId;
    @ApiModelProperty(value = "标签类型，行项目数据类型")
    String tabType;
    @ApiModelProperty(value = "过滤器")
    Object filter;
}