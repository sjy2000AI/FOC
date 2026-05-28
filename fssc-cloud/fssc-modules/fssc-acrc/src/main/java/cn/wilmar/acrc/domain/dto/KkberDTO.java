package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: KkberDTO
 * @description: 用于接收SAP推送过来客户的信贷范围-AV单账期控制数据
 * @author: guofeng5
 * @createAt: 2024-01-29 14:40
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-01-29 14:40
 * @comments: 接收信贷范围-AV单账期控制数据
 * @version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "KkberDTO", description = "接收客户信贷范围信息")
public class KkberDTO {
    @ApiModelProperty(value = "信贷范围")
    private String kkber;
    @ApiModelProperty(value = "公司代码")
    private String bukrs;
    @ApiModelProperty(value = "客户号")
    private String kunnr;
    @ApiModelProperty(value = "最后修改时间")
    private Date mddat;
    @ApiModelProperty(value = "AV单账期控制")
    private String zqctrl;
}