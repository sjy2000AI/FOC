package cn.wilmar.acrc.domain.dto;

import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.api.domain.AcrcFormSapData;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 对账报表我方数据
 * @date 2024/5/6 11:21
 */
@ApiModel(value = "对账报表我方数据")
@Data
public class AcrcBatchSapData {

    @ApiModelProperty(value = "对账报表表头")
    private AcrcFormBatchHead head;

    @ApiModelProperty(value = "对账报表我方数据")
    private AcrcFormSapData sapData;
}
