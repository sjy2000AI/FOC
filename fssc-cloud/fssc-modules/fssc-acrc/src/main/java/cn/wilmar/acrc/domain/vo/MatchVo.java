package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.api.domain.DiffFormBatchHead;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;

/**
 * @Description: 无法匹配Vo
 * @Author: xinpu
 * @Date: 2024-01-02 15:15
 * @Version: v1.0
 **/
@ApiModel(value = "MatchVo", description = "无法匹配Vo")
@Data
public class MatchVo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "表头数据", required = true)
    @Valid
    @NotNull(message = "{head}{canNotEmpty}")
    private CommCcpHead head;

    @ApiModelProperty(value = "对账业务表头数据", required = true)
    @Valid
    @NotNull(message = "{formBatchHead}{canNotEmpty}")
    private DiffFormBatchHead formBatchHead;
}
