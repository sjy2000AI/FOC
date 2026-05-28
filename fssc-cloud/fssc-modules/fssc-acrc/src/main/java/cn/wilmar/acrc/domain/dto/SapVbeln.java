package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: KkberDTO
 * @description: 用于接收SAP推送过来的SAP提单号，返回提单号与结算单号的对应关系
 * @author: guofeng5
 * @createAt: 2024-01-29 14:40
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-01-29 14:40
 * @comments: 提单号与结算单号的对应关系
 * @version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "SapVbeln", description = "获取提单号与结算单号的对应关系")
public class SapVbeln {
    @ApiModelProperty(value = "SAP提单号")
    private String vbeln;
    @ApiModelProperty(value = "结算单号")
    private String djbh;
}