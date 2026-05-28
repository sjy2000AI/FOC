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
 * 流程优先审批设置
 * @TableName flow_cfg_approve_priority
 */
@TableName(value ="flow_cfg_approve_priority")
@Data
@ApiModel("流程优先审批设置")
public class FlowCfgApprovePriority extends BaseEntity implements Serializable {

    @ApiModelProperty(value = "id", notes = "主键字段，删除时必填")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "用户账号(域账号)")
    private String userName;

    @ApiModelProperty(value = "单主键(流程类型)")
    private String formCode;

    @ApiModelProperty(value = "表单名称(流程类型名称)")
    private String formName;

    @ApiModelProperty(value = "业务类型代码")
    private String businessType;

    @ApiModelProperty(value = "业务类型描述")
    private String businessTypeTxt;

    @ApiModelProperty(value = "优先级顺序")
    private Integer priorityOrder;

    @TableField(exist = false)
    @Serial
    private static final long serialVersionUID = 1L;
}