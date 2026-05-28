package cn.wilmar.acrc.domain;

import cn.hutool.core.annotation.Alias;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.diff.domain.vo
 * @ClassName: InventoryWsDetail
 * @Description: 盘盈亏接口入参明细
 * @Author: yangmingrui
 * @CreateAt: 2024-03-24 16:43
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-24 16:43
 * @Comments: 盘盈亏接口入参明细
 * @version: V1.0
 */
@ApiModel(value = "盘盈亏接口入参", description = "包含盘盈亏接口入参所有字段")
@Data
public class InventoryWsDetail implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "每笔凭证的唯一id")
    @Alias("INTID")
    private String intid;
    @ApiModelProperty(value = "盘盈亏单号")
    @Alias("ZPYKNO")
    private String zpykno;
    @ApiModelProperty(value = "盘盈亏行号")
    @Alias("ZPYKSNR")
    private String zpyksnr;
    @ApiModelProperty(value = "对账批次号")
    @Alias("ZDZPCID")
    private String zdzpcid;
    @ApiModelProperty(value = "盘盈亏标记")
    @Alias("ZPYPK")
    private String zpypk;
    @ApiModelProperty(value = "调整原因")
    @Alias("ZAUGRU")
    private String zaugru;
    @ApiModelProperty(value = "外围系统ID")
    @Alias("SYSID")
    private String sysid;
    @ApiModelProperty(value = "调整物料号")
    @Alias("ZMATNR")
    private String zmatnr;
    @ApiModelProperty(value = "调整数量")
    @Alias("ZLGMNG")
    private BigDecimal zlgmng;
    @ApiModelProperty(value = "调整数量单位")
    @Alias("ZVRKME")
    private String zvrkme;
    @ApiModelProperty(value = "调整单价")
    @Alias("ZKZWI")
    private BigDecimal zkzwi;
    @ApiModelProperty(value = "系统发票号")
    @Alias("ZVBELN")
    private String zvbeln;
    @ApiModelProperty(value = "系统发票行项目号")
    @Alias("ZPOSNR")
    private String zposnr;
    @ApiModelProperty(value = "源销售订单号")
    @Alias("ZAUBEL")
    private String zaubel;
    @ApiModelProperty(value = "源销售订单行项目号")
    @Alias("ZAUPOS")
    private String zaupos;
    @ApiModelProperty(value = "源销售提单号")
    @Alias("ZVGBEL")
    private String zvgbel;
    @ApiModelProperty(value = "源销售提单行项目号")
    @Alias("ZVGPOS")
    private String zvgpos;
    @ApiModelProperty(value = "备注1")
    @Alias("ZBZ1")
    private String zbz1;
    @ApiModelProperty(value = "备注2")
    @Alias("ZBZ2")
    private String zbz2;

}
