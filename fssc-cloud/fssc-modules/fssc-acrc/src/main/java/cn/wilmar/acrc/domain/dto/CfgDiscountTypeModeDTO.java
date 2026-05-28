package cn.wilmar.acrc.domain.dto;

import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 票折扣款类型和处理方式配置表上传模板
 * @author xinpu
 */
@Data
@NoArgsConstructor
public class CfgDiscountTypeModeDTO extends BaseEntity implements Serializable {

    @ApiModelProperty(value = "流程类型编码")
    @Excel(name = "流程类型", cellType = Excel.ColumnType.STRING, prompt = "流程类型")
    private String procType;

    @ApiModelProperty(value = "扣款类型代码")
    @Excel(name = "扣款类型", cellType = Excel.ColumnType.STRING, prompt = "扣款类型")
    private String deductionTypeCode;

    @ApiModelProperty(value = "处理方式编码")
    @Excel(name = "处理方式", cellType = Excel.ColumnType.STRING, prompt = "处理方式")
    private String discountModeCode;

    @ApiModelProperty(value = "金额类型代码")
    @Excel(name = "金额类型", cellType = Excel.ColumnType.NUMERIC, prompt = "金额类型")
    private Integer amountTypeCode;

    @ApiModelProperty(value = "订单原因编码")
    @Excel(name = "订单原因", cellType = Excel.ColumnType.STRING, prompt = "订单原因")
    private String orderTypeCode;

//    @ApiModelProperty(value = "是否默认处理方式")
//    @Excel(name = "是否默认处理方式", cellType = Excel.ColumnType.STRING, prompt = "是否默认处理方式")
//    private boolean discountModeDefault;

    @Serial
    private static final long serialVersionUID = 1L;
}