package cn.wilmar.acrc.factory.impl;

import cn.hutool.extra.spring.SpringUtil;
import cn.wilmar.acrc.factory.VoucherOperator;
import cn.wilmar.acrc.service.IAcrcFormStacService;
import cn.wilmar.voucher.api.domain.PushBussSysDataDto;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.factory.impl
 * @ClassName: StacVoucherHandler
 * @Description: 清账记账凭证处理
 * @Author: yangmingrui
 * @CreateAt: 2025-12-07 12:00
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-12-07 12:00
 * @Comments: 清账记账凭证处理
 * @version: V1.0
 */
public class StacVoucherHandler implements VoucherOperator {
    @Override
    public boolean receiveVoucherResult(PushBussSysDataDto data) {
        IAcrcFormStacService stacService = SpringUtil.getBean(IAcrcFormStacService.class);
        return stacService.receiveStacAccountResult(data);
    }
}
