package com.ruoyi.auth.form;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 企业微信小程序code2session接口返回参数
 * @date 2024/8/12 10:09
 */
@Data
public class Code2SessionBody {

    /**
     * 用户所属企业的corpid
     */
    @Alias("corpid")
    private String corpId;

    /**
     * 用户在企业内的UserID，对应管理端的账号，企业内唯一
     */
    @Alias("userid")
    private String userId;

    /**
     * 会话密钥
     * 会话密钥 session_key 是对用户数据进行加密签名的密钥，为了应用自身的数据安全，开发者服务器不应该把会话密钥下发到小程序，也不应该对外提供这个密钥
     */
    @Alias("session_key")
    private String sessionKey;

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
}
