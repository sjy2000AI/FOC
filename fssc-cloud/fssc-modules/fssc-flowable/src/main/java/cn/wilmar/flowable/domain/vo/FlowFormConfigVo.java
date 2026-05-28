package cn.wilmar.flowable.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 表单属性&权限配置VO
 * @date 2024/5/29 14:10
 */
@ApiModel(value = "单属性&权限配置VO")
@Data
public class FlowFormConfigVo implements Serializable {

    @Serial
    private static final long serialVersionUID = -4846899779341821643L;

    /**
     * 表单ID
     */
    @ApiModelProperty(value = "表单ID")
    @NotNull(message = "{formId}{E_PARA_NULL}")
    private Integer formId;

    /**
     * 流程节点ID
     */
    @ApiModelProperty(value = "流程节点ID")
    private String taskNodeId;

    /**
     * 节点名称
     */
    @ApiModelProperty(value = "节点名称")
    private String taskNodeName;

    /**
     * 流程状态
     */
    private String status;

    /**
     * OA流程ID
     */
    @ApiModelProperty(value = "OA流程ID")
    private String flowDefId;

}
