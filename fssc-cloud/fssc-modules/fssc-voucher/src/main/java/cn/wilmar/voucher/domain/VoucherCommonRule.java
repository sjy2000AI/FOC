
package cn.wilmar.voucher.domain;

import cn.wilmar.voucher.dto.Condition;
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
import java.util.List;

/**
 * 凭证通用规则表
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "凭证通用规则")
@TableName(value = "voucher_common_rule")
@Data
public class VoucherCommonRule extends BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 规则名称
     */
    @ApiModelProperty(value = "规则名称")
    private String ruleName;

    /**
     * 规则类型(0-校验,1-赋值)
     */
    @ApiModelProperty(value = "规则类型(0-校验,1-赋值)")
    private Integer ruleType;

    /**
     * 规则
     */
    @ApiModelProperty(value = "规则")
    private String rule;

    /**
     * 规则表达式
     */
    @ApiModelProperty(value = "规则表达式")
    private String ruleExp;

    /**
     * 条件表达式
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "条件表达式")
    private List<Condition> conditionList;

    /**
     * 模板id
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "模板id")
    private Long templateId;
}