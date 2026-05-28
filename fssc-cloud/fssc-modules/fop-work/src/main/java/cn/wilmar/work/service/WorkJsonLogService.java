package cn.wilmar.work.service;

import cn.wilmar.work.domain.WorkJsonLog;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author kj189
* @description 针对表【work_json_log(智能审核json日志)】的数据库操作Service
* @createDate 2024-01-26 15:00:03
*/
public interface WorkJsonLogService extends IService<WorkJsonLog> {
    boolean isSuccess(String documentNumber, Integer pushTimes);
}
