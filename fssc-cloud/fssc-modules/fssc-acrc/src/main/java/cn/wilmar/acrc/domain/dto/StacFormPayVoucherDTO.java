package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.io.Serializable;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: StacFormPayVoucherDTO
 * @description: 付款明细凭证信息
 * @author: guofeng5
 * @createAt: 2024-02-22 9:06
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-02-22 9:06
 * @comments: 付款明细凭证信息
 * @version: V1.0
 */
@Data
@ApiModel(value = "StacFormPayVoucherDTO", description = "付款明细凭证信息")
public class StacFormPayVoucherDTO implements Serializable {
    @NotNull(message = "{payDetailId}{canNotEmpty}")
    @ApiModelProperty(value = "付款明细行项目id")
    private Long id;
    @ApiModelProperty(value = "记账凭证编号")
    private String belnrZq;
    @Pattern(regexp = "^\\d{10}-(19|20)\\d{2}$", message = "{voucherNo}{incorrectFormat}")
    @ApiModelProperty(value = "清账凭证编号",notes = "清账凭证编号")
    private String belnrQz ;
}