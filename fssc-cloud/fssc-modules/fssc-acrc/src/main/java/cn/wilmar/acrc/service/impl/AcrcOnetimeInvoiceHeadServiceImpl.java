package cn.wilmar.acrc.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.api.domain.InvoiceRequireDTO;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.domain.AcrcOnetimeInvoiceHead;
import cn.wilmar.acrc.domain.AcrcOnetimeInvoiceItem;
import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.vo.AcrcOnetimeInvoiceHeadVO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.mapper.AcrcOnetimeInvoiceHeadMapper;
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
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.RemoteMdmSapBukrsService;
import com.ruoyi.system.api.domain.MdmSapBukrs;
import com.ruoyi.system.api.domain.SysUser;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.wilmar.acrc.constant.InvoicePlateFormConstant.*;

@Slf4j
@Service
public class AcrcOnetimeInvoiceHeadServiceImpl extends ServiceImpl<AcrcOnetimeInvoiceHeadMapper, AcrcOnetimeInvoiceHead> implements IAcrcOnetimeInvoiceHeadService {
    /**
     * 票平台服务
     */
    private final IInvoicePlateFormService invoicePlateFormService;
    /**
     * 公司服务
     */
    private final RemoteMdmSapBukrsService remoteMdmSapBukrsService;
    /**
     * 流程服务
     */
    private final IProcessService processService;
    /**
     * 通知对账表头服务
     */
    private final ICommCcpHeadService commCcpHeadService;
    /**
     * 勾选开票项服务
     */
    private final IAcrcOnetimeInvoiceItemService acrcOnetimeInvoiceItemService;
    /**
     * 主数据服务
     */
    private final IAcrcMdmService acrcMdmService;

    public AcrcOnetimeInvoiceHeadServiceImpl(IInvoicePlateFormService invoicePlateFormService, RemoteMdmSapBukrsService remoteMdmSapBukrsService, IProcessService processService, ICommCcpHeadService commCcpHeadService, IAcrcOnetimeInvoiceItemService acrcOnetimeInvoiceItemService, IAcrcMdmService acrcMdmService) {
        this.invoicePlateFormService = invoicePlateFormService;
        this.remoteMdmSapBukrsService = remoteMdmSapBukrsService;
        this.processService = processService;
        this.commCcpHeadService = commCcpHeadService;
        this.acrcOnetimeInvoiceItemService = acrcOnetimeInvoiceItemService;
        this.acrcMdmService = acrcMdmService;
    }


