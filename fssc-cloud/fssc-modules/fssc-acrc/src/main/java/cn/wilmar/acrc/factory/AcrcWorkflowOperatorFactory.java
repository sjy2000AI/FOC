package cn.wilmar.acrc.factory;

import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.factory.impl.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.factory
 * @description: 流程审批完成，触发业务
 * @author: guofeng5
 * @createAt: 2024-04-29 19:12
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-04-29 19:12
 * @comments: 流程审批完成，触发业务
 * @version: V1.0
 */
public class AcrcWorkflowOperatorFactory {
    static Map<String, AcrcWorkflowOperator> operatorMap = new HashMap<>();

    static {
        //清账流程，判断是否有关闭的RV单，将关闭的RV单推送至SAP
        operatorMap.put(AcrcProcTypeEnum.AR09.getProcType(), new StacWorkflowHandler());
        //客户结算规则配置流程，数据推送SAP
        operatorMap.put(AcrcProcTypeEnum.AR01.getProcType(), new AcrcRuleWorkflowHandler());
        // 量差
        operatorMap.put(AcrcProcTypeEnum.AR03.getProcType(), new QuantityDifferenceWorkflowHandler());
        // 价差
        operatorMap.put(AcrcProcTypeEnum.AR04.getProcType(), new QuantityDifferenceWorkflowHandler());
        // 票折流程
        operatorMap.put(AcrcProcTypeEnum.AR05.getProcType(), new BillDiscountWorkflowHandler());
        //通知对账流程
        operatorMap.put(AcrcProcTypeEnum.AR02.getProcType(), new AcrcNotifyAcctHandler());
        // 扣费差异审批流程
        operatorMap.put(AcrcProcTypeEnum.AR07.getProcType(), new ReductionWorkflowHandler());
        // 勾选开票和临时开票流程
        operatorMap.put(AcrcProcTypeEnum.AR15.getProcType(), new AcrcCheckInvoiceWorkflowHandler());
    }

    public static Optional<AcrcWorkflowOperator> getOperation(String operator) {
        return Optional.ofNullable(operatorMap.get(operator));
    }
}
