package cn.wilmar.acrc.factory.impl;

import cn.wilmar.acrc.factory.VoucherOperator;
import cn.wilmar.acrc.service.IHandleBillItemService;
import cn.wilmar.voucher.api.domain.PushBussSysDataDto;
import com.ruoyi.common.core.utils.SpringUtils;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.factory.impl
 * @ClassName: BillDiscountVoucherHandler
 * @Description: 票折记账凭证处理
 * @Author: yangmingrui
 * @CreateAt: 2025-12-07 11:59
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-12-07 11:59
 * @Comments: 票折记账凭证处理
 * @version: V1.0
 */
public class BillDiscountVoucherHandler implements VoucherOperator {
    @Override
    public boolean receiveVoucherResult(PushBussSysDataDto data) {
            IHandleBillItemService handleBillItemService = SpringUtils.getBean(IHandleBillItemService.class);
            return handleBillItemService.receiveContractWriteOffResult(data);
        }
}
