package cn.wilmar.acrc.api;

import cn.wilmar.acrc.api.factory.RemoteAcrcVoucherFallbackFactory;
import cn.wilmar.voucher.api.domain.PushBussSysDataDto;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.api
 * @InterfaceName: RemoteAcrcVoucherService
 * @Description: 对账平台记账凭证处远程服务
 * @Author: yangmingrui
 * @CreateAt: 2025-11-03 14:33
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-11-03 14:33
 * @Comments: 对账平台记账凭证处远程服务
 * @version: V1.0
 */
@FeignClient(contextId = "remoteAcrcVoucherService", value = ServiceNameConstants.ACRC_SERVICE, fallbackFactory = RemoteAcrcVoucherFallbackFactory.class)
public interface RemoteAcrcVoucherService {

    /**
     * @MethodName: receiveVoucher
     * @Description: 接收并更新对账平台记账凭证数据
     * @Author: yangmingrui
     * @Date: 2025/11/3 14:32
     * @param: data
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     */
    @ApiOperation(value = "更新对账平台记账凭证数据", httpMethod = "POST")
    @PostMapping("/voucher")
    R<Boolean> receiveVoucher(@RequestBody PushBussSysDataDto data,
                              @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

}
