package cn.wilmar.voucher.enums;

/**
 * 启用状态枚举
 */
public enum BussOprEnum {
    DEL("DEL", "删除凭证数据"),
    PUSH("PUSH", "推送sap");
    /**
     * 状态码
     */
    private String value;
    /**
     * 描述
     */
    private String code;

    BussOprEnum(String value, String code) {
        this.value = value;
        this.code = code;
    }

    public String getValue() {
        return value;
    }

    public String getCode() {
        return code;
    }
}
