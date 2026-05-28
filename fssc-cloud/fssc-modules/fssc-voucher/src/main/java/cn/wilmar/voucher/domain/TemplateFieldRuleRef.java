
package cn.wilmar.voucher.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 模板字段规则关联表
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "模板字段规则关联")
@TableName(value = "template_field_rule_ref")
@Data
public class TemplateFieldRuleRef extends BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 模板id
     */
    @ApiModelProperty(value = "模板id")
    private Long templateId;

    /**
     * 字段id
     */
    @ApiModelProperty(value = "字段id")
    private String fieldId;

    /**
     * 字段名称
     */
    @ApiModelProperty(value = "字段名称")
    private String fieldName;

    /**
     * 规则id
     */
    @ApiModelProperty(value = "规则id")
    private Long ruleId;

    /**
     * 删除标记(Y-是,N-否)
     */
    @ApiModelProperty(value = "删除标记(Y-是,N-否)")
    private String delFlag;

    /**
     * 借贷方向(1:借方；2:贷方)
     */
    @ApiModelProperty(value = "分录区类型(1:借方；2:贷方)")
    private String entryAreaType;

    /**
     * 分录区名称
     */
    @ApiModelProperty(value = "分录区名称")
    private String entryAreaName;

    /**
     * 字段位置(1:凭证抬头；2:凭证行项目)
     */
    @ApiModelProperty(value = "字段位置(1:凭证抬头；2:凭证行项目)")
    private Integer fieldPosition;

    /**
     * 分录区行号
     */
    @ApiModelProperty(value = "分录区行号")
    private Integer pos;

    /**
     * 分录行描述
     */
    @ApiModelProperty(value = "分录行描述")
    private String entryAreaDesc;
}