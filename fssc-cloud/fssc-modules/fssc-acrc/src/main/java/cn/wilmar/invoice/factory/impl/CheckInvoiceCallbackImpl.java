package cn.wilmar.invoice.factory.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.acrc.domain.AcrcCheckInvoiceHead;
import cn.wilmar.acrc.domain.AcrcCheckInvoiceItem;
import cn.wilmar.acrc.service.IAcrcCheckInvoiceHeadService;
import cn.wilmar.acrc.service.IAcrcCheckInvoiceItemService;
import cn.wilmar.acrc.service.IProcessService;
import cn.wilmar.flowable.api.RemoteFlowInstanceService;
import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import cn.wilmar.invoice.dto.InvoiceCallback;
import cn.wilmar.invoice.dto.ManualInvoiceCallback;
import cn.wilmar.invoice.dto.PostSourceOrderUpdateReq;
import cn.wilmar.invoice.dto.SalesInvoiceCallback;
import cn.wilmar.invoice.factory.Callback;
import cn.wilmar.invoice.service.IInvoicePlateFormService;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 勾选开票
 */
@Slf4j
@Service
public class CheckInvoiceCallbackImpl implements Callback {
    /**
     * 勾选开票头
     */
    private final IAcrcCheckInvoiceHeadService acrcCheckInvoiceHeadService;
    /**
     * 勾选开票明细
     */
    private final IAcrcCheckInvoiceItemService acrcCheckInvoiceItemService;
    /**
     * 票平台服务
     */
    private final IInvoicePlateFormService invoicePlateFormService;
    /**
     * 流程服务
     */
    private final IProcessService processService;
    /**
     * 流程服务
     */
    private final RemoteFlowInstanceService flowInstanceService;

    @Autowired
    public CheckInvoiceCallbackImpl(IAcrcCheckInvoiceHeadService acrcCheckInvoiceHeadService, IAcrcCheckInvoiceItemService acrcCheckInvoiceItemService, IInvoicePlateFormService invoicePlateFormService, IProcessService processService, RemoteFlowInstanceService flowInstanceService) {
        this.acrcCheckInvoiceHeadService = acrcCheckInvoiceHeadService;
        this.acrcCheckInvoiceItemService = acrcCheckInvoiceItemService;
        this.invoicePlateFormService = invoicePlateFormService;
        this.processService = processService;
        this.flowInstanceService = flowInstanceService;
    }

