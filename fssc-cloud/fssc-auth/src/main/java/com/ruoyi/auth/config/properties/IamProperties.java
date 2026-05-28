package com.ruoyi.auth.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: IAM配置
 * @date 2025/4/7 10:40
 */
@ConfigurationProperties(prefix = "iam")
@Component
@Data
public class IamProperties {

    private String clientId;

    private String clientSecret;

    private String authUrl;

    private String tokenUrl;
}
