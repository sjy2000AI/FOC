package com.ruoyi.file.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.file.config
 * @ClassName: Fssc2Properties
 * @Description: 2.0相关属性配置
 * @Author: yangmingrui
 * @CreateAt: 2025-04-29 9:49
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-29 9:49
 * @Comments: 2.0相关属性配置
 * @version: V1.0
 */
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
        //sharePoint地址
        private String sharePointUrl;
    }

}
