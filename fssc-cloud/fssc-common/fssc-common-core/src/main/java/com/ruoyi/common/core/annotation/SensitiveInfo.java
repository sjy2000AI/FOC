package com.ruoyi.common.core.annotation;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.ruoyi.common.core.config.jackson.SensitiveInfoSerialize;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 脱敏注解类
 * @date 2025/6/10 14:59
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@JacksonAnnotationsInside
@JsonSerialize(using = SensitiveInfoSerialize.class)
public @interface SensitiveInfo {
    SensitiveType value();

    enum SensitiveType {
        ID_CARD, // 身份证
        MOBILE_PHONE, // 手机号
        BANK_CARD, // 银行卡
    }
}
