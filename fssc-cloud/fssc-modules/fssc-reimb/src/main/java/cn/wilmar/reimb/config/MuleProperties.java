package cn.wilmar.reimb.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties(prefix = "mule")
@Component
@Data
public class MuleProperties {

    private String sourceSysId;

    private CFCA cfca = new CFCA();

    @Data
    public class CFCA {
        private String targetSysId;
        private String clientId;
        private String clientSecret;
        private String nodeId;
        private String business;
        private Header wakeUpParam = new Header();
        private Header wakeUpResult = new Header();
    }

    @Data
    public class Header {
        private String url;
        private String serviceName;
    }

}
