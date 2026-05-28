package cn.wilmar.work.jobhandler;

import cn.wilmar.work.controller.EpmpendingFlowController;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class GenDocumentXc {

    @Autowired
    private EpmpendingFlowController rpaJiralistController ;

    /**
     * 定时任务  生成瑕疵单据
     */
    @XxlJob("getDocumentXc")
    public void processDocumentXc() throws Exception {
        rpaJiralistController.processDocumentXc();
        log.info("### getDocumentXc is invoked");
    }
}
