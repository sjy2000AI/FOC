package cn.wilmar.acrc.domain.dto;

import cn.wilmar.acrc.api.domain.AcrcFormMarketDataDele;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 对账报表查询结果
 * @date 2024/5/6 11:12
 */
@Data
public class AcrcBatchData {

    @ApiModelProperty(value = "对账报表卖场数据")
    private List<AcrcBatchMarketData> marketDataList;

    @ApiModelProperty(value = "对账报表我方数据")
    private List<AcrcBatchSapData> sapDataList;

    @ApiModelProperty(value = "客户未对账数据")
    private List<AcrcFormMarketDataDele> unAcctMktList;

    @ApiModelProperty(value =  "标记删除原因")
    private String markDeleteReason;

    @ApiModelProperty(value = "恢复类型")
    private String recoverType;

    @ApiModelProperty(value = "恢复批次号")
    private String recoverBatchNo;

    @ApiModelProperty(value = "是否校验弹窗信息", notes = "如果是true,会校验弹窗信息，如果返回消息不为空，需要给出弹窗二次确认")
    private boolean validateConfirmMsg;
}
