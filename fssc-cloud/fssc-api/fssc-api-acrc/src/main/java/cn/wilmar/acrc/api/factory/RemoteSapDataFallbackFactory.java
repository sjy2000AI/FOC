package cn.wilmar.acrc.api.factory;

import cn.wilmar.acrc.api.RemoteSapDataService;
import com.ruoyi.common.core.domain.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.api.factory
 * @ClassName: RemoteSapDataFallbackFactory
 * @Description: 对账平台我司基础数据外部服务服务降级类
 * @Author: yangmingrui
 * @CreateAt: 2024-02-23 10:08
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-23 10:08
 * @Comments: 对账平台我司基础数据外部服务服务降级类
 * @version: V1.0
 */
@Component
public class RemoteSapDataFallbackFactory implements FallbackFactory<RemoteSapDataService> {

    private static final Logger log = LoggerFactory.getLogger(RemoteSapDataFallbackFactory.class);

    @Override
    public RemoteSapDataService create(Throwable throwable) {
        log.error("对账平台我司基础数据服务调用失败:{}", throwable.getMessage());
        return (batchNo, vkorg, kunnr, bu, judgePgiDate, source) -> R.fail("对账平台我司基础数据服务调用失败");
    }
}
