package com.ruoyi.system.api.domain;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.api.domain
 * @className: MdmCustomerSalesDTO
 * @description: 查询客户销售数据条件
 * @author: guofeng5
 * @createAt: 2024-02-04 16:33
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-02-04 16:33
 * @comments: 查询客户销售数据条件
 * @version: V1.0
 */
@ApiModel(value = "MdmCustomerSalesDTO", description = "查询客户销售数据条件")
@Data
public class MdmCustomerSalesDTO {
    @ApiModelProperty(value = "客户号")
    private String kunnr;
    @ApiModelProperty(value = "销售组织")
    private String vkorg;
    @ApiModelProperty(value = "产品组")
    private List<String> spartList;
}