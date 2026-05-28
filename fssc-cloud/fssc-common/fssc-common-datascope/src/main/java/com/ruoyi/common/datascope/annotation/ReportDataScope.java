package com.ruoyi.common.datascope.annotation;

import java.lang.annotation.*;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 报表数据权限注解
 * @date 2024/9/30 10:24
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ReportDataScope {

    /**
     * 报表ID
     */
    public String reportId() default "";

    /**
     * 公司代码表的别名
     */
    public String companyAlias() default "";

    /**
     * 权限字符（用于多个角色匹配符合要求的权限）默认根据权限注解@RequiresPermissions获取，多个权限用逗号分隔开来
     */
    public String permission() default "";
}
