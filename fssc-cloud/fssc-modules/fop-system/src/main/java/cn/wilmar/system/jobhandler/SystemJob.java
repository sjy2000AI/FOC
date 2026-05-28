package cn.wilmar.system.jobhandler;


import cn.wilmar.system.controller.ProjectInfoMonitorController;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class SystemJob {

    @Autowired
    private ProjectInfoMonitorController projectInfoMonitorController;

    /**
     * 打卡时间 定时任务
     */
    @XxlJob("StatusJob")
    public void StatusJob() throws Exception {
        projectInfoMonitorController.StatusJob();
        log.info("### commitEpmJob is invoked");
    }


}
