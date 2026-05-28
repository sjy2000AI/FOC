package cn.wilmar.flowable.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 表单字段属性配置
 *
 * @TableName form_field_attr
 */
@ApiModel(value = "表单字段属性配置")
@TableName(value = "form_field_attr")
@Data
public class FormFieldAttr extends BaseEntity implements Serializable {
    /**
     * 自增ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 表单ID
     */
    @ApiModelProperty(value = "表单ID")
    private Integer formId;

    /**
     * OA流程ID
     */
    @ApiModelProperty(value = "OA流程ID")
    private String flowDefId;

    /**
     * 表单字段权限配置
     */
    @ApiModelProperty(value = "表单字段属性配置json")
    private String formConfig;


    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
