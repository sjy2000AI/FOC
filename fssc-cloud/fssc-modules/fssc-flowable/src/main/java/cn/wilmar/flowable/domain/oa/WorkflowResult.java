package cn.wilmar.flowable.domain.oa;

import lombok.Data;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 查询OA流程列表的返回结果
 * @date 2024/4/15 11:30
 */
@Data
public class WorkflowResult {

    /**
     * 流程信息
     */
    private List<WorkflowBaseInfo> workFlowInfos;

    /**
     * 成功1 失败2
     */
    private String status;

    /**
     * 返回消息
     */
    private String message;
}
