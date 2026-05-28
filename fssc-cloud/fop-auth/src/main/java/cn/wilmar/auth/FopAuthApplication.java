package cn.wilmar.auth;

import com.ctrip.framework.apollo.spring.annotation.EnableApolloConfig;
import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 财务运营中心的认证服务
 * @date 2023/10/25 14:04
 */
@EnableApolloConfig
@EnableRyFeignClients
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
@ComponentScan(basePackages = {"com.ruoyi", "cn.wilmar"})
public class FopAuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(FopAuthApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  fop-auth认证授权中心启动成功   ლ(´ڡ`ლ)ﾞ  ");
    }

}
