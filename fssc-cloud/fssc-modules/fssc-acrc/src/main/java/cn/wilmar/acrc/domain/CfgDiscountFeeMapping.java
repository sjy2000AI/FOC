package cn.wilmar.acrc.domain;

import cn.wilmar.acrc.constant.AcrcConstant;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * 费用映射表
 * @TableName cfg_discount_fee_mapping
 */
@ApiModel(value = "CfgDiscountFeeMapping", description = "费用映射表")
@ExcelIgnoreUnannotated
@TableName(value ="cfg_discount_fee_mapping")
@Data
public class CfgDiscountFeeMapping extends BaseEntity implements Serializable {

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "id")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "销售组织")
    private String vkorg;

    @ApiModelProperty(value = "销售组织名称")
    @Excel(name = "销售组织", cellType = Excel.ColumnType.STRING, prompt = "销售组织")
    @TableField(exist = false)
    private String vkorgTxt;

    @ApiModelProperty(value = "系统")
    private String kdgrp;

    @ApiModelProperty(value = "系统名称")
    @Excel(name = "系统", cellType = Excel.ColumnType.STRING, prompt = "系统")
    @TableField(exist = false)
    private String kdgrpTxt;

    @ApiModelProperty(value = "扣款方式")
    private String deductionMethod;

    @ApiModelProperty(value = "扣款方式描述")
    @Excel(name = "扣款方式", cellType = Excel.ColumnType.STRING, prompt = "扣款方式")
    @TableField(exist = false)
    private String deductionMethodTxt;

    @ApiModelProperty(value = "厂编")
    private String cscode;

    @ApiModelProperty(value = "厂编描述")
    @Excel(name = "厂编", cellType = Excel.ColumnType.STRING, prompt = "厂编")
    @TableField(exist = false)
    private String csTxt;

    @ApiModelProperty(value = "账单扣费名称")
    @Excel(name = "账单扣费名称", cellType = Excel.ColumnType.STRING, prompt = "账单扣费名称")
    private String expenseName;

    @ApiModelProperty(value = "合同条款内容即合同费用名称")
    @Excel(name = "合同条款内容", cellType = Excel.ColumnType.STRING, prompt = "合同条款内容")
    private String contractTermsType;

    @ApiModelProperty(value = "费用投入小类")
    private String investSubCategory;

    @ApiModelProperty(value = "费用投入小类描述")
    @Excel(name = "费用投入小类", cellType = Excel.ColumnType.STRING, prompt = "费用投入小类")
    @TableField(exist = false)
    private String investSubCategoryTxt;

    public String toKeyString(){
        return String.join(AcrcConstant.STR_CONNECTOR,
                vkorg,
                kdgrp,
                deductionMethod,
                cscode,
                expenseName,
                contractTermsType,
                investSubCategory
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        CfgDiscountFeeMapping that = (CfgDiscountFeeMapping) o;

        return StringUtils.equals(toKeyString(), that.toKeyString());
    }

    @Override
    public int hashCode() {
        return Objects.hash(vkorg, kdgrp, deductionMethod, cscode,
                expenseName, contractTermsType, investSubCategory);
    }

}