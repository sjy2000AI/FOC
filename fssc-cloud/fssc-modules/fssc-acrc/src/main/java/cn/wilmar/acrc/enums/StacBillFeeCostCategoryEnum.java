package cn.wilmar.acrc.enums;

import jodd.util.StringUtil;
import lombok.Getter;

/**
 * @Description: 账扣费用费用类型枚举类
 * @Author: xinpu
 * @Date: 2026-03-19 00:00
 * @Version: v1.0
 **/
@Getter
public enum StacBillFeeCostCategoryEnum {
    REBATE_FEE("rebateFee", "返利费用"),
    DIRECT_SALES_FEE("directSalesFee", "直销费用"),
    MARKETING_FEE("marketingFee", "营销费用"),
    // 以下几种费用类型 = 扣款类型，code 与 StacBillFeeDeductionTypeEnum 中对应项保持一致
    ERROR_DEDUCTION("errorDeduction", "错扣"),
    DEPOSIT("deposit", "压金/保证金"),
    TEMPORARY_DEDUCTION("temporaryDeduction", "暂扣款"),
    FEE_CHARGE("feeCharge", "手续费"),
    RETURN_RED_INVOICE("returnRedInvoice", "退货红字");

    private final String code;
    private final String desc;

    StacBillFeeCostCategoryEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static StacBillFeeCostCategoryEnum getByCode(String code) {
        if (StringUtil.isEmpty(code)) {
            return null;
        }
        for (StacBillFeeCostCategoryEnum item : StacBillFeeCostCategoryEnum.values()) {
            if (item.code.equals(code)) {
                return item;
            }
        }
        return null;
    }
}
