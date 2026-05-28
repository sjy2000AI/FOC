package com.ruoyi.common.log.annotation;

import com.ruoyi.common.log.enums.InterfaceType;

import java.lang.annotation.*;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 外部系统接口操作日志
 * @date 2024/2/7 10:12
 */
@Target({ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ExiLog {

    /**
     * 接口描述
     */
    public String title() default "";

    /**
     * 接口分类
     */
    public InterfaceType type() default InterfaceType.OTHER;

    /**
     * 排除指定的请求参数
     */
    public String[] excludeParamNames() default {};

}
