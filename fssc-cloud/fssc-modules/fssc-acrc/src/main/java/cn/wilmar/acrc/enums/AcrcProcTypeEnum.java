package cn.wilmar.acrc.enums;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.enums
 * @className: AcrcProcTypeEnum
 * @description: 配置流程类型
 * @author: guofeng5
 * @createAt: 2024-04-29 13:16
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-04-29 13:16
 * @comments: 配置流程类型
 * @version: V1.0
 */
public enum AcrcProcTypeEnum {
    AR01("AR01", "客户结算规则配置流程"),
    AR02("AR02", "通知对账流程"),
    AR0201("AR0201", "自动"),
    AR0202("AR0202", "手动"),

    AR03("AR03", "量差流程"),
    AR04("AR04", "价差流程"),
    AR05("AR05", "票折费用流程"),
    AR0501("AR0501", "票折费用流程-前置"),
    AR0502("AR0502", "票折费用流程-非前置"),
    AR06("AR06", "实销实补流程"),
    AR07("AR07", "扣费差异流程"),
    AR0702("AR0702", "票折"),
    AR0703("AR0703", "账扣"),
    AR08("AR08", "开票流程"),
    AR0801("AR0801", "通知开票"),
    AR0802("AR0802", "直挂直对开票申请"),
    AR09("AR09", "清账流程"),
    AR0901("AR0901", "客户明细至共享"),
    AR0902("AR0902", "客户明细至业务&贸易"),
    AR0903("AR0903", "客户无明细"),
    AR10("AR10", "回款明细获取流程"),
    AR1001("AR1001", "回款明细至共享"),
    AR1002("AR1002", "回款明细至业务"),
    AR14("AR14", "客户询证流程"),
    AR11("AR11", "账扣费用处理流程"),
    AR12("AR12", "特殊红字发票流程"),
    AR15("AR15", "勾选开票和临时开票流程"),
    AR1501("AR1501", "勾选及临时开票"),
    AR16("AR16", "一次性客户开票流程"),
    AR1601("AR1601", "ONETIME开票"),
    AR17("AR17", "无业务流程-人工开票"),
    AR1701("AR1701", "人工停留开票"),
    AR18("AR18", "期货开票流程"),
    AR1801("AR1801", "期货开票"),
    AR19("AR19", "通用红字发票流程"),
    AR1901("AR1901", "通用红字发票"),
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

    AcrcProcTypeEnum(String procType, String procTypeDesc) {
        this.procType = procType;
        this.procTypeDesc = procTypeDesc;
    }

    public static AcrcProcTypeEnum getByProcType(String procType) {
        for (AcrcProcTypeEnum item : AcrcProcTypeEnum.values()) {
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
