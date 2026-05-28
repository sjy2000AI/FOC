package cn.wilmar.acrc.domain.vo;

import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 保存物料映射关系入参Vo
 * @Author: xinpu
 * @Date: 2024-01-17 16:28
 * @Version: v1.0
 **/
@ApiModel(value = "MrtlMapVo", description = "保存物料映射关系入参Vo")
@Data
public class MrtlMapVo extends BaseEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "销售组织", required = true)
    @NotBlank(message = "{vkorg}{canNotEmpty}")
    private String vkorg;

    @ApiModelProperty(value = "事业部", required = true)
    @NotBlank(message = "{bu}{canNotEmpty}")
    private String bu;

    @ApiModelProperty(value = "客户编码", required = true)
    @NotBlank(message = "{kunnr}{canNotEmpty}")
    private String kunnr;

    @ApiModelProperty(value = "物料编码", required = true)
    @NotBlank(message = "{mrtl}{canNotEmpty}")
    private String mrtl;

    @ApiModelProperty(value = "转换系数", required = true)
    @NotNull(message = "{coefficient}{canNotEmpty}")
    @DecimalMin(value = "0.001", message = "{coefficient}{decimalMiniError}")
    private BigDecimal coefficient;
}
