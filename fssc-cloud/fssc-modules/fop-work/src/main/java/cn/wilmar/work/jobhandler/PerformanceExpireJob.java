package cn.wilmar.work.jobhandler;

import cn.wilmar.work.domain.PerformanceStd;
import cn.wilmar.work.domain.PerformanceTarget;
import cn.wilmar.work.mapper.PerformanceStdMapper;
import cn.wilmar.work.mapper.PerformanceTargetMapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.utils.DateUtils;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Component
@Slf4j
public class PerformanceExpireJob {

    @Autowired
    private PerformanceStdMapper performanceStdMapper;

    @Autowired
    private PerformanceTargetMapper performanceTargetMapper;

    /**
     * XXL-JOB handler name: expirePerformanceDataDaily
     *
     */
    @XxlJob("expirePerformanceDataDaily")
    @Transactional(rollbackFor = Exception.class)
    public void expirePerformanceDataDaily() {
        Date now = DateUtils.getNowDate();
        log.info("### PerformanceExpireJob start, now={}", now);

        int stdUpdated = expireStd(now);
        int targetUpdated = expireTarget(now);

        log.info("### PerformanceExpireJob done, stdUpdated={}, targetUpdated={}", stdUpdated, targetUpdated);
    }

    private int expireStd(Date now) {
        LambdaUpdateWrapper<PerformanceStd> uw = new LambdaUpdateWrapper<>();
        uw.eq(PerformanceStd::getIsDeleted, "0")
            .eq(PerformanceStd::getStatus, "1")
            .isNotNull(PerformanceStd::getExpireDate)
            .lt(PerformanceStd::getExpireDate, now)
            .set(PerformanceStd::getStatus, "2")
            .set(PerformanceStd::getUpdateTime, now);
        return performanceStdMapper.update(null, uw);
    }

    private int expireTarget(Date now) {
        LambdaUpdateWrapper<PerformanceTarget> uw = new LambdaUpdateWrapper<>();
        uw.eq(PerformanceTarget::getIsDeleted, "0")
            .eq(PerformanceTarget::getStatus, "1")
            .isNotNull(PerformanceTarget::getExpireDate)
            .lt(PerformanceTarget::getExpireDate, now)
            .set(PerformanceTarget::getStatus, "2")
            .set(PerformanceTarget::getUpdateTime, now);
        return performanceTargetMapper.update(null, uw);
    }
}

