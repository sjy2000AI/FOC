package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.domain.AcrcFormConfirmationItem;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.domain.TableColumn;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: ConfirmationExportVO
 * @Description: 询证函导出数据VO
 * @Author: yangmingrui
 * @CreateAt: 2025-04-15 10:29
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-15 10:29
 * @Comments: 询证函导出数据VO
 * @version: V1.0
 */
@ApiModel("询证函导出ExcelVO")
@Data
public class ConfirmationExportVO implements Serializable  {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("查询条件")
    private ConfirmationQueryVO filter;

    @ApiModelProperty("行项目数据")
    private List<AcrcFormConfirmationItem> data;

    @ApiModelProperty("数据列")
    private List<TableColumn> columns;

    @ApiModelProperty("多值过滤条件")
    Map<String, MultiVauleFilterVo> multiFilters;

}
