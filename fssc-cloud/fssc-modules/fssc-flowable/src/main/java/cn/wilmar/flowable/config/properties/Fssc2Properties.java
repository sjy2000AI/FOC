package cn.wilmar.flowable.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties(prefix = "fssc2")
@Component
@Data
public class Fssc2Properties {
    private BasicAuth basicAuth = new BasicAuth();
    private ConfigApi configApi = new ConfigApi();

    @Data
    public class BasicAuth {
        private String username;
        private String password;
    }

    @Data
    public class ConfigApi {
        //代办
        private String todoUrl;
        //已办
        private String finishUrl;
        
        private String todoCountUrl;

        private String approveRecordsUrl;

        private String countersignUrl;

        private String mobileApproveUrl;

        private String mbCounterSignUrl;
    }

}
