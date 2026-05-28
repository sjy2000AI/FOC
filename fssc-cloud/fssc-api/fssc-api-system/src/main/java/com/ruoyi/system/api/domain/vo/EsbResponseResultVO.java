package com.ruoyi.system.api.domain.vo;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api.domain.vo
 * @ClassName: EsbResponseResultVO
 * @Description: ESB返回结果VO
 * @Author: yangmingrui
 * @CreateAt: 2025-04-25 13:28
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-25 13:28
 * @Comments: ESB返回结果VO
 * @version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "ESB返回结果-结果信息", description = "通用结构")
public class EsbResponseResultVO implements Serializable  {

    @Serial
    private static final long serialVersionUID = 1L;
    //000000-成功,111111-错误
    @ApiModelProperty(value = "返回结果代码：000000-成功,111111-错误", required = true)
    @JsonProperty("ResponseCode")
    @Alias("ResponseCode")
    private String responseCode;

    @ApiModelProperty(value = "返回结果具体消息", required = true, example = "")
    @JsonProperty("ResponseDesc")
    @Alias("ResponseDesc")
    private String responseDesc;

}
