package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: MasterNumData
 * @description: 字典码
 * @author: guofeng5
 * @createAt: 2024-01-24 16:26
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-01-24 16:26
 * @comments: 字典码
 * @version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "MasterNumData", description = "字典码封装成key-value的格式，value为值，label为描述")
public class MasterNumData {
    @ApiModelProperty(value = "字典码值")
    private int value;
    @ApiModelProperty(value = "字典码描述")
    private String label;
}