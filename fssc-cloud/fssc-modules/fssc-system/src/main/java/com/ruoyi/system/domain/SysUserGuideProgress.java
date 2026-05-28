package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 用户指引进度表
 *
 * @TableName sys_user_guide_progress
 */
@TableName(value = "sys_user_guide_progress")
@Data
@Builder
@ApiModel(value = "用户指引进度表")
public class SysUserGuideProgress extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 用户ID
     */
    @ApiModelProperty("用户ID")
    private String userId;
    /**
     * 模块ID
     */
    @ApiModelProperty("模块ID")
    private Long moduleId;
    /**
     * 当前步骤ID
     */
    @ApiModelProperty("当前步骤ID")
    private Long currentStepId;
    /**
     * 是否完成(0:未完成 1:已完成)
     */
    @ApiModelProperty("是否完成(0:未完成 1:已完成)")
    private Integer completed;
    /**
     * 完成时间
     */
    @ApiModelProperty("完成时间")
    private Date completeTime;
}
