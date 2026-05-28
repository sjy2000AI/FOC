package cn.wilmar.mdm.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 利润目标达成上传-统一返回结果
 */
@ApiModel(value = "上传结果")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadResult implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("是否成功")
    private Boolean success;

    @ApiModelProperty("成功处理条数")
    private Integer successCount;

    @ApiModelProperty("校验/业务错误列表，无错误时为空")
    private List<ValidationError> errors;

    @ApiModelProperty("提示信息，如「上传成功，已处理 N 条，全量覆盖」")
    private String message;
}
