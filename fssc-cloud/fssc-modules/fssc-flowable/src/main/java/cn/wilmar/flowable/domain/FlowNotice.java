package cn.wilmar.flowable.domain;

import cn.wilmar.flowable.validate.ValidGroup;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;

import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 流程通知表
 * @TableName flow_notice
 */
@TableName(value ="flow_notice")
@Data
public class FlowNotice extends BaseEntity implements Serializable {
    /**
     * 自增ID
     */
    @TableId(type = IdType.AUTO)
    @NotNull(message = "id{E_PARA_NULL}", groups = {ValidGroup.Update.class, ValidGroup.Delete.class})
    private Long id;

    /**
     * 流程号
     */
    private String flowInstanceId;

    /**
     * 公告类型（1 通知）
     */
    private String noticeType;

    /**
     * 公告状态（0未读 1已读）
     */
    private String status;

    @TableField(exist = false)
    private String createByTxt;

    @TableField(exist = false)
    private Integer submitRound;

    /**
     * 节点id
     */
    @TableField(exist = false)
    private String taskNodeId;

    /**
     * 节点名称
     */
    @TableField(exist = false)
    private String taskNodeName;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}