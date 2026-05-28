package cn.wilmar.work;

import cn.wilmar.annotation.EnableXxlJob;
import com.ctrip.framework.apollo.spring.annotation.EnableApolloConfig;
import com.ruoyi.common.security.annotation.EnableCustomConfig;
import com.ruoyi.common.security.annotation.EnableRyFeignClients;
import com.ruoyi.common.swagger.annotation.EnableCustomSwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@EnableApolloConfig
@EnableCustomConfig
@EnableCustomSwagger2
@EnableRyFeignClients
@EnableTransactionManagement
@EnableXxlJob
@SpringBootApplication(scanBasePackages = {"com.ruoyi", "cn.wilmar"})
public class FopWorkApplication {
    public static void main(String[] args) {
        SpringApplication.run(FopWorkApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  微服务启动成功   ლ(´ڡ`ლ)ﾞ  \n" +
                " .-------.       ____     __        \n" +
                " |  _ _   \\      \\   \\   /  /    \n" +
                " | ( ' )  |       \\  _. /  '       \n" +
                " |(_ o _) /        _( )_ .'         \n" +
                " | (_,_).' __  ___(_ o _)'          \n" +
                " |  |\\ \\  |  ||   |(_,_)'         \n" +
                " |  | \\ `'   /|   `-'  /           \n" +
                " |  |  \\    /  \\      /           \n" +
                " ''-'   `'-'    `-..-'              ");
    }
}
