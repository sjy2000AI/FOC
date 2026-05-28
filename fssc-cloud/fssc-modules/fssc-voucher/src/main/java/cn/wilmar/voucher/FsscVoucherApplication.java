package cn.wilmar.voucher;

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
 * @description: 记账引擎模块
 * @date 2025/7/29 13:58
 */
@EnableApolloConfig
@EnableCustomConfig
@EnableCustomSwagger2
@EnableRyFeignClients(basePackages = {"com.ruoyi", "cn.wilmar"})
@EnableTransactionManagement
@SpringBootApplication(scanBasePackages = {"com.ruoyi", "cn.wilmar"})
public class FsscVoucherApplication {
    public static void main(String[] args) {
        SpringApplication.run(FsscVoucherApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  记账引擎模块启动成功   ლ(´ڡ`ლ)ﾞ  ");
    }
}
