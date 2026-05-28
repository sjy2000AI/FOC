package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.api.domain.InvoiceRequireDTO;
import cn.wilmar.acrc.domain.AcrcCheckInvoiceHead;
import cn.wilmar.acrc.domain.AcrcCheckInvoiceItem;
import cn.wilmar.acrc.domain.dto.AcrcCheckInvoiceQueryDTO;
import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.vo.AcrcCheckInvoiceHeadVO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.mapper.AcrcCheckInvoiceHeadMapper;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.invoice.dto.*;
import cn.wilmar.invoice.dto.base.BatchQueryReq;
import cn.wilmar.invoice.dto.base.BatchQueryRes;
import cn.wilmar.invoice.dto.base.Page;
import cn.wilmar.invoice.dto.base.WhereCondition;
import cn.wilmar.invoice.service.IInvoicePlateFormService;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.util.concurrent.RateLimiter;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.enums.OaNodeType;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.RemoteMdmSapBukrsService;
import com.ruoyi.system.api.domain.MdmCustomerBasic;
import com.ruoyi.system.api.domain.MdmSapBukrs;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.wilmar.acrc.constant.InvoicePlateFormConstant.*;

@Slf4j
@Service
public class AcrcCheckInvoiceHeadServiceImpl extends ServiceImpl<AcrcCheckInvoiceHeadMapper, AcrcCheckInvoiceHead> implements IAcrcCheckInvoiceHeadService {
    /**
     * 勾选开票项目行服务
     */
    private final IAcrcCheckInvoiceItemService acrcCheckInvoiceItemService;
    /**
     * 流程服务
     */
    private final IProcessService processService;
    /**
     * 通知对账表头服务
     */
    private final ICommCcpHeadService commCcpHeadService;
    /**
     * 票平台服务
     */
    private final IInvoicePlateFormService invoicePlateFormService;
    /**
     * 主数据服务
     */
    private final IAcrcMdmService acrcMdmService;
    /**
     * 公司服务
     */
    private final RemoteMdmSapBukrsService remoteMdmSapBukrsService;

    private final IAcrcFormRuleService acrcFormRuleService;

    // 状态常量
    private static final String STATUS_AVAILABLE = "0";
    private static final String STATUS_PROCESSED = "2";
    private static final Integer NON_ISSUE_FLAG_VALUE = 1;


    @Autowired
    public AcrcCheckInvoiceHeadServiceImpl(IAcrcCheckInvoiceItemService acrcCheckInvoiceItemService, IProcessService processService,
                                           ICommCcpHeadService commCcpHeadService, IInvoicePlateFormService invoicePlateFormService,
                                           IAcrcMdmService acrcMdmService, RemoteMdmSapBukrsService remoteMdmSapBukrsService, IAcrcFormRuleService acrcFormRuleService) {
        this.acrcCheckInvoiceItemService = acrcCheckInvoiceItemService;
        this.processService = processService;
        this.commCcpHeadService = commCcpHeadService;
        this.invoicePlateFormService = invoicePlateFormService;
        this.acrcMdmService = acrcMdmService;
        this.remoteMdmSapBukrsService = remoteMdmSapBukrsService;
        this.acrcFormRuleService = acrcFormRuleService;
    }

    /**
     * @see #submitForm(AcrcCheckInvoiceHeadVO, String)
     */
    @Override
    public CommFormSaveRespDto submitForm(AcrcCheckInvoiceHeadVO vo, String nodeType) {
        this.validateForm(vo);
        // 先保存表单，再提交流程
        SpringUtils.getAopProxy(this).saveForm(vo, nodeType);
        boolean flag = true;
        CommCcpHead head = vo.getHead();
        // 调用开票平台接口
        this.updatePostSourceOrderForSubmit(vo.getAcrcCheckInvoiceHead());
        this.invoiceInstructionApply(vo.getAcrcCheckInvoiceHead().getBusinessId());
        //首次提交流程，nodeType=0并且流程号为空
        if (OaNodeType.CREATE.getCode().equals(nodeType) && StringUtils.isEmpty(head.getFlowInstanceId())) {
            commCcpHeadService.fillUpCommonFields(head);
            //业务员
            List<String> approvers = new ArrayList<>();
            if (StringUtils.isNotEmpty(head.getSaleEmployees())) {
                approvers.add(head.getSaleEmployees());
            }
            flag = processService.startProc(head, approvers);
        } else {
            flag = processService.resubmit(head.getBusinessId());
        }
        if (flag) {
            CommFormSaveRespDto commFormSaveRespDto = new CommFormSaveRespDto();
            commFormSaveRespDto.setBusinessId(head.getBusinessId());
            return commFormSaveRespDto;
        }
        throw new ServiceException("勾选开票流程提交失败!");
    }

