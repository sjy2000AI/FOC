package cn.wilmar.acrc.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: InventoryQueryVO
 * @Description: 盘盈亏查询VO
 * @Author: yangmingrui
 * @CreateAt: 2024-06-06 10:05
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-06-06 10:05
 * @Comments: 盘盈亏查询VO
 * @version: V1.0
 */
@Data
@ApiModel("盘盈亏查询VO")
public class InventoryQueryVO extends BaseBatchVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("单据号")
    String businessId;

    @ApiModelProperty("物料号")
    String matnr;

    @ApiModelProperty("物料描述")
    String maktx;

    @ApiModelProperty("提单号")
    String bolNo;

}
