package cn.wilmar.acrc.domain;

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
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: ResponseResult
 * @Description: 客户对账数据返回类
 * @Author: yangmingrui
 * @CreateAt: 2023-12-27 9:58
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2023-12-27 9:58
 * @Comments: 需要按约定格式返回信息
 * @version: V1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "客户对账数据返回结果-结果信息", description = "专属结构")
public class ResponseResult implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    //000000-成功,111111-错误
    @ApiModelProperty(value = "返回结果代码：000000-成功,111111-错误", required = true)
    @JsonProperty("ResponseCode")
    @Alias("ResponseCode")
    private String ResponseCode;

    @ApiModelProperty(value = "返回结果具体消息", required = true, example = "")
    @JsonProperty("ResponseDesc")
    @Alias("ResponseDesc")
    private String ResponseDesc;
}
