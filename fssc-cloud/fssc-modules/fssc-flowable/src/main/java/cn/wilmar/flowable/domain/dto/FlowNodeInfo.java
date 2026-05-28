package cn.wilmar.flowable.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 流程节点信息
 * @date 2024/4/21 13:28
 */
@ApiModel(value = "流程节点信息")
@Data
@NoArgsConstructor
public class FlowNodeInfo {
    @ApiModelProperty(value = "节点ID")
    private String nodeId;

    @ApiModelProperty(value = "节点名称")
    private String nodeName;

    @ApiModelProperty(value = "节点分组")
    private String groupnames;
}
