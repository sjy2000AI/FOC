package cn.wilmar.system.jobhandler;

import cn.wilmar.system.controller.RpaJiralistController;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class RpaJira {

    @Autowired
    private RpaJiralistController rpaJiralistController;

    /**
     * 定时任务 捞取Rpa单据
     */
    @XxlJob("syncJiraIssues")
    public void syncJiraIssues() throws Exception {
        rpaJiralistController.syncJiraIssues("((project = CNEPM AND Ranks != Tier2 AND  assignee in (EMPTY) AND (cf[10405] not in (OA-flow) OR cf[10405] is EMPTY )) OR (issuetype =\"Sub-task for approval\"  AND  assignee in (\"CN MIS Team\") AND project in myProjects())) AND resolution = Unresolved  ORDER BY created ASC");
        log.info("### commitRpaJira is invoked");
    }
}
