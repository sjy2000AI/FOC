package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @Description: 红字确认单抬头表实体类
 * @Author:
 * @Date:
 * @Version: v1.0
 */
@ApiModel(value = "acrc_red_letter_head", description = "红字确认单抬头表")
@Data
public class AcrcRedLetterHead extends BaseEntity implements Serializable {

    @ApiModelProperty(value = "主键ID", required = true)
    private Long id;

    @ApiModelProperty(value = "红字确认单编号", required = true)
    private String redLetterNumber;

    @ApiModelProperty(value = "红字确认单状态")
    private String redLetterStatus;

    @ApiModelProperty(value = "价税合计")
    private String totalAmountWithTax;

    @ApiModelProperty(value = "合计不含税金额")
    private String totalAmountWithoutTax;

    @ApiModelProperty(value = "合计税额")
    private String totalTaxAmount;

    @ApiModelProperty(value = "红冲原因")
    private String reversalReason;

    @ApiModelProperty(value = "蓝字发票号")
    private String blueInvoiceNumber;

    @ApiModelProperty(value = "销方税号")
    private String sellerTaxNo;

    @ApiModelProperty(value = "购方税号")
    private String buyerTaxNo;

    @ApiModelProperty(value = "开票状态")
    private String billingStatus;

    @TableField(exist = false)
    private List<AcrcRedLetterDetail> detailList;
}
