package cn.wilmar.acrc.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.dto
 * @className: AcrcStacFormNotDetail
 * @description: 赊销客户应收清账申请
 * @author: guofeng5
 * @createAt: 2024-05-20 11:49
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-05-20 11:49
 * @comments: 客户无明细业务发起流程结构
 * @version: V1.0
 */
@Data
@ApiModel(value = "AcrcStacFormNotDetail", description = "清账流程，客户无明细业务，按组保存RV单应收明细数据")
public class AcrcStacFormNotDetail implements Serializable {
    @NotEmpty(message = "客户无明细业务，按组保存RV单应收明细数据不能为空")
    @ApiModelProperty(value = "客户无明细业务，按组保存RV单应收明细数据")
    private List<AcrcStacForm> stacFormList;
    @ApiModelProperty(value = "分组编码")
    private List<String> groupNoList;
    @ApiModelProperty(value = "清空修正金额，默认为空，为clear时，清空修正金额")
    private String clearModifyAmount;
}