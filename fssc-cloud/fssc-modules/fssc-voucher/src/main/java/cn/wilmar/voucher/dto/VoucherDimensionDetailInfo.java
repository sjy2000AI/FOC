package cn.wilmar.voucher.dto;

import cn.wilmar.voucher.domain.VoucherDimensionAttr;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 凭证维度明细信息
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "凭证维度明细信息")
@Data
public class VoucherDimensionDetailInfo extends VoucherDimensionAttr {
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
}
