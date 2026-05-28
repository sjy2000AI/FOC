package cn.wilmar.voucher.enums;

public enum VoucherStatusEnum {
    GEN_FAIL("GEN_FAIL", "生成失败"),
    NON_PUSH("NON_PUSH", "已生成未推送"),
    PUSHING("PUSHING", "推送中"),
    ACCOUNTING("ACCOUNTING", "已推送记账中"),
    ACCOUNT_SUCCESS("ACCOUNT_SUCCESS", "已推送记账成功"),
    ACCOUNT_FAIL("ACCOUNT_FAIL", "已推送记账失败"),
    PUSH_FAIL("PUSH_FAIL", "推送失败"),
    ;
    /**
     * 状态码
     */
    private String code;
    /**
     * 描述
     */
    private String desc;

    VoucherStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }
}
