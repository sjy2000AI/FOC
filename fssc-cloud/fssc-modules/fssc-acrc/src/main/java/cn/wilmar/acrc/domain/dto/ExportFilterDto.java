package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: ExportFilterDto
 * @description: 导出数据查询条件
 * @author: guofeng5
 * @createAt: 2024-02-20 14:53
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-02-20 14:53
 * @comments: 导出数据查询条件
 * @version: V1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "ExportFilterDto", description = "用于封装查询导出数据的过滤条件")
public class ExportFilterDto implements Serializable {
    @ApiModelProperty(value = "单据号")
    private String businessId;

    @ApiModelProperty(value = "需要导出的行项目id")
    private List<Long> idList;

    @ApiModelProperty(value = "销售组织")
    private String vkorg;

    @ApiModelProperty(value = "客户号")
    private String kunnr;

    @ApiModelProperty(value = "信贷范围")
    private String kkber;

    @ApiModelProperty(value = "sap记账清账接口返回type, S成功，E失败")
    private String toeccType;
}