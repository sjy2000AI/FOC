package cn.wilmar.work.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "SuggestionRemarkDTO", description = "更新备注请求参数")
public class SuggestionRemarkDTO {
    @ApiModelProperty(value = "申请记录ID（主键）", required = true)
    private String id;

    @ApiModelProperty(value = "新的备注内容", required = true)
    private String remark;
}
