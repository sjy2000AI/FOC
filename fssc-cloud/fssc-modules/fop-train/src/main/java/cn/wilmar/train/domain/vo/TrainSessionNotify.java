package cn.wilmar.train.domain.vo;

import lombok.Data;

import java.util.Date;

@Data
public class TrainSessionNotify {
    private String trainId;
    private String subject;
    private String content;
    private String remindTime;
    private Date planSendTime;
    private String channels;
    private String targetUserIds;
}
