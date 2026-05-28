package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @Description: 账扣费用触发扣费差异审批流程入参Dto
 * @Author: xinpu
 * @Date: 2026-03-07 10:55
 * @Version: v1.0
 **/
@Data
public class StacFeeReductionDiffDto {
    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("行项目数据")
    @Valid
    @NotNull
    private List<StacFeeReductionDiffItemDto> items;
}