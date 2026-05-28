package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.api.domain.AcrcFormMarketData;
import cn.wilmar.acrc.domain.AcrcFormDiscountFee;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_discount_fee(客户数据-折让费用)】的数据库操作Mapper
 * @createDate 2023-12-25 16:39:25
 * @Entity cn.wilmar.acrc.domain.AcrcFormDiscountFee
 */
public interface AcrcFormDiscountFeeMapper extends BaseMapper<AcrcFormDiscountFee> {

    /**
     * @MethodName: updateBatch
     * @Description: 批量更新折让费用
     * @Author: yangmingrui
     * @Date: 2023/12/28 20:42
     * @param: list
     * @return: int
     */
    int updateBatch(List<AcrcFormDiscountFee> list);

    /**
     * @MethodName: updateAcctFlag
     * @Description: 更新是否对账标记
     * @Author: yangmingrui
     * @Date: 2024/1/4 13:08
     * @param: isAcct
     * @param: list
     * @return int
     */
    int updateAcctFlag(@Param("isAcct") int isAcct, @Param("list") List<AcrcFormMarketData> list);

    /**
     * @MethodName: getMergeDetailByBatchNo
     * @Description: 根据批次号获取合并详情
     * @Author: yangmingrui
     * @Date: 2024/1/4 13:08
     * @param: batchNo
     * @return: List<AcrcFormDiscountFee>
     */
    List<AcrcFormDiscountFee> getMergeDetailByBatchNo(@Param("batchNo") String batchNo);

}




