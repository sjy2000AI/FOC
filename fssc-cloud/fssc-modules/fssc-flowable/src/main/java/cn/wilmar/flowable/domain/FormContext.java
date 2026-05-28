package cn.wilmar.flowable.domain;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhoum
 * @version 1.0
 * @description: 流程上下文字段
 * @date 2024年7月16日 17:41
 */
@ApiModel(value = "流程上下文字段")
@Data
public class FormContext implements Serializable {

    @Serial
    private static final long serialVersionUID = -9217482693453166656L;

    @ApiModelProperty(value = "流程实例ID")
    private String flowInstanceId;

    @ApiModelProperty(value = "业务单号")
    private String businessId;

    @ApiModelProperty(value = "推送FOC次数")
    private Integer pushFocTimes;

    @ApiModelProperty(value = "节点类型")
    private String taskNodeType;

}

