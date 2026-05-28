package cn.wilmar.flowable.api.domain.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * OA的节点信息
 * @author zhoum
 * @date 2024年5月11日 09:38
 */
@NoArgsConstructor
@Data
public class FlowNodeInfoVo {
    //节点ID、名称
    private String nodeId;
    private String nodeName;
    //节点类型。0:创建，1:批准，2:提交，3:归档
    private String nodeType;

}
