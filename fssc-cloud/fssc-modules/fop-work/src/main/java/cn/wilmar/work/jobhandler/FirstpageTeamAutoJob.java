package cn.wilmar.work.jobhandler;

import cn.wilmar.work.service.IWorkFirstpageConfigService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 首页团队表现等数据刷新：调用库中存储过程 {@code getFirstpage_Team_Auto}。
 */
@Component
@Slf4j
public class FirstpageTeamAutoJob {

    @Autowired
    private IWorkFirstpageConfigService workFirstpageConfigService;

    /**
     * XXL-JOB 任务名：getFirstpageTeamAutoJob
     */
    @XxlJob("getFirstpageTeamAutoJob")
    public void runGetFirstpageTeamAuto() {
        log.info("### getFirstpageTeamAutoJob 开始执行");
        workFirstpageConfigService.callGetFirstpageTeamAuto();
        log.info("### getFirstpageTeamAutoJob 执行完成");
    }
}
