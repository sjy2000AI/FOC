package cn.wilmar.mdm.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 上传校验错误明细（行号、列名、错误文案）
 */
@ApiModel(value = "上传校验错误")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationError implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("行号（从1开始，含表头）")
    private Integer rowIndex;

    @ApiModelProperty("列名或列标识")
    private String columnName;

    @ApiModelProperty("错误码或错误文案")
    private String message;
}
