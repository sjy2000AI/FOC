package cn.wilmar.acrc.domain;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: EsbReturnMsg
 * @Description: 客户对账数据返回类
 * @Author: yangmingrui
 * @CreateAt: 2023-12-27 10:08
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2023-12-27 10:08
 * @Comments: 需要按约定格式返回信息
 * @version: V1.0
 */
@Data
@ApiModel(value = "客户对账数据返回结果", description = "专属结构")
public class EsbReturnMsg implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @JsonProperty(value = "ResponseResult")
    @Alias("ResponseResult")
    @ApiModelProperty(value = "返回消息", required = true, notes = "json报文对象名称为ResponseResult")
    private ResponseResult rspRslt;

    @JsonProperty(value = "result")
    @Alias("result")
    @ApiModelProperty(value = "返回消息", notes = "json报文对象名称为result")
    private ResponseResult result;

    @ApiModelProperty(value = "错误信息明细", required = true)
    @JsonProperty(value = "error_info")
    @Alias("error_info")
    private List<ErrorInfo> error_info;

}
