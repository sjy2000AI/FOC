package cn.wilmar.flowable.domain.oa;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@Data
public class WorkflowMainTableInfo {
    private List<RequestRecord> requestRecords;
    private String tableDBName;

    @NoArgsConstructor
    @Data
    public static class RequestRecord {
        @JsonProperty("workflowRequestTableFields")
        private List<WorkflowTableField> workflowRequestTableFields;
        @JsonProperty("recordOrder")
        private Integer recordOrder;
    }

}
