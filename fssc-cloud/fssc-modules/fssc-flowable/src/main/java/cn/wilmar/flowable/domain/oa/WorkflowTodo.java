package cn.wilmar.flowable.domain.oa;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * OA返回的代办列表
 *
 * @author zhouming
 */
@NoArgsConstructor
@Data
public class WorkflowTodo {
    @JsonProperty("agentorbyagentid")
    private String agentorbyagentid;
    @JsonProperty("agenttype")
    private String agenttype;
    @JsonProperty("cid")
    private String cid;
    @JsonProperty("createTime")
    private String createTime;
    @JsonProperty("creatorDepartmentId")
    private String creatorDepartmentId;
    @JsonProperty("creatorDepartmentName")
    private String creatorDepartmentName;
    @JsonProperty("creatorId")
    private String creatorId;
    @JsonProperty("creatorName")
    private String creatorName;
    @JsonProperty("creatorSubcompanyId")
    private String creatorSubcompanyId;
    @JsonProperty("creatorSubcompanyName")
    private String creatorSubcompanyName;
    @JsonProperty("currentNodeId")
    private String currentNodeId;
    @JsonProperty("currentNodeName")
    private String currentNodeName;
    @JsonProperty("currentnodetype")
    private String currentnodetype;
    @JsonProperty("isbereject")
    private String isbereject;
    @JsonProperty("isprocessed")
    private String isprocessed;
    @JsonProperty("isremark")
    private String isremark;
    @JsonProperty("lastOperateTime")
    private String lastOperateTime;
    @JsonProperty("lastOperatorId")
    private String lastOperatorId;
    @JsonProperty("lastOperatorName")
    private String lastOperatorName;
    @JsonProperty("nodeid")
    private String nodeid;
    @JsonProperty("operateTime")
    private String operateTime;
    @JsonProperty("preisremark")
    private String preisremark;
    @JsonProperty("receiveTime")
    private String receiveTime;
    @JsonProperty("requestId")
    private String requestId;
    @JsonProperty("requestLevel")
    private String requestLevel;
    @JsonProperty("requestName")
    private String requestName;
    @JsonProperty("requestmark")
    private String requestmark;
    @JsonProperty("status")
    private String status;
    @JsonProperty("sysName")
    private String sysName;
    @JsonProperty("takisremark")
    private String takisremark;
    @JsonProperty("userDepartmentId")
    private String userDepartmentId;
    @JsonProperty("userDepartmentName")
    private String userDepartmentName;
    @JsonProperty("userName")
    private String userName;
    @JsonProperty("userSubcompanyId")
    private String userSubcompanyId;
    @JsonProperty("userSubcompanyName")
    private String userSubcompanyName;
    @JsonProperty("userid")
    private String userid;
    @JsonProperty("usertype")
    private String usertype;
    @JsonProperty("viewtype")
    private String viewtype;
    @JsonProperty("workflowBaseInfo")
    private WorkflowBaseInfo workflowBaseInfo;

    @NoArgsConstructor
    @Data
    public static class WorkflowBaseInfo {
        @JsonProperty("formId")
        private String formId;
        @JsonProperty("workflowId")
        private String workflowId;
        @JsonProperty("workflowName")
        private String workflowName;
        @JsonProperty("workflowTypeId")
        private String workflowTypeId;
        @JsonProperty("workflowTypeName")
        private String workflowTypeName;
    }
}
