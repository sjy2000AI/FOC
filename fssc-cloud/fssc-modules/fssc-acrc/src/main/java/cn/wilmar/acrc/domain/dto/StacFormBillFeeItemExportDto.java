package cn.wilmar.acrc.domain.dto;

import cn.wilmar.acrc.domain.StacFormBillFeeItem;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.domain.TableColumn;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * @Description: 账扣费用账扣明细导出请求类
 * @Author: xinpu
 * @Date: 2026-03-04 13:08
 * @Version: v1.0
 **/
@ApiModel(description = "账扣费用账扣明细导出请求类")
@Data
public class StacFormBillFeeItemExportDto {
    @ApiModelProperty("待导出数据，有值时仅导出数据，不再查询")
    private List<StacFormBillFeeItem> data;

    @ApiModelProperty("过滤条件")
    Map<String, MultiVauleFilterVo> filter;
    
    @ApiModelProperty(value = "导出列信息", required = true)
    @Valid
    @NotNull(message = "导出列信息不能为空")
    private List<TableColumn> columns;
}