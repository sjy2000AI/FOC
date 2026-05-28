package cn.wilmar.flowable.domain.oa;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * OA流程提交请求参数
 *
 * @author zhouming
 * @date 2024年4月8日 11:00
 */
@Data
public class SubmitFlowRequest {
    //流程requestId
    private Long requestId;
    //提交人用户Id
    private Long userId;
    //提交类型：submit reject
    private String type;
    private String remark = "";
    private WorkflowRequestInfo workflowRequestInfo = new WorkflowRequestInfo();

    public void setRequestId(String requestId) {
        this.requestId = Long.parseLong(requestId);
        this.workflowRequestInfo.setRequestId(requestId);
    }

    public void setWorkflowBaseInfo(String workflowId) {
        this.workflowRequestInfo.setWorkflowBaseInfo(WorkflowBaseInfo.builder()
                .workflowId(workflowId)
                .workflowName("")
                .workflowTypeId("")
                .workflowTypeName("")
                .build());
    }

    @NoArgsConstructor
    @Data
    public static class WorkflowRequestInfo {
        private WorkflowBaseInfo workflowBaseInfo;
        private Boolean canEdit;
        private Boolean mustInputRemark;
        private String creatorId;
        private String lastOperateTime;
        private String requestLevel;
        private Boolean canView;
        //流程标题, 传值会更新，如果不需要更新，可以传空，但是一定要有结构
        private String requestName;
        private WorkflowMainTableInfo workflowMainTableInfo;
        private Object workflowDetailTableInfos;
        private String messageType;
        private String createTime;
        private String beagentid;
        private String requestId;
        private String currentNodeId;
        private String currentNodeName;
        private String lastOperatorName;
        private String status;
        private Object workflowHtmlShow;
        private Object workflowHtmlTemplete;
        private Object workflowPhrases;
        private Object workflowRequestLogs;
    }

}
