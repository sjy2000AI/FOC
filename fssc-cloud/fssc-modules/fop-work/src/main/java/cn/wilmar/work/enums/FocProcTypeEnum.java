package cn.wilmar.work.enums;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.foc.enums
 * @className: FocProcTypeEnum
 * @description: 配置流程类型
 * @author: shijunyi
 * @comments: 配置流程类型
 * @version: V1.0
 */
public enum FocProcTypeEnum {
    NP01("NP01", "瑕疵待办-审批"),
    NP02("NP02", "改善建议-审批"),

    //流程类型不存在
    NOT_EXIST("NotExist", "服务不存在");
    /**
     * 流程类型
     */
    private String procType;
    /**
     * 流程类型描述
     */
    private String procTypeDesc;

    FocProcTypeEnum(String procType, String procTypeDesc) {
        this.procType = procType;
        this.procTypeDesc = procTypeDesc;
    }

    public static FocProcTypeEnum getByProcType(String procType) {
        for (FocProcTypeEnum item : FocProcTypeEnum.values()) {
            if (item.procType.equals(procType)) {
                return item;
            }
        }
        return NOT_EXIST;
    }

    public static String getProcTypeDescByProcType(String procType) {
        return getByProcType(procType).procTypeDesc;
    }

    public String getProcType() {
        return procType;
    }

    public void setProcType(String procType) {
        this.procType = procType;
    }

    public String getProcTypeDesc() {
        return procTypeDesc;
    }

    public void setProcTypeDesc(String procTypeDesc) {
        this.procTypeDesc = procTypeDesc;
    }
}
