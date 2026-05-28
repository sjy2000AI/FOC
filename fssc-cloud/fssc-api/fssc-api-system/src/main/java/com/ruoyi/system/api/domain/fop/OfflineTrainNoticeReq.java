package com.ruoyi.system.api.domain.fop;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 线下培训通知请求：写入 SysNotice 消息（notice_type=4）。
 */
@Data
public class OfflineTrainNoticeReq implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 培训主题/标题 */
    private String title;

    /** 通知内容 */
    private String content;

    /** 接收人员工号列表 */
    private List<String> userCodes;

    /** 创建人（可选，用于 create_by） */
    private String createBy;

    /** 提醒类型：SEND / BEFORE_10_MIN（用于前端展示/区分） */
    private String remindType;
}

