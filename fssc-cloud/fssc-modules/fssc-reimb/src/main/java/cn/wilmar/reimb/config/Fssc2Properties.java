package cn.wilmar.reimb.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: FSSC2.0相关的配置
 * @date 2025/4/28 8:43
 */
@ConfigurationProperties(prefix = "fssc2")
@Component
@Data
public class Fssc2Properties {
    private BasicAuth basicAuth = new BasicAuth();
    private FormUrl formUrl = new FormUrl();

    @Data
    public class BasicAuth {
        private String username;
        private String password;
    }

    @Data
    public class FormUrl {
        private String customer;
    }
}
