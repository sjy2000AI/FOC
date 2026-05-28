package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: VkorgDTO
 * @description: 销售组织主数据
 * @author: guofeng5
 * @createAt: 2024-01-22 11:01
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-01-22 11:01
 * @comments: 销售组织主数据
 * @version: V1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "VkorgDTO", description = "基础数据-销售组织公司代码信息")
public class VkorgDTO {
    @ApiModelProperty(value = "公司代码")
    private String bukrs;
    @ApiModelProperty(value = "公司名称")
    private String bukrsTxt;
    @ApiModelProperty(value = "销售组织代码")
    private String vkorg;
    @ApiModelProperty(value = "销售组织名称")
    private String vkorgTxt;
}