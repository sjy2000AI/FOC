package cn.wilmar.diff.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Description: KMIS价策单入参类
 * @Author: xinpu
 * @Date: 2024-01-26 16:11
 * @Version: v1.0
 **/
@ApiModel(value = "KmisPriceStrategyVo", description = "KMIS价策单入参类")
@Data
public class KmisPriceStrategyVo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "KMIS传输流水号", required = true)
    private String batch;

    @ApiModelProperty(value = "传输时间戳", required = true)
    private String timestamp;
    
    @ApiModelProperty(value = "数据来源-中台必传：MDP")
    private String dataSource;

    @ApiModelProperty(value = "mule的trans_id")
    private String transId;

    @ApiModelProperty(value = "价策单数据", required = true)
    private List<KmisPriceStrategyItemVo> pricing;
}