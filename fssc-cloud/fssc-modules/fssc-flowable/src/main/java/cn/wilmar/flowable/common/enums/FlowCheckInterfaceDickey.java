package cn.wilmar.flowable.common.enums;

import cn.wilmar.flowable.common.constant.FlowConstant;
import lombok.Getter;

/**
 * @Description: 流程检查接口字典key枚举类
 * @Author: xinpu
 * @Date: 2025-02-14 9:26
 * @Version: v1.0
 **/
@Getter
public enum FlowCheckInterfaceDickey {
    // 结算规则审批提交前校验接口字典码
    AC_AR01("AR01", FlowConstant.FLOW_CHECK_INTERFACE_ACRC_AR01),
    // 票折流程提交前校验接口字典码
    AC_AR05("AR05", FlowConstant.FLOW_CHECK_INTERFACE_ACRC_AR05),
    // 价差流程提交前校验接口字典码
    AC_AR04("AR04", FlowConstant.FLOW_CHECK_INTERFACE_ACRC_AR04),
    // 价差流程提交前校验接口字典码
    AC_AR08("AR08", FlowConstant.FLOW_CHECK_INTERFACE_ACRC_AR08),
    // 回款明细获取流程提交前校验接口字典码
    AC_AR10("AR10", FlowConstant.FLOW_CHECK_INTERFACE_ACRC_AR10),
    // 一次性客户开票流程提交前校验接口字典码
    AC_AR16("AR16", FlowConstant.FLOW_CHECK_INTERFACE_ACRC_AR16),
    ;

    // 流程编码
    private String formCode;
    // 字典码
    private String dicKey;

    FlowCheckInterfaceDickey(String formCode, String dicKey) {
        this.formCode = formCode;
        this.dicKey = dicKey;
    }

    // 根据key获取value
    public static String getDicKey(String key) {
        for (FlowCheckInterfaceDickey dickey : FlowCheckInterfaceDickey.values()) {
            if (dickey.getFormCode().equals(key)) {
                return dickey.getDicKey();
            }
        }
        return null;
    }
}
