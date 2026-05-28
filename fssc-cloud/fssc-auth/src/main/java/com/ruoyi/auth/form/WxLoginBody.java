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
public class WxLoginBody implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * 用户名(域账号)
     */
    private String username;

    /**
     * 用户密码
     */
    private String password;

    /**
     * 企业微信账号(手机号)
     */
    private String wxUserId;

}
