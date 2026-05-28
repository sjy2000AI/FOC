package com.ruoyi.auth.iam;

/**
 * 退出登陆类型枚举
 */
public enum SecurityTypeEnum {
    OAUTH2("oauth2"),
    CAS("cas");

    private String code;

    SecurityTypeEnum(String code){
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
