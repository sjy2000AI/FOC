package cn.wilmar.mdm.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 设置目标上传全局开关请求体
 */
@Data
@ApiModel("设置目标上传全局开关")
public class TargetSwitchSetRequest {

    @NotBlank(message = "上传入口不能为空")
    @ApiModelProperty(value = "上传入口枚举值：ENTERPRISE_BUDGET 或 ENTERPRISE_CAPACITY", required = true,
            example = "ENTERPRISE_BUDGET")
    private String entryType;

    @NotNull(message = "开关状态不能为空")
    @ApiModelProperty(value = "是否开启目标列上传：true-允许，false-禁止", required = true, example = "true")
    private Boolean enabled;

    @ApiModelProperty("备注（可选）")
    private String remark;
}
