package cn.wilmar.flowable.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

/**
 * 流程上下文
 * @TableName flow_context
 */
@TableName(value ="flow_context")
@Data
public class FlowContext extends BaseEntity implements Serializable {
    /**
     * 流程实例ID
     */
    @TableId
    private String flowInstanceId;

    /**
     * 上下文数据
     */
    private String context;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}