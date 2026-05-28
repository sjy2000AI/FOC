package cn.wilmar.work.jobhandler;

import cn.wilmar.work.controller.EpmpendingController;
import cn.wilmar.work.controller.EpmpendingFlowController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

import static com.ruoyi.common.core.web.domain.AjaxResult.MSG_TAG;

@Component
@Slf4j
public class DocumentAuditJob {

    @Autowired
    private EpmpendingController epmpendingController;

    @Autowired
    private EpmpendingFlowController epmpendingFlowController;

    /**
     * 审核结果提交EPM 定时任务
     */
    @XxlJob("commitEpmJob")
    public void commitEpmJob() throws Exception {
        epmpendingController.handleCommitEpmJob();
        log.info("### 审核结果提交EPM 定时任务 is invoked");
    }

    /**
     * 单据分单 定时任务
     */
    @XxlJob("documentSplitJob")
    public void documentSplitJob() throws Exception {
        epmpendingController.handleDocumentSplitJob();
        log.info("### 单据分单 定时任务 is invoked");
    }

    /**
     * 处理通知审核失败单据 定时任务
     */
    @XxlJob("auditFailedDocumentsJob")
    public void auditFailedDocumentsJob() throws Exception {
        epmpendingController.handleAuditFailedDocumentsJob();
        log.info("### 处理通知审核失败单据 定时任务 is invoked");
    }

    /**
     * 更新 任务池-待办时间 定时任务
     */
    @XxlJob("updatePendingDayBatchJob")
    public void updatePendingDayBatchJob() throws Exception {
        epmpendingController.updatePendingDayBatch();
        log.info("### 更新 任务池-待办时间 定时任务 is invoked");
    }


    /**
     * 更新 作业待办-待办时间 定时任务
     */
    @XxlJob("updatePendingFlowDayBatchJob")
    public void updatePendingFlowDayBatchJob() throws Exception {
        epmpendingFlowController.updatePendingDayBatch();
        log.info("### 更新 作业待办-待办时间 定时任务 is invoked");
    }

    /**
     * 捞取状态异常单子并记录
     */
    @XxlJob("reUpdateFlagJob")
    public void reUpdateFlagJob() throws Exception{
        log.info("### 捞取状态异常单子并记录 定时任务 is invoked");
        AjaxResult ajaxResult = epmpendingController.reUpdateFlagJob();
        log.info((String) ajaxResult.get(MSG_TAG));

    }

}
