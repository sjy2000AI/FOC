package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description:
 * @Author: xinpu
 * @Date: 2024-02-20 13:43
 * @Version: v1.0
 **/
@ApiModel(value = "ItGr", description = "ZDF理货数据")
@Data
public class TallyItGrDto implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @ApiModelProperty(value = "提单号码")
    @Alias("VBELN")
    private String vbeln;
    @ApiModelProperty(value = "提单项目")
    @Alias("POSNR")
    private int posnr;
    @ApiModelProperty(value = "实物退回数量，通威整数，支持三位小数")
    @Alias("ZTHSL")
    private BigDecimal zthsl;
    @ApiModelProperty(value = "结算数量，支持三位小数")
    @Alias("LGMNG")
    private BigDecimal lgmng;
    @ApiModelProperty(value = "单位")
    @Alias("UNITCODE_SAP")
    private String unitcodeSap;
    @ApiModelProperty(value = "备注")
    @Alias("REMARK")
    private String remark;
}