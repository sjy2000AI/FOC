package com.ruoyi.common.core.config.fssc2;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * 配置fssc2接口账号
 * @author zhoum
 * @date 2024年12月31日 10:00
 */
@ConfigurationProperties(prefix = "fssc2-auth")
@Component
@Data
public class Fssc2AuthProperties {
    private String username;
    private String password;

    public String getAuthorization() {
        //Basic认证
        String auth = username + ":" + password;
        byte[] encodedAuth = Base64.getEncoder().encode(auth.getBytes(StandardCharsets.US_ASCII));
        return "Basic " + new String(encodedAuth);
    }

}
