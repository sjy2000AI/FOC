package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.api.domain.AcrcFormMarketData;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_market_data(对账平台-客户数据)】的数据库操作Mapper
 * @createDate 2024-01-03 16:54:04
 * @Entity cn.wilmar.acrc.domain.AcrcFormMarketData
 */
public interface AcrcFormMarketDataMapper extends BaseMapper<AcrcFormMarketData> {

    /**
     * @MethodName: coverMarketData
     * @Description: 覆盖数据
     * @Author: yangmingrui
     * @Date: 2024/8/15 15:12
     * @param: list
     * @return: int
     */
    int coverMarketData(List<AcrcFormMarketData> list);

    /**
     * @Description 分页查询卖场箱对账待确认物料清掉
     * @param batchHead 对账批次表头数据
     * @return java.util.List<java.lang.String>
     * @Author xinpu
     * @Date 2024-12-16 8:39
     */
    List<String> searchUnMarketMrtlByBoxPage(@Param("batchHead") AcrcFormBatchHead batchHead);

    /**
     * @Description 分页查询卖场非箱对账待确认物料清掉
     * @param batchHead 对账批次表头数据
     * @return java.util.List<java.lang.String>
     * @Author xinpu
     * @Date 2024-12-16 8:39
     */
    List<String> searchUnMarketMrtlByNotBoxPage(@Param("batchHead") AcrcFormBatchHead batchHead);

    /**
     * @Description 分页查询卖场箱对账已匹配物料清掉
     * @param batchHead 对账批次表头数据
     * @return java.util.List<java.lang.String>
     * @Author xinpu
     * @Date 2024-12-16 8:39
     */
    List<String> searchMarketedMrtlByBoxPage(@Param("batchHead") AcrcFormBatchHead batchHead);

    /**
     * @Description 分页查询卖场非箱对账已匹配物料清掉
     * @param batchHead 对账批次表头数据
     * @return java.util.List<java.lang.String>
     * @Author xinpu
     * @Date 2024-12-16 8:39
     */
    List<String> searchMarketedMrtlByNotBoxPage(@Param("batchHead") AcrcFormBatchHead batchHead);

    /**
     * @Description 获取箱对账的未匹配数据的所有物料映射的物料清单
     * @param batchHead 对账批次号
     * @return java.util.List<java.lang.String>
     * @Author xinpu
     * @Date 2024-12-23 10:49
     */
    List<String> searchUnMarketMrtlAllMapByBox(@Param("batchHead") AcrcFormBatchHead batchHead);

    /**
     * @Description 获取非箱对账的未匹配数据的所有物料映射的物料清单
     * @param batchHead
     * @return java.util.List<java.lang.String>
     * @Author xinpu
     * @Date 2024-12-23 10:50
     */
    List<String> searchUnMarketMrtlAllMapByNotBox(@Param("batchHead") AcrcFormBatchHead batchHead);
}




