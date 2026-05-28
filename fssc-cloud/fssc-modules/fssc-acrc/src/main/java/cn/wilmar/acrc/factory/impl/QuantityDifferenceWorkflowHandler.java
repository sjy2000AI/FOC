package cn.wilmar.acrc.factory.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.api.domain.DiffFormBatchHead;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.MatchConstant;
import cn.wilmar.acrc.constant.SpreadConstant;
import cn.wilmar.acrc.constant.TallyConstant;
import cn.wilmar.acrc.domain.DiffFormInventoryItem;
import cn.wilmar.acrc.domain.DiffFormSpreadRppi;
import cn.wilmar.acrc.factory.AcrcWorkflowOperator;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.flowable.api.domain.FlowInstance;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.constant.Constants;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: 量差流程流程审批完成处理器
 * @Author: xinpu
 * @Date: 2024-05-06 16:47
 * @Version: v1.0
 **/
@Slf4j
public class QuantityDifferenceWorkflowHandler implements AcrcWorkflowOperator {

    @Override
    public boolean workflowComplete(String businessId) {
        if (StringUtils.isEmpty(businessId)) {
            return false;
        }
        ICommCcpHeadService headService = SpringUtils.getBean(ICommCcpHeadService.class);
        IAcrcBatchBizLogicService acrcBatchBizLogicService = SpringUtils.getBean(IAcrcBatchBizLogicService.class);
        CommCcpHead head = headService.searchHeadByBusinessId(businessId);
        // 业务类型编码
        String businessType = head.getBusinessType();
        String batchNo = head.getBatchNo();
        log.info("流程结束后，对账批次号：{}业务单号：{}执行业务类型：{}", batchNo, businessId, businessType);
        return switch (businessType) {
            case TallyConstant.BUSINESS_TYPE -> refreshInvoiceZdf(businessId, batchNo, acrcBatchBizLogicService);
            case AcrcConstant.BUSINESS_TYPE_MATCH -> handleMatchProcess(businessId, batchNo, acrcBatchBizLogicService);
            case SpreadConstant.BUSINESS_TYPE_NORMAL, SpreadConstant.BUSINESS_TYPE_ADVANCE -> handleSpreadProcess(businessId, businessType);
            //改为等待节点调用
            //case AcrcConstant.BUSINESS_TYPE_INVENTORY -> invokeInventoryService(businessId);
            //case SpreadConstant.BUSINESS_TYPE_NORMAL -> handleSpreadProcess(businessId);
            default -> true;
        };
    }

    private boolean refreshInvoiceZdf(String businessId, String batchNo, IAcrcBatchBizLogicService acrcBatchBizLogicService) {
        // 新启线程，调用对账平台的刷新zdf和系统发票服务
        try {
            acrcBatchBizLogicService.refreshInvoiceZdf(batchNo, false);
            //
            List<String> msgList = new ArrayList<>();
            IAcrcSapWsService acrcSapWsService = SpringUtils.getBean(IAcrcSapWsService.class);
            //触发子流程
            BatchFormUtils.triggerSubProcess(batchNo, true, msgList);
            //匹配完成直接提交金税开票，方法内部会自动判断满足条件的会自动提交金税开票
            acrcSapWsService.submitToInvoice(batchNo, true, msgList);
            //触发通知开票流程
            BatchFormUtils.triggerNoticeInvoiceProc(batchNo, msgList, true);
        } catch (Exception e) {
            log.error("流程结束后，业务单号：{}执行对账平台的刷新发票及ZDF信息！错误消息：{}", businessId, e.getMessage());
        }
        return true;
    }

