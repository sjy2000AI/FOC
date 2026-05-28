package cn.wilmar.flowable.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.util.Date;

import lombok.Builder;
import lombok.Data;

/**
 * @TableName flow_task_instance
 * @author zhoum
 */
@TableName(value = "flow_task_instance")
@Builder
@Data
public class FlowTaskInstance implements Serializable {
    /**
     * 任务ID
     */
    @TableId
    private String taskId;

    /**
     * 流程实例ID
     */
    private String flowInstanceId;

    /**
     * 节点id
     */
    private String taskNodeId;

    /**
     * 节点名称
     */
    private String taskNodeName;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 创建人名称
     */
    private String createdByTxt;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 完成人
     */
    private String completedBy;

    /**
     * 完成人名称
     */
    private String completedByTxt;

    /**
     * 完成时间
     */
    private Date completedAt;

    /**
     *
     */
    private String agentBy;

    /**
     * 代理人姓名
     */
    private String agentByTxt;

    /**
     * 提交轮次
     */
    private Integer submitRound;

    /**
     * 操作类型
     */
    private String action;

    /**
     * 审批结果(Y: 同意；N: 驳回)
     */
    private String approveResult;

    /**
     * 审批意见
     */
    private String approveComments;

    /**
     * 电脑端还是移动端审批
     */
    private String approveFrom;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}