    /**
     * @see #submitForm(AcrcOnetimeInvoiceHeadVO, String)
     */
    @Override
    public CommFormSaveRespDto submitForm(AcrcOnetimeInvoiceHeadVO vo, String nodeType) {
        // 先保存表单，再提交流程
        SpringUtils.getAopProxy(this).saveForm(vo, nodeType);
        boolean flag = true;
        CommCcpHead head = vo.getHead();
        // 调用开票平台接口
        this.updatePostSourceOrderForSubmit(vo.getAcrcOnetimeInvoiceHead());
        this.invoiceInstructionApply(vo.getAcrcOnetimeInvoiceHead().getBusinessId());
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
     * @see #saveForm(AcrcOnetimeInvoiceHeadVO, String)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public CommFormSaveRespDto saveForm(AcrcOnetimeInvoiceHeadVO vo, String nodeType) {
        CommFormSaveRespDto commFormSaveRespDto = new CommFormSaveRespDto();
        CommCcpHead head = vo.getHead();
        commCcpHeadService.fillUpCommonFields(head);
        AcrcOnetimeInvoiceHead acrcOnetimeInvoiceHead = vo.getAcrcOnetimeInvoiceHead();
        String businessId = head.getBusinessId();
        if (StringUtils.isEmpty(businessId)) {
            // 赋值流程类型和业务类型，描述统一在公共表头服务中处理
            head.setProcType(AcrcProcTypeEnum.AR16.getProcType());
            // 根据销售组织对应的公司编码，流程类型编码获取业务单号
            businessId = processService.generateBusinessId(head);
            acrcOnetimeInvoiceHead.setBusinessId(businessId);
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
        throw new ServiceException("一次性开票表单数据保存失败!");
    }

    /**
     * @see #saveOrUpdate(AcrcOnetimeInvoiceHeadVO)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean saveOrUpdate(AcrcOnetimeInvoiceHeadVO vo) {
        AcrcOnetimeInvoiceHead acrcOnetimeInvoiceHead = vo.getAcrcOnetimeInvoiceHead();
        if (Objects.nonNull(acrcOnetimeInvoiceHead)) {
            AcrcOnetimeInvoiceHead old = this.lambdaQuery()
                    .eq(AcrcOnetimeInvoiceHead::getBusinessId, acrcOnetimeInvoiceHead.getBusinessId())
                    .one();

            if (Objects.nonNull(old)) {
                acrcOnetimeInvoiceHead.setId(old.getId());
            }
            List<AcrcOnetimeInvoiceItem> invoiceItemList = acrcOnetimeInvoiceHead.getInvoiceItemList();
            String isInvoice = invoiceItemList.stream().anyMatch(item -> StringUtils.equals(item.getIsInvoice(), CommonConstants.YES_FLAG)) ? "1" : "0";
            acrcOnetimeInvoiceHead.setIsInvoice(isInvoice);
            this.saveOrUpdate(acrcOnetimeInvoiceHead);
            acrcOnetimeInvoiceItemService.lambdaUpdate()
                    .eq(AcrcOnetimeInvoiceItem::getHeadId, acrcOnetimeInvoiceHead.getId())
                    .remove();
            if (!CollectionUtils.isEmpty(invoiceItemList)) {
                invoiceItemList.forEach(item -> {
                    item.setId(null);
                    item.setHeadId(acrcOnetimeInvoiceHead.getId());
                });
                acrcOnetimeInvoiceItemService.saveBatch(invoiceItemList);
            }
        }
        return true;
    }

    /**
     * @see cn.wilmar.acrc.service.IAcrcOnetimeInvoiceHeadService#onetimeInvoice()
     */
    @Override
    public Boolean onetimeInvoice() {
        List<PostSourceOrderDetailRes> details = this.queryInvoicePlateFormData(null);
        if (CollectionUtils.isEmpty(details)) {
            return true;
        }
        // 会计凭证号类型明细
        Map<String, List<PostSourceOrderDetailRes>> belnrClassMap = details.stream()
                .filter(detail -> StringUtils.isNotBlank(detail.getBelnr()))
                .collect(Collectors.groupingBy(PostSourceOrderDetailRes::getBelnr));

        R<List<MdmSapBukrs>> r = remoteMdmSapBukrsService.getAllCompanies();
        if (R.isError(r)) {
            log.error("获取公司数据失败：{}", r.getMsg());
            return false;
        }
        Map<String, MdmSapBukrs> companyMap = r.getData().stream().filter(company -> StringUtils.isNotBlank(company.getStceg()) && StringUtils.isNotBlank(company.getBukrs())).collect(Collectors.toMap(MdmSapBukrs::getStceg, Function.identity()));
        belnrClassMap.forEach((belnr, list) -> {
            AcrcOnetimeInvoiceHeadVO vo = this.buildInvoiceHead(list, companyMap);
            if (Objects.isNull(vo)) {
                return;
            }
            vo.getAcrcOnetimeInvoiceHead().setBelnr(belnr);
            this.submitForm(vo, OaNodeType.CREATE.getCode());
        });

        // 订单号类型明细
        Map<Pair<String, String>, List<PostSourceOrderDetailRes>> orderClassMap = details.stream()
                .filter(detail -> StringUtils.isNotBlank(detail.getPoNo()))
                .collect(Collectors.groupingBy(item -> new ImmutablePair<>(item.getPoNo(), item.getSendToTxt())));
        orderClassMap.forEach((pair, list) -> {
            AcrcOnetimeInvoiceHeadVO vo = this.buildInvoiceHead(list, companyMap);
            if (Objects.isNull(vo)) {
                return;
            }
            vo.getAcrcOnetimeInvoiceHead().setPoNo(pair.getLeft());
            vo.getAcrcOnetimeInvoiceHead().setSendToTxt(pair.getRight());
            this.submitForm(vo, OaNodeType.CREATE.getCode());
        });
        return true;
    }

    /**
     * 构建一次性开票表单
     *
     * @param list       订单明细
     * @param companyMap 公司
     * @return AcrcOnetimeInvoiceHeadVO
     */
    private AcrcOnetimeInvoiceHeadVO buildInvoiceHead(List<PostSourceOrderDetailRes> list, Map<String, MdmSapBukrs> companyMap) {
        PostSourceOrderDetailRes first = list.getFirst();
        MdmSapBukrs company = companyMap.get(first.getBukrsTaxNo());
        CommCcpHead head = new CommCcpHead();
        head.setBusinessType(AcrcProcTypeEnum.AR1601.getProcType());
        if (StringUtils.isBlank(first.getApplicant())) {
            log.error("申请人字段为空，无需处理：{}", first);
            return null;
        }
        SysUser sysUser =acrcMdmService.querySysUser(first.getApplicant());
        if (Objects.isNull(sysUser)) {
            log.error("申请人信息不存在，请检查：{}", first.getApplicant());
            return null;
        }
        head.setSaleEmployees(sysUser.getUserName());

        MasterData backendAccount = BatchFormUtils.getBackendAccount();
        String userId = backendAccount.getValue();
        String userName = backendAccount.getLabel();

        head.setCreateBy(userId);
        head.setCreateByTxt(userName);

        head.setApplicant(userId);
        head.setApplicantTxt(userName);

        head.setBu(first.getBu());
        head.setBuTxt(acrcMdmService.queryBuTxt(head.getBu()));
        head.setSalesOrg(first.getSalesOrg());
        head.setSalesOrgTxt(acrcMdmService.queryVkorgTxt(head.getSalesOrg()));
        head.setBukrs(company.getBukrs());
        head.setBukrsTxt(company.getName1());
        head.setCustomer("0122005670");
        head.setCustomerTxt("ONETIME");
        AcrcOnetimeInvoiceHead acrcOnetimeInvoiceHead = new AcrcOnetimeInvoiceHead();
        BeanUtils.copyProperties(head, acrcOnetimeInvoiceHead);
        List<AcrcOnetimeInvoiceItem> invoiceItems = this.convertToInvoiceItem(list);
        acrcOnetimeInvoiceHead.setInvoiceItemList(invoiceItems);
        acrcOnetimeInvoiceHead.setInvoiceProcParam(CommonConstants.NO_FLAG);
        acrcOnetimeInvoiceHead.setCustomerBizOrderCategory(first.getCustomerBizOrderCategory());
        AcrcOnetimeInvoiceHeadVO vo = new AcrcOnetimeInvoiceHeadVO();
        vo.setHead(head);
        vo.setAcrcOnetimeInvoiceHead(acrcOnetimeInvoiceHead);
        return vo;
    }

    /**
     * 订单明细转换成发票明细
     *
     * @param details 订单明细
     * @return List
     */
    private List<AcrcOnetimeInvoiceItem> convertToInvoiceItem(List<PostSourceOrderDetailRes> details) {
        List<AcrcOnetimeInvoiceItem> invoiceItems = new ArrayList<>();
        details.forEach(detail -> {
            AcrcOnetimeInvoiceItem invoiceItem = new AcrcOnetimeInvoiceItem();

            invoiceItem.setSysInvoice(detail.getBizOrderNo());
            invoiceItem.setBolNo(detail.getBolNo());
            invoiceItem.setSalesOrder(detail.getPoNo());
            invoiceItem.setInvoiceItem(detail.getBizOrderDetailNo());
            invoiceItem.setMaterialCode(detail.getItemCode());
            invoiceItem.setMaterialDesc(detail.getItemName());
            invoiceItem.setTaxIncludedUnitPrice(detail.getUnitPriceWithTax());
            invoiceItem.setInvoiceQuantity(detail.getQuantity());
            invoiceItem.setInvoiceAmount(detail.getAmountWithTax());
            invoiceItem.setSpecification(detail.getSpecifications());
            invoiceItem.setTaxRate(detail.getTaxRate());
            // SAP系统发票日期
            invoiceItem.setSysInvoiceDate(detail.getSysInvoiceDate());
            invoiceItems.add(invoiceItem);
        });
        return invoiceItems;
    }

    /**
     * @see #queryInvoicePlateFormData(AcrcOnetimeInvoiceHead)
     */
    @Override
    public List<PostSourceOrderDetailRes> queryInvoicePlateFormData(AcrcOnetimeInvoiceHead head) {
        List<PostSourceOrderDetailRes> details = new ArrayList<>();
        // 查询贴源单主数据
        int pageSize = 1000;
        int pageNum = 1;
        BatchQueryReq batchQueryReq = this.buildBatchQueryReq(head, pageNum, pageSize);
        BatchQueryRes<PostSourceOrderRes> batchQueryRes = invoicePlateFormService.batchQueryPostSourceOrder(batchQueryReq);
        if (Objects.isNull(batchQueryRes)) {
            return details;
        }
        Integer total = batchQueryRes.getTotal();
        if (Objects.isNull(total) || total <= 0) {
            return new ArrayList<>();
        }
        List<PostSourceOrderRes> postSourceOrderResList = batchQueryRes.getData()
                .stream()
                .filter(item -> StringUtils.isBlank(item.getExtendedAttrs().getExt25())
                        && !item.getExtendedAttrs().getExt1().equals("关联方采方为准"))
                .toList();
        int totalPages = (total + pageSize - 1) / pageSize;
        for (pageNum = 2; pageNum <= totalPages; pageNum++) {
            batchQueryReq.getPage().setPageNo(pageNum);
            BatchQueryRes<PostSourceOrderRes> res = invoicePlateFormService.batchQueryPostSourceOrder(batchQueryReq);
            postSourceOrderResList.addAll(res.getData());
        }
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
            List<PostSourceOrderDetailRes> detailResList = this.queryPostSourceOrderDetailRes(batch);
            details.addAll(detailResList);
        }
        return details;
    }

