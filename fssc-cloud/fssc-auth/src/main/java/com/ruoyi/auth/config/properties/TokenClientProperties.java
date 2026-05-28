package com.ruoyi.auth.config.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 外部系统token配置
 * @date 2025/12/30 15:02
 */
@Data
@Component
public class TokenClientProperties {

    @Value("${token.fssc2.clientId}")
    private String fssc2ClientId;

    @Value("${token.fssc2.clientSecret}")
    private String fssc2ClientSecret;

    @Value("${token.mule.clientId}")
    private String muleClientId;

    @Value("${token.mule.clientSecret}")
    private String muleClientSecret;

    private Map<String, String> tokenClients = new HashMap<>();

    @PostConstruct
    public void init() {
        tokenClients.put(fssc2ClientId, fssc2ClientSecret);
        tokenClients.put(muleClientId, muleClientSecret);
    }
}
