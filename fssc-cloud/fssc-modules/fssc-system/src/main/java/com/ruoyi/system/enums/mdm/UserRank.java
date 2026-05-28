package com.ruoyi.system.enums.mdm;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 员工职级
 * @date 2024/3/17 11:15
 */
public enum UserRank {
    MANAGEMENT("10", "管理层"),
    SENIOR_MANAGER("15", "高级经理"),
    MANAGER("20", "经理层"),
    DIRECTOR("30", "主任层"),
    EMPLOYEE("40", "员工层"),
    NOT_EXIST("", "");

    private final String code;
    private final String description;

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    UserRank(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static UserRank fromCode(String code) {
        for (UserRank rank : UserRank.values()) {
            if (rank.getCode().equals(code)) {
                return rank;
            }
        }
        return NOT_EXIST;
    }

    public static String getRankDesc(String code) {
        return fromCode(code).getDescription();
    }

}
