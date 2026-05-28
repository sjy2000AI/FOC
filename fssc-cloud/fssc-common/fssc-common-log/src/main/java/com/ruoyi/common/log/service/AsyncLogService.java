package com.ruoyi.common.log.service;

import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.system.api.RemoteLogService;
import com.ruoyi.system.api.domain.SysDeadQueueLog;
import com.ruoyi.system.api.domain.SysInterfaceLog;
import com.ruoyi.system.api.domain.SysOperLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 异步调用日志服务
 *
 * @author ruoyi
 */
@Service
public class AsyncLogService {
    private final RemoteLogService remoteLogService;
    private final WxMessageService wxMessageService;

    @Autowired
    public AsyncLogService(RemoteLogService remoteLogService, WxMessageService wxMessageService) {
        this.remoteLogService = remoteLogService;
        this.wxMessageService = wxMessageService;
    }

    /**
     * 保存系统日志记录
     */
    @Async
    public void saveSysLog(SysOperLog sysOperLog) throws Exception {
        remoteLogService.saveLog(sysOperLog, SecurityConstants.INNER);
    }

    @Async
    public void saveExiLog(SysInterfaceLog interfaceLog) throws Exception {
        remoteLogService.saveExiLog(interfaceLog, SecurityConstants.INNER);
    }

    @Async
    public void saveDeadQueueLog(SysDeadQueueLog deadQueueLog) {
        remoteLogService.saveDeadQueueLog(deadQueueLog, SecurityConstants.INNER);
        //发送企业微信群消息
        Map<String, String> messageFields = HashMap.newHashMap(4);
        messageFields.put("服务描述", deadQueueLog.getServiceDesc());
        messageFields.put("交换机名称", deadQueueLog.getExchangeName());
        messageFields.put("队列名称", deadQueueLog.getQueueName());
        messageFields.put("路由key", deadQueueLog.getRoutingKey());
        wxMessageService.sendMarkdownMessage("死信队列收到消息，请关注", messageFields);
    }
}
