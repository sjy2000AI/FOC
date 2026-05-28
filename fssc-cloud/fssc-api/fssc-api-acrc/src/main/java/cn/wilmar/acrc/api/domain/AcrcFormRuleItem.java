package cn.wilmar.acrc.api.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: Test
 * @Description: 智能对账系统配置对账规则信息
 * @Author: guofeng5
 * @CreateAt: 2023-12-27 17:18
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2023-12-27 17:18
 * @Comments: 智能对账系统配置对账规则信息
 * @version: V1.0
 */
@TableName(value ="acrc_form_rule_item")
@Data
@NoArgsConstructor
@ApiModel(value = "AcrcFormRuleItem", description = "智能对账系统配置对账规则信息")
public class AcrcFormRuleItem extends BaseEntity implements Serializable {
    /**
     * 主键
     */
    @ApiModelProperty(value = "主键", notes = "主键")
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 单据号
     */
    @ApiModelProperty(value = "单据号", notes = "单据号")
    private String businessId;

    /**
     * 对账规则
     */
    @ApiModelProperty(value = "对账规则", notes = "对账规则,多个对账规则使用逗号分隔", required = true)
    @NotBlank(message = "{ruleItem}{canNotEmpty}")
    private String balanceAccountRule;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}