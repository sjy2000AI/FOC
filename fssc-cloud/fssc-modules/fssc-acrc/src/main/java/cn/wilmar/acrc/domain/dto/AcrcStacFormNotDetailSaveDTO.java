package cn.wilmar.acrc.domain.dto;

import cn.wilmar.acrc.domain.StacFormRvDetail;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: AcrcStacFormNotDetailSaveDTO
 * @description: 清账流程-客户无明细业务-保存DTO
 * @author: guofeng5
 * @createAt: 2024-05-22 18:10
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-05-22 18:10
 * @comments: 清账流程-客户无明细业务-保存DTO
 * @version: V1.0
 */
@Data
@ApiModel(value = "AcrcStacFormNotDetailSaveDTO", description = "清账流程，客户无明细业务，按组保存RV单应收明细数据")
public class AcrcStacFormNotDetailSaveDTO {
    @ApiModelProperty(value = "客户无明细业务，未处理RV单数据")
    private List<StacFormRvDetail> rvDetailList;
    @ApiModelProperty(value = "客户无明细业务，按组保存RV单应收明细数据")
    private List<AcrcStacForm> stacFormList;
}