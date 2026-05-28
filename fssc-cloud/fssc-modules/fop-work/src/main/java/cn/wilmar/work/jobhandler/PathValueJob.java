package cn.wilmar.work.jobhandler;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import cn.wilmar.work.service.IDocumentAuditResultCheckpointPathvalueService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * @author kongjie
 * @version 1.0
 * @description: path_value数据清理job
 * @date 2024/6/25 11:53
 */

@Component
@Slf4j
public class PathValueJob {

    @Autowired
    private IDocumentAuditResultCheckpointPathvalueService documentAuditResultCheckpointPathvalueService;

    @XxlJob("clearPathValueJob")
    public void clearPathValueJob() throws Exception {
        // 定时任务清理两个月前的数据
        Date beginDate = DateUtil.beginOfDay(DateUtil.offset(new Date(), DateField.MONTH,-2));
        Date endDate = DateUtil.endOfDay(DateUtil.offset(new Date(), DateField.MONTH,-2));
        documentAuditResultCheckpointPathvalueService.clearDataByDateRange(beginDate, endDate);
        log.info("### path_value数据清理 定时任务 is invoked");
    }
}
