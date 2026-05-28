package cn.wilmar.acrc.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.vo
 * @className: SettlementDataVO
 * @description: 下载客户数据上传模板
 * @author: guofeng5
 * @createAt: 2024-03-05 10:08
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-05 10:08
 * @comments: 下载客户数据上传模板
 * @version: V1.0
 */
@Data
@ApiModel("下载客户数据上传模板")
public class SettlementDataVO implements Serializable {
    @ApiModelProperty(value = "销售组织代码")
    @NotBlank(message = "{salesOrg}{canNotEmpty}")
    private String salesOrg;
    @ApiModelProperty(value = "事业部代码")
    @NotBlank(message = "{bu}{canNotEmpty}")
    private String bu;
    @ApiModelProperty(value = "客户代码")
    @NotBlank(message = "{customer}{canNotEmpty}")
    private String customer;
}