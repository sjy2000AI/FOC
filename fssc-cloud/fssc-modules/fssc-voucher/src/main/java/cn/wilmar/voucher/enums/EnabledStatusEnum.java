package cn.wilmar.voucher.enums;

/**
 * 启用状态枚举
 */
public enum EnabledStatusEnum {
    ENABLED(0, "启用"),
    DISABLED(1, "禁用");
    /**
     * 状态码
     */
    private Integer code;
    /**
     * 描述
     */
    private String desc;

    EnabledStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }
}
