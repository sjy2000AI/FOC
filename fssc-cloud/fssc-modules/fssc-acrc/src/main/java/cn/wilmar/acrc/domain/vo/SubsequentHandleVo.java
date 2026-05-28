package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.domain.dto.DiffFormMatchDisDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Description: 盘盈亏和拆分入参类
 * @Author: xinpu
 * @Date: 2024-04-24 15:24
 * @Version: v1.0
 **/
@Data
public class SubsequentHandleVo {
    @ApiModelProperty(value = "处理类型", required = true)
    private String handleType;

    @ApiModelProperty(value = "提单号", required = true)
    private String bolNo;

    @ApiModelProperty(value = "新分组号", required = true)
    private int newGroupNo;

    @ApiModelProperty(value = "匹配备注", required = true)
    private String remark;

    @ApiModelProperty(value = "匹配原因清单", required = true)
    private List<String> handleOptions;

    @ApiModelProperty(value = "分组号清单", required = true)
    private List<Integer> groupNoList;

    @ApiModelProperty(value = "待处理数据", required = true)
    private List<DiffFormMatchDisDto> sapData;
}