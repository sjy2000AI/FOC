package cn.wilmar.flowable.domain.itportal;

import lombok.Builder;
import lombok.Data;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 任务节点信息
 * @date 2026/2/9 11:13
 */
@Data
@Builder
public class TaskNodeInfoVo {
    /**
     * 平台类别  KMIS/KWF/EPM2/FSSC3
     */
    private String platform;
    /**
     * 流程定义ID
     */
    private String flowDefId;
    /**
     * 节点ID
     */
    private String nodeId;
    /**
     * 节点名称
     */
    private String nodeName;
    /**
     * 是否启用移动审批 1-允许，0-不允许
     */
    private int enableMobile;
}