    /**
     * @see #refresh(AcrcOnetimeInvoiceHead)
     */
    @Override
    public List<AcrcOnetimeInvoiceItem> refresh(AcrcOnetimeInvoiceHead head) {
        head = this.lambdaQuery()
                .eq(AcrcOnetimeInvoiceHead::getBusinessId, head.getBusinessId())
                .one();
        Long id = head.getId();
        List<AcrcOnetimeInvoiceItem> invoiceItemList = acrcOnetimeInvoiceItemService.lambdaQuery()
                .eq(AcrcOnetimeInvoiceItem::getHeadId, id)
                .list();
        List<PostSourceOrderDetailRes> details = this.queryInvoicePlateFormData(head);
        List<AcrcOnetimeInvoiceItem> invoiceItems = this.convertToInvoiceItem(details);
        if (CollectionUtils.isNotEmpty(invoiceItems)) {
            head.setInvoiceItemList(invoiceItems);
            this.updatePostSourceOrderForSubmit(head);
            invoiceItems.forEach(invoiceItem -> invoiceItem.setHeadId(id));
            acrcOnetimeInvoiceItemService.saveBatch(invoiceItems);
        }
        invoiceItemList.addAll(invoiceItems);
        return invoiceItemList;
    }

    /**
     * @see #getFormData(String)
     */
    @Override
    public AcrcOnetimeInvoiceHeadVO getFormData(String businessId) {
        AcrcOnetimeInvoiceHeadVO vo = new AcrcOnetimeInvoiceHeadVO();
        CommCcpHead commCcpHead = commCcpHeadService.getOne(Wrappers.<CommCcpHead>lambdaQuery().eq(CommCcpHead::getBusinessId, businessId));
        if (Objects.isNull(commCcpHead)) {
            return null;
        }
        AcrcOnetimeInvoiceHead acrcOnetimeInvoiceHead = this.lambdaQuery()
                .eq(AcrcOnetimeInvoiceHead::getBusinessId, businessId)
                .one();
        if (Objects.nonNull(acrcOnetimeInvoiceHead)) {
            List<AcrcOnetimeInvoiceItem> invoiceItemList = acrcOnetimeInvoiceItemService.lambdaQuery()
                    .eq(AcrcOnetimeInvoiceItem::getHeadId, acrcOnetimeInvoiceHead.getId())
                    .list();
            acrcOnetimeInvoiceHead.setInvoiceItemList(invoiceItemList);
        }
        vo.setHead(commCcpHead);
        vo.setAcrcOnetimeInvoiceHead(acrcOnetimeInvoiceHead);
        return vo;
    }

