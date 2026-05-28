package cn.wilmar.acrc.domain.vo;

import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @Description: 无法匹配流程根据字段查询我司单边数据入参
 * @Author: xinpu
 * @Date: 2024-05-29 12:13
 * @Version: v1.0
 **/
@ApiModel(value = "SapUnilateralDataVo", description = "无法匹配流程根据字段查询我司单边数据入参")
@Data
public class SapUnilateralDataVo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "业务单号")
    private String businessId;

    @ApiModelProperty(value = "过滤器")
    Map<String, MultiVauleFilterVo> filter;

    @ApiModelProperty(value = "排除提单清单")
    private List<MatchExcludedBolsVo> excludedBols;
}