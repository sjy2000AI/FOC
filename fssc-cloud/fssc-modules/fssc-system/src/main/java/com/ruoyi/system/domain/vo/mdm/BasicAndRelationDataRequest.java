package com.ruoyi.system.domain.vo.mdm;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: MDG通过MULE广播的通用对象
 * @date 2024/1/31 14:31
 */
@ApiModel(value = "MDG通过MULE广播的通用对象")
@Data
public class BasicAndRelationDataRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = 3429422971343205204L;

    /**
     * 数据类型
     */
    @ApiModelProperty(value = "服务名称", notes = "表示具体是哪一个主数据")
    @JsonProperty(value = "servicename")
    private String serviceName;
    /**
     * 目标系统
     */
    @ApiModelProperty(value = "目标系统")
    private String target;
    /**
     * 请求的数据
     */
    @ApiModelProperty(value = "具体请求的数据内容")
    @Valid
    @NotEmpty(message = "传入的数据不能为空！")
    private List<EvaRelations> body;
}
