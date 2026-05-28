package cn.wilmar.acrc.domain.rfc;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: StacResutItem
 * @description: SAP返回账扣记账、清账、冲销结果至portal接口-入参表结构
 * @author: guofeng5
 * @createAt: 2024-01-29 16:24
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-01-29 16:24
 * @comments: 接收数据
 * @version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "StacResutItem", description = "SAP返回账扣记账、清账、冲销结果至portal接口-入参表结构")
public class StacResutItem {
    @ApiModelProperty(value = "申请单号")
    private String num;
    @ApiModelProperty(value = "portal行项目号")
    private String sid;
    @ApiModelProperty(value = "公司代码")
    private String bukrs;
    @ApiModelProperty(value = "账扣凭证编号")
    private String belnr;
    @ApiModelProperty(value = "账扣凭证行项目号")
    private String buzei;
    @ApiModelProperty(value = "账扣凭证会计年度")
    private BigDecimal gjahr;
}