package com.ruoyi.system.api.domain;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;


/**
 * @author zhanliangliang
 * @version 1.0
 * @description: IDOC返回的状态
 * @date 2024/3/22 14:22
 */
@Data
@ApiModel(value = "IDOC返回的行项目的状态")
public class SapIdocStatus implements Serializable {
    @Serial
    private static final long serialVersionUID = 2221734296836634795L;

    @ApiModelProperty(value = "行项目号")
    private String item;

    @ApiModelProperty(value = "状态")
    private String status;

    @ApiModelProperty(value = "消息")
    private String message;
}