    private boolean handleMatchProcess(String businessId, String batchNo, IAcrcBatchBizLogicService acrcBatchBizLogicService) {
        // 根据对账批次号，查询是否有在途未理货流程
        ICommCcpHeadService headService = SpringUtils.getBean(ICommCcpHeadService.class);
        List<CommCcpHead> tallyProcessList = headService.list(new LambdaQueryWrapper<CommCcpHead>()
                .eq(CommCcpHead::getBatchNo, batchNo)
                .eq(CommCcpHead::getBusinessType, TallyConstant.BUSINESS_TYPE));
        log.info("流程结束后，业务单号：{}相关的理货流程数量:{}！", businessId, tallyProcessList.size());
        if (CollUtil.isNotEmpty(tallyProcessList)) {
            List<String> busidList = tallyProcessList.stream().map(CommCcpHead::getBusinessId).toList();
            // 获取流程状态
            IAcrcMdmService acrcMdmService = SpringUtils.getBean(IAcrcMdmService.class);
            List<FlowInstance> procList = acrcMdmService.queryProcStatusMap(busidList);
            log.info("流程结束后，业务单号：{}相关的理货流程流程数据：{}！", businessId, procList.toString());
            if (CollUtil.isNotEmpty(procList)) {
                // 键是businessId，值是status
                Map<String, String> procStatucMap = new HashMap<>();
                Map<String, String> procMap = new HashMap<>();
                procList.forEach(flowInstance -> {
                    procStatucMap.put(flowInstance.getBusinessId(), flowInstance.getStatus());
                    procMap.put(flowInstance.getBusinessId(), flowInstance.getFlowInstanceId());
                });
                for (String busId : busidList) {
                    String status = procStatucMap.get(busId);
                    if (ProcessConstants.Status.IN_PROCESS.getState().equals(status)) {
                        log.info("流程结束后，业务单号：{}自动结束理货流程流程单据号：{}！", businessId, busId);
                        completeProcess(busId, procMap.get(busId));
                    }
                }
            }
        }

        //#670 重出结算也要删除对账批次表头数据 2025-2-10 15:16:39-ymr
        IDiffFormBatchHeadService diffBatchHeadService = SpringUtils.getBean(IDiffFormBatchHeadService.class);
        DiffFormBatchHead unMtchHead = diffBatchHeadService.searchBatchHead(businessId);
        if(ObjectUtil.isNotNull(unMtchHead) && unMtchHead.isResettlementFlag()){
            log.info("流程结束后，业务单号：{}由于重出结算自动删除对账批次表头数据！", businessId);
            IAcrcFormBatchHeadService acrcFormBatchHeadService = SpringUtils.getBean(IAcrcFormBatchHeadService.class);
            acrcFormBatchHeadService.deleteBatchHeadByBatchNo(batchNo);
            //重出结算触发通知对账流程
            BatchFormUtils.triggerNotifyAcctProc(unMtchHead.getSalesOrg(), unMtchHead.getCust(), unMtchHead.getBu());
        }

        if (ObjectUtil.isNotNull(unMtchHead) && !unMtchHead.isResettlementFlag()) {
            // 不是重出结算的情况下才需要调用对账平台的匹配方法
            matchDataByBatchNo(businessId, batchNo, acrcBatchBizLogicService);
        }
        return true;
    }

    private void completeProcess(String businessId, String flowInstanceId) {
        IProcessService processService = SpringUtils.getBean(IProcessService.class);
        R r = processService.autoComplete(flowInstanceId);
        log.info("业务单号：{}，流程单号：{}，自动结束流程结果编码：{}，自动结束流程结果数据：{}，自动结束流程结果消息：{}",
                businessId, flowInstanceId, r.getCode(), r.getData(), r.getMsg());
        if (r.getCode() == Constants.SUCCESS) {
            log.info("业务单号：{}，流程单号：{}自动结束流程成功！", businessId, flowInstanceId);
        } else {
            log.error("业务单号：{}，流程单号：{}自动结束流程失败！", businessId, flowInstanceId);
        }
    }

    private boolean matchDataByBatchNo(String businessId, String batchNo, IAcrcBatchBizLogicService acrcBatchBizLogicService) {
        // 调用对账平台的匹配方法
        try {
//            acrcBatchBizLogicService.handleWriteOff(batchNo, true, false, true, null);
//            List<String> msgList = new ArrayList<>();
//            IAcrcSapWsService acrcSapWsService = SpringUtils.getBean(IAcrcSapWsService.class);
//            //触发子流程
//            BatchFormUtils.triggerSubProcess(batchNo, true, msgList);
//            //匹配完成直接提交金税开票，方法内部会自动判断满足条件的会自动提交金税开票
//            acrcSapWsService.submitToInvoice(batchNo, true, msgList);
//            //触发通知开票流程
//            BatchFormUtils.triggerNoticeInvoiceProc(batchNo, msgList, true);
            acrcBatchBizLogicService.handleWriteOff4Job(batchNo, true, false, true, null);
        } catch (Exception e) {
            log.error("流程结束后，业务单号：{}执行对账平台匹的对特定对账批次匹配数据失败！错误消息：{}", businessId, e.getMessage());
        }
        return true;
    }

