package cn.wilmar.diff.api.domain.vo;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.diff.api.domain.DiffFormBatchHead;
import cn.wilmar.diff.api.domain.DiffFormMatchAll;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Description: 无法匹配Vo
 * @Author: xinpu
 * @Date: 2024-01-02 15:15
 * @Version: v1.0
 **/
@ApiModel(value = "MatchVo", description = "无法匹配Vo：包含表头数据和行项目数据")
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

    @ApiModelProperty(value = "行项目数据", required = true)
    @Valid
    @NotEmpty(message = "{items}{canNotEmpty}")
    private List<DiffFormMatchAll> items;

}
