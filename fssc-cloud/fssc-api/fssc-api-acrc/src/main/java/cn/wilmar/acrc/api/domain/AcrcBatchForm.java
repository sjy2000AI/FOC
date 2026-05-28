package cn.wilmar.acrc.api.domain;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: AcrcBatchForm
 * @Description: 对账平台表单类
 * @Author: yangmingrui
 * @CreateAt: 2024-01-03 17:05
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-01-03 17:05
 * @Comments: 包含抬头信息、我司数据、卖场数据、已匹配数据
 * @version: V1.0
 */
@Data
public class AcrcBatchForm implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    //对账批次号
    private String batchNo;
    //对账批次-抬头信息
    private AcrcFormBatchHead head;
    //对账批次-我司数据
    private List<AcrcFormSapData> sapList;
    //对账批次-客户数据
    private List<AcrcFormMarketData> mktList;
    //对账批次-已匹配数据
    private List<AcrcFormMatchedData> mtchList;
    //对账批次-已取消及标记删除数据
    private List<AcrcFormMarketDataDele> mktDeleList;
    //是否抓取最新的sap待对账数据
    private boolean fetchSapData;
    //是否从主库读取数据
    private boolean fromMaster;
    //不需要处理拆分及对账记录
    private boolean noNeedHandle;
    //票折合并数据
    private List<BillMergeDataDTO> billMergeData;


}
