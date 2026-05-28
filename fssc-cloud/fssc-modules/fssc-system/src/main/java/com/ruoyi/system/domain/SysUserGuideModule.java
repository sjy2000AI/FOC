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

/**
 * 新手指引模块表
 *
 * @TableName sys_user_guide_module
 */
@TableName(value = "sys_user_guide_module")
@Data
@Builder
@ApiModel(value = "用户指引模块表")
public class SysUserGuideModule extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 模块名称
     */
    @ApiModelProperty("模块名称")
    private String moduleName;
    /**
     * 模块唯一标识key
     */
    @ApiModelProperty("模块唯一标识key")
    private String moduleKey;
    /**
     * 模块描述
     */
    @ApiModelProperty("模块描述")
    private String description;
    /**
     * 状态(0:禁用 1:启用)
     */
    @ApiModelProperty("状态(0:禁用 1:启用)")
    private Integer status;
    /**
     * 排序权重
     */
    @ApiModelProperty("排序权重")
    private Integer sortOrder;
}
