package cn.wilmar.acrc.domain.vo;

import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 待理货行项目Vo
 * @Author: xinpu
 * @Date: 2024-01-16 16:27
 * @Version: v1.0
 **/
@ApiModel(value = "TallyItemVo", description = "待理货行项目Vo")
@Data
public class TallyItemVo extends BaseEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "序号", notes = "数据库唯一主键")
    @NotNull(message = "id不能为空")
    private Long id;

    @ApiModelProperty(value = "验收数量", required = true)
    @NotNull(message = "{tally.quantity}{canNotEmpty}")
    private BigDecimal quantity;
}