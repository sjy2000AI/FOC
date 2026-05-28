package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.domain.dto.DiffFormMatchDisDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Description: 处理无法匹配数据实体类
 * @Author: xinpu
 * @Date: 2024-01-11 16:29
 * @Version: v1.0
 **/
@ApiModel(value = "HandleMatchVo", description = "处理无法匹配数据实体类")
@Data
public class HandleMatchVo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @ApiModelProperty(value = "匹配备注", required = true)
    private String remark;

    @ApiModelProperty(value = "匹配原因清单", required = true)
    @NotNull(message = "{matchReason}{canNotEmpty}")
    private List<String> handleOptions;

    @ApiModelProperty(value = "分组号清单", required = true)
    private List<Integer> groupNoList;

    @ApiModelProperty(value = "待处理数据", required = true)
    @NotEmpty(message = "{items}{canNotEmpty}")
    private List<DiffFormMatchDisDto> sapData;
}
