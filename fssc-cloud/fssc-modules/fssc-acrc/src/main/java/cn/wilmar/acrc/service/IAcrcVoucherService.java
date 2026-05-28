package cn.wilmar.acrc.service;

import cn.wilmar.voucher.api.domain.PushBussSysDataDto;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service
 * @InterfaceName: IAcrcVoucherService
 * @Description: 记账凭证服务接口
 * @Author: yangmingrui
 * @CreateAt: 2025-11-03 13:53
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-11-03 13:53
 * @Comments: 记账凭证服务接口
 * @version: V1.0
 */
public interface IAcrcVoucherService {


    /**
     * @MethodName: receiveVoucher
     * @Description: 接收记账凭证信息
     * @Author: yangmingrui
     * @Date: 2025/11/3 14:28
     * @param: data
     * @return: boolean
     */
    boolean receiveVoucher(PushBussSysDataDto data);
}
