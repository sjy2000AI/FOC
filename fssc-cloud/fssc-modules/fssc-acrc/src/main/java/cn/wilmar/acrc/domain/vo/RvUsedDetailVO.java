package cn.wilmar.acrc.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: RvUsedDetailVO
 * @Description: rv单已使用情况VO
 * @Author: yangmingrui
 * @CreateAt: 2025-08-09 11:51
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-08-09 11:51
 * @Comments: rv单已使用情况VO
 * @version: V1.0
 */
@Data
@ApiModel(value = "RvUsedDetailVO",description = "rv单已使用情况VO")
public class RvUsedDetailVO {

    @ApiModelProperty(value = "已使用金额")
    private BigDecimal usedAmt;

    @ApiModelProperty(value = "已使用业务ID")
    private List<String> bizIdList;

    @ApiModelProperty(value = "已使用流程状态")
    private List<String> procStatusList;
}
