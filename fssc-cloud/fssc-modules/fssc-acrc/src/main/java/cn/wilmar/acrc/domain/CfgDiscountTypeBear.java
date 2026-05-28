package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 票折扣款类型和差异承担方配置表
 * @author xinpu
 * @TableName cfg_discount_type_bear
 */
@TableName(value ="cfg_discount_type_bear")
@Data
public class CfgDiscountTypeBear extends BaseEntity implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "流程类型编码")
    @Excel(name = "流程类型编码")
    private String procType;

    @ApiModelProperty(value = "流程类型描述")
    @Excel(name = "流程类型描述")
    @TableField(exist = false)
    private String procTypeTxt;

    @ApiModelProperty(value = "扣款类型代码")
    @Excel(name = "扣款类型代码")
    private String deductionTypeCode;

    @ApiModelProperty(value = "扣款类型描述")
    @Excel(name = "扣款类型描述")
    @TableField(exist = false)
    private String deductionTypeTxt;

    @ApiModelProperty(value = "差异承担方编码")
    @Excel(name = "差异承担方编码")
    private String bearCode;

    @ApiModelProperty(value = "差异承担方描述")
    @Excel(name = "差异承担方描述")
    @TableField(exist = false)
    private String bearTxt;
}