    /**
     * @see #cancel(String)
     */
    @Override
    public void cancel(String businessId) {
        AcrcOnetimeInvoiceHeadVO vo = this.getFormData(businessId);
        this.updatePostSourceOrderForReject(vo.getAcrcOnetimeInvoiceHead());
    }

    /**
     * 构建查询参数
     *
     * @param head 查询参数
     * @return BatchQueryReq
     */
    private BatchQueryReq buildBatchQueryReq(AcrcOnetimeInvoiceHead head, Integer pageNum, Integer pageSize) {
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
                .conditionOP(EQUALS)
                .value("ONETIME开票")
                .build();
        WhereCondition buyerNam = WhereCondition.builder()
                .field(FIELD_BUYER_NAM)
                .conditionOP(EQUALS)
                .value("ONETIME")
                .build();
        conditions.add(customerBizOrderCategory);
        conditions.add(buyerNam);

        Date now = new Date();
        Date begin = DateUtil.offsetMonth(now, -3);
        WhereCondition createTime = WhereCondition.builder()
                .field(FIELD_CREATE_TIME)
                .conditionOP(RANGE)
                .values(List.of(begin.getTime() + "", now.getTime() + ""))
                .build();
        conditions.add(createTime);

        if (Objects.nonNull(head)) {
            if (StringUtils.isNotBlank(head.getPoNo())) {
                // 订单号
                WhereCondition poNo = WhereCondition.builder()
                        .field(FIELD_EXT4)
                        .conditionOP(EQUALS)
                        .value(head.getPoNo())
                        .build();
                conditions.add(poNo);
                // 送达方名称
                WhereCondition sendToTxt = WhereCondition.builder()
                        .field(FIELD_EXT18)
                        .conditionOP(EQUALS)
                        .value(head.getSendToTxt())
                        .build();
                conditions.add(sendToTxt);
            }
            if (StringUtils.isNotBlank(head.getBelnr())) {
                // 公司
                if (StringUtils.isNotBlank(head.getBukrs())) {
                    R<MdmSapBukrs> byBukrs = remoteMdmSapBukrsService.getByBukrs(head.getBukrs());
                    WhereCondition sellerTaxNo = WhereCondition.builder()
                            .field(FIELD_SELLER_TAX_NO)
                            .conditionOP(EQUALS)
                            .value(byBukrs.getData().getStceg())
                            .build();
                    conditions.add(sellerTaxNo);
                }
                // 会计凭证号
                WhereCondition sellerTaxNo = WhereCondition.builder()
                        .field(FIELD_EXT12)
                        .conditionOP(EQUALS)
                        .value(head.getBelnr())
                        .build();
                conditions.add(sellerTaxNo);
            }
        }
        batchQueryReq.setConditions(conditions);
        Page page = new Page();
        page.setPageNo(pageNum);
        page.setPageSize(pageSize);
        batchQueryReq.setPage(page);
        return batchQueryReq;
    }

