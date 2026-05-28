package cn.wilmar.auth.iam;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Data
@Component
public class AppProperties {

    @Value("${app.security.type}")
    private String appSecurityType;

    @Value("${app.logout.url}")
    private String appLogoutUrl;
}
