
package cn.wilmar.voucher.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 凭证映射配置字段信息
 */
@ApiModel(value = "凭证映射配置字段信息")
@Data
public class VoucherCfgRefFieldInfo implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 字段ID
     */
    @ApiModelProperty(value = "字段ID")
    private String fieldId;

    /**
     * 字段名称
     */
    @ApiModelProperty(value = "字段名称")
    private String fieldName;

    /**
     * 字段位置
     */
    @ApiModelProperty(value = "字段位置")
    private String fieldPosition;

    /**
     * 字段值
     */
    @ApiModelProperty(value = "字段值")
    private String fieldValue;

    /**
     * 字段值名称
     */
    @ApiModelProperty(value = "字段值名称")
    private String valueName;

    /**
     * 字段来源
     */
    @ApiModelProperty(value = "字段来源")
    private String fieldDataSource;

    /**
     * 字段来源类型
     */
    @ApiModelProperty(value = "字段来源类型")
    private String fieldDataSourceType;

    /**
     * 字段类型
     */
    @ApiModelProperty(value = "字段类型")
    private String fieldType;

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
}