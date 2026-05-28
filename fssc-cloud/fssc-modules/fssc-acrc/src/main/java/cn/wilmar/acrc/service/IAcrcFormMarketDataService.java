package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcFormMarketData;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_market_data(对账平台-客户数据)】的数据库操作Service
 * @createDate 2024-01-03 16:54:04
 */
public interface IAcrcFormMarketDataService extends IService<AcrcFormMarketData> {

    /**
     * @MethodName: queryFormMarketData
     * @Description: 查询对账批次客户数据
     * @Author: yangmingrui
     * @Date: 2024/1/4 10:18
     * @param: batchNo 对账批次号
     * @param: sourceType 数据来源：U-未匹配；MD-已匹配
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormMarketData>
     */
    List<AcrcFormMarketData> queryFormMarketData(String batchNo, String sourceType);

    /**
     * @MethodName: queryFormMarketDataFromMaster
     * @Description: 从主库查询对账批次客户数据
     * @Author: yangmingrui
     * @Date: 2024/1/4 10:18
     * @param: batchNo 对账批次号
     * @param: sourceType 数据来源：U-未匹配；MD-已匹配
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormMarketData>
     */
    List<AcrcFormMarketData> queryFormMarketDataFromMaster(String batchNo, String sourceType);

    /**
     * @MethodName: getDataByGrpNoFromMaster
     * @Description: 根据组号查询客户数据
     * @Author: yangmingrui
     * @Date: 2025/11/3 21:06
     * @param: batchNo
     * @param: sourceType
     * @param: groupNoList
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketData>
     */
    List<AcrcFormMarketData> getDataByGrpNoFromMaster(String batchNo, String sourceType, List<Integer> groupNoList);

    /**
     * @MethodName: deleteMarketDataByBatchNo
     * @Description: 删除客户数据
     * @Author: yangmingrui
     * @Date: 2024/1/4 12:19
     * @param: batchNo 对账批次号
     * @return: int
     */
    int deleteMarketDataByBatchNo(String batchNo);

    /**
     * @MethodName: queryCustData
     * @Description: 查询客户数据
     * @Author: yangmingrui
     * @Date: 2024/1/15 12:52
     * @param: batchNoList
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketData>
     */
    List<AcrcFormMarketData> queryCustData(List<String> batchNoList);

    /**
     * @MethodName: queryCustDataByUuid
     * @Description: 根据uuid查询客户数据
     * @Author: yangmingrui
     * @Date: 2024/11/12 22:52
     * @param: uuidList
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketData>
     */
    List<AcrcFormMarketData> queryCustDataByUuid(List<String> uuidList);

    /**
     * @MethodName: queryDataByMtchNo
     * @Description: 根据匹配单号查询数据
     * @Author: yangmingrui
     * @Date: 2024/1/17 13:45
     * @param: matchNoList
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketData>
     */
    List<AcrcFormMarketData> queryDataByMtchNo(List<String> matchNoList);

    /**
     * @MethodName: coverMarketData
     * @Description: 覆盖数据
     * @Author: yangmingrui
     * @Date: 2024/8/15 15:12
     * @param: list
     * @return: int
     */
    int coverMarketData(List<AcrcFormMarketData> list);

}