    /**
     * @see #handleInvoiceCallback(InvoiceCallback)
     */
    @Override
    public Boolean handleInvoiceCallback(InvoiceCallback callback) {
        // 获取业务单号
        String businessId = JSONUtil.getByPath(JSONUtil.parse(callback.getExtJson()), "ext25", "");
        AcrcCheckInvoiceHead acrcCheckInvoiceHead = acrcCheckInvoiceHeadService.lambdaQuery()
                .eq(AcrcCheckInvoiceHead::getBusinessId, businessId)
                .one();
        List<String> salesBillNos = Arrays.asList(callback.getSalesBillNos().split(","));
        List<InvoiceCallback.StatusInfo> processlist = callback.getProcesslist();
        // processlist为空，更新本地勾选开票明细为开具成功
        if (processlist.isEmpty()) {
            acrcCheckInvoiceHead.setInvoiceProcParam(CommonConstants.SUCCESS);
            acrcCheckInvoiceHeadService.updateById(acrcCheckInvoiceHead);
            List<AcrcCheckInvoiceItem> acrcCheckInvoiceItemList = acrcCheckInvoiceItemService.lambdaQuery()
                    .eq(AcrcCheckInvoiceItem::getHeadId, acrcCheckInvoiceHead.getId())
                    .list();
            acrcCheckInvoiceHead.setInvoiceItemList(acrcCheckInvoiceItemList);
            this.updatePostSourceOrderForSuccess(acrcCheckInvoiceHead);

            R<FlowInstance> result = flowInstanceService.getProcInstInfo(businessId, SecurityConstants.INNER);
            if (HttpStatus.SUCCESS == result.getCode() && ObjectUtil.isNotEmpty(result.getData())) {
                FlowInstance flowInstance = result.getData();
                FlowTaskVo taskVo = new FlowTaskVo();
                taskVo.setFlowInstanceId(flowInstance.getFlowInstanceId());
                processService.autoCompleteWaitTask(taskVo);
            }
            return true;
        }
        // 存在开票失败需要推送foc
        acrcCheckInvoiceHead.setInvoicePlatformBizOrder(callback.getSalesBillNos());
        acrcCheckInvoiceHead.setInvoiceProcParam(CommonConstants.FAIL);
        acrcCheckInvoiceHeadService.updateById(acrcCheckInvoiceHead);
        R<FlowInstance> result = flowInstanceService.getProcInstInfo(businessId, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == result.getCode() && ObjectUtil.isNotEmpty(result.getData())) {
            FlowInstance flowInstance = result.getData();
            FlowTaskVo taskVo = new FlowTaskVo();
            taskVo.setFlowInstanceId(flowInstance.getFlowInstanceId());
            processService.autoCompleteWaitTask(taskVo);
        }
        // 如果非空，则更新失败消息
        String errorMessage = processlist.stream()
                .map(InvoiceCallback.StatusInfo::getErrorMessage)
                .distinct()
                .collect(Collectors.joining(","));
        return acrcCheckInvoiceItemService.lambdaUpdate()
                .set(AcrcCheckInvoiceItem::getVatRes, errorMessage)
                .eq(AcrcCheckInvoiceItem::getHeadId, acrcCheckInvoiceHead.getId())
                .in(AcrcCheckInvoiceItem::getSysInvoice, salesBillNos)
                .isNull(AcrcCheckInvoiceItem::getVatRes)
                .update();
    }

    /**
     * @see #handleSalesInvoiceCallback(SalesInvoiceCallback)
     */
    @Override
    public Boolean handleSalesInvoiceCallback(SalesInvoiceCallback callback) {
        String businessId = callback.getInvoiceMain().getExt25();
        AcrcCheckInvoiceHead acrcCheckInvoiceHead = acrcCheckInvoiceHeadService.lambdaQuery()
                .eq(AcrcCheckInvoiceHead::getBusinessId, businessId)
                .one();
        List<AcrcCheckInvoiceItem> acrcCheckInvoiceItemList = acrcCheckInvoiceItemService.lambdaQuery()
                .eq(AcrcCheckInvoiceItem::getHeadId, acrcCheckInvoiceHead.getId())
                .list();
        Map<Pair<String, String>, AcrcCheckInvoiceItem> map = acrcCheckInvoiceItemList.stream()
                .collect(Collectors.toMap(item -> new ImmutablePair<>(item.getSysInvoice(), item.getInvoiceItem()), Function.identity()));
        String invoiceNo = callback.getInvoiceMain().getInvoiceNo();
        List<SalesInvoiceCallback.Relation> relationList = callback.getRelationList();
        List<AcrcCheckInvoiceItem> updateList = new ArrayList<>();
        relationList.forEach(relation -> {
            Pair<String, String> pair = new ImmutablePair<>(relation.getSalesbillNo().substring(0, relation.getSalesbillNo().indexOf("-")), relation.getSalesbillItemNo());
            AcrcCheckInvoiceItem item = map.get(pair);
            if (Objects.nonNull(item)) {
                item.setVatNum(invoiceNo);
                String str = relation.getAmountWithTax().compareTo(new BigDecimal(item.getInvoiceAmount())) == 0 ? "开票成功" : "部分成功";
                item.setVatRes(str);
                updateList.add(item);
            }
        });
        acrcCheckInvoiceItemService.updateBatchById(updateList);
        return true;
    }

