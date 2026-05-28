package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Description: 字典码输出类
 * @Author: xinpu
 * @Date: 2024-01-09 08:36
 * @Version: v1.0
 **/
@ApiModel(value = "DicDataDto", description = "字典码输出类")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class DicDataDto implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @ApiModelProperty(value = "字段key")
    private Long key;

    @ApiModelProperty(value = "字典码描述")
    private String label;

    @ApiModelProperty(value = "字典码值")
    private String value;
}
