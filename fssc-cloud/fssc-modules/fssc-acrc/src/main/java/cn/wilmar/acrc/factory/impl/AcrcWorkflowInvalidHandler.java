package cn.wilmar.acrc.factory.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.MatchConstant;
import cn.wilmar.acrc.domain.AcrcFormContractDeductDetail;
import cn.wilmar.acrc.factory.AcrcWorkflowInvalidOperator;
import cn.wilmar.acrc.mapper.DiffFormInventoryItemMapper;
import cn.wilmar.acrc.service.IAcrcBatchFormService;
import cn.wilmar.acrc.service.IAcrcFormContractDeductDetailService;
import cn.wilmar.acrc.service.IDiffFormInventoryItemService;
import cn.wilmar.acrc.service.IHandleBillItemService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * @Description: 流程作废后业务处理类
 * @Author: xinpu
 * @Date: 2024-10-25 10:42
 * @Version: v1.0
 **/
@Slf4j
public class AcrcWorkflowInvalidHandler implements AcrcWorkflowInvalidOperator {
    @Override
    public boolean workflowInvalid(CommCcpHead head) {
        log.info("流程作废处理业务逻辑，入参：{}", head);
        if (head != null) {
            // 业务类型
            String businessType = head.getBusinessType();
            return switch (businessType) {
                case AcrcConstant.BUSINESS_TYPE_INVENTORY -> handleInventory(head);
                case AcrcConstant.BUSINESS_TYPE_BILL_PRE, AcrcConstant.BUSINESS_TYPE_BILL -> handleInvalidBillProc(head);
                default -> true;
            };
        }
        return true;
    }

    /**
     * @Description 处理盘盈亏流程作废后的业务数据处理
     * @param head 业务表头
     * @return boolean
     * @Author xinpu
     * @Date 2024-10-25 14:37
     */
    private boolean handleInventory(CommCcpHead head) {
        boolean result = false;
        if (MatchConstant.INVENTORY_TYPE_SYS.equals(head.getAttr1())) {
            // 重要的事情说三遍！！！：系统触发盘盈亏，在作废时需要校验是否在跑job，如果在跑job，不允许作废
            // 仅系统触发盘盈亏，把对应对账批次中这个分组号的我司数据删除，每行卖场数据重新分配分组号
            IDiffFormInventoryItemService inventoryItemService = SpringUtils.getBean(IDiffFormInventoryItemService.class);
            // 查询系统触发盘盈亏参考的分组号清单
            List<String> busList = new ArrayList<>();
            busList.add(head.getBusinessId());
            DiffFormInventoryItemMapper inventoryItemMapper = (DiffFormInventoryItemMapper) inventoryItemService.getBaseMapper();
            List<Integer> inventoryGroupNoList = inventoryItemMapper.searchNoWriteBackGroupNo(busList);
            if (CollUtil.isNotEmpty(inventoryGroupNoList)) {
                IAcrcBatchFormService batchFormService = SpringUtils.getBean(IAcrcBatchFormService.class);
                result = batchFormService.cancelMatch(head.getBusinessId(), head.getBatchNo(), inventoryGroupNoList);
            }
        }
        return result;
    }

    /**
     * @MethodName: handleInvalidBillProc
     * @Description: 票折流程作废需要更新扣费记录表状态为作废
     * @Author: yangmingrui
     * @Date: 2025/11/25 21:33
     * @param: head
     * @return: boolean
     */
    private boolean handleInvalidBillProc(CommCcpHead head){
        boolean result = true;
        if(ObjectUtil.isNotNull(head) && StringUtils.isNotEmpty(head.getBusinessId())){
            String businessId = head.getBusinessId();
            log.info("处理票折流程作废，业务ID：{}", businessId);
            IAcrcFormContractDeductDetailService deductDetailService = SpringUtils.getBean(IAcrcFormContractDeductDetailService.class);
            List<AcrcFormContractDeductDetail> list = deductDetailService.list(new LambdaQueryWrapper<AcrcFormContractDeductDetail>()
                    .eq(AcrcFormContractDeductDetail::getBusinessId, businessId));
            if(CollUtil.isEmpty(list)){
                log.info("处理票折流程作废，没有找到对应的扣费记录，业务ID：{}", businessId);
                return true;
            }
            result = deductDetailService.update(new LambdaUpdateWrapper<AcrcFormContractDeductDetail>()
                    .set(AcrcFormContractDeductDetail::getStatus, ProcessConstants.Status.CANCELED.getState())
                    .eq(AcrcFormContractDeductDetail::getBusinessId, businessId));
            if(result){
                //修正受影响的扣费记录信息
                log.info("处理票折流程作废，更新扣费记录状态成功，开始修正受影响的扣费记录信息，业务ID：{}", businessId);
                IHandleBillItemService handleBillItemService = SpringUtils.getBean(IHandleBillItemService.class);
                handleBillItemService.sendMsgAdjustContractDeduct(businessId);
            }
        }
        return result;
    }
}