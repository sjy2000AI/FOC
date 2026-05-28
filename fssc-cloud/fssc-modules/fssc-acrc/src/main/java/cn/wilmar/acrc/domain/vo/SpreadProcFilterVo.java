package cn.wilmar.acrc.domain.vo;

import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * @Description: 价差差异数据过滤类
 * @Author: xinpu
 * @Date: 2024-04-21 9:00
 * @Version: v1.0
 **/
@ApiModel(value = "SpreadProcFilterVo", description = "价差差异数据过滤类")
@Data
public class SpreadProcFilterVo {
    @ApiModelProperty(value = "差异数据类型")
    private String procType;
    @ApiModelProperty(value = "过滤条件")
    private Map<String, MultiVauleFilterVo> filters;
}