
package cn.wilmar.voucher.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 模板通用规则关联表
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "模板通用规则关联")
@TableName(value = "template_common_rule_ref")
@Data
public class TemplateCommonRuleRef extends BaseEntity implements Serializable {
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
     * 规则id
     */
    @ApiModelProperty(value = "规则id")
    private Long ruleId;

    /**
     * 删除标记(Y-是,N-否)
     */
    @ApiModelProperty(value = "删除标记(Y-是,N-否)")
    private Integer delFlag;
}