    private boolean invokeInventoryService(String businessId) {
        // 新启线程，调用盘盈亏接口
        try {
            log.info("流程结束后，业务单号：{}调用盘盈亏接口开始！", businessId);
            ICommCcpHeadService headService = SpringUtils.getBean(ICommCcpHeadService.class);
            IDiffFormInventoryService inventoryService = SpringUtils.getBean(IDiffFormInventoryService.class);
            IDiffFormInventoryItemService inventoryItemService = SpringUtils.getBean(IDiffFormInventoryItemService.class);
            CommCcpHead commHead = headService.searchHeadByBusinessId(businessId);
            List<DiffFormInventoryItem> itemList = inventoryItemService.searchByBusinessId(businessId);
            if (ObjectUtil.isNotEmpty(commHead) && CollUtil.isNotEmpty(itemList)) {
                //调用接口
                log.info("流程结束后，业务单号：{}调用盘盈亏接口开始excuteSapInventory！", businessId);
                inventoryService.excuteSapInventory(commHead, itemList);
            }
        } catch (Exception e) {
            log.error(MessageFormat.format("流程结束后，业务单号：{0}调用盘盈亏接口失败！错误消息：{1}", businessId, e.getMessage()));
        }
        return true;
    }

    private boolean handleSpreadProcess(String businessId, String businessType) {
        IDiffFormBatchHeadService batchHeadService = SpringUtils.getBean(IDiffFormBatchHeadService.class);
        DiffFormBatchHead diffFormBatchHead = batchHeadService.searchBatchHead(businessId);
        if (StringUtils.equals(SpreadConstant.BUSINESS_TYPE_NORMAL, businessType)) {
        /*
           价差非前置流程结束后，准备回写对账批次逻辑：
           1、loan_flag	是否需要调借贷项（0-false, 1-true）：0-false
           2、back_batch_flag	回写对账批次标识：0-不回写,1-准备回写，2-已回写：0-不回写
         */
            if (diffFormBatchHead != null
                    && !diffFormBatchHead.isLoanFlag()
                    && diffFormBatchHead.getBackBatchFlag() == SpreadConstant.BACK_BATCH_FLAG_NO
                    && !diffFormBatchHead.isResettlementFlag()){
                diffFormBatchHead.setBackBatchFlag(SpreadConstant.BACK_BATCH_FLAG_PREPARE);
                batchHeadService.updateById(diffFormBatchHead);
            }

            //重出结算处理逻辑
            if(diffFormBatchHead != null && diffFormBatchHead.isResettlementFlag()){
                String batchNo = diffFormBatchHead.getBatchNo();
                log.info("流程结束后，对账批次：{}，业务单号：{}由于差异承担方选择客户承担-重出结算，自动删除对账批次数据！", batchNo, businessId);
                /* *
                 * 选择客户承担-重出结算处理逻辑，和无法匹配数据跟进流程选择重出结算相同
                 * 1、整单重出结算，整个批次的我司数据从对账批次移除，卖场数据全部：标记删除；
                 */
                IAcrcBatchFormService acrcBatchFormService = SpringUtils.getBean(IAcrcBatchFormService.class);
                acrcBatchFormService.resettlementByBatchNo(batchNo, businessId, MatchConstant.MATCHING_REASON_14, MatchConstant.DESC_MATCHING_REASON_14);
                //结束审批中的流程
                IAcrcBatchBizLogicService bizLogicService = SpringUtils.getBean(IAcrcBatchBizLogicService.class);
                bizLogicService.invalidInProcessProc(batchNo);
                //重出结算触发通知对账流程
                BatchFormUtils.triggerNotifyAcctProc(diffFormBatchHead.getSalesOrg(), diffFormBatchHead.getCust(), diffFormBatchHead.getBu());
                // 删除关联价策价策数据
                IDiffFormSpreadRppiService spreadRppiService = SpringUtils.getBean(IDiffFormSpreadRppiService.class);
                spreadRppiService.remove(new LambdaQueryWrapper<>(DiffFormSpreadRppi.class)
                        .eq(DiffFormSpreadRppi::getBusinessId, businessId));
            }
        }

        //不论前置还是非前置，结束后都重新匹配，提交开票，触发通知开票流程
        if (ObjectUtil.isNotNull(diffFormBatchHead) && !diffFormBatchHead.isResettlementFlag()) {
            // 不是重出结算的情况下才需要调用对账平台的匹配方法
            IAcrcBatchBizLogicService bizLogicService = SpringUtils.getBean(IAcrcBatchBizLogicService.class);
            matchDataByBatchNo(businessId, diffFormBatchHead.getBatchNo(), bizLogicService);
        }
        return true;
    }
}