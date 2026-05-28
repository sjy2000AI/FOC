package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: StacRvDetailDTO
 * @description: 用于更新RV单备注信息
 * @author: guofeng5
 * @createAt: 2024-04-24 15:09
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-04-24 15:09
 * @comments: 用于更新RV单备注信息
 * @version: V1.0
 */
@Data
@ApiModel(value = "StacRvDetailDTO", description = "用于更新RV单备注信息")
public class StacRvDetailDTO {
    @NotNull(message = "{rvDetailId}{canNotEmpty}")
    @ApiModelProperty(value = "收款数据信息编号")
    private Long id;
    @ApiModelProperty(value = "备注")
    private String remarks;
    @ApiModelProperty(value = "单据号")
    private String businessId;
}