    /**
     * 校验表单信息
     *
     * @param vo 勾选开票表单
     */
    private void validateForm(AcrcCheckInvoiceHeadVO vo) {
        AcrcRuleForm ruleForm = acrcFormRuleService.queryRuleFormByBusKey(vo.getHead().getSalesOrg()
                , vo.getHead().getBu()
                , vo.getHead().getCustomer());
        List<AcrcCheckInvoiceItem> invoiceItemList = vo.getAcrcCheckInvoiceHead().getInvoiceItemList();
        Map<String, List<AcrcCheckInvoiceItem>> invoiceItemMap = invoiceItemList.stream().collect(Collectors.groupingBy(AcrcCheckInvoiceItem::getMaterialCode));
        invoiceItemMap.forEach((materialCode, list) -> {
            BigDecimal totalAmount = list.stream().map(item -> new BigDecimal(item.getInvoiceAmount())).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
            if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
                throw new ServiceException("同物料下正负数合并小于0，请调整，如需开红票请走红票流程");
            }
            // 如果物料对应明细行全都满足条件：21结尾代表借项 && 借项的末月单独开票为否
            boolean hasDebitOrAllowedEndMonthInvoice = list.stream().allMatch(item -> item.getSapInvoiceType().endsWith("21") && Objects.equals(ruleForm.getSeparInvoice(), 0));
            if (hasDebitOrAllowedEndMonthInvoice) {
                throw new ServiceException("借项订单不能单独开票，请调整开票规则或修改借项订单！");
            }
        });
        // 校验票易通贴源单是否有3.0单据号
        List<String> sysInvoiceList = invoiceItemList.stream().map(AcrcCheckInvoiceItem::getSysInvoice).distinct().toList();
        AcrcCheckInvoiceQueryDTO dto = new AcrcCheckInvoiceQueryDTO();
        dto.setSysInvoiceList(sysInvoiceList);
        BatchQueryReq batchQueryReq = this.buildBatchQueryReq(dto);
        BatchQueryRes<PostSourceOrderRes> batchQueryRes = invoicePlateFormService.batchQueryPostSourceOrder(batchQueryReq);
        if (CollectionUtils.isNotEmpty(batchQueryRes.getData())) {
            batchQueryRes.getData().forEach(item -> {
                if (StringUtils.isNotEmpty(item.getExtendedAttrs().getExt25())
                        && !StringUtils.equals(vo.getHead().getBusinessId(), item.getExtendedAttrs().getExt25())) {
                    throw new ServiceException("该数据已被单据占用，单据号为" + item.getExtendedAttrs().getExt25());
                }
                if (StringUtils.equals(item.getStatus(), "2")) {
                    throw new ServiceException("该数据已生成业务单处理中！");
                }
            });
        }
    }

    /**
     * @see #saveForm(AcrcCheckInvoiceHeadVO, String)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public CommFormSaveRespDto saveForm(AcrcCheckInvoiceHeadVO vo, String nodeType) {
        CommFormSaveRespDto commFormSaveRespDto = new CommFormSaveRespDto();
        CommCcpHead head = vo.getHead();
        commCcpHeadService.fillUpCommonFields(head);
        AcrcCheckInvoiceHead acrcCheckInvoiceHead = vo.getAcrcCheckInvoiceHead();
        String businessId = head.getBusinessId();
        if (StringUtils.isEmpty(businessId)) {
            // 赋值流程类型和业务类型，描述统一在公共表头服务中处理
            head.setProcType(AcrcProcTypeEnum.AR15.getProcType());
            // 根据销售组织对应的公司编码，流程类型编码获取业务单号
            businessId = processService.generateBusinessId(head);
            acrcCheckInvoiceHead.setBusinessId(businessId);
            head.setBusinessId(businessId);
        }
        //业务员赋值
        if (StringUtils.isEmpty(head.getSaleEmployees())) {
            String salesEmployee = BatchFormUtils.getSaleEmployees(head.getSalesOrg(), head.getCustomer(), head.getBu());
            head.setSaleEmployees(salesEmployee);
        }
        commFormSaveRespDto.setBusinessId(businessId);
        //保存通知对账表单信息
        boolean flag = SpringUtils.getAopProxy(this).saveOrUpdate(vo);

        //首次提交流程才需要保存草稿
        if (OaNodeType.CREATE.getCode().equals(nodeType) && StringUtils.isEmpty(head.getFlowInstanceId())) {
            flag = flag && processService.saveDraft(head, ProcessConstants.Status.APPL.getState());
        } else {
            flag = flag && processService.saveDraft(head, ProcessConstants.Status.IN_PROCESS.getState());
        }
        if (flag) {
            return commFormSaveRespDto;
        }
        throw new ServiceException("勾选开票表单数据保存失败!");
    }

    /**
     * @see #saveOrUpdate(AcrcCheckInvoiceHeadVO)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean saveOrUpdate(AcrcCheckInvoiceHeadVO vo) {
        AcrcCheckInvoiceHead acrcCheckInvoiceHead = vo.getAcrcCheckInvoiceHead();
        if (Objects.nonNull(acrcCheckInvoiceHead)) {
            AcrcCheckInvoiceHead oldAcrcCheckInvoiceHead = this.lambdaQuery()
                    .eq(AcrcCheckInvoiceHead::getBusinessId, acrcCheckInvoiceHead.getBusinessId())
                    .one();

            if (Objects.nonNull(oldAcrcCheckInvoiceHead)) {
                acrcCheckInvoiceHead.setId(oldAcrcCheckInvoiceHead.getId());
            }
            this.saveOrUpdate(acrcCheckInvoiceHead);
            List<AcrcCheckInvoiceItem> invoiceItemList = acrcCheckInvoiceHead.getInvoiceItemList();
            acrcCheckInvoiceItemService.lambdaUpdate()
                    .eq(AcrcCheckInvoiceItem::getHeadId, acrcCheckInvoiceHead.getId())
                    .remove();
            if (!CollectionUtils.isEmpty(invoiceItemList)) {
                invoiceItemList.forEach(item -> {
                    item.setId(null);
                    item.setHeadId(acrcCheckInvoiceHead.getId());
                });
                acrcCheckInvoiceItemService.saveBatch(invoiceItemList);
            }
        }
        return true;
    }

    /**
     * @see #queryInvoicePlateFormData(AcrcCheckInvoiceQueryDTO)
     */
    @Override
    public List<PostSourceOrderDetailRes> queryInvoicePlateFormData(AcrcCheckInvoiceQueryDTO dto) {
        List<PostSourceOrderDetailRes> details = new ArrayList<>();
        // 查询贴源单主数据
        BatchQueryReq batchQueryReq = buildBatchQueryReq(dto);
        BatchQueryRes<PostSourceOrderRes> batchQueryRes = invoicePlateFormService.batchQueryPostSourceOrder(batchQueryReq);
        if (Objects.isNull(batchQueryRes)) {
            return details;
        }
        if (batchQueryRes.getTotal() > 1000) {
            throw new ServiceException("查询结果超出1000条，请缩小查询条件！");
        }
        List<PostSourceOrderRes> postSourceOrderResList = batchQueryRes.getData()
                .stream()
                .filter(item -> StringUtils.isBlank(item.getExtendedAttrs().getExt25())
                        && !item.getExtendedAttrs().getExt1().equals("关联方采方为准"))
                .toList();
        if (CollectionUtils.isEmpty(postSourceOrderResList)) {
            return details;
        }
        int batchSize = 50;
        int totalBatches = (postSourceOrderResList.size() + batchSize - 1) / batchSize;
        // 创建一个限速器，限制每秒执行10个任务
        RateLimiter rateLimiter = RateLimiter.create(10);
        for (int i = 0; i < totalBatches; i++) {
            rateLimiter.acquire();
            int fromIndex = i * batchSize;
            int toIndex = Math.min(fromIndex + batchSize, postSourceOrderResList.size());
            List<PostSourceOrderRes> batch = postSourceOrderResList.subList(fromIndex, toIndex);
            List<PostSourceOrderDetailRes> detailResList = this.queryPostSourceOrderDetailRes(batch, dto);
            details.addAll(detailResList);
        }
        return details;
    }

    /**
     * @see #getFormData(String)
     */
    @Override
    public AcrcCheckInvoiceHeadVO getFormData(String businessId) {
        AcrcCheckInvoiceHeadVO acrcCheckInvoiceHeadVO = new AcrcCheckInvoiceHeadVO();
        CommCcpHead commCcpHead = commCcpHeadService.getOne(Wrappers.<CommCcpHead>lambdaQuery().eq(CommCcpHead::getBusinessId, businessId));
        if (Objects.isNull(commCcpHead)) {
            return null;
        }
        AcrcCheckInvoiceHead acrcCheckInvoiceHead = this.lambdaQuery()
                .eq(AcrcCheckInvoiceHead::getBusinessId, businessId)
                .one();
        if (Objects.nonNull(acrcCheckInvoiceHead)) {
            List<AcrcCheckInvoiceItem> acrcCheckInvoiceItemList = acrcCheckInvoiceItemService.lambdaQuery()
                    .eq(AcrcCheckInvoiceItem::getHeadId, acrcCheckInvoiceHead.getId())
                    .list();
            acrcCheckInvoiceHead.setInvoiceItemList(acrcCheckInvoiceItemList);
        }
        acrcCheckInvoiceHeadVO.setHead(commCcpHead);
        acrcCheckInvoiceHeadVO.setAcrcCheckInvoiceHead(acrcCheckInvoiceHead);
        return acrcCheckInvoiceHeadVO;
    }

    /**
     * @see #cancel(String)
     */
    @Override
    public void cancel(String businessId) {
        AcrcCheckInvoiceHeadVO acrcCheckInvoiceHead = this.getFormData(businessId);
        this.updatePostSourceOrderForReject(acrcCheckInvoiceHead.getAcrcCheckInvoiceHead());
    }

    @Override
    public void complete(String businessId) {
        AcrcCheckInvoiceHeadVO acrcCheckInvoiceHead = this.getFormData(businessId);
        this.updatePostSourceOrderForSuccess(acrcCheckInvoiceHead.getAcrcCheckInvoiceHead());
    }

    /**
     * 构建查询参数
     *
     * @param dto 查询参数
     * @return BatchQueryReq
     */
    private BatchQueryReq buildBatchQueryReq(AcrcCheckInvoiceQueryDTO dto) {
        BatchQueryReq batchQueryReq = new BatchQueryReq();
        List<WhereCondition> conditions = new ArrayList<>();
        WhereCondition accountType = WhereCondition.builder()
                .field(FIELD_ACCOUNT_TYPE)
                .conditionOP(EQUALS)
                .value("AR")
                .build();
        conditions.add(accountType);

        WhereCondition customerBizOrderCategory = WhereCondition.builder()
                .field(FIELD_CUSTOMER_BIZ_ORDER_CATEGORY)
                .conditionOP(IN)
                .values(List.of("勾选开票", "直接开票"))
                .build();

        WhereCondition status = WhereCondition.builder()
                .field(FIELD_STATUS)
                .conditionOP(IN)
                .values(List.of("1", "3"))
                .build();

        WhereCondition nonIssueFlag = WhereCondition.builder()
                .field(FIELD_NON_ISSUE_FLAG)
                .conditionOP(EQUALS)
                .value("1")
                .build();
        conditions.add(customerBizOrderCategory);
        conditions.add(status);
        conditions.add(nonIssueFlag);

        if (StringUtils.isNotBlank(dto.getBukrs())) {
            R<MdmSapBukrs> byBukrs = remoteMdmSapBukrsService.getByBukrs(dto.getBukrs());
            WhereCondition sellerTaxNo = WhereCondition.builder()
                    .field(FIELD_SELLER_TAX_NO)
                    .conditionOP(EQUALS)
                    .value(byBukrs.getData().getStceg())
                    .build();
            conditions.add(sellerTaxNo);
        }

        if (StringUtils.isNotBlank(dto.getSalesOrg())) {
            WhereCondition ext3 = WhereCondition.builder()
                    .field(FIELD_EXT3)
                    .conditionOP(EQUALS)
                    .value(dto.getSalesOrg())
                    .build();
            conditions.add(ext3);
        }

        if (StringUtils.isNotBlank(dto.getBu())) {
            WhereCondition ext10 = WhereCondition.builder()
                    .field(FIELD_EXT10)
                    .conditionOP(EQUALS)
                    .value(dto.getBu())
                    .build();
            conditions.add(ext10);
        }

        if (StringUtils.isNotBlank(dto.getCustomer())) {
            MdmCustomerBasic custBasic = acrcMdmService.getCustBasic(dto.getCustomer());
            WhereCondition buyerTaxNo = WhereCondition.builder()
                    .field(FIELD_BUYER_TAX_NO)
                    .conditionOP(EQUALS)
                    .value(custBasic.getStceg())
                    .build();
            conditions.add(buyerTaxNo);
        }

        /*if (StringUtils.isNotBlank(dto.getSalesOrder())) {
            WhereCondition ext4 = WhereCondition.builder()
                    .field(FIELD_EXT4)
                    .conditionOP(EQUALS)
                    .value(dto.getSalesOrder())
                    .build();
            conditions.add(ext4);
        }*/

        if (StringUtils.isNotBlank(dto.getBolNo())) {
            WhereCondition ext20 = WhereCondition.builder()
                    .field(FIELD_EXT20)
                    .conditionOP(EQUALS)
                    .value(dto.getBolNo())
                    .build();
            conditions.add(ext20);
        }

        if (StringUtils.isNotBlank(dto.getSysInvoice())) {
            WhereCondition bizOrderNo = WhereCondition.builder()
                    .field(FIELD_BIZ_ORDER_NO)
                    .conditionOP(EQUALS)
                    .value(dto.getSysInvoice())
                    .build();
            conditions.add(bizOrderNo);
        }

        if (CollectionUtils.isNotEmpty(dto.getSysInvoiceList())) {
            WhereCondition bizOrderNo = WhereCondition.builder()
                    .field(FIELD_BIZ_ORDER_NO)
                    .conditionOP(IN)
                    .values(dto.getSysInvoiceList())
                    .build();
            conditions.add(bizOrderNo);
        }

        if (Objects.nonNull(dto.getSysInvoiceDateBegin()) && Objects.nonNull(dto.getSysInvoiceDateEnd())) {
            WhereCondition createTime = WhereCondition.builder()
                    .field(FIELD_CREATE_TIME)
                    .conditionOP(RANGE)
                    .values(List.of(dto.getSysInvoiceDateBegin().getTime() + "", dto.getSysInvoiceDateEnd().getTime() + ""))
                    .build();
            conditions.add(createTime);
        }

        batchQueryReq.setConditions(conditions);
        Page page = new Page();
        page.setPageNo(1);
        page.setPageSize(1000);
        batchQueryReq.setPage(page);
        return batchQueryReq;
    }

    /**
     * 查询贴源单明细
     *
     * @param batch 贴源单数据
     * @return List
     */
    private List<PostSourceOrderDetailRes> queryPostSourceOrderDetailRes(List<PostSourceOrderRes> batch, AcrcCheckInvoiceQueryDTO dto) {
        List<PostSourceOrderDetailRes> results = new ArrayList<>();
        // 查询贴源单明细数据
        PostSourceOrderReq postSourceOrderReq = new PostSourceOrderReq();
        postSourceOrderReq.setBizOrderNos(batch.stream().map(PostSourceOrderRes::getBizOrderNo).distinct().toList());
        postSourceOrderReq.setIncludeDetails("true");
        List<PostSourceOrderRes> postSourceOrderResList = invoicePlateFormService.batchQueryPostSourceOrderDetail(postSourceOrderReq);
        if (CollectionUtils.isNotEmpty(postSourceOrderResList)) {
            postSourceOrderResList.forEach(postSourceOrderRes -> {
                List<PostSourceOrderDetailRes> postSourceOrderDetailResList = postSourceOrderRes.getDetails();
                postSourceOrderDetailResList = postSourceOrderDetailResList.stream()
                        .filter(item -> {
                            // 检查状态是否有效
                            boolean isValidStatus = StringUtils.equals(item.getStatus(), STATUS_AVAILABLE)
                                    || StringUtils.equals(item.getStatus(), STATUS_PROCESSED);

                            // 检查业务属性及未开票标识
                            boolean isValidBusinessAttrs = Objects.nonNull(item.getDetailBusinessAttrs())
                                    && Objects.equals(item.getDetailBusinessAttrs().getNonIssueFlag(), NON_ISSUE_FLAG_VALUE);

                            // 检查产品线编码（如果 DTO 中提供了该条件）
                            boolean isValidProdLine = true;
                            if (StringUtils.isNotBlank(dto.getMaterialProdLineCode())) {
                                isValidProdLine = Objects.nonNull(item.getDetailExtendedAttrs())
                                        && StringUtils.equals(item.getDetailExtendedAttrs().getExt16(), dto.getMaterialProdLineCode());
                            }

                            // 检查物料编码（如果 DTO 中提供了该条件）
                            boolean isValidMaterialCode = true;
                            if (StringUtils.isNotBlank(dto.getMaterialCode())) {
                                isValidMaterialCode = StringUtils.equals(item.getItemCode(), dto.getMaterialCode());
                            }

                            // 检查销售订单（如果 DTO 中提供了该条件）
                            boolean isValidSalesOrder = true;
                            if (StringUtils.isNotBlank(dto.getSalesOrder())) {
                                isValidSalesOrder = StringUtils.equals(item.getDetailExtendedAttrs().getExt3(), dto.getSalesOrder());
                            }

                            // 所有条件必须同时满足
                            return isValidStatus && isValidBusinessAttrs && isValidProdLine && isValidMaterialCode && isValidSalesOrder;
                        }).toList();
                postSourceOrderDetailResList.forEach(item -> {
                    item.setInvoiceType(postSourceOrderRes.getInvoiceType());
                    item.setSapInvoiceType(postSourceOrderRes.getExtendedAttrs().getExt17());

                    // 销售订单号
                    item.setSalesOrder(item.getDetailExtendedAttrs().getExt3());
                    item.setBolNo(postSourceOrderRes.getExtendedAttrs().getExt20());

                    // SAP系统发票日期
                    item.setCreateTime(postSourceOrderRes.getExtendedAttrs().getExt9());

                    item.setCustomerBizOrderCategory(postSourceOrderRes.getCustomerBizOrderCategory());
                });
                results.addAll(postSourceOrderDetailResList);
            });
        }
        return results;
    }

    /**
     * 调用YL21045-贴源单主信息修改接口
     *
     * @param acrcCheckInvoiceHead 勾选开票数据
     */
    private void updatePostSourceOrderForSubmit(AcrcCheckInvoiceHead acrcCheckInvoiceHead) {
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
            extendedAttrs.setExt25(acrcCheckInvoiceHead.getBusinessId());
            if (StringUtils.equals(acrcCheckInvoiceHead.getIsBaseRule(), "N")) {
                extendedAttrs.setExt24("停留");
            }
            updateFields.setExtendedAttrs(extendedAttrs);

            List<PostSourceOrderUpdateReq.SourceBillDetailUpdate> details = new ArrayList<>();
            list.forEach(invoiceItem -> {
                PostSourceOrderUpdateReq.SourceBillDetailUpdate detailUpdate = new PostSourceOrderUpdateReq.SourceBillDetailUpdate();
                detailUpdate.setBizOrderDetailNo(invoiceItem.getInvoiceItem());
                PostSourceOrderUpdateReq.DetailUpdateField fields = new PostSourceOrderUpdateReq.DetailUpdateField();
                // 明细扩展信息
                PostSourceOrderUpdateReq.DetailExtendedAttr detailExtendedAttr = new PostSourceOrderUpdateReq.DetailExtendedAttr();
                detailExtendedAttr.setExt20(acrcCheckInvoiceHead.getInvoiceRequire());
                detailExtendedAttr.setExt18(acrcCheckInvoiceHead.getBusinessId());
                /*if (StringUtils.equals(acrcCheckInvoiceHead.getIsBaseRule(), "N")) {
                    detailExtendedAttr.setExt19("停留");
                }*/
                fields.setExtendedAttrs(detailExtendedAttr);
                detailUpdate.setFields(fields);
                details.add(detailUpdate);
            });
            updateFields.setDetails(details);
            updateItem.setFields(updateFields);
            updates.add(updateItem);
        });
        postSourceOrderUpdateReq.setUpdates(updates);
        invoicePlateFormService.updatePostSourceOrder(postSourceOrderUpdateReq, acrcCheckInvoiceHead.getBusinessId());
    }

    /**
     * 调用YL21045-贴源单主信息修改接口
     *
     * @param acrcCheckInvoiceHead 勾选开票数据
     */
    private void updatePostSourceOrderForReject(AcrcCheckInvoiceHead acrcCheckInvoiceHead) {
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
            extendedAttrs.setExt25("");
            extendedAttrs.setExt24("自动");
            updateFields.setExtendedAttrs(extendedAttrs);

            List<PostSourceOrderUpdateReq.SourceBillDetailUpdate> details = new ArrayList<>();
            list.forEach(invoiceItem -> {
                PostSourceOrderUpdateReq.SourceBillDetailUpdate detailUpdate = new PostSourceOrderUpdateReq.SourceBillDetailUpdate();
                detailUpdate.setBizOrderDetailNo(invoiceItem.getInvoiceItem());
                PostSourceOrderUpdateReq.DetailUpdateField fields = new PostSourceOrderUpdateReq.DetailUpdateField();
                // 明细扩展信息
                PostSourceOrderUpdateReq.DetailExtendedAttr detailExtendedAttr = new PostSourceOrderUpdateReq.DetailExtendedAttr();
                detailExtendedAttr.setExt20("");
                detailExtendedAttr.setExt18("");
                detailExtendedAttr.setExt19("自动");
                fields.setExtendedAttrs(detailExtendedAttr);
                detailUpdate.setFields(fields);
                details.add(detailUpdate);
            });
            updateFields.setDetails(details);
            updateItem.setFields(updateFields);
            updates.add(updateItem);
        });
        postSourceOrderUpdateReq.setUpdates(updates);
        invoicePlateFormService.updatePostSourceOrder(postSourceOrderUpdateReq, acrcCheckInvoiceHead.getBusinessId());
    }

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
            extendedAttrs.setExt24("自动");
            updateFields.setExtendedAttrs(extendedAttrs);
            List<PostSourceOrderUpdateReq.SourceBillDetailUpdate> details = new ArrayList<>();
            list.forEach(invoiceItem -> {
                PostSourceOrderUpdateReq.SourceBillDetailUpdate detailUpdate = new PostSourceOrderUpdateReq.SourceBillDetailUpdate();
                detailUpdate.setBizOrderDetailNo(invoiceItem.getInvoiceItem());
                PostSourceOrderUpdateReq.DetailUpdateField fields = new PostSourceOrderUpdateReq.DetailUpdateField();
                // 明细扩展信息
                PostSourceOrderUpdateReq.DetailExtendedAttr detailExtendedAttr = new PostSourceOrderUpdateReq.DetailExtendedAttr();
                detailExtendedAttr.setExt19("自动");
                fields.setExtendedAttrs(detailExtendedAttr);
                detailUpdate.setFields(fields);
                details.add(detailUpdate);
            });
            updateFields.setDetails(details);
            updateItem.setFields(updateFields);
            updates.add(updateItem);
        });
        postSourceOrderUpdateReq.setUpdates(updates);
        invoicePlateFormService.updatePostSourceOrder(postSourceOrderUpdateReq, acrcCheckInvoiceHead.getBusinessId());
    }

    /**
     * 调用YL21043-开票指令申请
     *
     * @param acrcCheckInvoiceHead 勾选开票数据
     * @return InvoicingInstructionApplyRes
     */
    private InvoicingInstructionApplyRes invoiceInstructionApply(AcrcCheckInvoiceHead acrcCheckInvoiceHead) {
        List<AcrcCheckInvoiceItem> invoiceItemList = acrcCheckInvoiceHead.getInvoiceItemList();
        Map<String, List<AcrcCheckInvoiceItem>> invoiceItemMap = invoiceItemList.stream().collect(Collectors.groupingBy(AcrcCheckInvoiceItem::getSysInvoice));
        InvoicingInstructionApplyReq invoicingInstructionApplyReq = new InvoicingInstructionApplyReq();
        invoicingInstructionApplyReq.setInstructionNo(acrcCheckInvoiceHead.getBusinessId());
        invoicingInstructionApplyReq.setTaskId(acrcCheckInvoiceHead.getBusinessId());
        invoicingInstructionApplyReq.setApplyType(1);
        invoicingInstructionApplyReq.setSapBatchNo(acrcCheckInvoiceHead.getBusinessId());

        invoicingInstructionApplyReq.setCustomerBizOrderCategory(acrcCheckInvoiceHead.getCustomerBizOrderCategory());
        R<MdmSapBukrs> bukrs = remoteMdmSapBukrsService.getByBukrs(acrcCheckInvoiceHead.getBukrs());
        invoicingInstructionApplyReq.setSellerTaxNo(bukrs.getData().getStceg());
        MdmCustomerBasic custBasic = acrcMdmService.getCustBasic(acrcCheckInvoiceHead.getCustomer());
        invoicingInstructionApplyReq.setBuyerTaxNo(custBasic.getStceg());
        invoicingInstructionApplyReq.setSellerOrgCode(acrcCheckInvoiceHead.getSalesOrg());
        invoicingInstructionApplyReq.setDivisionCode(acrcCheckInvoiceHead.getBu());
        /*invoicingInstructionApplyReq.setAccountingDocumentNumber();
        invoicingInstructionApplyReq.setShipToName();*/

        List<InvoicingInstructionApplyReq.InvoicingInstructionSourceBill> sourceBills = new ArrayList<>();
        invoiceItemMap.forEach((sysInvoice, list) -> {
            InvoicingInstructionApplyReq.InvoicingInstructionSourceBill sourceBill = new InvoicingInstructionApplyReq.InvoicingInstructionSourceBill();
            sourceBill.setSourceBillNo(sysInvoice);
            sourceBill.setSplitType(4);
            sourceBill.setFullAmountApply(false);
            List<InvoicingInstructionApplyReq.InvoicingInstructionSourceBill.InvoicingInstructionSourceBillDetail> details = new ArrayList<>();
            list.forEach(invoiceItem -> {
                InvoicingInstructionApplyReq.InvoicingInstructionSourceBill.InvoicingInstructionSourceBillDetail detail = new InvoicingInstructionApplyReq.InvoicingInstructionSourceBill.InvoicingInstructionSourceBillDetail();
                detail.setSourceBillDetailNo(invoiceItem.getInvoiceItem());
                //detail.setQuantity(StringUtils.isNotBlank(invoiceItem.getCurInvoiceQuantity()) ? new BigDecimal(invoiceItem.getCurInvoiceQuantity()) : new BigDecimal(invoiceItem.getInvoiceAmount()));
                BigDecimal amountWithoutTax = BigDecimal.ZERO;
                if (StringUtils.isNotBlank(invoiceItem.getTaxIncludedUnitPrice()) && StringUtils.isNotBlank(invoiceItem.getCurInvoiceQuantity())) {
                    amountWithoutTax = new BigDecimal(invoiceItem.getCurInvoiceQuantity()).multiply(new BigDecimal(invoiceItem.getTaxIncludedUnitPrice())).setScale(2, RoundingMode.HALF_UP);
                }
                detail.setAmountWithTax(amountWithoutTax);
                details.add(detail);
            });
            sourceBill.setDetails(details);
            sourceBills.add(sourceBill);
        });
        invoicingInstructionApplyReq.setSourceBills(sourceBills);
        return invoicePlateFormService.integrationInvoiceInstructionApply(invoicingInstructionApplyReq, acrcCheckInvoiceHead.getBusinessId());
    }

    /**
     * @see IOutputInvoiceService#invoiceInstructionApply(String)
     */
    @Override
    public Boolean invoiceInstructionApply(String businessId) {
        AcrcCheckInvoiceHead head = this.lambdaQuery()
                .eq(AcrcCheckInvoiceHead::getBusinessId, businessId)
                .one();
        List<AcrcCheckInvoiceItem> invoiceItemList = acrcCheckInvoiceItemService.lambdaQuery()
                .eq(AcrcCheckInvoiceItem::getHeadId, head.getId())
                .list();
        head.setInvoiceItemList(invoiceItemList);
        this.invoiceInstructionApply(head);
        return true;
    }

    /**
     * @see IOutputInvoiceService#getRequireAndBizOrderList(String)
     */
    @Override
    public InvoiceRequireDTO getRequireAndBizOrderList(String businessId) {
        AcrcCheckInvoiceHead head = this.lambdaQuery()
                .eq(AcrcCheckInvoiceHead::getBusinessId, businessId)
                .one();
        String require = head.getInvoiceRequire();
        //是否按原开票规则开票=是，获取开票规则的【人工开票要求】
        if (StringUtils.equals(head.getIsBaseRule(), CommonConstants.YES_FLAG)) {
            AcrcRuleForm ruleBasis = acrcFormRuleService.queryRuleFormByBusKey(head.getSalesOrg(), head.getBu(), head.getCustomer());
            if (ruleBasis != null) {
                require = ruleBasis.getManualInvoiceRequirement();
            }
        }
        InvoiceRequireDTO invoiceRequireDTO = new InvoiceRequireDTO();
        invoiceRequireDTO.setRequire(require);
        invoiceRequireDTO.setInvoicePlatformBizOrder(head.getInvoicePlatformBizOrder());
        invoiceRequireDTO.setInvoiceProcParam(head.getInvoiceProcParam());
        invoiceRequireDTO.setCustomerBizOrderCategory(head.getCustomerBizOrderCategory());
        return invoiceRequireDTO;
    }
}
