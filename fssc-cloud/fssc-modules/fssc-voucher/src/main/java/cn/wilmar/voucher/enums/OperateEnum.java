package cn.wilmar.voucher.enums;

public enum OperateEnum {
    CREATE("C", "新増"),

    RECREATE("R", "重新产生"),

    UPDATE("U", "修改"),

    DELETE("D", "删除");

    /**
     * 状态码
     */
    private String code;
    /**
     * 描述
     */
    private String desc;

    OperateEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }
}
