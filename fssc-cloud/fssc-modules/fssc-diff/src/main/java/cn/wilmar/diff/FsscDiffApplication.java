package cn.wilmar.diff;

import com.ctrip.framework.apollo.spring.annotation.EnableApolloConfig;
import com.ruoyi.common.security.annotation.EnableCustomConfig;
import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import com.ruoyi.common.swagger.annotation.EnableCustomSwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: CCP差异处理模块
 * @date 2023/12/6 10:32
 */
@EnableApolloConfig
@EnableCustomConfig
@EnableCustomSwagger2
@EnableRyFeignClients(basePackages = {"com.ruoyi", "cn.wilmar"})
@SpringBootApplication(scanBasePackages = {"com.ruoyi", "cn.wilmar"})
public class FsscDiffApplication {
    public static void main(String[] args) {
        SpringApplication.run(FsscDiffApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  CCP差异处理服务模块启动成功   ლ(´ڡ`ლ)ﾞ ");
    }
}
