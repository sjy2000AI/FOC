package cn.wilmar.acrc.api.factory;

import cn.wilmar.acrc.api.RemoteOperationLogService;
import cn.wilmar.acrc.api.domain.AcrcFormOperationLog;
import com.ruoyi.common.core.domain.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.api.factory
 * @ClassName: RemoteOperationLogFallbackFactory
 * @Description: 操作日志远程服务服务降级类
 * @Author: yangmingrui
 * @CreateAt: 2024-03-07 21:15
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-07 21:15
 * @Comments: 操作日志远程服务服务降级类
 * @version: V1.0
 */
@Component
public class RemoteOperationLogFallbackFactory implements FallbackFactory<RemoteOperationLogService> {

    private static final Logger log = LoggerFactory.getLogger(RemoteOperationLogFallbackFactory.class);

    @Override
    public RemoteOperationLogService create(Throwable throwable) {
        log.error("操作日志服务调用失败:{}", throwable.getMessage());
        return new RemoteOperationLogService() {

            @Override
            public R<Boolean> saveOperationLog(AcrcFormOperationLog operationLog, String source) {
                return R.fail("保存操作日志信息失败:" + throwable.getMessage());
            }

            @Override
            public R<List<AcrcFormOperationLog>> getOperationLog(String businessId, String salesOrg, String cust, String bu, String source) {
                return R.fail("查询操作日志信息失败:" + throwable.getMessage());
            }
        };
    }
}