    /**
     * 查询贴源单明细
     *
     * @param batch  贴源单数据
     * @return List
     */
    private List<PostSourceOrderDetailRes> queryPostSourceOrderDetailRes(List<PostSourceOrderRes> batch) {
        List<PostSourceOrderDetailRes> results = new ArrayList<>();
        // 查询贴源单明细数据
        PostSourceOrderReq postSourceOrderReq = new PostSourceOrderReq();
        postSourceOrderReq.setBizOrderNos(batch.stream().map(PostSourceOrderRes::getBizOrderNo).distinct().toList());
        postSourceOrderReq.setIncludeDetails("true");
        List<PostSourceOrderRes> postSourceOrderResList = invoicePlateFormService.batchQueryPostSourceOrderDetail(postSourceOrderReq);
        if (CollectionUtils.isNotEmpty(postSourceOrderResList)) {
            postSourceOrderResList.forEach(res -> {
                List<PostSourceOrderDetailRes> postSourceOrderDetailResList = res.getDetails();
                postSourceOrderDetailResList.forEach(item -> {
                    item.setPoNo(res.getExtendedAttrs().getExt14());
                    item.setBolNo(res.getExtendedAttrs().getExt20());
                    item.setSendToTxt(res.getExtendedAttrs().getExt18());
                    item.setBelnr(res.getExtendedAttrs().getExt12());
                    item.setBu(res.getExtendedAttrs().getExt10());
                    item.setSalesOrg(res.getExtendedAttrs().getExt3());
                    item.setBukrsTaxNo(res.getSellerTaxNo());
                    item.setApplicant(res.getExtendedAttrs().getExt7());
                    item.setCustomerBizOrderCategory(res.getCustomerBizOrderCategory());
                    item.setSysInvoiceDate(res.getExtendedAttrs().getExt9());
                });
                results.addAll(postSourceOrderDetailResList);
            });
        }
        return results;
    }

