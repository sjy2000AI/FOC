package cn.wilmar.acrc.domain.dto;

import com.ruoyi.common.core.domain.TableColumn;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 费用确认流程跟进表导出参数（含自定义字段）
 *
 * @author xinpu
 * @date 2026/03/31
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "CostConfirmTrackingExportDTO", description = "费用确认流程跟进表导出参数")
public class CostConfirmTrackingExportDTO extends CostConfirmTrackingQueryDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 自定义导出字段列表（使用公共类 TableColumn）
     * [{label: "列标题", key: "字段prop", index: 0}]
     */
    @ApiModelProperty(value = "自定义导出字段列表")
    private List<TableColumn> columns;
}
