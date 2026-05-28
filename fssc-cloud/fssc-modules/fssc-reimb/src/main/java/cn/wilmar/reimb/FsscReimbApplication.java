package cn.wilmar.reimb;

import com.ctrip.framework.apollo.spring.annotation.EnableApolloConfig;
import com.ruoyi.common.security.annotation.EnableCustomConfig;
import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import com.ruoyi.common.swagger.annotation.EnableCustomSwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 费用报销模块
 * @date 2024/8/27 10:58
 */
@EnableApolloConfig
@EnableCustomConfig
@EnableCustomSwagger2
@EnableRyFeignClients
@SpringBootApplication(scanBasePackages = {"com.ruoyi", "cn.wilmar"})
public class FsscReimbApplication {

    public static void main(String[] args) {
        SpringApplication.run(FsscReimbApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  费用报销模块启动成功   ლ(´ڡ`ლ)ﾞ ");
    }
}
