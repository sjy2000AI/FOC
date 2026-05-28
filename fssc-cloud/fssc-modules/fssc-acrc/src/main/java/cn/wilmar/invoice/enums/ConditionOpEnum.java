package cn.wilmar.invoice.enums;

/**
 * 票易通条件运算符枚举
 */
public enum ConditionOpEnum {
    EQ("eq", "等于"),
    IN("in", "在范围内"),
    GT("gt", "大于"),
    GE("ge", "大于等于"),
    LT("lt", "小于"),
    LE("le", "小于等于"),
    NE("ne", "不等于"),
    RANGE("range", "在什么之间");;

    private final String code;
    private final String message;

    ConditionOpEnum(String code, String message) {
        this.code = code;
        this.message = message;
    }
}
