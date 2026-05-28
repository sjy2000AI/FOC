package cn.wilmar.acrc.factory.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.factory.SapIdocStatusOperator;
import cn.wilmar.acrc.service.IHandleBillItemService;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.system.api.domain.SapIdocStatusData;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.factory.impl
 * @ClassName: ContractCostWriteOffHandler
 * @Description: 合同条款冲销返回结果处理
 * @Author: yangmingrui
 * @CreateAt: 2025-08-20 20:53
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-08-20 20:53
 * @Comments: 合同条款冲销返回结果处理
 * @version: V1.0
 */
@Slf4j
public class ContractCostWriteOffHandler implements SapIdocStatusOperator {
    @Override
    public boolean handleIdocStatus(List<SapIdocStatusData> sapIdocStatusList) {
        if(CollUtil.isEmpty(sapIdocStatusList)){
            log.info("合同条款冲销返回结果为空！");
        }
        log.info("合同条款冲销返回结果:{}", sapIdocStatusList);
        IHandleBillItemService handleBillItemService = SpringUtils.getBean(IHandleBillItemService.class);
        return handleBillItemService.updateContractWriteOffResult(sapIdocStatusList);
    }
}
