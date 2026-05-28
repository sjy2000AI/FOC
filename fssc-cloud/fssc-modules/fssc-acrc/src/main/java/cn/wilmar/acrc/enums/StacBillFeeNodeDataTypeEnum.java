package cn.wilmar.acrc.enums;

import jodd.util.StringUtil;
import lombok.Getter;

/**
 * @Description: 账扣费用流程审批节点类型枚举类
 * @Author: xinpu
 * @Date: 2026-03-17 15:23
 * @Version: v1.0
 **/
@Getter
public enum StacBillFeeNodeDataTypeEnum {

    /*
        REBATE_TIER_CONFIRM 确认返利达成坎级
        DEDUCT_DEPOSIT_AUDIT 暂扣款、押金保证金审核	
        DISCREPANCY_CONFIRM 确认差异
        ALL 默认
     */
    REBATE_TIER_CONFIRM("rebateTierConfirm", "确认返利达成坎级"),

    DEDUCT_DEPOSIT_AUDIT("deductDepositAudit", "暂扣款、押金保证金审核"),

    DISCREPANCY_CONFIRM("discrepancyConfirm", "确认差异");

    private final String code;
    private final String name;

    StacBillFeeNodeDataTypeEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public static StacBillFeeNodeDataTypeEnum getByCode(String code) {
        if (StringUtil.isEmpty( code)) {
            return null;
        }
        for (StacBillFeeNodeDataTypeEnum value : StacBillFeeNodeDataTypeEnum.values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }
}