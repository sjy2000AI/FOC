package cn.wilmar.acrc.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description: 账扣可关联对账批次Vo
 * @Author: xinpu
 * @Date: 2026-03-07 10:01
 * @Version: v1.0
 **/
@Data
public class StacFeeAcrcBatchVo {
    @ApiModelProperty("对账批次号")
    private String batchNo;
    
    @ApiModelProperty("结算单号")
    private String docNo;
    
    @ApiModelProperty("结算单含税金额")
    private BigDecimal stmtAmt;
}