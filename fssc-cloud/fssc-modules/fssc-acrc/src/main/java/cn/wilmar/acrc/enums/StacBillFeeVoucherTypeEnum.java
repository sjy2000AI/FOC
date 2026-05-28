package cn.wilmar.acrc.enums;

import lombok.Getter;

/**
 * 账扣费用凭证记账&清账类型枚举
 *
 * @author xinpu
 */
@Getter
public enum StacBillFeeVoucherTypeEnum {
    /*
        记账：1-初始记账，2-过度记账，4-重新记账，5-预提记账
        清账：11-错扣暂扣款
     */
    INITIAL(1, "初始记账"),
    TRANSITION(2, "过度记账"),
    ADJUST(3, "调整凭证"),
    REDO(4, "重新记账"),
    PROVISION(5, "预提记账"),
    ERROR_TEMPORARY_DEDUCTION(11, "错扣暂扣款");

    private final int code;
    private final String desc;

    StacBillFeeVoucherTypeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static String getDesc(int code) {
        for (StacBillFeeVoucherTypeEnum item : StacBillFeeVoucherTypeEnum.values()) {
            if (item.getCode() == code) {
                return item.getDesc();
            }
        }
        return null;
    }
}
