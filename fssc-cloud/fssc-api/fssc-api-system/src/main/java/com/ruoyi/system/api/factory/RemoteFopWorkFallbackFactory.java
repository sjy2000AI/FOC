package com.ruoyi.system.api.factory;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.RemoteFopWorkService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 *  fop-work服务降级处理
 * @author KongJie
 */
@Component
public class RemoteFopWorkFallbackFactory implements FallbackFactory<RemoteFopWorkService> {
    private static final Logger log = LoggerFactory.getLogger(RemoteFopWorkFallbackFactory.class);

    @Override
    public RemoteFopWorkService create(Throwable throwable) {
        log.error("作业中心服务调用失败:{}", throwable.getMessage());
        return new RemoteFopWorkService() {

            @Override
            public R<Long> getTotalNum() {
                return R.fail("工单待办总数获取失败:" + throwable.getMessage());
            }

        };
    }
}
