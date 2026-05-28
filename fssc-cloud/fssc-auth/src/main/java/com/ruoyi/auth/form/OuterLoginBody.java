package com.ruoyi.auth.form;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 企业微信登陆的body
 * @date 2025/4/8 11:02
 */
@Data
public class OuterLoginBody implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * 用户名(域账号)
     */
    private String userName;

    /**
     * 企业微信账号(手机号)
     */
    private String wxUserId;

    /**
     * 登录来源系统ID
     */
    private String sourceSysId;

    /**
     * 登录票据
     */
    private String ssoTicket;
}
