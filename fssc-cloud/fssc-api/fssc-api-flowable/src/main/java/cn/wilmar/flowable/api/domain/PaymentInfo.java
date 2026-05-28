package cn.wilmar.flowable.api.domain;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 公共字段的付款信息
 * @date 2024/4/14 9:28
 */
@ApiModel(value = "付款信息")
@Data
public class PaymentInfo implements Serializable {
    @Serial
    private static final long serialVersionUID = 2380581973917421510L;

    /**
     * 付款金额
     */
    @ApiModelProperty(value = "付款金额")
    private BigDecimal paymentAmount;
    /**
     * 收款方名称
     */
    @ApiModelProperty(value = "收款方名称")
    private String bankAccountName;
    /**
     * 收款人编码
     */
    @ApiModelProperty(value = "收款人编码")
    private String payee;
    /**
     * 收款人名称
     */
    @ApiModelProperty(value = "收款人名称")
    private String payeeTxt;
}
