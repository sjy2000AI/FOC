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
 * @Description: 我司未开票明细-对账批次汇总
 * @Version: 1.0
 */
@Data
@ApiModel(value = "AcrcInvcngOurcmpnySum", description = "我司未开票明细-对账批次汇总接口返回结果")
public class AcrcInvcngOurcmpnySum implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "总数")
    private long total;

    @ApiModelProperty(value = "当前页码")
    private long pageNo;

    @ApiModelProperty(value = "每页数量")
    private long pageSize;

    @ApiModelProperty(value = "客户未对账明细", required = true)
    private List<AcrcInvcngOurcmpnySumItem> data;

}
