package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.api.domain.AcrcFormMarketData;
import cn.wilmar.acrc.api.domain.AcrcFormSapData;
import lombok.Data;

import java.util.List;

@Data
public class AcrcFormBatchHeadVO {
    /**
     * 批次头信息
     */
    private AcrcFormBatchHead acrcFormBatchHead;
    /**
     * 我司批次信息
     */
    private List<AcrcFormSapData> acrcFormSapDataList;
    /**
     * 客户批次信息
     */
    private List<AcrcFormMarketData> acrcFormMarketDataList;
}
