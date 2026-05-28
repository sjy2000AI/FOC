package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;

import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 智能对账系统配置变更记录
 */
@TableName(value ="acrc_form_rule_modify_log")
@Data
@ApiModel(value = "AcrcFormRuleModifyLog", description = "智能对账系统配置数据变更记录")
public class AcrcFormRuleModifyLog extends BaseEntity implements Serializable {
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "主键")
    private Long id;

    @ApiModelProperty(value = "单据号")
    private String businessId;


    @ApiModelProperty(value = "字段名")
    private String fieldName;


    @ApiModelProperty(value = "字段描述")
    private String fieldDesc;

    @ApiModelProperty(value = "原值")
    private String oldValue;


    @ApiModelProperty(value = "修改值")
    private String modifyValue;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}