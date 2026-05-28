package cn.wilmar.mdm.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 新增上传公司代码权限请求体
 */
@Data
@ApiModel("新增上传公司代码权限")
public class PermissionAddRequest {

    @NotBlank(message = "用户名不能为空")
    @ApiModelProperty(value = "用户名（域账号）", required = true)
    private String username;

    @NotBlank(message = "公司代码不能为空")
    @ApiModelProperty(value = "公司代码", required = true)
    private String companyCode;

    @ApiModelProperty("备注")
    private String remark;
}
