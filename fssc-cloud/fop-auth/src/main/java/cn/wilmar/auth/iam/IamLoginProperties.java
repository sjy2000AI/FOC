package cn.wilmar.auth.iam;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: IAM配置
 * @date 2025/4/7 10:40
 */
@ConfigurationProperties(prefix = "iam.login")
@Component
@Data
public class IamLoginProperties {

    private String clientId;

    private String appSecret;

    private String serverUrlPrefix;

    private String tokenUrl;

    private String profileUrl;

    private String redirectUri;

    private String loginUrl;

    private String logoutUrl;

    private String apiId;

    private String apiSecret;

    @Value("${app.server.host.url}")
    private String appServerUrl;

    @Value("${app.login.url}")
    private String appLoginUrl;
}
