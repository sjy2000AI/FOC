package cn.wilmar.diff.domain.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 价策活动单返回消息类
 * @Author: xinpu
 * @Date: 2024-03-29 9:34
 * @Version: v1.0
 **/
@Data
public class KmisPsactMessageDto implements Serializable{
    private int bgActapplyId;
    private int detailId;
    private int status;
    private String message;
}