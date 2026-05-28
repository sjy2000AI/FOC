package cn.wilmar.acrc.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: MaterialGrossProfitOccupationVO
 * @Description: 物料毛利占用情况
 * @Author: yangmingrui
 * @CreateAt: 2024-12-23 21:42
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-12-23 21:42
 * @Comments: 物料毛利占用情况VO
 * @version: V1.0
 */
@Data
@ApiModel("物料毛利占用情况VO")
public class MaterialGrossProfitOccupationVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "对账批次号")
    private String sumname;

    @ApiModelProperty(value = "物料号&归属项目组&产线")
    private String sumid;

    @ApiModelProperty(value = "占用金额")
    private BigDecimal sumAmount;

    @ApiModelProperty(value = "公司代码")
    private String note;
}
