package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.domain.StacFormBillFeeVoucher;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.service.IAcrcFlowEventService;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.acrc.service.IDiffFormInventoryService;
import cn.wilmar.acrc.service.IHandleBillItemService;
import cn.wilmar.acrc.service.IStacFormBillFeeVoucherService;
import cn.wilmar.flowable.api.domain.FlowEvent;
import com.ruoyi.common.core.constant.ProcessConstants;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service.impl
 * @ClassName: AcrcFlowEventServiceImpl
 * @Description: 对账模块流程事件处理服务实现类
 * @Author: yangmingrui
 * @CreateAt: 2024-11-08 15:55
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-11-08 15:55
 * @Comments: 提供对账模块关于流程事件的处理方法
 * @version: V1.0
 */
@Service
@Slf4j
public class AcrcFlowEventServiceImpl implements IAcrcFlowEventService {

    private final IDiffFormInventoryService inventoryService;
    private final ICommCcpHeadService commCcpHeadService;
    private final IHandleBillItemService handleBillItemService;
    private final IStacFormBillFeeVoucherService stacFormBillFeeVoucherService;

    @Autowired
    public AcrcFlowEventServiceImpl(IDiffFormInventoryService inventoryService,
                                    ICommCcpHeadService commCcpHeadService,
                                    IHandleBillItemService handleBillItemService,
                                    IStacFormBillFeeVoucherService stacFormBillFeeVoucherService) {
        this.inventoryService = inventoryService;
        this.commCcpHeadService = commCcpHeadService;
        this.handleBillItemService = handleBillItemService;
        this.stacFormBillFeeVoucherService = stacFormBillFeeVoucherService;
    }

    @Override
    public String verifyFlowEvent(FlowEvent flowEvent) {
        //流程事件校验，根据action判断具体事件如作废，驳回等
        StringBuilder sbd = new StringBuilder();
        log.info("对账模块流程事件校验入参  {}", JSONUtil.toJsonStr(flowEvent));
        if(ObjectUtil.isNotEmpty(flowEvent)){
            String businessId = flowEvent.getBusinessId();
            String action = flowEvent.getAction();
            //删除草稿是可以多选的，传的是MultiBusinessId,作废流程传的是businessId
            if(ProcessConstants.Action.CANCEL.getState().equals(action)){
                // 调用具体流程处理方法
                checkFlowEvent(businessId, action, sbd);
            }else if(ProcessConstants.Action.DELETE_DRAFT.getState().equals(action)){
                List<String> ids = flowEvent.getMultiBusinessId();
                if(CollUtil.isNotEmpty(ids)){
                    for(String busId: ids){
                        // 调用具体流程处理方法
                        checkFlowEvent(busId, action, sbd);
                    }
                }
            }
        }
        return sbd.toString();
    }

    private void checkFlowEvent(String businessId, String action, StringBuilder sbd){
        if(StringUtil.isNotEmpty(businessId)){
            CommCcpHead head = commCcpHeadService.searchHeadByBusinessId(businessId);
            if (ObjectUtil.isNotEmpty(head)) {
                String bussType = head.getBusinessType();
                String procType = head.getProcType();
                // 盘盈亏流程
                if (bussType.equals(AcrcConstant.BUSINESS_TYPE_INVENTORY)) {
                    String inventoryCheckStr = inventoryService.checkFlowEvent(businessId, action);
                    if (StringUtil.isNotEmpty(inventoryCheckStr)) {
                        sbd.append(inventoryCheckStr);
                    }
                }

                if(StringUtil.equals(procType, AcrcProcTypeEnum.AR05.getProcType())){
                    String billCheckStr = handleBillItemService.checkFlowEvent(businessId, action);
                    if (StringUtil.isNotEmpty(billCheckStr)) {
                        sbd.append(billCheckStr);
                    }
                }

                // 账扣费用流程（AR11）作废时：校验是否已生成凭证
                if (ProcessConstants.Action.CANCEL.getState().equals(action)
                        && StringUtil.equals(procType, AcrcProcTypeEnum.AR11.getProcType())) {
                    List<StacFormBillFeeVoucher> voucherList = stacFormBillFeeVoucherService.lambdaQuery()
                            .eq(StacFormBillFeeVoucher::getBusinessId, businessId)
                            .isNotNull(StacFormBillFeeVoucher::getBelnr)
                            .last("LIMIT 1")
                            .list();
                    if (CollUtil.isNotEmpty(voucherList)) {
                        sbd.append("账扣凭证已生成，请处理凭证后作废");
                    }
                }
            }
        }
    }
}
