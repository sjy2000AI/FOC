package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.AcrcFormSettlementReceiptReturn;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_settlement_receipt_return(云砺财务基础数据-结算单-收退货单据)】的数据库操作Mapper
* @createDate 2024-08-20 22:12:04
* @Entity cn.wilmar.acrc.domain.AcrcFormSettlementReceiptReturn
*/
public interface AcrcFormSettlementReceiptReturnMapper extends BaseMapper<AcrcFormSettlementReceiptReturn> {

    /**
     * @MethodName: coverData
     * @Description: 覆盖数据
     * @Author: yangmingrui
     * @Date: 2024/8/21 14:55
     * @param: list
     * @return: int
     */
    int coverData(List<AcrcFormSettlementReceiptReturn> list);

}




