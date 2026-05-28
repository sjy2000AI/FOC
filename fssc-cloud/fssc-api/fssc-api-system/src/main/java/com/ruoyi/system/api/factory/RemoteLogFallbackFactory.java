package com.ruoyi.system.api.factory;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.RemoteLogService;
import com.ruoyi.system.api.domain.SysDeadQueueLog;
import com.ruoyi.system.api.domain.SysInterfaceLog;
import com.ruoyi.system.api.domain.SysLogininfor;
import com.ruoyi.system.api.domain.SysOperLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 日志服务降级处理
 *
 * @author ruoyi
 */
@Component
public class RemoteLogFallbackFactory implements FallbackFactory<RemoteLogService> {
    private static final Logger log = LoggerFactory.getLogger(RemoteLogFallbackFactory.class);

    @Override
    public RemoteLogService create(Throwable throwable) {
        log.error("日志服务调用失败:{}", throwable.getMessage());
        return new RemoteLogService() {
            @Override
            public R<Boolean> saveLog(SysOperLog sysOperLog, String source) {
                return R.fail("保存操作日志失败:" + throwable.getMessage());
            }

            @Override
            public R<Boolean> saveLogininfor(SysLogininfor sysLogininfor, String source) {
                return R.fail("保存登录日志失败:" + throwable.getMessage());
            }

            @Override
            public R<Boolean> saveExiLog(SysInterfaceLog interfaceLog, String source) {
                return R.fail("保存外部系统接口调用日志失败:" + throwable.getMessage());
            }

            @Override
            public R<Void> saveDeadQueueLog(SysDeadQueueLog deadQueueLog, String source) {
                return R.fail("保存死信队列日志接口调用日志失败:" + throwable.getMessage());
            }
        };

    }
}
