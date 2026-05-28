package cn.wilmar.train.jobhandler;

import cn.wilmar.train.domain.TrainNoticeTask;
import cn.wilmar.train.mapper.TrainOfflineIssueMapper;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.OfflineTrainNoticeReq;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import com.ruoyi.common.core.utils.DateUtils;

@Component
@Slf4j
public class OfflineTrainNoticeJob {

    @Autowired
    private TrainOfflineIssueMapper trainOfflineIssueMapper;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    /**
     * 线下培训通知：拉取待发送的 BEFORE_10_MIN 任务，并写入 SysNotice 消息（notice_type=4）。
     *
     * 需要在 XXL-JOB 配置该 handler 定时执行，例如每 1 分钟执行一次。
     */
    @XxlJob("offlineTrainNoticeJob")
    public void offlineTrainNoticeJob() {
        Date now = new Date();
        // 只查一个短时间窗口，避免每分钟扫描大量历史任务
        Date startTime = DateUtils.addMinutes(now, -5);
        List<TrainNoticeTask> tasks = trainOfflineIssueMapper.selectPendingNoticeTaskInWindow(
                "BEFORE_10_MIN", startTime, now, 500
        );
        if (tasks == null || tasks.isEmpty()) {
            return;
        }

        List<String> successIds = new ArrayList<>();
        for (TrainNoticeTask task : tasks) {
            try {
                List<String> userCodes = parseTargetUserCodes(task.getTargetUserIds());
                if (userCodes.isEmpty()) {
                    successIds.add(task.getId());
                    continue;
                }
                OfflineTrainNoticeReq req = new OfflineTrainNoticeReq();
                req.setTitle(task.getTitle());
                req.setContent(task.getContent());
                req.setUserCodes(userCodes);
                req.setCreateBy(task.getCreateBy());
                req.setRemindType("BEFORE_10_MIN");
                remoteFopSystemService.offlineTrainNotifyBatch(req, SecurityConstants.INNER);
                successIds.add(task.getId());
            } catch (Exception e) {
                log.error("offlineTrainNoticeJob send failed, taskId={}", task.getId(), e);
            }
        }

        if (!successIds.isEmpty()) {
            trainOfflineIssueMapper.updateNoticeTaskSendStatus(successIds, "1");
        }
    }

    private List<String> parseTargetUserCodes(String targetUserIds) {
        if (targetUserIds == null || targetUserIds.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String s = targetUserIds.trim();
        // 约定：targetUserIds 存 CSV（例如 1001,1002）。
        return List.of(s.split(",")).stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(v -> !v.isEmpty())
                .distinct()
                .collect(Collectors.toList());
    }
}
