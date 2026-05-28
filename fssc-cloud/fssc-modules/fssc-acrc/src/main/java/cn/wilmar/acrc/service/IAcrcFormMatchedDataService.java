package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcFormMatchedData;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_matched_data(对账平台_已匹配数据)】的数据库操作Service
 * @createDate 2024-01-03 16:54:04
 */
public interface IAcrcFormMatchedDataService extends IService<AcrcFormMatchedData> {

    /**
     * @MethodName: queryFormMatchedData
     * @Description: 查询对账批次已匹配数据
     * @Author: yangmingrui
     * @Date: 2024/1/4 10:20
     * @param: batchNo 对账批次号
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormMatchedData>
     */
    List<AcrcFormMatchedData> queryFormMatchedData(String batchNo);

    /**
     * @MethodName: deleteMatchedDataByBatchNo
     * @Description: 删除已匹配数据
     * @Author: yangmingrui
     * @Date: 2024/1/4 12:20
     * @param: batchNo 对账批次号
     * @return: int
     */
    int deleteMatchedDataByBatchNo(String batchNo);

    /**
     * @MethodName: queryMatchedDataByList
     * @Description: 根据list查询已匹配数据
     * @Author: yangmingrui
     * @Date: 2024/1/17 13:39
     * @param: mtchNoList
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMatchedData>
     */
    List<AcrcFormMatchedData> queryMatchedDataByList(List<String> mtchNoList);

}
