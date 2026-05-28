package cn.wilmar.voucher.enums;

/**
 * mvel运算符枚举
 */
public enum MvelOperatorEnum {
    IS_NULL("isNull", "为空"),

    NON_NULL("nonNull", "非空"),

    CONTAINS("contains", "包含"),

    NON_CONTAINS("nonContains", "不包含"),

    BELONG("belong", "属于"),

    NON_BELONG("nonBelong", "不属于"),

    FIRST_ROW("firstRow", "第一行值"),

    LAST_ROW("lastRow", "最后行值"),

    ANY_ROW("anyRow", "任意行值"),

    SUM("sum", "合计值"),

    FIELD_PROPERTY("fieldProperty", "字段属性"),

    CURRENT_DATE("currentDate", "当前日期"),

    ABS("abs", "绝对值"),

    MULTIPLY("multiply", "乘法"),
    ;

    /**
     * 状态码
     */
    private String code;
    /**
     * 描述
     */
    private String desc;

    MvelOperatorEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }
}
