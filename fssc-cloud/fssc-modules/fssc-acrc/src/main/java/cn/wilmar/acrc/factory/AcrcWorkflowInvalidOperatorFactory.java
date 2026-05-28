package cn.wilmar.acrc.factory;

import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.factory.impl.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @Description: 流程作废操作工厂
 * @Author: xinpu
 * @Date: 2024-10-25 10:27
 * @Version: v1.0
 **/
public class AcrcWorkflowInvalidOperatorFactory {
    static Map<String, AcrcWorkflowInvalidOperator> operatorMap = new HashMap<>();

    static {
        operatorMap.put(AcrcProcTypeEnum.AR03.getProcType(), new AcrcWorkflowInvalidHandler());
        operatorMap.put(AcrcProcTypeEnum.AR05.getProcType(), new AcrcWorkflowInvalidHandler());
        operatorMap.put(AcrcProcTypeEnum.AR09.getProcType(), new StacInvalidHandler());
        operatorMap.put(AcrcProcTypeEnum.AR07.getProcType(), new ReductionInvalidHandler());
        operatorMap.put(AcrcProcTypeEnum.AR15.getProcType(), new AcrcCheckInvoiceInvalidHandler());
        operatorMap.put(AcrcProcTypeEnum.AR16.getProcType(), new AcrcOnetimeInvoiceInvalidHandler());
    }

    public static Optional<AcrcWorkflowInvalidOperator> getOperation(String operator) {
        return Optional.ofNullable(operatorMap.get(operator));
    }
}