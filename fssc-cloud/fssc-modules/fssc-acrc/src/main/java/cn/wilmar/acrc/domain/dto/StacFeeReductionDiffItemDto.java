package cn.wilmar.acrc.domain.dto;

import com.ruoyi.common.log.annotation.Log;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Description: 账扣费用触发扣费差异审批流程行项目Dto
 * @Author: xinpu
 * @Date: 2026-03-07 11:01
 * @Version: v1.0
 **/
@Data
public class StacFeeReductionDiffItemDto {
    @ApiModelProperty("账扣费用明细的id")
    private Long stacFeeItemId;
    
    @ApiModelProperty("账单扣费明细的扣款类型")
    private String deductionType;

    @ApiModelProperty("扣费差异数据行号")
    private BigDecimal itemIndex;

    @ApiModelProperty("账单扣费名称")
    private String deductionName;

    @ApiModelProperty("扣费金额，扣费金额（含税）或拆分金额")
    private BigDecimal amount;
    
    @ApiModelProperty("扣费金额（含税）")
    private BigDecimal deductionAmount;
    
    @ApiModelProperty("拆分金额")
    private BigDecimal splitAmount;

    @ApiModelProperty("处理方式")
    private String handleType;

    @ApiModelProperty("原因分类")
    private String reasonCategory;

    @ApiModelProperty("备注")
    private String remark;
}