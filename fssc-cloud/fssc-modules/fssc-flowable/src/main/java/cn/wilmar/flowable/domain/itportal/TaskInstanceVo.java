package cn.wilmar.flowable.domain.itportal;

import lombok.Data;

import javax.validation.constraints.NotEmpty;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 待办中心审批任务VO
 * @date 2026/1/30 17:08
 */
@Data
public class TaskInstanceVo {
    /**
     * 平台类别 KMIS/KWF/EPM2/CCP3
     */
    private String platform;
    /**
     * 流程实例ID
     */
    @NotEmpty(message = "流程实例ID不能为空")
    private String flowInstanceId;
    /**
     * 单据ID
     */
    private String billId;
    /**
     * 待办ID
     */
    @NotEmpty(message = "待办ID不能为空")
    private String itemId;
    /**
     * 审批人 传域账号
     */
    @NotEmpty(message = "审批人不能为空")
    private String approver;
    /**
     * 审批动作 agree-同意、reject-退回
     */
    @NotEmpty(message = "审批动作不能为空")
    private String action;
    /**
     * 审批意见
     */
    private String opinion;

    /**
     * 节点ID
     */
    private String nodeId;

}
