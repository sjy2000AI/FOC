package cn.wilmar.acrc.factory.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.domain.DiffFormBillItem;
import cn.wilmar.acrc.domain.StacFormBillFeeItem;
import cn.wilmar.acrc.factory.AcrcWorkflowInvalidOperator;
import cn.wilmar.acrc.service.IDiffFormBillItemService;
import cn.wilmar.acrc.service.IStacFormBillFeeItemService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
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
public class ReductionInvalidHandler implements AcrcWorkflowInvalidOperator {
    @Override
    public boolean workflowInvalid(CommCcpHead head) {
        log.info("扣费差异流程作废处理业务逻辑，入参：{}", head);
        if(ObjectUtil.isNotEmpty(head)){
            String businessId = head.getBusinessId();
            IDiffFormBillItemService diffFormBillItemService = SpringUtils.getBean(IDiffFormBillItemService.class);
            diffFormBillItemService.update(new LambdaUpdateWrapper<DiffFormBillItem>()
                    .set(DiffFormBillItem::getDiffApproveBid, null)
                    .set(DiffFormBillItem::getRefundType, null)
                    .eq(DiffFormBillItem::getDiffApproveBid, businessId)
            );

            IStacFormBillFeeItemService stacFormBillFeeItemService = SpringUtils.getBean(IStacFormBillFeeItemService.class);
            stacFormBillFeeItemService.update(new LambdaUpdateWrapper<>(StacFormBillFeeItem.class)
                    .eq(StacFormBillFeeItem::getRelatedReductionNo, businessId)
                    // 关联错扣审批单号
                    .set(StacFormBillFeeItem::getRelatedReductionNo, null)
                    // 清空处理方式
                    .set(StacFormBillFeeItem::getHandMethod, null)
            );
        }
        return true;
    }
}
