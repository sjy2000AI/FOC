package com.ruoyi.system.api;

import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.system.api.domain.SysDeadQueueLog;
import com.ruoyi.system.api.domain.SysInterfaceLog;
import com.ruoyi.system.api.domain.SysLogininfor;
import com.ruoyi.system.api.domain.SysOperLog;
import com.ruoyi.system.api.domain.vo.StartTimeOperLogVO;
import com.ruoyi.system.api.factory.RemoteFopLogFallbackFactory;
import com.ruoyi.system.api.factory.RemoteLogFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

/**
 * FOC日志服务
 *
 * @author kongjie
 */
@FeignClient(contextId = "remoteFopLogService",
        value = ServiceNameConstants.FOP_SYSTEM, fallbackFactory = RemoteFopLogFallbackFactory.class)
public interface RemoteFopLogService {
    /**
     * 保存系统日志
     *
     * @param sysOperLog 日志实体
     * @param source     请求来源
     * @return 结果
     */
    @PostMapping("/operlog")
    public R<Boolean> saveLog(@RequestBody SysOperLog sysOperLog,
                              @RequestHeader(SecurityConstants.FROM_SOURCE) String source) throws Exception;

    /**
     * 保存访问记录
     *
     * @param sysLogininfor 访问实体
     * @param source        请求来源
     * @return 结果
     */
    @PostMapping("/logininfor")
    public R<Boolean> saveLogininfor(@RequestBody SysLogininfor sysLogininfor,
                                     @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @PostMapping("/operlog/startTime")
    public R<List<SysOperLog>> getStartTimeOperLog(@RequestBody StartTimeOperLogVO startTimeOperLogVO,
                                                   @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

}
