package cn.wilmar.flowable.domain.fssc2;

import lombok.Data;

/**
 * fssc2消息通知数据
 * @author zhouming
 */
@Data
public class NotificationVo {
    private String adAccountNo;
    private String msgType;
    private String title;
    private String description;
    private String url;
    /**
     * 企业微信号
     */
    private String wxUserId;

}
