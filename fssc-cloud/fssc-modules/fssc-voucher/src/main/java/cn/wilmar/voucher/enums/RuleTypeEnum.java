package cn.wilmar.voucher.enums;

/**
 * 启用状态枚举
 */
public enum RuleTypeEnum {
    FORM(0, "单据取值"),
    FIXED(1, "固定值"),
    CONDITION(2, "条件取值"),
    MAPPING(3, "映射取值"),
    CODE(4, "代码取值");
    /**
     * 状态码
     */
    private Integer code;
    /**
     * 描述
     */
    private String desc;

    RuleTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public static RuleTypeEnum getByCode(Integer code) {
        for (RuleTypeEnum value : RuleTypeEnum.values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }
}
