package com.ruoyi.system.api.domain.vo;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api.domain.vo
 * @ClassName: EsbResponseVO
 * @Description: ESB返回结果VO
 * @Author: yangmingrui
 * @CreateAt: 2025-04-25 13:27
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-25 13:27
 * @Comments: ESB返回结果VO
 * @version: V1.0
 */
@Data
@ApiModel(value = "ESB返回结果", description = "通用结构")
public class EsbResponseVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @JsonProperty(value = "ResponseResult")
    @Alias("ResponseResult")
    @ApiModelProperty(value = "返回消息", required = true, notes = "json报文对象名称为ResponseResult")
    private EsbResponseResultVO rspRslt;
}
