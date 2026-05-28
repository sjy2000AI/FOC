package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;

/**
 * 票折扣款类型和处理方式配置表
 * @author xinpu
 * @TableName cfg_discount_type_mode
 */
@TableName(value = "cfg_discount_type_mode", autoResultMap = true)
@Data
public class CfgDiscountTypeMode extends BaseEntity implements Serializable {
    @ApiModelProperty(value = "序号", notes = "数据库主键")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "流程类型编码")
    @Excel(name = "流程类型", cellType = Excel.ColumnType.STRING, prompt = "流程类型")
    @NotBlank(message = "流程类型编码不能为空")
    private String procType;

    @ApiModelProperty(value = "流程类型描述")
    @TableField(exist = false)
    private String procTypeTxt;

    @ApiModelProperty(value = "扣款类型代码")
    @Excel(name = "扣款类型", cellType = Excel.ColumnType.STRING, prompt = "扣款类型")
    @NotBlank(message = "扣款类型代码不能为空")
    private String deductionTypeCode;

    @ApiModelProperty(value = "扣款类型描述")
    @TableField(exist = false)
    private String deductionTypeTxt;

    @ApiModelProperty(value = "处理方式编码")
    @Excel(name = "处理方式", cellType = Excel.ColumnType.STRING, prompt = "处理方式")
    private String discountModeCode;

    @ApiModelProperty(value = "处理方式描述")
    @TableField(exist = false)
    private String discountModeTxt;

    @ApiModelProperty(value = "金额类型代码")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    @Excel(name = "金额类型", cellType = Excel.ColumnType.NUMERIC, prompt = "金额类型", readConverterExp = "-1=负数,0=不限,1=正数")
    private Integer amountTypeCode;

    @ApiModelProperty(value = "金额类型描述", notes = "-1=负数,0=不限,1=正数")
    @TableField(exist = false)
    private String amountTypeTxt;

    @ApiModelProperty(value = "订单原因编码")
    @Excel(name = "订单原因", cellType = Excel.ColumnType.STRING, prompt = "订单原因")
    private String orderTypeCode;

    @ApiModelProperty(value = "订单原因描述")
    @TableField(exist = false)
    private String orderTypeTxt;

    @ApiModelProperty(value = "是否默认处理方式")
    @Excel(name = "是否默认处理方式", cellType = Excel.ColumnType.STRING, prompt = "是否默认处理方式",readConverterExp = "false=否,true=是")
    private boolean discountModeDefault;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}