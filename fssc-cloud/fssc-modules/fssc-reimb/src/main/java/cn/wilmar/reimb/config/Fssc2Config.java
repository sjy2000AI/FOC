package cn.wilmar.reimb.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: FSSC2.0相关配置
 * @date 2025/4/28 8:48
 */
@Component
public class Fssc2Config {
    private final Fssc2Properties fssc2Properties;

    @Autowired
    public Fssc2Config(Fssc2Properties fssc2Properties) {
        this.fssc2Properties = fssc2Properties;
    }

    public String getAuthorization() {
        //Basic认证
        String username = fssc2Properties.getBasicAuth().getUsername();
        String password = fssc2Properties.getBasicAuth().getPassword();
        String auth = username + ":" + password;
        byte[] encodedAuth = Base64.getEncoder().encode(auth.getBytes(StandardCharsets.US_ASCII));
        return "Basic " + new String(encodedAuth);
    }
}
