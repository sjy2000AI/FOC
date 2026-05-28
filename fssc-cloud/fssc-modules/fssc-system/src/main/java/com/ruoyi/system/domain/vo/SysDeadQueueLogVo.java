package com.ruoyi.system.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 死信队列日志表
 */
@ApiModel(value = "死信队列查询VO")
@Data
public class SysDeadQueueLogVo implements Serializable {

    /**
     * 服务描述
     */
    @ApiModelProperty(value = "服务描述")
    private String serviceDesc;

    /**
     * 交换机名称
     */
    @ApiModelProperty(value = "交换机名称")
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
    private String routingKey;

    /**
     * 消息实体
     */
    @ApiModelProperty(value = "消息实体")
    private String messageEntity;

    /**
     * 创建时间从
     */
    @ApiModelProperty(value = "创建时间从")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date dateFrom;

    /**
     * 创建时间至
     */
    @ApiModelProperty(value = "创建时间至")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date dateTo;

    @Serial
    private static final long serialVersionUID = 1L;
}
