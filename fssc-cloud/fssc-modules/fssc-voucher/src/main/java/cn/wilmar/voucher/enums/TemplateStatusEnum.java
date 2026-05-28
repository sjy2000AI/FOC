package cn.wilmar.voucher.enums;

/**
 * 模板状态枚举
 */
public enum TemplateStatusEnum {
    DRAFT(0, "草稿"),
    PUBLISHED(1, "发布");
    /**
     * 状态码
     */
    private Integer code;
    /**
     * 描述
     */
    private String desc;

    TemplateStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }
}
