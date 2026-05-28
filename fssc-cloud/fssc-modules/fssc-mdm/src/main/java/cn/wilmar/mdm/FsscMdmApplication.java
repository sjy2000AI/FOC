package cn.wilmar.mdm;

import com.ctrip.framework.apollo.spring.annotation.EnableApolloConfig;
import com.ruoyi.common.security.annotation.EnableCustomConfig;
import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import com.ruoyi.common.swagger.annotation.EnableCustomSwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 启动类
 * @date 2025/6/9 14:57
 */
@EnableApolloConfig
@EnableCustomConfig
@EnableCustomSwagger2
@EnableRyFeignClients(basePackages = {"com.ruoyi", "cn.wilmar"})
@EnableTransactionManagement
@SpringBootApplication(scanBasePackages = {"com.ruoyi", "cn.wilmar"})
public class FsscMdmApplication {
    public static void main(String[] args) {
        SpringApplication.run(FsscMdmApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  主数据模块启动成功   ლ(´ڡ`ლ)ﾞ  ");
    }
}
