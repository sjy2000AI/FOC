package cn.wilmar.flowable.domain.oa;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zhouming
 */
@NoArgsConstructor
@Data
public class WorkflowDto {
    @JsonProperty("userId")
    private Long userId;
    @JsonProperty("workflowRequestInfo")
    private WorkflowRequestInfo workflowRequestInfo;

    @NoArgsConstructor
    @Data
    public static class WorkflowRequestInfo {
        @JsonProperty("requestId")
        private String requestId;
        @JsonProperty("requestName")
        private String requestName;
        @JsonProperty("requestLevel")
        private String requestLevel;
        @JsonProperty("messageType")
        private String messageType;
        @JsonProperty("workflowBaseInfo")
        private WorkflowBaseInfo workflowBaseInfo;
        @JsonProperty("currentNodeName")
        private String currentNodeName;
        @JsonProperty("currentNodeId")
        private String currentNodeId;
        @JsonProperty("status")
        private String status;
        @JsonProperty("creatorId")
        private String creatorId;
        @JsonProperty("createTime")
        private String createTime;
        @JsonProperty("lastOperatorName")
        private String lastOperatorName;
        @JsonProperty("lastOperateTime")
        private String lastOperateTime;
        @JsonProperty("canView")
        private Boolean canView;
        @JsonProperty("canEdit")
        private Boolean canEdit;
        @JsonProperty("mustInputRemark")
        private Boolean mustInputRemark;
        @JsonProperty("workflowMainTableInfo")
        private WorkflowMainTableInfo workflowMainTableInfo;
        @JsonProperty("workflowDetailTableInfos")
        private List<WorkflowDetailTableInfos> workflowDetailTableInfos;
        @JsonProperty("WorkflowHtmlTemplete")
        private List<String> workflowHtmlTemplete;
        @JsonProperty("WorkflowHtmlShow")
        private List<String> workflowHtmlShow;
        @JsonProperty("beagentid")
        private String beagentid;
        @JsonProperty("workflowPhrases")
        private List<WorkflowPhrases> workflowPhrases;

        @NoArgsConstructor
        @Data
        public static class WorkflowDetailTableInfos {
            @JsonProperty("tableDBName")
            private String tableDBName;
            @JsonProperty("tableFieldName")
            private List<?> tableFieldName;
            @JsonProperty("tableTitle")
            private String tableTitle;
            @JsonProperty("workflowRequestTableRecords")
            private List<WorkflowRequestTableRecords> workflowRequestTableRecords;

            @NoArgsConstructor
            @Data
            public static class WorkflowRequestTableRecords {
                @JsonProperty("workflowRequestTableFields")
                private List<WorkflowTableField> workflowRequestTableFields;
                @JsonProperty("recordOrder")
                private Integer recordOrder;
            }
        }

        @NoArgsConstructor
        @Data
        public static class WorkflowPhrases {
            @JsonProperty("string")
            private List<String> string;
        }
    }

}
