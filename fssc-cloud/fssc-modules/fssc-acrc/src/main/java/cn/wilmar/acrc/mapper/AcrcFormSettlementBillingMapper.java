package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.AcrcFormSettlementBilling;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_settlement_billing(云砺财务基础数据-结算单开票明细)】的数据库操作Mapper
 * @createDate 2024-08-20 22:12:04
 * @Entity cn.wilmar.acrc.domain.AcrcFormSettlementBilling
 */
public interface AcrcFormSettlementBillingMapper extends BaseMapper<AcrcFormSettlementBilling> {

    /**
     * @MethodName: coverData
     * @Description: 覆盖数据
     * @Author: yangmingrui
     * @Date: 2024/8/21 14:26
     * @param: list
     * @return: int
     */
    int coverData(List<AcrcFormSettlementBilling> list);

}




