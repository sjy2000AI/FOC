package com.ruoyi.common.log.service;

import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.system.api.RemoteFopLogService;
import com.ruoyi.system.api.RemoteLogService;
import com.ruoyi.system.api.domain.SysDeadQueueLog;
import com.ruoyi.system.api.domain.SysInterfaceLog;
import com.ruoyi.system.api.domain.SysOperLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * FOC异步调用日志服务
 *
 * @author ruoyi
 */
@Service
public class AsyncFopLogService {
    private final RemoteFopLogService remoteLogService;

    @Autowired
    public AsyncFopLogService(RemoteFopLogService remoteLogService) {
        this.remoteLogService = remoteLogService;
    }

    /**
     * 保存系统日志记录
     */
    @Async
    public void saveSysLog(SysOperLog sysOperLog) throws Exception {
        remoteLogService.saveLog(sysOperLog, SecurityConstants.INNER);
    }

}
