package cn.wilmar.flowable.api.domain.oa;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: OA通用审批结果回传
 * @date 2024/4/9 10:17
 */
@NoArgsConstructor
@ApiModel(value = "OA通用审批结果回传")
@Data
public class FlowTaskResult implements Serializable {

    @Serial
    private static final long serialVersionUID = 2229692580227399379L;

    @ApiModelProperty("OA中流程的唯一标识")
    private String oaRequestId;

    /**
     * OA配置时只能配置在节点前, 配置在节点后currentOperatorNodeInfo、nextOperatorNodeInfos会无值
     * A节点 → B节点
     * 配置在B节点前, currentOperatorNodeInfo = A, nextOperatorNodeInfos = B
     */
    @ApiModelProperty("当前节点信息")
    private CurrentOperatorNodeInfoDTO currentOperatorNodeInfo;

    @ApiModelProperty("下一个审批节点信息")
    private List<NextOperatorNodeInfosDTO> nextOperatorNodeInfos;

    @ApiModelProperty("下一个审批抄送节点信息")
    private List<NextOperatorNodeInfosDTO> nextCCOperatorNodeInfos;

    @NoArgsConstructor
    @Data
    public static class CurrentOperatorNodeInfoDTO implements Serializable {
        @Serial
        private static final long serialVersionUID = -1848441510879908489L;

        @ApiModelProperty("当前节点Id")
        private String actionNodeId;

        @ApiModelProperty("当前节点名称")
        private String actionNode;

        @ApiModelProperty("当前节点审批人域账号")
        private String actionDomainAccount;

        @ApiModelProperty("当前节点审批人名称")
        private String actionUserName;

        @ApiModelProperty(value = "当前节点操作", notes = "Finish：审批完，已归档；Approve：审批通过，但是流程未归档；Cancel：审批驳回，流程回到发起节点；Reject：审批作废，流程直接作废")
        private String action;

        @ApiModelProperty("当前审批时间")
        private String actionOperateTime;

        @ApiModelProperty("审批意见")
        private String remark;
    }

    @NoArgsConstructor
    @Data
    public static class NextOperatorNodeInfosDTO implements Serializable {
        @Serial
        private static final long serialVersionUID = -2517444046029506765L;

        @ApiModelProperty("下一个节点Id")
        private String nextNodeId;

        @ApiModelProperty("下一个节点名称")
        private String nextNode;

        @ApiModelProperty("下一节点审批人域账号")
        private String ad;

        @ApiModelProperty("下一节点审批人名称")
        private String name;
    }

}
