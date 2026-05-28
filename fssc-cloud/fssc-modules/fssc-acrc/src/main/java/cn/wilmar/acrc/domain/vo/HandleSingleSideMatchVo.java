package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.domain.dto.DiffFormMatchDisDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Description: 处理无法匹配单据数据实体类
 * @Author: xinpu
 * @Date: 2026-02-03 15:29
 * @Version: v1.0
 **/

@ApiModel(value = "HandleSingleSideMatchVo", description = "处理无法匹配单据数据实体类")
@Data
public class HandleSingleSideMatchVo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "分组号清单", required = true)
    private List<Integer> groupNoList;

    @ApiModelProperty(value = "待处理数据", required = true)
    private List<DiffFormMatchDisDto> sapData;
}
