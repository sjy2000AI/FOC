package cn.wilmar.acrc.domain;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Author: liuliwen
 * @Date: 2025-05-15 10:14
 * @Description: 客户未对账明细
 * @Version: 1.0
 */
@ApiModel(value = "AcrcInvAcctrecnclCstmr", description = "客户未对账接口返回结果")
@Data
public class AcrcInvAcctrecnclCstmr implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "总数")
    private long total;

    @ApiModelProperty(value = "当前页码")
    private long pageNo;

    @ApiModelProperty(value = "每页数量")
    private long pageSize;

    @ApiModelProperty(value = "客户未对账明细", required = true)
    private List<AcrcInvAcctrecnclCstmrItem> data;

}
