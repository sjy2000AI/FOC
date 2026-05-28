package cn.wilmar.diff.api.factory;

import cn.wilmar.diff.api.RemoteMrtlMapService;
import com.ruoyi.common.core.domain.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * @Description: 物料映射外部服务降级处理
 * @Author: xinpu
 * @Date: 2024-01-22 9:46
 * @Version: v1.0
 **/
@Component
public class RemoteMrtlMapFallbackFactory implements FallbackFactory<RemoteMrtlMapService> {
    private static final Logger log = LoggerFactory.getLogger(RemoteMrtlMapFallbackFactory.class);

    @Override
    public RemoteMrtlMapService create(Throwable throwable) {
        log.error("物料映射服务调用失败:{}", throwable.getMessage());
        return (vkorg, bu, kunnr, source) -> R.fail("根据销售组织，事业部和客户编码查询物料映射清单:" + throwable.getMessage());
    }
}
