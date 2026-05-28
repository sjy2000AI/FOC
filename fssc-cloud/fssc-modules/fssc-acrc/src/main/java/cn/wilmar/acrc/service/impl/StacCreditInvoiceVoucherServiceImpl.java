package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.acrc.service.IHandleBillItemService;
import cn.wilmar.acrc.service.IProcessService;
import cn.wilmar.acrc.service.IStacCreditInvoiceVoucherService;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service.impl
 * @ClassName: StacCreditInvoiceVoucherServiceImpl
 * @Description: 红字发票特殊流程凭证服务实现类
 * @Author: yangmingrui
 * @CreateAt: 2025-12-07 17:23
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-12-07 17:23
 * @Comments: 红字发票特殊流程凭证服务实现类
 * @version: V1.0
 */
@Service
@Slf4j
public class StacCreditInvoiceVoucherServiceImpl implements IStacCreditInvoiceVoucherService {

    private final ICommCcpHeadService headService;
//    private final IStacFormCreditInvoiceHeadService ciHeadService;
    private final IProcessService processService;

    @Autowired
    public StacCreditInvoiceVoucherServiceImpl(ICommCcpHeadService headService,
//                                               IStacFormCreditInvoiceHeadService ciHeadService,
                                               IProcessService processService) {
        this.headService = headService;
//        this.ciHeadService = ciHeadService;
        this.processService = processService;
    }


    @Override
    public boolean handleStacCreditInvoiceVoucher(String businessId) {
        //推送记账信息至记账引擎
        log.info("开始处理红字发票特殊流程记账信息：{}", businessId);
        try {
            IHandleBillItemService curProxy = (IHandleBillItemService) AopContext.currentProxy();
            curProxy.convertBillAccountData(businessId);
        } catch (ServiceException e) {
            // 报错时：complete_writeoff_flag：合同条款冲销是否完成 0-false, 1-true
            // 查询公共表头
            CommCcpHead head = headService.searchHeadByBusinessId(businessId);
            // 查询对账业务表头信息
//            StacFormCreditInvoiceHead ciHead = ciHeadService.getBusinessHeadData(businessId);
            // 结束等待节点
            // 更新业务表头
//            updateProcessBusiData(ciHead, head);
            // 结束等待节点
            FlowTaskVo taskVo = new FlowTaskVo();
            taskVo.setFlowInstanceId(head.getFlowInstanceId());
            // 是否进入FOC任务池, Y-是, N-否
            taskVo.setIsFocPool(CommonConstants.NO_FLAG);
            if (processService.autoCompleteWaitTask(taskVo)) {
                log.info("单据号：{}处理红字发票特殊流程记账信息自动完成流程", businessId);
            } else {
                log.error("单据号：{}处理红字发票特殊流程记账信息自动完成流程失败", businessId);
            }
        }
        return true;
    }

//    private void updateProcessBusiData(StacFormCreditInvoiceHead ciHead, CommCcpHead head) {
//        ciHeadService.updateById(ciHead);
//        // 更新流程公共表头
//        processService.updateDraft(head, ProcessConstants.Status.IN_PROCESS.getState());
//    }

    @Override
    public boolean handleStacCrditInvoiceClearAcct(String businessId) {
        return false;
    }
}
