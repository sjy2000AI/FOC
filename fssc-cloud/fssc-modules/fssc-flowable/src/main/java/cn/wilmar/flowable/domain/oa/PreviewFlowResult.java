package cn.wilmar.flowable.domain.oa;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * OA流程预测返回信息
 * @author zhoum
 * @date 2024年5月11日 09:38
 */
@NoArgsConstructor
@Data
public class PreviewFlowResult {
    /**
     * 成功S 失败E
     */
    private String status;

    /**
     * 返回消息
     */
    private String message;

    /**
     * 任务信息
     */
    private Data data;

    @NoArgsConstructor
    @lombok.Data
    public static class Data {
        @JsonProperty("api_status")
        private Boolean apiStatus;
        @JsonProperty("nodeInfo")
        private List<PreviewFlowNodeInfo> nodeInfo;
    }

}
