package cn.wilmar.work.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.wilmar.work.domain.WorkJsonLog;
import cn.wilmar.work.service.WorkJsonLogService;
import cn.wilmar.work.mapper.WorkJsonLogMapper;
import org.springframework.stereotype.Service;

/**
* @author kj189
* @description 针对表【work_json_log(智能审核json日志)】的数据库操作Service实现
* @createDate 2024-01-26 15:00:03
*/
@Service
public class WorkJsonLogServiceImpl extends ServiceImpl<WorkJsonLogMapper, WorkJsonLog>
    implements WorkJsonLogService{

    /**
     * 判断指定单据号+轮次的操作是否执行成功
     * @param documentNumber 单据号
     * @param pushTimes 轮次
     * @return true：执行成功；false：未执行/执行失败
     */
    public boolean isSuccess(String documentNumber, Integer pushTimes) {
        // 2. 构造查询条件：单据号+轮次 匹配，且状态为“成功”（需根据WorkJsonLog实际字段调整）
        LambdaQueryWrapper<WorkJsonLog> queryWrapper = new LambdaQueryWrapper<WorkJsonLog>()
                .eq(WorkJsonLog::getDocumentNumber, documentNumber)
                .eq(WorkJsonLog::getPushTimes, pushTimes)
                .eq(WorkJsonLog::getJsonType,"11")
                .eq(WorkJsonLog::getIsSuccess, true);
        long count = this.count(queryWrapper);
        return count > 0;
    }

}




