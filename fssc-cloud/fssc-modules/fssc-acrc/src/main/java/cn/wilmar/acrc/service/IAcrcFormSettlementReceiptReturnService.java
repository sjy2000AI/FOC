package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcFormSettlementReceiptReturn;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_settlement_receipt_return(云砺财务基础数据-结算单-收退货单据)】的数据库操作Service
* @createDate 2024-08-20 22:12:04
*/
public interface IAcrcFormSettlementReceiptReturnService extends IService<AcrcFormSettlementReceiptReturn> {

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
