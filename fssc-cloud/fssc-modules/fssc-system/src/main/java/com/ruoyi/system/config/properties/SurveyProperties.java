package com.ruoyi.system.config.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties(prefix = "survey")
@Component
@Data
public class SurveyProperties {

    private String secret;

    private Long resultExpire;

}
