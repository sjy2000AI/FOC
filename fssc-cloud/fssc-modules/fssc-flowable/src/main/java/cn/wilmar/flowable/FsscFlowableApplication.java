package cn.wilmar.flowable;

import com.ctrip.framework.apollo.spring.annotation.EnableApolloConfig;
import com.ruoyi.common.security.annotation.EnableCustomConfig;
import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import com.ruoyi.common.swagger.annotation.EnableCustomSwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 工作流引擎服务
 * @date 2023/10/11 16:22
 */
@EnableApolloConfig
@EnableCustomConfig
@EnableCustomSwagger2
@EnableDiscoveryClient
@EnableRyFeignClients(basePackages = {"com.ruoyi", "cn.wilmar"})
@SpringBootApplication(scanBasePackages = {"com.ruoyi", "cn.wilmar"})
public class FsscFlowableApplication {

    public static void main(String[] args) {
        SpringApplication.run(FsscFlowableApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  工作流引擎模块启动成功   ლ(´ڡ`ლ)ﾞ");
    }

}
