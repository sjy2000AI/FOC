package cn.wilmar.diff.api.factory;

import cn.wilmar.diff.api.RemoteSpreadService;
import com.ruoyi.common.core.domain.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * @Description: 价差流程外部服务降级处理
 * @Author: xinpu
 * @Date: 2024-01-22 9:46
 * @Version: v1.0
 **/
@Component
public class RemoteSpreadFallbackFactory implements FallbackFactory<RemoteSpreadService> {
    private static final Logger log = LoggerFactory.getLogger(RemoteSpreadFallbackFactory.class);

    @Override
    public RemoteSpreadService create(Throwable throwable) {
        log.error("未理货流程服务调用失败:{}", throwable.getMessage());
        return (data, source) -> R.fail("创建价差流程表单失败:"+ throwable.getMessage());
    }
}
