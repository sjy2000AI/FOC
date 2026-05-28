package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.util.Date;

/**
 * train_notice_task
 *
 * @author shijunyi
 */
@Data
@TableName("train_notice_task")
public class TrainNoticeTask {
    private static final long serialVersionUID = 1L;
    private String id;
    private String trainId;
    private String title;
    private String content;
    private String remindType;
    private Date planSendTime;
    private String noticeType;
    private String targetUserIds;
    private String sendStatus;
    private Date submitTime;
    private String createBy;
}
