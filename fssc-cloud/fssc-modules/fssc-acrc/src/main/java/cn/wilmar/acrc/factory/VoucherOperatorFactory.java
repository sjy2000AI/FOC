package cn.wilmar.acrc.factory;

import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.factory.impl.BillDiscountVoucherHandler;
import cn.wilmar.acrc.factory.impl.StacStacBillFeeVoucherHandler;
import cn.wilmar.acrc.factory.impl.StacVoucherHandler;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.factory
 * @ClassName: VoucherOperatorFactory
 * @Description: 记账引擎处理工厂类
 * @Author: yangmingrui
 * @CreateAt: 2025-12-07 11:53
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-12-07 11:53
 * @Comments: 记账引擎处理工厂类
 * @version: V1.0
 */
public class VoucherOperatorFactory {

    static Map<String, VoucherOperator> operatorMap = new HashMap<>();

    static {
        // 票折合同条款冲销记账
        operatorMap.put(AcrcProcTypeEnum.AR05.getProcType(), new BillDiscountVoucherHandler());
        // 清账
        operatorMap.put(AcrcProcTypeEnum.AR09.getProcType(), new StacVoucherHandler());
        // 账扣费用
        operatorMap.put(AcrcProcTypeEnum.AR11.getProcType(), new StacStacBillFeeVoucherHandler());
    }

    public static Optional<VoucherOperator> getOperation(String operator) {
        return Optional.ofNullable(operatorMap.get(operator));
    }
}
