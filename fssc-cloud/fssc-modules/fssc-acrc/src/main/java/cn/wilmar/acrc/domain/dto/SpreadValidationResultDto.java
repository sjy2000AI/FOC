package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Description: 价差校验结果数据类
 * @Author: xinpu
 * @Date: 2025-12-30 12:26
 * @Version: v1.0
 **/
@Data
@ApiModel("价差校验结果数据类")
public class SpreadValidationResultDto {
    @ApiModelProperty("是否成功")
    boolean isSuccess;
    
    @ApiModelProperty("价差价策错误结果类")
    List<SpreadRppiErrorResultDto> rppiErrorResult;
}