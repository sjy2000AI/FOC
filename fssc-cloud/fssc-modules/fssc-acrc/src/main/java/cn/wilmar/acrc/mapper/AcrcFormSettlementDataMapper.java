package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.api.domain.AcrcFormMarketData;
import cn.wilmar.acrc.domain.AcrcFormSettlementData;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_settlement_data(客户数据—结算单数据)】的数据库操作Mapper
 * @createDate 2023-12-25 16:39:25
 * @Entity cn.wilmar.acrc.domain.AcrcFormSettlementData
 */
public interface AcrcFormSettlementDataMapper extends BaseMapper<AcrcFormSettlementData> {

    /**
     * @MethodName: updateBatch
     * @Description: 批量更新收退货结算单信息
     * @Author: yangmingrui
     * @Date: 2023/12/28 20:23
     * @param: list
     * @return: int
     */
    int updateBatch(List<AcrcFormSettlementData> list);

    /**
     * @MethodName: updateAcctFlag
     * @Description: 更新对账标记
     * @Author: yangmingrui
     * @Date: 2024/1/4 13:17
     * @param: isAcct
     * @param: list
     * @return: int
     */
    int updateAcctFlag(@Param("isAcct") int isAcct, @Param("list") List<AcrcFormMarketData> list);

    /**
     * 批量保存数据
     * @param list
     * @return
     */
    int saveAcctBatch(@Param("list") List<AcrcFormSettlementData> list);
}