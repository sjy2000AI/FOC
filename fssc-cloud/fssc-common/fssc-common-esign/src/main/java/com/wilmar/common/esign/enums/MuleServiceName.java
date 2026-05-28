package com.wilmar.common.esign.enums;

/**
 * @author zhouming
 * @version 1.0
 * @description: MULE的e签宝接口服务名称
 * @date 2025/4/16 16:04
 */
public enum MuleServiceName {
    //内/外部机构管理
    QUERY_BY_MGR_LISTS("QueryByMgrLists", "内/外部机构管理"),
    //内/外部机构管理
    CREATE_SIGN_FLOWS("signflowsCreate", "创建签署流程"),
    //不存在
    NOT_EXIST("NotExist", "服务名不存在！");

    /**
     * 服务名
     */
    private final String serviceName;

    /**
     * 服务描述
     */
    private final String serviceDesc;

    public String getServiceName() {
        return serviceName;
    }

    public String getServiceDesc() {
        return serviceDesc;
    }

    MuleServiceName(String serviceName, String serviceDesc) {
        this.serviceName = serviceName;
        this.serviceDesc = serviceDesc;
    }

    public static MuleServiceName getByServiceName(String serviceName) {
        for (MuleServiceName item : MuleServiceName.values()) {
            if (item.serviceName.equals(serviceName)) {
                return item;
            }
        }

        return NOT_EXIST;
    }

}
