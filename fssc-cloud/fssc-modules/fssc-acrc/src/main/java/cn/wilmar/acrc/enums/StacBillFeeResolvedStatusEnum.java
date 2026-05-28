package cn.wilmar.acrc.enums;

import lombok.Getter;

/**
 * @Description: 账扣费用解决状态枚举类
 * @Author: xinpu
 * @Date: 2026-03-13 13:20
 * @Version: v1.0
 **/
@Getter
public enum StacBillFeeResolvedStatusEnum {
    // 解决状态 0-未解决，1-已解决，3-部分解决
    UNSOLVED(0, "未解决"),
    SOLVED(1, "已解决"),
    PARTIALLY_SOLVED(3, "部分解决");
    
    private final int code;
    private final String name;
    StacBillFeeResolvedStatusEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }
    public static String getName(int code) {
        for (StacBillFeeResolvedStatusEnum item : StacBillFeeResolvedStatusEnum.values()) {
            if (item.getCode()== code) {
                return item.getName();
            }
        }
        return null;
    }
}