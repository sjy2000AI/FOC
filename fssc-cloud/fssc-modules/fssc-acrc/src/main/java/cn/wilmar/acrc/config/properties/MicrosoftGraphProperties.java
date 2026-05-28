package cn.wilmar.acrc.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties(prefix = "microsoft.graph")
@Component
@Data
public class MicrosoftGraphProperties {

    //创建应用ID
    private String clientId;

    //创建应用租户ID
    private String tenantId;

    //创建应用的secret
    private String clientSecret;

    //创建应用的权限范围
    private String scopes;

    //要读取的邮件
    private String extractMailId;

    //要读取的邮件文件夹
    private String extractMailFolderId;

    //处理完成的邮件夹
    private String doneFolderId;

    //处理完成的邮件夹
    private String failFolderId;

}
