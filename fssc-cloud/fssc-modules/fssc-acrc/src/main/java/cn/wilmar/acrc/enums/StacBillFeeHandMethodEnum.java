package cn.wilmar.acrc.enums;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * @Description: 账扣费用处理方式枚举类
 * @Author: xinpu
 * @Date: 2026-03-08 23:03
 * @Version: v1.0
 **/
@Getter
public enum StacBillFeeHandMethodEnum {
    /*
        feePay	费用报销
        contractFeeJt 合同费用（计提）
        settlementReturn	结算单返还
     */
    FEE_PAY("feePay", "费用报销", "02"),
    CONTRACT_FEE_JT("contractFeeJt", "合同费用（计提）", "01"),
    SETTLEMENT_RETURN("settlementReturn", "结算单返还", "03");
    
    private final String code;
    private final String desc;
    /** 扣费差异流程编码 */
    private final String processCode;
    StacBillFeeHandMethodEnum(String code, String desc, String processCode) {
        this.code = code;
        this.desc = desc;
        this.processCode = processCode;
    }
    
    public static StacBillFeeHandMethodEnum getByCode(String code) {
        for (StacBillFeeHandMethodEnum value : StacBillFeeHandMethodEnum.values()) {
            if (StringUtils.equals(value.code, code)) {
                return value;
            }
        }
        return null;
    }

    public static StacBillFeeHandMethodEnum getByProcessCode(String processCode) {
        for (StacBillFeeHandMethodEnum value : StacBillFeeHandMethodEnum.values()) {
            if (StringUtils.equals(value.processCode, processCode)) {
                return value;
            }
        }
        return null;
    }
}