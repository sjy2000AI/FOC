package cn.wilmar.acrc.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties(prefix = "fssc2")
@Component
@Data
public class Fssc2Properties {
    private BasicAuth basicAuth = new BasicAuth();

    @Data
    public class BasicAuth {
        private String username;
        private String password;
    }

}
