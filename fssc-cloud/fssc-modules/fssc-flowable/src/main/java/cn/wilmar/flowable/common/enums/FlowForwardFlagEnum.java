package cn.wilmar.flowable.common.enums;

/**
 * 流程转发转办标志枚举
 */
public enum FlowForwardFlagEnum {
    /**
     * 转发
     */
    FORWARD("1", "转发"),
    /**
     * 意见征询
     */
    OPINION("2", "意见征询"),
    /**
     * 转办
     */
    REASSIGN("3", "转办");

    private String value;

    private String desc;

    FlowForwardFlagEnum(String value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public String getValue() {
        return value;
    }

    public String getDesc() {
        return desc;
    }
}
