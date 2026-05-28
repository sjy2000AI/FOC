package cn.wilmar.flowable.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties(prefix = "wx")
@Component
@Data
public class WxProperties {

    /**
     * 企业微信应用id
     */
    private String agentId;

    /**
     * WX消息通知接口地址
     */
    private String messageUrl;

}
