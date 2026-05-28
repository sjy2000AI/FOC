package cn.wilmar.acrc.api.factory;

import cn.wilmar.acrc.api.RemoteAcrcFlowEventService;
import com.ruoyi.common.core.domain.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.api.factory
 * @ClassName: RemoteAcrcFlowEventFallbackFactory
 * @Description: 对账模块流程事件远程服务降级类
 * @Author: yangmingrui
 * @CreateAt: 2024-11-11 21:07
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-11-11 21:07
 * @Comments: 对账模块流程事件远程服务降级类
 * @version: V1.0
 */
@Component
public class RemoteAcrcFlowEventFallbackFactory implements FallbackFactory<RemoteAcrcFlowEventService> {

    private static final Logger log = LoggerFactory.getLogger(RemoteAcrcFlowEventFallbackFactory.class);

    @Override
    public RemoteAcrcFlowEventService create(Throwable throwable) {
        log.error("对账模块流程事件远程服务调用失败:{}", throwable.getMessage());
        return (flowEvent, source) -> R.fail("对账模块流程事件校验服务调用失败{}",throwable.getMessage());
    }
}
