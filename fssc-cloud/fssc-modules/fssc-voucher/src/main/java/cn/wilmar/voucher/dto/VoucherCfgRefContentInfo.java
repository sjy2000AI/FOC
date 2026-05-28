
package cn.wilmar.voucher.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 凭证映射配置内容信息
 */
@ApiModel(value = "凭证映射配置内容信息")
@Data
public class VoucherCfgRefContentInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 条件
     */
    @ApiModelProperty(value = "条件")
    private ContentCondition condition;

    /**
     * 优先级
     */
    @ApiModelProperty(value = "优先级")
    private Integer priority;

    /**
     * 源数据
     */
    @ApiModelProperty(value = "源数据")
    private List<VoucherCfgRefFieldInfo> source;

    /**
     * 目标数据
     */
    @ApiModelProperty(value = "目标数据")
    private List<VoucherCfgRefFieldInfo> target;

    /**
     * 条件表达式
     */
    @ApiModelProperty(value = "条件表达式")
    private List<Condition> conditionList;

    @ApiModel(value = "凭证映射配置内容条件")
    @Data
    public static class ContentCondition implements Serializable {
        private static final long serialVersionUID = 1L;
        /**
         * 规则
         */
        @ApiModelProperty(value = "规则")
        private String originRule;
        /**
         * 规则表达式
         */
        @ApiModelProperty(value = "规则表达式")
        private String ruleExp;
    }
}