package cn.wilmar.flowable.domain.oa;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * OA流程预测返回的节点信息
 * @author zhoum
 * @date 2024年5月11日 09:38
 */
@NoArgsConstructor
@Data
public class PreviewFlowNodeInfo {
    //节点ID、名称
    private String nodeId;
    private String nodeName;
    //节点类型  0--已经经过的节点  1--当前节点 3--预测的
    private Integer nodeType;
    //节点顺序 0表示创建节点
    private Integer nodeOrder;
    //操作信息
    private List<OperatorInfo> operatorInfo;

    @NoArgsConstructor
    @Data
    public static class OperatorInfo {
        private String loginId;
        private String operateDateTime;
        private String operateType;
        private String operatorName;
        //代理人信息
        private String agentLoginId;
        private String agentOperatorName;
    }

}
