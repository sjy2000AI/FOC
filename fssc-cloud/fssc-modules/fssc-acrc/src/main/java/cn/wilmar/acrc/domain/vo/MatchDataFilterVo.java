package cn.wilmar.acrc.domain.vo;

import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.domain.TableColumn;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;

/**
 * @Description: 无法匹配流程行项目数据查询类
 * @Author: xinpu
 * @Date: 2024-02-01 14:25
 * @Version: v1.0
 **/
@ApiModel(value = "MatchDataFilterVo", description = "无法匹配流程行项目数据查询类")
@Data
public class MatchDataFilterVo {
    @ApiModelProperty(value = "业务单号", required = true)
    @NotBlank(message = "{businessid}{canNotEmpty}")
    String businessId;
    @ApiModelProperty(value = "标签类型，行项目数据类型：T-未理货，U-待确认，M-已匹配，C-已取消")
    String tabType;
    @ApiModelProperty(value = "过滤器")
    Map<String, MultiVauleFilterVo> filter;
    @ApiModelProperty(value = "每页显示的行数")
    int pageSize;
    @ApiModelProperty(value = "是否待办打开")
    String openByUwl;
    @ApiModelProperty(value = "Excel需要导出的列")
    List<TableColumn> columns;
}
