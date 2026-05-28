package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;

/**
 * 扣款类型及原因分类关联关系配置
 * @author yangmingrui
 * @TableName cfg_deduction_type_cause_relation
 */
@TableName(value ="cfg_deduction_type_cause_relation")
@ApiModel(value = "扣款类型及原因分类关联关系配置表", description = "款类型及原因分类关联关系信息")
@Data
public class CfgDeductionTypeCauseRelation extends BaseEntity implements Serializable {

    @ApiModelProperty(value = "行项目id")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "序号")
    @TableField(exist = false)
    @Excel(name = "序号", cellType = Excel.ColumnType.NUMERIC, prompt = "序号")
    private int itemNo;

    @ApiModelProperty(value = "流程类型编码")
    @Excel(name = "流程类型编码")
    @NotBlank(message = "流程类型编码不能为空")
    private String procType;

    @ApiModelProperty(value = "流程类型描述")
    @Excel(name = "流程类型描述")
    @TableField(exist = false)
    private String procTypeTxt;

    @ApiModelProperty(value = "扣款类型代码")
    @Excel(name = "扣款类型代码", cellType = Excel.ColumnType.STRING, prompt = "扣款类型代码")
    @NotBlank(message = "扣款类型代码不能为空")
    private String deductionTypeCode;

    @ApiModelProperty(value = "扣款类型描述")
    @Excel(name = "扣款类型描述", cellType = Excel.ColumnType.STRING, prompt = "扣款类型描述")
    @TableField(exist = false)
    private String deductionTypeTxt;

    @ApiModelProperty(value = "原因分类代码")
    @Excel(name = "原因分类代码", cellType = Excel.ColumnType.STRING, prompt = "原因分类代码")
    @NotBlank(message = "原因分类代码不能为空")
    private String causeCategoryCode;

    @ApiModelProperty(value = "原因分类描述")
    @Excel(name = "原因分类描述", cellType = Excel.ColumnType.STRING, prompt = "原因分类描述")
    @TableField(exist = false)
    private String causeCategoryTxt;

    @ApiModelProperty(value = "金额类型代码", notes = "-1:负数；0：不限制；1：正数；")
    @Excel(name = "金额类型代码", cellType = Excel.ColumnType.NUMERIC, prompt = "金额类型代码")
    @NotNull(message = "金额类型代码不能为空")
    private int amountTypeCode;

    @ApiModelProperty(value = "金额类型描述")
    @Excel(name = "金额类型描述", cellType = Excel.ColumnType.STRING, prompt = "金额类型描述")
    @TableField(exist = false)
    private String amountTypeTxt;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}