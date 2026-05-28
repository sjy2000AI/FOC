package cn.wilmar.acrc.factory.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.factory.AcrcWorkflowInvalidOperator;
import cn.wilmar.acrc.service.IAcrcCheckInvoiceHeadService;
import com.ruoyi.common.core.utils.SpringUtils;
import lombok.extern.slf4j.Slf4j;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.factory.impl
 * @ClassName: ReductionInvalidHandler
 * @Description: 扣费差异流程作废处理类
 * @Author: yangmingrui
 * @CreateAt: 2025-12-21 9:33
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-12-21 9:33
 * @Comments: 扣费差异流程作废处理类
 * @version: V1.0
 */
@Slf4j
public class AcrcCheckInvoiceInvalidHandler implements AcrcWorkflowInvalidOperator {
    @Override
    public boolean workflowInvalid(CommCcpHead head) {
        log.info("勾选开票流程作废处理业务逻辑，入参：{}", head);
        if (ObjectUtil.isNotEmpty(head)) {
            String businessId = head.getBusinessId();
            IAcrcCheckInvoiceHeadService acrcCheckInvoiceHeadService = SpringUtils.getBean(IAcrcCheckInvoiceHeadService.class);
            acrcCheckInvoiceHeadService.cancel(businessId);
        }
        return true;
    }
}
