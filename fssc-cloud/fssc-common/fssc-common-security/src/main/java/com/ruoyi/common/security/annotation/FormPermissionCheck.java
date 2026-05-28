package com.ruoyi.common.security.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 表单数据权限切面标记：在特定来源（如我的草稿）下对业务单号做补充鉴权。
 * <p>
 * 具体业务由各模块实现 FormMyDraftApplicantChecker 完成。
 * </p>
 *
 * @author ymr
 * @date 2026/04/02
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface FormPermissionCheck {

    /**
     * 请求参数名：来源标识（同时会尝试从 Referer 的 query 中解析同名参数）
     */
    String fromParam() default "from";

    /**
     * 触发鉴权时 from 的取值
     */
    String fromValue() default "myDraft";

    /**
     * 业务单号在方法参数中的名称（支持 {@link org.springframework.web.bind.annotation.PathVariable}
     * 与 {@link org.springframework.web.bind.annotation.RequestParam}）
     */
    String businessIdParam() default "businessId";
}
