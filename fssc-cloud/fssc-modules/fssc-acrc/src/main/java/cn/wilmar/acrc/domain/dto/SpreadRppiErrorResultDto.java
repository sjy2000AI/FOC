package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description: 价差价策错误结果类
 * @Author: xinpu
 * @Date: 2025-12-30 12:22
 * @Version: v1.0
 **/
@Data
@ApiModel("价差价策错误结果类")
public class SpreadRppiErrorResultDto {
    @ApiModelProperty(value = "分组号", notes = "命名规则：F+7分组编码，不够补0")
    private String group;

    @ApiModelProperty("物料号")
    private String mrtl;

    @ApiModelProperty("价策单号")
    private String priceNo;
}