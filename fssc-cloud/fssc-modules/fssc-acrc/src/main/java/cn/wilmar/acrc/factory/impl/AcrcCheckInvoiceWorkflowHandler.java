package cn.wilmar.acrc.factory.impl;

import cn.wilmar.acrc.factory.AcrcWorkflowOperator;
import cn.wilmar.acrc.service.IAcrcCheckInvoiceHeadService;
import com.ruoyi.common.core.utils.SpringUtils;
import lombok.extern.slf4j.Slf4j;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 勾选开票流程审批完成处理业务逻辑
 * @date 2026/5/6 10:57
 */
@Slf4j
public class AcrcCheckInvoiceWorkflowHandler implements AcrcWorkflowOperator {
    @Override
    public boolean workflowComplete(String businessId) {
        log.info("勾选开票流程审批完成处理业务逻辑，businessId：{}", businessId);
        IAcrcCheckInvoiceHeadService acrcCheckInvoiceHeadService = SpringUtils.getBean(IAcrcCheckInvoiceHeadService.class);
        acrcCheckInvoiceHeadService.complete(businessId);
        return true;
    }
}
