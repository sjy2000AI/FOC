package com.ruoyi.auth.form;

import lombok.Data;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 外部系统获取token的输入参数
 * @date 2023/12/8 8:51
 */
@Data
public class SsoBody {
    String clientId;
    String clientSecret;
}
