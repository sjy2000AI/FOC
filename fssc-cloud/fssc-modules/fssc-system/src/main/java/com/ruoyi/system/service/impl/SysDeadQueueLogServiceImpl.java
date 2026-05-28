package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.SysDeadQueueLog;
import com.ruoyi.system.domain.vo.SysDeadQueueLogVo;
import com.ruoyi.system.mapper.SysDeadQueueLogMapper;
import com.ruoyi.system.service.ISysDeadQueueLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【sys_dead_queue_log(死信队列日志表)】的数据库操作Service实现
 * @createDate 2024-05-21 15:00:01
 */
@Slf4j
@Service
public class SysDeadQueueLogServiceImpl extends ServiceImpl<SysDeadQueueLogMapper, SysDeadQueueLog>
        implements ISysDeadQueueLogService {

    @Slave
    @Override
    public List<SysDeadQueueLog> list(SysDeadQueueLogVo sysDeadQueueLogVo) {
        return list(
                new LambdaQueryWrapper<SysDeadQueueLog>()
                        .like(StringUtils.isNotBlank(sysDeadQueueLogVo.getQueueName()), SysDeadQueueLog::getQueueName, sysDeadQueueLogVo.getQueueName())
                        .like(StringUtils.isNotBlank(sysDeadQueueLogVo.getExchangeName()), SysDeadQueueLog::getExchangeName, sysDeadQueueLogVo.getExchangeName())
                        .like(StringUtils.isNotBlank(sysDeadQueueLogVo.getRoutingKey()), SysDeadQueueLog::getRoutingKey, sysDeadQueueLogVo.getRoutingKey())
                        .like(StringUtils.isNotBlank(sysDeadQueueLogVo.getServiceDesc()), SysDeadQueueLog::getServiceDesc, sysDeadQueueLogVo.getServiceDesc())
                        .like(StringUtils.isNotBlank(sysDeadQueueLogVo.getMessageEntity()), SysDeadQueueLog::getMessageEntity, sysDeadQueueLogVo.getMessageEntity())
                        .le(sysDeadQueueLogVo.getDateTo() != null, SysDeadQueueLog::getCreateTime, sysDeadQueueLogVo.getDateTo())
                        .ge(sysDeadQueueLogVo.getDateFrom() != null, SysDeadQueueLog::getCreateTime, sysDeadQueueLogVo.getDateFrom())
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int archiveByDate(String beforeDate) {
        // 1. 日期格式转换校验
        LocalDate date;
        try {
            date = LocalDate.parse(beforeDate);
        } catch (DateTimeParseException e) {
            throw new ServiceException("日期格式必须为YYYY-MM-DD");
        }

        // 2. 执行批量删除
        boolean success = remove(
                Wrappers.<SysDeadQueueLog>lambdaUpdate()
                        .le(SysDeadQueueLog::getCreateTime, date.atStartOfDay())
        );

        if (!success) {
            log.error("死信队列日志归档失败");
            return 0;
        }

        log.info("成功归档早于{}的死信队列日志记录", beforeDate);
        return 1;
    }

}




