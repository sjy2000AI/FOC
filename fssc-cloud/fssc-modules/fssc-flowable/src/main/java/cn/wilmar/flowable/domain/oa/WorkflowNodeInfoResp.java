package cn.wilmar.flowable.domain.oa;

import cn.wilmar.flowable.domain.dto.FlowNodeInfo;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 流程的节点信息
 * @date 2024/4/21 12:33
 */
@NoArgsConstructor
@Data
@ApiModel(value = "流程节点信息")
public class WorkflowNodeInfoResp {

    private List<FlowNodeInfo> nodeInfos;

    private String status;

    private String message;
}
