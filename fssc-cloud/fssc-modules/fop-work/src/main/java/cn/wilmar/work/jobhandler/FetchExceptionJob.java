package cn.wilmar.work.jobhandler;

import cn.hutool.core.date.DateUtil;
import cn.wilmar.work.controller.ExcptionTurnoverNodeController;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;


/**
 * 捞取异常单据
 */
@Component
@Slf4j
public class FetchExceptionJob {

    @Autowired
    private ExcptionTurnoverNodeController excptionTurnoverNodeController;

    @XxlJob("fetchExceptionJob")
    public void fetchExceptionJob() throws Exception {
        List<Date> dateRangeList = new ArrayList<>();
        dateRangeList.add(DateUtil.beginOfDay(new Date()));
        dateRangeList.add(DateUtil.endOfDay(new Date()));
        excptionTurnoverNodeController.fetchException(dateRangeList);
        log.info("### 捞取异常数据 定时任务 is invoked");
    }
}
