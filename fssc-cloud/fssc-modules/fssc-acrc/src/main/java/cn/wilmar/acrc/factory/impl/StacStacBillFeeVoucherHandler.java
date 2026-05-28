package cn.wilmar.acrc.factory.impl;

import cn.wilmar.acrc.factory.VoucherOperator;
import cn.wilmar.acrc.service.IHandleStacBillFeeService;
import cn.wilmar.voucher.api.domain.PushBussSysDataDto;
import com.ruoyi.common.core.utils.SpringUtils;

/**
 * @Description: 账扣费用接收记账凭证反馈的记账凭证数据
 * @Author: xinpu
 * @Date: 2026-03-16 13:28
 * @Version: v1.0
 **/
public class StacStacBillFeeVoucherHandler implements VoucherOperator {
    @Override
    public boolean receiveVoucherResult(PushBussSysDataDto data) {
        // 实现AR11业务类型处理
        IHandleStacBillFeeService handleStacBillFeeService = SpringUtils.getBean(IHandleStacBillFeeService.class);
        return handleStacBillFeeService.receiveContractWriteOffResult(data);
    }
}