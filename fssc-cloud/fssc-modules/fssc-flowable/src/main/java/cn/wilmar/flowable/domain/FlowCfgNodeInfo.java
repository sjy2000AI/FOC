package cn.wilmar.flowable.domain;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;

import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * 流程节点信息表
 * @TableName flow_cfg_node_info
 */
@TableName(value ="flow_cfg_node_info")
@Data
public class FlowCfgNodeInfo extends BaseEntity implements Serializable {
    /**
     * 自增ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 表单ID
     */
    private Integer formId;

    /**
     * OA流程ID
     */
    private String flowDefId;

    /**
     * 节点ID
     */
    private String taskNodeId;

    /**
     * 节点名称
     */
    private String taskNodeName;

    /**
     * 是否移动审批Y, N
     */
    private String isMobile;

    /**
     * 审批节点提交前校验接口地址
     */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String fsscCheckRule;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}