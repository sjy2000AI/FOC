package cn.wilmar.diff.api.factory;

import cn.wilmar.diff.api.RemoteTallyService;
import cn.wilmar.diff.api.domain.vo.TallyVo;
import com.ruoyi.common.core.domain.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * @Description: 未理货流程外部服务降级处理
 * @Author: xinpu
 * @Date: 2024-01-22 9:46
 * @Version: v1.0
 **/
@Component
public class RemoteTallyFallbackFactory implements FallbackFactory<RemoteTallyService> {
    private static final Logger log = LoggerFactory.getLogger(RemoteTallyFallbackFactory.class);

    @Override
    public RemoteTallyService create(Throwable throwable) {
        log.error("未理货流程服务调用失败:{}", throwable.getMessage());
        return (data, source) -> R.fail("创建未理货流程表单失败:"+ throwable.getMessage());
    }
}
