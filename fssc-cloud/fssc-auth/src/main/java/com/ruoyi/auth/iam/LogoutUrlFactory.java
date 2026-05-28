package com.ruoyi.auth.iam;

import com.ruoyi.auth.cas.CasProperties;
import org.springframework.stereotype.Component;

/**
 * @author zhoum
 * @description: 退出登陆地址工厂
 */
@Component
public class LogoutUrlFactory {

    private final CasProperties casProperties;

    private final IamLoginProperties iamProperties;

    private final AppProperties appProperties;

    public LogoutUrlFactory(CasProperties casProperties, IamLoginProperties iamProperties, AppProperties appProperties) {
        this.casProperties = casProperties;
        this.iamProperties = iamProperties;
        this.appProperties = appProperties;
    }

    /**
     * 获取退出登陆地址
     *
     * @return
     */
    public String getLogoutUrl() {
        String appSecurityType = appProperties.getAppSecurityType();
        if (SecurityTypeEnum.CAS.getCode().equals(appSecurityType)) {
            return casProperties.getCasServerLogoutUrl();
        }

        if (SecurityTypeEnum.OAUTH2.getCode().equals(appSecurityType)) {
            return iamProperties.getLogoutUrl();
        }

        return appProperties.getAppLogoutUrl();
    }
}
