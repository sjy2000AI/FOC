package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcFormMarketDataDele;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_market_data_dele(对账平台-客户数据)】的数据库操作Service
* @createDate 2024-09-20 14:05:37
*/
public interface IAcrcFormMarketDataDeleService extends IService<AcrcFormMarketDataDele> {

    /**
     * @MethodName: coverMarketDataDele
     * @Description: 覆盖数据
     * @Author: yangmingrui
     * @Date: 2024/9/20 14:19
     * @param: list
     * @return: int
     */
    int coverMarketDataDele(List<AcrcFormMarketDataDele> list);

    /**
     * @MethodName: queryData
     * @Description: 从从库查询数据
     * @Author: yangmingrui
     * @Date: 2024/9/20 14:21
     * @param: batchNo 对账批次号
     * @param: sourceType 数据类型
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketDataDele>
     */
    List<AcrcFormMarketDataDele> queryData(String batchNo, String sourceType);

    /**
     * @MethodName: queryDataFromMaster
     * @Description: 从主库查询数据
     * @Author: yangmingrui
     * @Date: 2024/9/20 14:21
     * @param: batchNo 对账批次号
     * @param: sourceType 数据类型
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketDataDele>
     */
    List<AcrcFormMarketDataDele> queryDataFromMaster(String batchNo, String sourceType);

    /**
     * @MethodName: deleteDataByBatchNo
     * @Description: 根据批次号删除数据
     * @Author: yangmingrui
     * @Date: 2024/9/20 14:22
     * @param: batchNo 对账批次号
     * @return: int
     */
    int deleteDataByBatchNo(String batchNo);

}
