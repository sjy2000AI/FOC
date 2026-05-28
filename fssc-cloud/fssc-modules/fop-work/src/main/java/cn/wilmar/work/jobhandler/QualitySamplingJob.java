package cn.wilmar.work.jobhandler;

import cn.wilmar.work.controller.QualitySamplingController;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class QualitySamplingJob {

    @Autowired
    private QualitySamplingController qualitySamplingController ;

    /**
     * 定时任务 处理超期抽检单据
     */
    @XxlJob("QualitySamplingJob")
    public void overdueQualitySampling() throws Exception {
        // 处理超期抽检单据
        qualitySamplingController.overdueQualitySamplingJob();
        log.info("### overdueQualitySampling is invoked");
    }
}
