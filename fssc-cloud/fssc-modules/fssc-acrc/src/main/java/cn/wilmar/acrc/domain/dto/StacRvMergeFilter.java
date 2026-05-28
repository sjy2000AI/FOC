package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: StacRvMergeFilter
 * @description: 用于查询需要款项合并的银行流水信息
 * @author: guofeng5
 * @createAt: 2024-02-17 20:36
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-02-17 20:36
 * @comments: 封装查询条件
 * @version: V1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "StacRvMergeFilter", description = "用于查询需要款项合并的银行流水信息")
public class StacRvMergeFilter {
    @ApiModelProperty(value = "销售组织")
    @NotBlank(message = "{salesOrg}{canNotEmpty}")
    private String vkorg;
    @ApiModelProperty(value = "客户")
    @NotBlank(message = "{customer}{canNotEmpty}")
    private String kunnr;
    @ApiModelProperty(value = "信贷范围")
    @NotBlank(message = "{kkber}{canNotEmpty}")
    private String kkber;
    @ApiModelProperty(value = "银行流水号")
    @NotBlank(message = "{bankrefid}{canNotEmpty}")
    private String bankrefid;
    @ApiModelProperty(value = "回款明细来源", notes = "回款明细来源")
    private String inforSources;
    @ApiModelProperty(value = "单据号")
    @NotBlank(message = "{businessId}{canNotEmpty}")
    private String businessId;
}