package com.ruoyi.system.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 死信队列日志表
 *
 * @TableName sys_dead_queue_log
 */
@ApiModel(value = "死信队列日志对象")
@TableName(value = "sys_dead_queue_log")
@Data
public class SysDeadQueueLog implements Serializable {
    /**
     * 自增ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 服务描述
     */
    @ApiModelProperty(value = "服务描述")
    private String serviceDesc;

    /**
     * 交换机名称
     */
    @ApiModelProperty(value = "交换机名称")
    @NotNull(message = "交换机名称为空")
    private String exchangeName;

    /**
     * 队列名称
     */
    @ApiModelProperty(value = "队列名称")
    private String queueName;

    /**
     * 路由的key
     */
    @ApiModelProperty(value = "路由的key")
    @NotNull(message = "routingKey为空")
    private String routingKey;

    /**
     * 消息实体
     */
    @ApiModelProperty(value = "消息实体")
    @NotNull(message = "消息实体为空")
    private String messageEntity;

    /**
     * 错误消息
     */
    @ApiModelProperty(value = "错误消息")
    private String errorMsg;

    @ApiModelProperty(value = "自动处理标识Y 是, N 否")
    private String auto_handle;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
