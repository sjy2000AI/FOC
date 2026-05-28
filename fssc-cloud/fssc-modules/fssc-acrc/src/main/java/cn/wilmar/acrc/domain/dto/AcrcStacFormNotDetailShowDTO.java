package cn.wilmar.acrc.domain.dto;

import cn.wilmar.acrc.domain.StacFormRvDetail;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: AcrcStacFormNotDetailShowDTO
 * @description: 查询客户无明细表单数据
 * @author: guofeng5
 * @createAt: 2024-05-24 13:59
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-05-24 13:59
 * @comments: 查询客户无明细表单数据
 * @version: V1.0
 */
@Data
@ApiModel(value = "AcrcStacFormNotDetailShowDTO", description = "清账流程，客户无明细业务，按组查询RV单应收明细数据")
public class AcrcStacFormNotDetailShowDTO implements Serializable {
    @ApiModelProperty(value = "客户无明细业务，未处理RV单数据")
    private List<StacFormRvDetail> rvDetailList;
    @ApiModelProperty(value = "客户无明细业务，按组保存RV单应收明细数据")
    private List<AcrcStacNoDetailForm> stacFormList;
}