    /**
     * 调用YL21045-贴源单主信息修改接口
     *
     * @param head 开票数据
     */
    private void updatePostSourceOrderForSubmit(AcrcOnetimeInvoiceHead head) {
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
            extendedAttrs.setExt25(head.getBusinessId());
            updateFields.setExtendedAttrs(extendedAttrs);

            List<PostSourceOrderUpdateReq.SourceBillDetailUpdate> details = new ArrayList<>();
            list.forEach(invoiceItem -> {
                PostSourceOrderUpdateReq.SourceBillDetailUpdate detailUpdate = new PostSourceOrderUpdateReq.SourceBillDetailUpdate();
                detailUpdate.setBizOrderDetailNo(invoiceItem.getInvoiceItem());
                PostSourceOrderUpdateReq.DetailUpdateField fields = new PostSourceOrderUpdateReq.DetailUpdateField();
                // 明细扩展信息
                PostSourceOrderUpdateReq.DetailExtendedAttr detailExtendedAttr = new PostSourceOrderUpdateReq.DetailExtendedAttr();
                detailExtendedAttr.setExt18(head.getBusinessId());
                fields.setExtendedAttrs(detailExtendedAttr);
                detailUpdate.setFields(fields);
                details.add(detailUpdate);
            });
            updateFields.setDetails(details);
            updateItem.setFields(updateFields);
            updates.add(updateItem);
        });
        postSourceOrderUpdateReq.setUpdates(updates);
        invoicePlateFormService.updatePostSourceOrder(postSourceOrderUpdateReq, head.getBusinessId());
    }

    /**
     * 调用YL21045-贴源单主信息修改接口
     *
     * @param head 勾选开票数据
     */
    private void updatePostSourceOrderForReject(AcrcOnetimeInvoiceHead head) {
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
            extendedAttrs.setExt25("");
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
                fields.setExtendedAttrs(detailExtendedAttr);
                detailUpdate.setFields(fields);
                details.add(detailUpdate);
            });
            updateFields.setDetails(details);
            updateItem.setFields(updateFields);
            updates.add(updateItem);
        });
        postSourceOrderUpdateReq.setUpdates(updates);
        invoicePlateFormService.updatePostSourceOrder(postSourceOrderUpdateReq, head.getBusinessId());
    }

    /**
     * 调用YL21045-贴源单主信息修改接口
     *
     * @param head 开票数据
     */
    public void updateBizOrderForSubmit(AcrcOnetimeInvoiceHead head) {
        BizOrderUpdateReq request = new BizOrderUpdateReq();
        List<String> invoiceItemNoList = List.of(head.getInvoicePlatformBizOrder().split(","));
        WhereCondition whereCondition = WhereCondition.builder()
                .field(FIELD_BIZ_ORDER_NO)
                .conditionOP(IN)
                .values(invoiceItemNoList)
                .build();
        BizOrderUpdateReq.UpdateFields fields = new BizOrderUpdateReq.UpdateFields();
        fields.setBuyerName(head.getPurchaserName());
        fields.setBuyerTaxNo(head.getPurchaserTaxNumber());
        fields.setInvoiceType(head.getInvoiceType());
        fields.setUsingStatus("1");
        /*ExtendedAttrs extendedAttrs = new ExtendedAttrs();
        extendedAttrs.setExt20(head.getInvoiceRequire());
        fields.setExtendedAttrs(extendedAttrs);*/
        request.setConditions(whereCondition);
        request.setFields(fields);
        invoicePlateFormService.updateBizOrder(request, head.getBusinessId());
    }

    /**
     * 调用YL21043-开票指令申请
     *
     * @param head 一次性开票数据
     * @return InvoicingInstructionApplyRes
     */
    private InvoicingInstructionApplyRes invoiceInstructionApply(AcrcOnetimeInvoiceHead head) {
        List<AcrcOnetimeInvoiceItem> invoiceItemList = head.getInvoiceItemList();
        Map<String, List<AcrcOnetimeInvoiceItem>> invoiceItemMap = invoiceItemList
                .stream()
                .filter(invoiceItem -> StringUtils.equals(invoiceItem.getIsInvoice(), CommonConstants.YES_FLAG))
                .collect(Collectors.groupingBy(AcrcOnetimeInvoiceItem::getSysInvoice));
        InvoicingInstructionApplyReq invoicingInstructionApplyReq = new InvoicingInstructionApplyReq();
        invoicingInstructionApplyReq.setInstructionNo(head.getBusinessId());
        invoicingInstructionApplyReq.setTaskId(head.getBusinessId());
        invoicingInstructionApplyReq.setApplyType(1);
        invoicingInstructionApplyReq.setSapBatchNo(head.getBusinessId());

        invoicingInstructionApplyReq.setCustomerBizOrderCategory(head.getCustomerBizOrderCategory());
        R<MdmSapBukrs> bukrs = remoteMdmSapBukrsService.getByBukrs(head.getBukrs());
        invoicingInstructionApplyReq.setSellerTaxNo(bukrs.getData().getStceg());
        invoicingInstructionApplyReq.setBuyerTaxNo(head.getPurchaserTaxNumber());
        invoicingInstructionApplyReq.setSellerOrgCode(head.getSalesOrg());
        invoicingInstructionApplyReq.setDivisionCode(head.getBu());
        invoicingInstructionApplyReq.setAccountingDocumentNumber(head.getBelnr());
        invoicingInstructionApplyReq.setShipToName(head.getSendToTxt());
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
                //detail.setQuantity(StringUtils.isNotBlank(invoiceItem.getInvoiceQuantity()) ? new BigDecimal(invoiceItem.getInvoiceQuantity()) : new BigDecimal(invoiceItem.getInvoiceAmount()));
                detail.setAmountWithTax(StringUtils.isNotBlank(invoiceItem.getInvoiceAmount()) ? new BigDecimal(invoiceItem.getInvoiceAmount()) : BigDecimal.ZERO);
                details.add(detail);
            });
            sourceBill.setDetails(details);
            sourceBills.add(sourceBill);
        });
        if (CollectionUtils.isEmpty(sourceBills)) {
            log.info("无开票明细，请检查数据！");
            return null;
        }
        invoicingInstructionApplyReq.setSourceBills(sourceBills);
        return invoicePlateFormService.integrationInvoiceInstructionApply(invoicingInstructionApplyReq, head.getBusinessId());
    }

    /**
     * @see IOutputInvoiceService#invoiceInstructionApply(String)
     */
    @Override
    public Boolean invoiceInstructionApply(String businessId) {
        AcrcOnetimeInvoiceHead head = this.lambdaQuery()
                .eq(AcrcOnetimeInvoiceHead::getBusinessId, businessId)
                .one();
        List<AcrcOnetimeInvoiceItem> invoiceItemList = acrcOnetimeInvoiceItemService.lambdaQuery()
                .eq(AcrcOnetimeInvoiceItem::getHeadId, head.getId())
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
        AcrcOnetimeInvoiceHead head = this.lambdaQuery()
                .eq(AcrcOnetimeInvoiceHead::getBusinessId, businessId)
                .one();
        InvoiceRequireDTO invoiceRequireDTO = new InvoiceRequireDTO();
        invoiceRequireDTO.setRequire(head.getInvoiceRequire());
        invoiceRequireDTO.setInvoicePlatformBizOrder(head.getInvoicePlatformBizOrder());
        invoiceRequireDTO.setCustomerBizOrderCategory(head.getCustomerBizOrderCategory());
        return invoiceRequireDTO;
    }

    /**
     * @see #validateCommit(String)
     */
    @Slave
    @Override
    public Boolean validateCommit(String businessId) {
        AcrcOnetimeInvoiceHead head = this.lambdaQuery()
                .eq(AcrcOnetimeInvoiceHead::getBusinessId, businessId)
                .one();
        if (Objects.isNull(head)) {
            String msg = MessageFormat.format("业务单号：{0}的业务表头数据不存在", businessId);
            log.error(msg);
            throw new ServiceException(msg);
        }
        if (!StringUtils.equals(head.getIsInvoice(), "1")) {
            return true;
        }
        if (StringUtils.equalsIgnoreCase(head.getPurchaserName(), "onetime")) {
            throw new ServiceException("购方名称不能为onetime，请提供真实客户抬头信息");
        }
        if (StringUtils.isNotBlank(head.getPoNo()) && !StringUtils.equals(head.getPurchaserName(), head.getSendToTxt())) {
            throw new ServiceException("购方名称需和送达方名称保持一致，请调整");
        }
        List<AcrcOnetimeInvoiceItem> invoiceItemList = acrcOnetimeInvoiceItemService.lambdaQuery()
                .eq(AcrcOnetimeInvoiceItem::getHeadId, head.getId())
                .eq(AcrcOnetimeInvoiceItem::getIsInvoice, CommonConstants.YES_FLAG)
                .list();
        BigDecimal amount = invoiceItemList.stream()
                .map(item -> new BigDecimal(item.getInvoiceAmount()))
                .reduce(BigDecimal::add)
                .orElse(BigDecimal.ZERO);
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new ServiceException("开票汇总金额小于0不合理，请调整。如需开红票请走通用红字发票流程");
        }
        return true;
    }
}
