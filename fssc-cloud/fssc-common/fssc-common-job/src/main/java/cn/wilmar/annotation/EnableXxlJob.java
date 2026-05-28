package cn.wilmar.annotation;

import cn.wilmar.XxlJobAutoConfiguration;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * @author zhoum
 * @version 1.0
 * @description: 激活xxl-job配置
 * @date 2024年2月29日 17:11:26
 */
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
// 自动加载类
@Import({ XxlJobAutoConfiguration.class })
public @interface EnableXxlJob {

}
