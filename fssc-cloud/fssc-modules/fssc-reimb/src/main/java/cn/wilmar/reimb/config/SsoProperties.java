package cn.wilmar.reimb.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: sso相关的配置
 * @date 2024/8/28 14:25
 */
@Data
@Configuration
public class SsoProperties {

    /**
     * 每刻BOSS系统接口地址
     */
    @Value("${sso.maycur.url}")
    private String maycurUrl;

    /**
     * 单点登录用到的secret
     */
    @Value("${sso.maycur.secret}")
    private String maycurSecret;

    /**
     * 每刻颁发的企业CODE
     */
    @Value("${sso.maycur.entCode}")
    private String maycurentCode;
}
