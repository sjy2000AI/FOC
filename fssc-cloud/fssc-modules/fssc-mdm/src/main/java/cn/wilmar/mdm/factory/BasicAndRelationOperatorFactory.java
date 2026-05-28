package cn.wilmar.mdm.factory;


import cn.wilmar.mdm.constant.MuleServiceNameEnum;
import cn.wilmar.mdm.factory.impl.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 基础项和关联关系保存的工厂类
 * @date 2024/2/2 15:48
 */
public class BasicAndRelationOperatorFactory {
    static Map<String, BasicAndRelationOperator> operationMap = new HashMap<>();

    static {
        //销售业务线
        operationMap.put(MuleServiceNameEnum.SALE_BUSINESS_LIENE.getServiceName(), new MdmSalesBusinessLineHandler());
        //记账用信贷范围
        operationMap.put(MuleServiceNameEnum.CREDIT_AREA.getServiceName(), new MdmCreditAreaHandler());
        //销售组织
        operationMap.put(MuleServiceNameEnum.SALES_ORGANIZATION.getServiceName(), new MdmSalesOrganizationHandler());
        //销售组织所属公司
        operationMap.put(MuleServiceNameEnum.SALES_ORGANIZATION_COMPANY_CODE.getServiceName(), new MdmSalesOrganizationBukrsHandler());
        //订单原因
        operationMap.put(MuleServiceNameEnum.ORDER_REASON.getServiceName(), new MdmSapOrderReasonHandler());
        //产品组
        operationMap.put(MuleServiceNameEnum.PRODUCT_GROUP.getServiceName(), new MdmSapDivisionHandler());
        //虚拟销售组织
        operationMap.put(MuleServiceNameEnum.VIRTUAL_SALES_ORGANIZATION.getServiceName(), new MdmSapXkorgHandler());
        //接收客户信贷范围账期控制类型关系数据
        operationMap.put(MuleServiceNameEnum.CUSTOMER_AV_CREDIT.getServiceName(), new MdmCustomerAvCreditHandler());
        //接收所属系统主数据
        operationMap.put(MuleServiceNameEnum.MDM_SAP_SYSTEM.getServiceName(), new MdmSapSystemDataHandler());
        //客户组3与业务线关联关系 (ZTMDGC020)"
        operationMap.put(MuleServiceNameEnum.MDM_SAP_CUSTOMER_TYPE.getServiceName(), new MdmCustomerTypeHandler());
        //产品组和业务线关联关系
        operationMap.put(MuleServiceNameEnum.MDM_BUSINESS_LINE_PRODUCT_GROUP_REL.getServiceName(), new MdmBusinessLineProductGroupRelationHandler());
        //物料大类
        operationMap.put(MuleServiceNameEnum.MDM_MATERIAL_BIG_CLASS.getServiceName(), new MdmMaterialBigClassHandler());
        //物料中类
        operationMap.put(MuleServiceNameEnum.MDM_MATERIAL_MIDDLE_CLASS.getServiceName(), new MdmMaterialMidClassHandler());
        //物料小类
        operationMap.put(MuleServiceNameEnum.MDM_MATERIAL_SMALL_CLASS.getServiceName(), new MdmMaterialSmallClassHandler());
        //物料小小类
        operationMap.put(MuleServiceNameEnum.MDM_MATERIAL_SUB_SMALL_CLASS.getServiceName(), new MdmMaterialSubSmallClassHandler());
        //#592 订单渠道-价格组(客户) 2025-2-20 17:56:54-ymr
        operationMap.put(MuleServiceNameEnum.ORDER_CHANNEL.getServiceName(), new MdmSapOrderChannelHandler());
        //物料组-产线 2025-2-26 13:36:46-ymr
        operationMap.put(MuleServiceNameEnum.MATERIAL_GROUP.getServiceName(), new MdmSapMaterialGroupHandler());
        //归属项目组 2025-2-26 15:10:57-ymr
        operationMap.put(MuleServiceNameEnum.PROJECT_TEAM.getServiceName(), new MdmSapProjectTeamHandler());
        //销售办事处
        operationMap.put(MuleServiceNameEnum.SALES_OFFICE.getServiceName(), new MdmSapSalesOfficeHandler());
        //物料评估类科目主数据关系
        operationMap.put(MuleServiceNameEnum.EVAL_CLASS_ACCOUNT_REL.getServiceName(), new MdmSapEvaClassAccountHandler());
        //税率税码关联关系
        operationMap.put(MuleServiceNameEnum.TAX_CN.getServiceName(), new MdmSapTaxRateHandler());
        // more operators
    }

    public static Optional<BasicAndRelationOperator> getOperation(String operator) {
        return Optional.ofNullable(operationMap.get(operator));
    }
}
