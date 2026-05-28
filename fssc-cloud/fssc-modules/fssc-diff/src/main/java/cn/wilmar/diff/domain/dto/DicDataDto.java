package cn.wilmar.diff.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @Description: 字典码输出类
 * @Author: xinpu
 * @Date: 2024-01-09 08:36
 * @Version: v1.0
 **/
@ApiModel(value = "DicDataDto", description = "字典码输出类")
@AllArgsConstructor
@Data
public class DicDataDto {
    @ApiModelProperty(value = "字段key")
    private Long key;

    @ApiModelProperty(value = "字典码描述")
    private String label;

    @ApiModelProperty(value = "字典码值")
    private String value;
}
