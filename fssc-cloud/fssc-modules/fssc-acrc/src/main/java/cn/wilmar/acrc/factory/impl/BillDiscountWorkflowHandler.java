package cn.wilmar.acrc.factory.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.api.domain.DiffFormBatchHead;
import cn.wilmar.acrc.constant.MatchConstant;
import cn.wilmar.acrc.factory.AcrcWorkflowOperator;
import cn.wilmar.acrc.service.IAcrcBatchFormService;
import cn.wilmar.acrc.service.IAcrcFormNotifyAcctService;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.acrc.service.IDiffFormBatchHeadService;
import cn.wilmar.acrc.service.IHandleBillItemService;
import cn.wilmar.acrc.util.BatchFormUtils;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.factory.impl
 * @ClassName: BillDiscountWorkflowHandler
 * @Description: 票折流程审批完成处理器
 * @Author: yangmingrui
 * @CreateAt: 2025-03-03 15:46
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-03-03 15:46
 * @Comments: 票折流程审批完成处理器
 * @version: V1.0
 */
@Slf4j
public class BillDiscountWorkflowHandler implements AcrcWorkflowOperator {

    @Override
    public boolean workflowComplete(String businessId) {
        log.info("票折流程结束后业务逻辑处理，业务单号：{}", businessId);
        if (StringUtils.isEmpty(businessId)) {
            return false;
        }
        ICommCcpHeadService headService = SpringUtils.getBean(ICommCcpHeadService.class);
        CommCcpHead head = headService.searchHeadByBusinessId(businessId);
        // 业务类型编码
        String batchNo = head.getBatchNo();
        //#670 重出结算也要删除对账批次表头数据
        IDiffFormBatchHeadService diffBatchHeadService = SpringUtils.getBean(IDiffFormBatchHeadService.class);
        DiffFormBatchHead unMtchHead = diffBatchHeadService.searchBatchHead(businessId);
        if(StringUtils.isNotEmpty(batchNo) && ObjectUtil.isNotNull(unMtchHead)){
            if (unMtchHead.isResettlementFlag()) {
                log.info("流程结束后，业务单号：{}由于差异承担方选择客户承担-重出结算，自动删除对账批次数据！", businessId);
                /* *
                 * 选择客户承担-重出结算处理逻辑，和无法匹配数据跟进流程选择重出结算相同
                 * 1、整单重出结算，整个批次的我司数据从对账批次移除，卖场数据全部：标记删除；
                 */
                IAcrcBatchFormService acrcBatchFormService = SpringUtils.getBean(IAcrcBatchFormService.class);
                acrcBatchFormService.resettlementByBatchNo(batchNo, businessId, MatchConstant.MATCHING_REASON_14, MatchConstant.DESC_MATCHING_REASON_14);
                //重出结算触发通知对账流程
                BatchFormUtils.triggerNotifyAcctProc(head.getSalesOrg(), head.getCustomer(), head.getBu());
            }else{
                log.info("流程结束后，业务单号：{}处理！", businessId);
                IHandleBillItemService handleBillItemService = SpringUtils.getBean(IHandleBillItemService.class);
                return handleBillItemService.workflowComplete(businessId);
            }
        }
        return true;
    }
}
