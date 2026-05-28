package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: RebateAchievementDataDTO
 * @Description: 返利达成信息数据
 * @Author: yangmingrui
 * @CreateAt: 2025-08-23 13:36
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-08-23 13:36
 * @Comments: 返利达成信息数据
 * @version: V1.0
 */
@Data
@ApiModel("返利达成信息数据")
public class RebateAchievementDataDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("返利达成坎级")
    BigDecimal rebateTier;

    @ApiModelProperty("返利达成坎级文字描述")
    String rebateTierTxt;

    @ApiModelProperty("返利达成比例")
    BigDecimal rebateRate;

    @ApiModelProperty("返利达成类型")
    String rebateType;

    @ApiModelProperty("合同费用可扣金额")
    BigDecimal contractDeductibleAmount;

}
