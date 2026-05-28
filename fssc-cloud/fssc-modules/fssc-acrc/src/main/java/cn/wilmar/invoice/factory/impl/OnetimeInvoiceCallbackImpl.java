package cn.wilmar.invoice.factory.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.domain.AcrcOnetimeInvoiceHead;
import cn.wilmar.acrc.domain.AcrcOnetimeInvoiceItem;
import cn.wilmar.acrc.domain.vo.AcrcOnetimeInvoiceHeadVO;
import cn.wilmar.acrc.service.IAcrcOnetimeInvoiceHeadService;
import cn.wilmar.acrc.service.IAcrcOnetimeInvoiceItemService;
import cn.wilmar.acrc.service.IProcessService;
import cn.wilmar.flowable.api.RemoteFlowInstanceService;
import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 一次性开票
 */
@Slf4j
@Service
public class OnetimeInvoiceCallbackImpl implements Callback {
    /**
     * 勾选开票头
     */
    private final IAcrcOnetimeInvoiceHeadService acrcOnetimeInvoiceHeadService;
    /**
     * 勾选开票明细
     */
    private final IAcrcOnetimeInvoiceItemService acrcOnetimeInvoiceItemService;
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
    public OnetimeInvoiceCallbackImpl(IAcrcOnetimeInvoiceHeadService acrcOnetimeInvoiceHeadService, IAcrcOnetimeInvoiceItemService acrcOnetimeInvoiceItemService, IInvoicePlateFormService invoicePlateFormService, IProcessService processService, RemoteFlowInstanceService flowInstanceService) {
        this.acrcOnetimeInvoiceHeadService = acrcOnetimeInvoiceHeadService;
        this.acrcOnetimeInvoiceItemService = acrcOnetimeInvoiceItemService;
        this.invoicePlateFormService = invoicePlateFormService;
        this.processService = processService;
        this.flowInstanceService = flowInstanceService;
    }

    /**
     * @see #handleSalesInvoiceCallback(SalesInvoiceCallback)
     */
    @Override
    public Boolean handleSalesInvoiceCallback(SalesInvoiceCallback callback) {
        String businessId = callback.getInvoiceMain().getExt25();
        AcrcOnetimeInvoiceHead head = acrcOnetimeInvoiceHeadService.lambdaQuery()
                .eq(AcrcOnetimeInvoiceHead::getBusinessId, businessId)
                .one();
        List<AcrcOnetimeInvoiceItem> invoiceItemList = acrcOnetimeInvoiceItemService.lambdaQuery()
                .eq(AcrcOnetimeInvoiceItem::getHeadId, head.getId())
                .list();
        Map<Pair<String, String>, AcrcOnetimeInvoiceItem> map = invoiceItemList.stream()
                .collect(Collectors.toMap(item -> new ImmutablePair<>(item.getSysInvoice(), item.getInvoiceItem()), Function.identity()));
        String invoiceNo = callback.getInvoiceMain().getInvoiceNo();
        List<SalesInvoiceCallback.Relation> relationList = callback.getRelationList();
        List<AcrcOnetimeInvoiceItem> updateList = new ArrayList<>();
        relationList.forEach(relation -> {
            Pair<String, String> pair = new ImmutablePair<>(relation.getSalesbillNo().substring(0, relation.getSalesbillNo().indexOf("-")), relation.getSalesbillItemNo());
            AcrcOnetimeInvoiceItem item = map.get(pair);
            if (Objects.nonNull(item)) {
                item.setVatNum(invoiceNo);
                String str = relation.getAmountWithTax().compareTo(new BigDecimal(item.getInvoiceAmount())) == 0 ? "开票成功" : "部分成功";
                item.setVatRes(str);
                updateList.add(item);
            }
        });
        /*boolean allSuccess = map.values().stream().allMatch(item -> StringUtils.equals(item.getVatRes(), "开票成功"));
        if (allSuccess) {
            //head.setInvoiceProcParam(CommonConstants.SUCCESS);
            acrcOnetimeInvoiceHeadService.updateById(head);
            this.updatePostSourceOrderForSuccess(head);
            R<FlowInstance> result = flowInstanceService.getProcInstInfo(businessId, SecurityConstants.INNER);
            if (HttpStatus.SUCCESS == result.getCode() && ObjectUtil.isNotEmpty(result.getData())) {
                FlowInstance flowInstance = result.getData();
                FlowTaskVo taskVo = new FlowTaskVo();
                taskVo.setFlowInstanceId(flowInstance.getFlowInstanceId());
                processService.autoCompleteWaitTask(taskVo);
            }
        }*/
        acrcOnetimeInvoiceItemService.updateBatchById(updateList);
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
            }
            String invoicePlatformBizOrder = String.join(",", billInfo.getBizOrderNoList());
            acrcOnetimeInvoiceHeadService.lambdaUpdate()
                    .set(AcrcOnetimeInvoiceHead::getInvoicePlatformBizOrder, invoicePlatformBizOrder)
                    .set(AcrcOnetimeInvoiceHead::getCustomerBizOrderCategory, billInfo.getCustomerBizOrderCategory())
                    .set(AcrcOnetimeInvoiceHead::getInvoiceProcParam, invoiceProcParam)
                    .eq(AcrcOnetimeInvoiceHead::getBusinessId, billInfo.getSourceOrderNos())
                    .update();
            AcrcOnetimeInvoiceHeadVO vo = acrcOnetimeInvoiceHeadService.getFormData(billInfo.getSourceOrderNos());
            acrcOnetimeInvoiceHeadService.updateBizOrderForSubmit(vo.getAcrcOnetimeInvoiceHead());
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
     * @param head 勾选开票数据
     */
    private void updatePostSourceOrderForSuccess(AcrcOnetimeInvoiceHead head) {
        PostSourceOrderUpdateReq postSourceOrderUpdateReq = new PostSourceOrderUpdateReq();
        List<PostSourceOrderUpdateReq.UpdateItem> updates = new ArrayList<>();
        List<AcrcOnetimeInvoiceItem> invoiceItemList = head.getInvoiceItemList();
        Map<String, List<AcrcOnetimeInvoiceItem>> invoiceItemMap = invoiceItemList.stream().collect(Collectors.groupingBy(AcrcOnetimeInvoiceItem::getSysInvoice));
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
        invoicePlateFormService.updatePostSourceOrder(postSourceOrderUpdateReq, head.getBusinessId());
    }
}
