package cn.wilmar.acrc.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Description: 无法匹配流程查询我司单边数据时排除提单数据入参
 * @Author: xinpu
 * @Date: 2024-05-29 12:22
 * @Version: v1.0
 **/
@ApiModel(value = "MatchExcludedBolsVo", description = "无法匹配流程查询我司单边数据时排除提单数据入参")
@Data
public class MatchExcludedBolsVo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "提单号")
    private String bolNo;

    @ApiModelProperty(value = "提单行项目")
    private String bolItemNo;

    @ApiModelProperty(value = "系统发票")
    private String sysInvoice;
}