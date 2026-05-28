package com.ruoyi.system.api.factory;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.system.api.RemoteFopLogService;
import com.ruoyi.system.api.domain.SysDeadQueueLog;
import com.ruoyi.system.api.domain.SysInterfaceLog;
import com.ruoyi.system.api.domain.SysLogininfor;
import com.ruoyi.system.api.domain.SysOperLog;
import com.ruoyi.system.api.domain.vo.StartTimeOperLogVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * FOC日志服务降级处理
 *
 * @author ruoyi
 */
@Component
public class RemoteFopLogFallbackFactory implements FallbackFactory<RemoteFopLogService> {
    private static final Logger log = LoggerFactory.getLogger(RemoteFopLogFallbackFactory.class);

    @Override
    public RemoteFopLogService create(Throwable throwable) {
        log.error("FOC日志服务调用失败:{}", throwable.getMessage());
        return new RemoteFopLogService() {
            @Override
            public R<Boolean> saveLog(SysOperLog sysOperLog, String source) {
                return R.fail("FOC保存操作日志失败:" + throwable.getMessage());
            }

            @Override
            public R<Boolean> saveLogininfor(SysLogininfor sysLogininfor, String source) {
                return R.fail("FOC保存登录日志失败:" + throwable.getMessage());
            }

            @Override
            public R<List<SysOperLog>> getStartTimeOperLog(StartTimeOperLogVO startTimeOperLogVO, String source) {
                return R.fail("getStartTimeOperLog失败:" + throwable.getMessage());
            }


        };

    }
}
