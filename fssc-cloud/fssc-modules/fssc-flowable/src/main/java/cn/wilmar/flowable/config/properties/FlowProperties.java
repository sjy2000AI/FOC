package cn.wilmar.flowable.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties(prefix = "flow")
@Component
@Data
public class FlowProperties {

    //流程未知状态超时时间
    private Long unknownStateTimeout;

    //单据详情地址
    private String formDetailUrl;

}
