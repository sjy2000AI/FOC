package cn.wilmar.acrc.domain.rfc;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: StacResult
 * @description: SAP返回账扣记账、清账、冲销结果至portal接口-入参表结构
 * @author: guofeng5
 * @createAt: 2024-01-29 16:17
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-01-29 16:17
 * @comments: 接收数据
 * @version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "StacResult", description = "SAP返回账扣记账、清账、冲销结果至portal接口-入参表结构")
public class StacResult {
    @ApiModelProperty(value = "申请单号")
    @NotBlank(message = "{businessid}{canNotEmpty}")
    private String num;
    @ApiModelProperty(value = "公司代码")
    private String bukrs;
    @ApiModelProperty(value = "portal行项目号")
    @NotBlank(message = "{sid}{canNotEmpty}")
    private String sid;
    @ApiModelProperty(value = "账扣凭证编号")
    private String belnrZq;
    @ApiModelProperty(value = "账扣凭证行项目号")
    private String buzeiZq;
    @ApiModelProperty(value = "账扣凭证会计年度")
    private String gjahrZq;
    @ApiModelProperty(value = "预提凭证编号")
    private String belnrYt;
    @ApiModelProperty(value = "预提凭证会计年度")
    private String gjahrYt;
    @ApiModelProperty(value = "清账凭证编号")
    private String belnrQz;
    @ApiModelProperty(value = "清账凭证会计年度")
    private String gjahrQz;
    @ApiModelProperty(value = "冲销账扣凭证编号")
    private String belnrZqc;
    @ApiModelProperty(value = "冲销账扣凭证会计年度")
    private String gjahrZqc;
    @ApiModelProperty(value = "冲销预提凭证编号")
    private String belnrYtc;
    @ApiModelProperty(value = "冲销预提凭证会计年度")
    private String gjahrYtc;
    @ApiModelProperty(value = "返回结果，S成功，E失败")
    @NotBlank(message = "{resultType}{canNotEmpty}")
    private String returnType;
    @ApiModelProperty(value = "返回消息")
    private String msg;
    @ApiModelProperty(value = "操作类型：P-记账、C-清账、R-冲销")
    @NotBlank(message = "{voucherType}{canNotEmpty}")
    private String flag;
    @ApiModelProperty(value = "账扣行项目")
    private List<StacResutItem> item;
}