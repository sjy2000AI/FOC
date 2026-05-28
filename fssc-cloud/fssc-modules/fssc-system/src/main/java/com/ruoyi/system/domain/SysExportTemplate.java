package com.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;

/**
 * excel导出模板表
 *
 * @TableName sys_export_template
 */
@ApiModel("excel导出模板表")
@EqualsAndHashCode(callSuper = true)
@TableName(value = "sys_export_template")
@Data
public class SysExportTemplate extends BaseEntity implements Serializable {

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 模块ID
     */
    @ApiModelProperty(value = "模块ID(需要前端传入)")
    private String moduleId;
    /**
     * 模块名称
     */
    @ApiModelProperty("模块名称")
    private String moduleName;
    /**
     * 模板名称
     */
    @ApiModelProperty("模板名称")
    private String templateName;

    @ApiModelProperty(value = "模板内容,示例：[{\"label\":\"序号\",\"key\":\"itemNumIndex\",\"index\":1},{\"label\":\"分组号\",\"key\":\"group\",\"index\":2}]")
    private String templateContent;
}
