
package cn.wilmar.voucher.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 凭证映射配置表头信息
 */
@ApiModel(value = "凭证映射配置表头信息")
@Data
public class VoucherCfgRefHeaderInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 启用条件
     */
    @ApiModelProperty(value = "启用条件")
    private Integer isCondition;

    /**
     * 启用优先级
     */
    @ApiModelProperty(value = "启用优先级")
    private Integer isPriority;

    /**
     * 源数据
     */
    @ApiModelProperty(value = "源数据")
    private List<VoucherCfgRefFieldInfo> source;

    /**
     * 目标数据
     */
    @ApiModelProperty(value = "目标数据")
    private List<VoucherCfgRefFieldInfo> target;
}