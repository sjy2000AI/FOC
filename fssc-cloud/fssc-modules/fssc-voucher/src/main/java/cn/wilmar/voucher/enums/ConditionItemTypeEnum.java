package cn.wilmar.voucher.enums;

/**
 * 启用状态枚举
 */
public enum ConditionItemTypeEnum {
    FIELD("FIELD", "字段"),
    OPERATOR("OPERATOR", "运算符"),
    VALUE("VALUE", "值"),
    CONNECTOR("CONNECTOR", "连接符"),
    BRACKET("BRACKET", "括号");
    /**
     * 状态码
     */
    private String code;
    /**
     * 描述
     */
    private String desc;

    ConditionItemTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }
}
