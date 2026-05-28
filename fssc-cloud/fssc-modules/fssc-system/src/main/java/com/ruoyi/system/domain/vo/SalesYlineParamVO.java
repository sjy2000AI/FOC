package com.ruoyi.system.domain.vo;

import cn.hutool.core.annotation.Alias;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.domain.vo
 * @className: SalesYlineParamVO
 * @description: 查询条件
 * @author: guofeng5
 * @createAt: 2024-03-18 9:35
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-18 9:35
 * @comments: 查询条件
 * @version: V1.0
 */
@Data
public class SalesYlineParamVO implements Serializable {
    @ApiModelProperty(value = "查询条件")
    @Alias("IM_FLAG")
    private String imFlag;
}