    /**
     * @see #handleSalesInvoiceCallback(SalesInvoiceCallback)
     */
    @Override
    public Boolean handleManualInvoiceCallback(ManualInvoiceCallback callback) {
        // 成功推送foc，失败回到提单人
        ManualInvoiceCallback.BillInfo billInfo = callback.getBillList().getFirst();
        R<FlowInstance> result = flowInstanceService.getProcInstInfo(billInfo.getSourceOrderNos(), SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == result.getCode() && ObjectUtil.isNotEmpty(result.getData())) {
            String invoiceProcParam = CommonConstants.NO_FLAG;
            if (billInfo.getCode().equals("1")) {
                invoiceProcParam = CommonConstants.YES_FLAG;
            } else {
                acrcCheckInvoiceItemService.lambdaUpdate()
                        .set(AcrcCheckInvoiceItem::getVatRes, billInfo.getMessage())
                        .eq(AcrcCheckInvoiceItem::getHeadId, billInfo.getSourceOrderNos())
                        .update();
            }
            String invoicePlatformBizOrder = String.join(",", billInfo.getBizOrderNoList());
            acrcCheckInvoiceHeadService.lambdaUpdate()
                    .set(AcrcCheckInvoiceHead::getInvoicePlatformBizOrder, invoicePlatformBizOrder)
                    .set(AcrcCheckInvoiceHead::getCustomerBizOrderCategory, billInfo.getCustomerBizOrderCategory())
                    .set(AcrcCheckInvoiceHead::getInvoiceProcParam, invoiceProcParam)
                    .eq(AcrcCheckInvoiceHead::getBusinessId, billInfo.getSourceOrderNos())
                    .update();
            FlowInstance flowInstance = result.getData();
            FlowTaskVo taskVo = new FlowTaskVo();
            taskVo.setFlowInstanceId(flowInstance.getFlowInstanceId());
            processService.autoCompleteWaitTask(taskVo);
        } else {
            log.error("单据号：{}查询流程信息失败", billInfo.getSourceOrderNos());
            throw new ServiceException(billInfo.getSourceOrderNos() + "查询流程信息失败");
        }
        return true;
    }

    /**
     * 调用YL21045-贴源单主信息修改接口
     *
     * @param acrcCheckInvoiceHead 勾选开票数据
     */
    private void updatePostSourceOrderForSuccess(AcrcCheckInvoiceHead acrcCheckInvoiceHead) {
        PostSourceOrderUpdateReq postSourceOrderUpdateReq = new PostSourceOrderUpdateReq();
        List<PostSourceOrderUpdateReq.UpdateItem> updates = new ArrayList<>();
        List<AcrcCheckInvoiceItem> invoiceItemList = acrcCheckInvoiceHead.getInvoiceItemList();
        Map<String, List<AcrcCheckInvoiceItem>> invoiceItemMap = invoiceItemList.stream().collect(Collectors.groupingBy(AcrcCheckInvoiceItem::getSysInvoice));
        invoiceItemMap.forEach((sysInvoice, list) -> {
            PostSourceOrderUpdateReq.UpdateItem updateItem = new PostSourceOrderUpdateReq.UpdateItem();
            updateItem.setBizOrderNo(sysInvoice);
            PostSourceOrderUpdateReq.UpdateFields updateFields = new PostSourceOrderUpdateReq.UpdateFields();
            // 主信息扩展属性
            PostSourceOrderUpdateReq.ExtendedAttr extendedAttrs = new PostSourceOrderUpdateReq.ExtendedAttr();
            // 全部开票成功需要清空ext25字段
            extendedAttrs.setExt25("");
            updateFields.setExtendedAttrs(extendedAttrs);
            updateItem.setFields(updateFields);
            updates.add(updateItem);
        });
        postSourceOrderUpdateReq.setUpdates(updates);
        invoicePlateFormService.updatePostSourceOrder(postSourceOrderUpdateReq, acrcCheckInvoiceHead.getBusinessId());
    }
}
