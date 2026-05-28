package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.SysDeadQueueLog;
import com.ruoyi.system.domain.vo.SysDeadQueueLogVo;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【sys_dead_queue_log(死信队列日志表)】的数据库操作Service
 * @createDate 2024-05-21 15:00:01
 */
public interface ISysDeadQueueLogService extends IService<SysDeadQueueLog> {

    /**
     * 根据查询条件查询数据
     *
     * @param sysDeadQueueLogVo
     * @return: java.util.List<com.ruoyi.system.domain.SysDeadQueueLog>
     * @author: zhanliangliang
     * @time: 2024/5/21 15:08
     */
    List<SysDeadQueueLog> list(SysDeadQueueLogVo sysDeadQueueLogVo);

    /**
     * @param beforeDate 归档截止日期(格式YYYY-MM-DD)
     * @return int 归档的日志条数
     * @Description 按日期归档日志
     */
    int archiveByDate(String beforeDate);
}
