package com.ruoyi.common.core.annotation;

import java.lang.annotation.*;

@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
public @interface TaskStatusCheck {
    /**
     * 单据号
     */
    String businessId() default "";

    /**
     * 任务节点id
     */
    String taskNodeId() default "";
}
