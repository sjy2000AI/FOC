package cn.wilmar.acrc.factory;

import cn.wilmar.voucher.api.domain.PushBussSysDataDto;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.factory
 * @InterfaceName: VoucherOperator
 * @Description: 记账引擎处理接口
 * @Author: yangmingrui
 * @CreateAt: 2025-12-07 11:54
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-12-07 11:54
 * @Comments: 记账引擎处理接口
 * @version: V1.0
 */
public interface VoucherOperator {

    /**
     * @MethodName: receiveVoucherResult
     * @Description: 处理记账凭证结果
     * @Author: yangmingrui
     * @Date: 2025/12/7 11:58
     * @param: data
     * @return: boolean
     */
    boolean receiveVoucherResult(PushBussSysDataDto data);
}
