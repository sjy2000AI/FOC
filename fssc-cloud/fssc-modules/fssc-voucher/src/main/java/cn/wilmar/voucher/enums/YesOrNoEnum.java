package cn.wilmar.voucher.enums;

/**
 * 启用状态枚举
 */
public enum YesOrNoEnum {
    YES(1, "是"),
    NO(0, "否");
    /**
     * 状态码
     */
    private Integer value;
    /**
     * 描述
     */
    private String code;

    YesOrNoEnum(Integer value, String code) {
        this.value = value;
        this.code = code;
    }

    public Integer getValue() {
        return value;
    }

    public String getCode() {
        return code;
    }
}
