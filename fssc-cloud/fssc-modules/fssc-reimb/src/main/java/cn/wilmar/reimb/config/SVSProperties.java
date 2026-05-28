package cn.wilmar.reimb.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: sso相关的配置
 * @date 2024/8/28 14:25
 */
@Data
@Configuration
public class SVSProperties {

    // 服务器 IP,多个时以半角逗号分隔
    @Value("${svs.hosts}")
    private String[] hosts;

    // 服务器端口
    @Value("${svs.port}")
    private String port;

    // 连接时间(ms)
    @Value("${svs.connectTimeout}")
    private String connectTimeout;

    // 接收时间(ms)
    @Value("${svs.receiveTimeout}")
    private String receiveTimeout;

    // 日志配置文件路径
    @Value("${svs.logbackConfigPath}")
    private String logbackConfigPath;

    // 多机证书同步接口服务器 IP 设置
    @Value("${svs.logbackConfigPath}")
    private List<String> syncHosts;

}
