package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: EmplInfoDTO
 * @description: 封装业务员主数据
 * @author: guofeng5
 * @createAt: 2024-01-22 11:03
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-01-22 11:03
 * @comments: 封装业务员主数据
 * @version: V1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "EmplInfoDTO", description = "基础数据-业务员信息")
public class EmplInfoDTO {
    //员工编号
    @ApiModelProperty(value = "员工域账号")
    private String epmpId;
    //员工名称
    @ApiModelProperty(value = "员工名称")
    private String emplName;
    //员工电话
    @ApiModelProperty(value = "员工电话")
    private String emplPhone;
}