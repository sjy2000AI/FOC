
package cn.wilmar.voucher.domain;

import cn.hutool.json.JSONUtil;
import cn.wilmar.voucher.constants.CommonConstants;
import cn.wilmar.voucher.dto.Condition;
import cn.wilmar.voucher.dto.DynamicClassField;
import cn.wilmar.voucher.dto.RuleInfo;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;

/**
 * 凭证字段规则表
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "凭证字段规则")
@TableName(value = "voucher_field_rule")
@Data
public class VoucherFieldRule extends BaseEntity implements Serializable, DynamicClassField {
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 字段取值类型(0-单据取值,1-固定值,2-条件取值,3-映射取值,4-代码取值)
     */
    @ApiModelProperty(value = "字段取值类型(0-单据取值,1-固定值,2-条件取值,3-映射取值,4-代码取值)")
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

    /**
     * 字段id
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "字段id")
    private String fieldId;

    /**
     * 字段名称
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "字段名称")
    private String fieldName;

    /**
     * 字段位置(1:凭证抬头；2:凭证行项目)
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "字段位置(1:凭证抬头；2:凭证行项目)")
    private Integer fieldPosition;

    /**
     * 借贷方向(1:借方；2:贷方)
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "分录区类型(1:借方；2:贷方)")
    private String entryAreaType;

    /**
     * 分录区名称
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "分录区名称")
    private String entryAreaName;

    /**
     * 分录区行号
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "分录区行号")
    private Integer pos;

    /**
     * 分录行描述
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "分录行描述")
    private String entryAreaDesc;

    /**
     * 模板名称
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "模板名称")
    private String templateName;

    @Override
    public String getDynamicField() {
        return fieldId;
    }

    @Override
    public String getCacheKey() {
        return id + CommonConstants.DOLLAR + fieldId + CommonConstants.DOLLAR
                + (Objects.nonNull(fieldPosition) ? fieldPosition : "") + CommonConstants.DOLLAR
                + (StringUtils.isNotBlank(entryAreaType) ? entryAreaType : "") + CommonConstants.DOLLAR
                + (Objects.nonNull(pos) && pos > 0 ? pos : "") + CommonConstants.DOLLAR
                + (StringUtils.isNotBlank(fieldName) ? fieldName : "");
    }

    @Override
    public Object getFieldValue() {
        if (Objects.isNull(this.ruleType)) {
            return this.getRule();
        }
        if (this.ruleType == 2) {
            StringJoiner stringJoiner = new StringJoiner(CommonConstants.SEMICOLON);
            List<Condition> conditionList = JSONUtil.toList(this.getRule(), Condition.class);
            conditionList.forEach(condition -> {
                List<Condition.ConditionItem> conditions = condition.getConditions();
                List<Condition.ConditionItem> results = condition.getResults();
                StringJoiner c = new StringJoiner(" ");
                conditions.forEach(conditionItem -> {
                    c.add(conditionItem.getName());
                });
                StringJoiner r = new StringJoiner(" ");
                results.forEach(conditionItem -> {
                    r.add("\r\n"+conditionItem.getName());
                });
                stringJoiner.add("如果:" + c + ",那么:" + r);
            });
            return stringJoiner.toString();
        }
        RuleInfo ruleInfo = JSONUtil.toBean(this.getRule(), RuleInfo.class);
        return ruleInfo.getName();
    }

    @Override
    public String getDynamicFieldName() {
        if (Objects.isNull(fieldPosition)) {
            return fieldName;
        }
        return (fieldPosition == 1 ? "凭证抬头" : "凭证行项目") + CommonConstants.UNDERLINE + fieldName;
    }

    /**
     * 排序用于导出文件字段排序
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "排序")
    private Integer sort;

    @Override
    public Integer getSort() {
        if (Objects.isNull(sort)) {
            return Integer.MAX_VALUE;
        }
        return sort;
    }
}