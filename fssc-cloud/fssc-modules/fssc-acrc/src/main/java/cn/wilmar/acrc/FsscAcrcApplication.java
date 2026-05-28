package cn.wilmar.acrc;

import cn.wilmar.annotation.EnableXxlJob;
import com.ctrip.framework.apollo.spring.annotation.EnableApolloConfig;
import com.ruoyi.common.security.annotation.EnableCustomConfig;
import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import com.ruoyi.common.swagger.annotation.EnableCustomSwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 对账服务模块
 *
 * @author zhanliangliang
 * @date 2023/12/6 9:17
 */
@EnableApolloConfig
@EnableXxlJob
@EnableCustomConfig
@EnableCustomSwagger2
@EnableRyFeignClients(basePackages = {"com.ruoyi", "cn.wilmar"})
@SpringBootApplication(scanBasePackages = {"com.ruoyi", "cn.wilmar"})
public class FsscAcrcApplication {

    public static void main(String[] args) {
        SpringApplication.run(FsscAcrcApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  CCP对账服务模块启动成功   ლ(´ڡ`ლ)ﾞ ");
    }

}
