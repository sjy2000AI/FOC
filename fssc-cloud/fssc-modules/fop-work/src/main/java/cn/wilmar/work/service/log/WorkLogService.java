package cn.wilmar.work.service.log;

import cn.wilmar.work.domain.WorkJsonLog;
import cn.wilmar.work.service.WorkJsonLogService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * @author kongjie
 * @version 1.0
 * @description: 作业中心的json_log
 * @date 2024/3/22 16:54
 */
@Service
public class WorkLogService {
    @Autowired
    private WorkJsonLogService jsonLogService;

    /**
     * 保存json_log
     * @author kongjie
     */
    @Async
    public void saveJsonLog(WorkJsonLog log){
        jsonLogService.save(log);
    }

}

