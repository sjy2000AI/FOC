package cn.wilmar.acrc.enums;

import jodd.util.StringUtil;
import lombok.Getter;

/**
 * @Description: 账扣费用扣款类型枚举类
 * @Author: xinpu
 * @Date: 2026-03-02 18:21
 * @Version: v1.0
 **/
@Getter
public enum StacBillFeeDeductionTypeEnum {
    NON_CONTRACT_FEE("nonContractFee", "非合同费用"),
    CONTRACT_FEE("contractFee", "合同费用"),
    ERROR_DEDUCTION("errorDeduction", "错扣"),
    TEMPORARY_DEDUCTION("temporaryDeduction", "暂扣款"),
    RETURN_RED_INVOICE("returnRedInvoice", "退货红字"),
    FEE_CHARGE("feeCharge", "手续费"),
    DEPOSIT("deposit", "押金/保证金"),
    // 暂扣（未匹配）
    NOT_MATCHED("notMatched", "暂扣（未匹配）");
    private final String code;
    private final String desc;

    StacBillFeeDeductionTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
    
    public static StacBillFeeDeductionTypeEnum getByCode(String code) {
        if (StringUtil.isEmpty( code)) {
            return null;
        }
        for (StacBillFeeDeductionTypeEnum item : StacBillFeeDeductionTypeEnum.values()) {
            if (item.code.equals(code)) {
                return item;
            }
        }
        return null;
    }
}