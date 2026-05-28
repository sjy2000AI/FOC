package cn.wilmar.acrc.domain;

import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 红字确认单明细表实体类
 * @Author:
 * @Date:
 * @Version: v1.0
 */
@ApiModel(value = "acrc_red_letter_detail", description = "红字确认单明细表")
@Data
public class AcrcRedLetterDetail extends BaseEntity implements Serializable {

    @ApiModelProperty(value = "主键ID", required = true)
    private Long id;

    @ApiModelProperty(value = "抬头表ID", required = true)
    private Long headId;

    @ApiModelProperty(value = "行号", required = true)
    private String lineNumber;

    @ApiModelProperty(value = "项目名称", required = true)
    private String itemName;

    @ApiModelProperty(value = "规格型号")
    private String specifications;

    @ApiModelProperty(value = "单位")
    private String unit;

    @ApiModelProperty(value = "数量")
    private String quantity;

    @ApiModelProperty(value = "单价（不含税）")
    private String unitPriceWithoutTax;

    @ApiModelProperty(value = "金额（不含税）")
    private String amountWithoutTax;

    @ApiModelProperty(value = "税率")
    private String taxRate;

    @ApiModelProperty(value = "税额")
    private String taxAmount;
}
