package cn.wilmar.acrc.factory.impl;

import cn.wilmar.acrc.enums.MuleServiceNameAcrcEnum;
import cn.wilmar.acrc.factory.SapIdocStatusOperator;
import cn.wilmar.acrc.util.DiffIdocUtil;
import com.ruoyi.system.api.domain.SapIdocStatusData;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * @Description: 处理SAP idoc异步返回消息类
 * @Author: xinpu
 * @Date: 2024-03-26 17:00
 * @Version: v1.0
 **/
@Slf4j
public record DiffIdocStatusHandler(String serviceName) implements SapIdocStatusOperator {
    private static final Map<String, Predicate<List<SapIdocStatusData>>> SERVICE_HANDLER_MAP = Map.of(
            MuleServiceNameAcrcEnum.CREATE_LOANORDER.getServiceName(), DiffIdocUtil::writeBackLoanData,
            MuleServiceNameAcrcEnum.CREATE_INVOICE.getServiceName(), DiffIdocUtil::writeBackInvoiceData,
            MuleServiceNameAcrcEnum.INVENTORY.getServiceName(), DiffIdocUtil::writeBackInventoryData
    );

    @Override
    public boolean handleIdocStatus(List<SapIdocStatusData> sapIdocStatusList) {
        Predicate<List<SapIdocStatusData>> predicate = SERVICE_HANDLER_MAP.get(serviceName);
        if (predicate  == null) {
            return false;
        }
        return predicate.test(sapIdocStatusList);
    }
}