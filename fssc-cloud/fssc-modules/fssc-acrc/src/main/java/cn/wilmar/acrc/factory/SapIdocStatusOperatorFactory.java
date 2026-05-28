package cn.wilmar.acrc.factory;

import cn.wilmar.acrc.enums.MuleServiceNameAcrcEnum;
import cn.wilmar.acrc.factory.impl.ContractCostWriteOffHandler;
import cn.wilmar.acrc.factory.impl.DiffIdocStatusHandler;
import cn.wilmar.acrc.factory.impl.StacAccountDeductionHandler;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: SAP IDOC状态处理工厂类
 * @date 2024/3/24 15:10
 */
public class SapIdocStatusOperatorFactory {
    static Map<String, SapIdocStatusOperator> operatorMap = new HashMap<>();

    static {
        //清账
        operatorMap.put(MuleServiceNameAcrcEnum.ACCOUNT_DEDUCTION.getServiceName(), new StacAccountDeductionHandler());
        // 借贷项订单
        operatorMap.put(MuleServiceNameAcrcEnum.CREATE_LOANORDER.getServiceName(),
                new DiffIdocStatusHandler(MuleServiceNameAcrcEnum.CREATE_LOANORDER.getServiceName()));
        // VF01系统发票
        operatorMap.put(MuleServiceNameAcrcEnum.CREATE_INVOICE.getServiceName(),
                new DiffIdocStatusHandler(MuleServiceNameAcrcEnum.CREATE_INVOICE.getServiceName()));
        //盘盈亏接口
        operatorMap.put(MuleServiceNameAcrcEnum.INVENTORY.getServiceName(),
                new DiffIdocStatusHandler(MuleServiceNameAcrcEnum.INVENTORY.getServiceName()));
        //合同条款冲销接口
        operatorMap.put(MuleServiceNameAcrcEnum.COTRACT_COST_WRITE_OFF.getServiceName(),new ContractCostWriteOffHandler());
    }

    public static Optional<SapIdocStatusOperator> getOperation(String operator) {
        return Optional.ofNullable(operatorMap.get(operator));
    }
}
