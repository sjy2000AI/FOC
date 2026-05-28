package cn.wilmar.acrc.api.factory;

import cn.wilmar.acrc.api.RemoteAcrcVoucherService;
import com.ruoyi.common.core.domain.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.api.factory
 * @ClassName: RemoteAcrcVoucherFallbackFactory
 * @Description: 对账模块记账凭证外部服务降级处理
 * @Author: yangmingrui
 * @CreateAt: 2025-11-03 14:38
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-11-03 14:38
 * @Comments: 对账模块记账凭证外部服务降级处理
 * @version: V1.0
 */
@Component
public class RemoteAcrcVoucherFallbackFactory implements FallbackFactory<RemoteAcrcVoucherService> {
    private static final Logger log = LoggerFactory.getLogger(RemoteAcrcVoucherFallbackFactory.class);
    @Override
    public RemoteAcrcVoucherService create(Throwable throwable) {
        log.error("对账模块记账凭证远程服务调用失败:{}", throwable.getMessage());
        return (data, source) -> R.fail(false, "对账平台记账凭证服务调用失败！"+ throwable.getMessage());
    }
}
