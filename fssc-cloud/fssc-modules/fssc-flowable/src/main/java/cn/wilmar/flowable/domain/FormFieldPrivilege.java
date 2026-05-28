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
 * 表单字段权限配置
 *
 * @TableName form_field_privilege
 */
@ApiModel(value = "表单字段权限配置")
@TableName(value = "form_field_privilege")
@Data
public class FormFieldPrivilege extends BaseEntity implements Serializable {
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
     * 流程节点ID
     */
    @ApiModelProperty(value = "流程节点ID")
    private String taskNodeId;

    /**
     * 节点名称
     */
    @ApiModelProperty(value = "节点名称")
    private String taskNodeName;

    /**
     * 权限配置信息
     */
    @ApiModelProperty(value = "表单权限配置信息json")
    private String formConfig;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
