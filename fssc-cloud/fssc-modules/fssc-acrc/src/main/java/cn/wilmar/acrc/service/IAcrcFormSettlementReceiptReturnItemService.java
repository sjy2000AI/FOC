package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcFormSettlementReceiptReturnItem;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_settlement_receipt_return_item(云砺财务基础数据-结算单--收退货单据明细)】的数据库操作Service
* @createDate 2024-08-20 22:12:04
*/
public interface IAcrcFormSettlementReceiptReturnItemService extends IService<AcrcFormSettlementReceiptReturnItem> {

    /**
     * @MethodName: coverData
     * @Description: 覆盖数据
     * @Author: yangmingrui
     * @Date: 2024/8/21 15:00
     * @param: list
     * @return: int
     */
    int coverData(List<AcrcFormSettlementReceiptReturnItem> list);

}
