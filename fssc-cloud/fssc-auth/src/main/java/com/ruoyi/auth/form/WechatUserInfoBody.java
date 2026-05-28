package com.ruoyi.auth.form;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 企业微信根据CODE获取用户信息返回的body
 * @date 2024/7/24 9:03
 */
@Data
public class WechatUserInfoBody {

    /**
     * 出错返回码，为0表示成功，非0表示调用失败
     */
    @Alias("errcode")
    private int errorCode;

    /**
     * 返回码提示语
     */
    @Alias("errmsg")
    private String errorMsg;

    /**
     * 企业微信用户id
     */
    @Alias("userid")
    private String userId;

    /**
     * 成员票据，最大为512字节，有效期为1800s。
     */
    @Alias("user_ticket")
    private String userTicket;
}
