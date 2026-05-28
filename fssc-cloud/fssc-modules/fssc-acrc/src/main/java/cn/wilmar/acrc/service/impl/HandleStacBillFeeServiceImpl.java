package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.*;
import cn.wilmar.acrc.constant.*;
import cn.wilmar.acrc.domain.*;
import cn.wilmar.acrc.domain.dto.*;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import cn.wilmar.acrc.domain.vo.*;
import cn.wilmar.acrc.enums.*;
import cn.wilmar.acrc.mapper.StacFormBillFeeItemMapper;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.acrc.util.DictUtil;
import cn.wilmar.acrc.util.TicketDiscountUtils;
import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.flowable.api.domain.vo.FlowTaskVo;
import cn.wilmar.mdm.api.RemoteMdmService;
import cn.wilmar.mdm.api.domain.vo.CodeNameVo;
import cn.wilmar.mdm.api.domain.vo.MdmMaterialBigClassVo;
import cn.wilmar.voucher.api.RemoteVoucherService;
import cn.wilmar.voucher.api.domain.BussDataBase;
import cn.wilmar.voucher.api.domain.BussOperatorDto;
import cn.wilmar.voucher.api.domain.PushBussSysDataDto;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.*;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.MultiVauleFilterUtil;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.poi.EasyExcelUtil;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.SysUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.MessageFormat;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Description: 处理账扣费用实现类
 * @Author: xinpu
 * @Date: 2026-03-02 15:09
 * @Version: v1.0
 **/
@Service
@Slf4j
@RequiredArgsConstructor
public class HandleStacBillFeeServiceImpl implements IHandleStacBillFeeService {
    private final ICommCcpHeadService commCcpHeadService;
    private final IProcessService processService;
    private final IStacFormBillFeeHeadService stacFormBillFeeHeadService;
    private final IStacFormBillFeeItemService stacFormBillFeeItemService;
    private final IStacFormBillFeeRelatedBatchService relatedBatchService;
    private final IAcrcFormRuleService ruleService;
    private final ICfgDiscountFeeMappingService feeMappingService;
    private final IDiffFormFeeAssociationService feeAssociationService;
    private final ICfgMatchContractTermService matchContractTermService;
    private final IFssc2Service fssc2Service;
    private final IHandleFssc2FlowService fssc2FlowService;
    private final RemoteVoucherService remoteVoucherService;
    private final IDiffFormReductionService diffFormReductionService;
    private final IDiffFormBillReimbRelationService reimbRelationService;
    private final IAcrcMdmService acrcMdmService;
    private final IAcrcFormRuleBasisService ruleBasisService;
    private final IStacFormBillFeeVoucherService stacFormBillFeeVoucherService;
    private final IStacFormBillFeeActService stacFormBillFeeActService;
    private final IAcrcFormContractDeductDetailService deductDetailService;
    private final HttpMuleService muleService;
    private final RemoteMdmService remoteMdmService;
    private final IStacFormCreditInvoiceHeadService stacFormCreditInvoiceHeadService;
    private final IStacCreditInvoiceService stacCreditInvoiceService;
    private final IAcrcFormPaymentCollectionZkService acrcFormPaymentCollectionZkService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createForm(StacBillFeeDto data) {
        handleCreateData(data);
        CommCcpHead commCcpHead = data.getCommCcpHead();
        // 执行入库
        // 发起流程时，会保存公共表头数据，所以不需要再额外保存
        StacFormBillFeeHead stacFormBillFeeHead = new StacFormBillFeeHead();
        BeanUtils.copyProperties(commCcpHead, stacFormBillFeeHead);
        stacFormBillFeeHead.setTotalAmount(data.getItems().stream()
                .map(StacFormBillFeeItem::getDeductionAmount)
                .filter(Objects::nonNull)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add));
        stacFormBillFeeHeadService.save(stacFormBillFeeHead);
        boolean saveItem = stacFormBillFeeItemService.saveBatch(data.getItems(), 100);
        if (!saveItem) {
            throw new ServiceException("账扣费用行项目数据保存失败");
        }
        // 发起流程
        List<String> approvers = new ArrayList<>();
        approvers.add(commCcpHead.getSaleEmployees());
        if (processService.startProc(commCcpHead, approvers)) {
            return commCcpHead.getBusinessId();
        } else {
            // 标记事务为回滚
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            throw new ServiceException("账扣费用发起流程失败");
        }
    }

    private void handleCreateData(StacBillFeeDto data) {
        CommCcpHead commCcpHead = data.getCommCcpHead();
        // 申请人：智能助手 增加校验，如果Applicant为空时才默认赋值
        if (StringUtils.isEmpty(commCcpHead.getApplicant())) {
            commCcpHead.setApplicant(UserConstants.CCP_SYS_USER_START_PROC);
            commCcpHead.setApplicantTxt("智能财务助手");
        }
        // 发起流程时会动态取流程描述
        commCcpHead.setProcType(AcrcProcTypeEnum.AR11.getProcType());
        commCcpHead.setBusinessType(commCcpHead.getProcType());
        String salesOrg = commCcpHead.getSalesOrg();
        String bu = commCcpHead.getBu();
        String customer = commCcpHead.getCustomer();
        // 根据销售组织，事业部，客户编码查询对账规则，发起流程时起业务员用
        AcrcRuleForm acrcRuleForm = ruleService.queryRuleFormByBusKey(salesOrg, bu, customer);
        if (acrcRuleForm == null) {
            throw new ServiceException("未获取对账规则表数据，发起流程失败");
        }
        // 赋值业务表头数据的业务员
        String saleEmployees = BatchFormUtils.getSaleEmployees(salesOrg, customer, bu);
        if (StringUtils.isNotEmpty(saleEmployees)) {
            // 表头赋值业务员
            commCcpHead.setSaleEmployees(saleEmployees);
        } else {
            String errorTxt = MessageFormat.format("创建账扣费用流程：根据销售组织{0}，事业部{1}，客户编码{2}查询对账规则表数据，未找到业务员",
                    salesOrg, bu, customer);
            log.error(errorTxt);
            throw new ServiceException(errorTxt);
        }

        // 根据销售组织对应的公司编码，流程类型编码获取业务单号
        final String businessId = processService.generateBusinessId(commCcpHead);
        if (StringUtils.isEmpty(businessId)) {
            throw new ServiceException("创建账扣费用流程：获取业务单号失败");
        }
        commCcpHead.setBusinessId(businessId);
        // 补齐表头数据：待补齐字段：公司性质（1营销公司），HR组织编码，HR组织描述，集团，系统，客户组3编码，销售区域信息
        commCcpHeadService.completeHead(commCcpHead);
        // 补充业务数据
        completeBusiData(businessId, data, acrcRuleForm);
    }

    @Override
    public List<StacFormBillFeeItem> queryItems(String businessId, String dataType, Map<String, MultiVauleFilterVo> filter) {
        // 必须要指定排序字段，不然查出的数据顺序可能不同
        LambdaQueryWrapper<StacFormBillFeeItem> lqw = MultiVauleFilterUtil.buildFilterConditions(filter, StacFormBillFeeItem.class);
        lqw.eq(StacFormBillFeeItem::getBusinessId, businessId);
        if (StringUtils.isNotEmpty(dataType)) {
            // 根据指定的数据类型编码，查询不同的数据
            StacBillFeeNodeDataTypeEnum approveNodeType = StacBillFeeNodeDataTypeEnum.getByCode(dataType);
            if (approveNodeType != null) {
                switch (approveNodeType) {
                    case REBATE_TIER_CONFIRM ->
                        // 确认返利达成坎级
                            lqw.eq(StacFormBillFeeItem::getRebateNeedConfirm, "01");
                    case DEDUCT_DEPOSIT_AUDIT -> {
                        // 暂扣款、押金保证金审核
                        List<String> deductionTypeList = List.of(
                                StacBillFeeDeductionTypeEnum.TEMPORARY_DEDUCTION.getCode(),
                                StacBillFeeDeductionTypeEnum.DEPOSIT.getCode());
                        lqw.in(StacFormBillFeeItem::getDeductionType, deductionTypeList);
                    }
                    case DISCREPANCY_CONFIRM ->
                        // 确认差异：存在实扣金额超可扣金额的费用，请确认差异
                            lqw.eq(StacFormBillFeeItem::getDiscrepancyConfirmFlag, 1);
                    default -> throw new ServiceException("暂不支持的数据类型：" + approveNodeType);
                }
            }
        }
        lqw.orderByAsc(StacFormBillFeeItem::getDisplayOrder)
                .orderByAsc(StacFormBillFeeItem::getItemIndex);
        List<StacFormBillFeeItem> output = stacFormBillFeeItemService.list(lqw);
        // 处理前端显示字段
        handleItemWebData(output);
        return output;
    }

    private void handleItemWebData(List<StacFormBillFeeItem> output) {
        // 账扣费用凭证号-前端显示，记账返回消息-前端显示，清账返回消息-前端显示
        if (CollUtil.isNotEmpty(output)) {
            Integer ar07O3FormId = BatchFormUtils.getFormId(AcrcProcTypeEnum.AR07.getProcType(), AcrcProcTypeEnum.AR0703.getProcType());
            String businessId = output.getFirst().getBusinessId();
            List<Long> itemIdList = output.stream()
                    .map(StacFormBillFeeItem::getId)
                    .toList();

            // 一次加载字典描述映射：扣款类型、处理方式、原因分类、费用类型
            Map<String, Map<String, String>> dictDataMap = DictUtil.getDictDataMap(false,
                    DictConstant.STAC_FEE_TYPE,
                    DictConstant.STAC_FEE_HAND_METHOD,
                    DictConstant.STAC_FEE_REASON_CATEGORY,
                    DictConstant.STAC_FEE_COST_CATEGORY);
            Map<String, String> deductionTypeMap = dictDataMap.getOrDefault("arStacFeeDeductionType", Map.of());
            Map<String, String> handMethodMap = dictDataMap.getOrDefault("arStacFeeHandMethod", Map.of());
            Map<String, String> reasonCategoryMap = dictDataMap.getOrDefault("arStacFeeReasonCategory", Map.of());
            Map<String, String> costCategoryMap = dictDataMap.getOrDefault("arStacFeeCostCategory", Map.of());

            // 从账扣费用凭证表查询初始记账（voucher_type=1）凭证数据，回写到 item 的 belnrJz/buzeiJz/gjahrJz
            // itemIdList 超1000时分批查询，避免 IN 子句超限
            Map<Long, StacFormBillFeeVoucher> initialVoucherMap = ListUtil.partition(itemIdList, 1000).stream()
                    .flatMap(batch -> stacFormBillFeeVoucherService.list(
                            new LambdaQueryWrapper<StacFormBillFeeVoucher>()
                                    .eq(StacFormBillFeeVoucher::getVoucherType, StacBillFeeVoucherTypeEnum.INITIAL.getCode())
                                    .in(StacFormBillFeeVoucher::getFeeItemId, batch)).stream())
                    .filter(ObjectUtil::isNotNull)
                    .collect(Collectors.toMap(
                            StacFormBillFeeVoucher::getFeeItemId,
                            v -> v,
                            (existing, replacement) -> replacement));

            Map<Long, String> reimbRelationMap = ListUtil.partition(itemIdList, 1000).stream()
                    .flatMap(batch -> reimbRelationService.list(new LambdaQueryWrapper<DiffFormBillReimbRelation>()
                            .eq(DiffFormBillReimbRelation::getBillBusinessId, businessId)
                            .in(DiffFormBillReimbRelation::getBillItemId, batch)
                            .eq(DiffFormBillReimbRelation::getDeleteFlag, 0)).stream())
                    .collect(Collectors.groupingBy(DiffFormBillReimbRelation::getBillItemId,
                            Collectors.mapping(
                                    DiffFormBillReimbRelation::getReimbBusinessId, // 提取字段：batchNo
                                    Collectors.joining(",") // 连接符：英文逗号
                            )
                    ));
            // 活动单明细
            Map<Long, List<StacFormBillFeeAct>> actMap = ListUtil.partition(itemIdList, 1000).stream()
                    .flatMap(batch -> stacFormBillFeeActService.list(new LambdaQueryWrapper<StacFormBillFeeAct>()
                            .eq(StacFormBillFeeAct::getBusinessId, businessId)
                            .in(StacFormBillFeeAct::getFeeItemId, batch)).stream())
                    .collect(Collectors.groupingBy(StacFormBillFeeAct::getFeeItemId));

            // 查询关联的对账批次
            List<BigDecimal> itemIndexList = output.stream()
                    .map(StacFormBillFeeItem::getItemIndex)
                    .toList();
            Map<BigDecimal, String> relatedBatchNoMap = ListUtil.partition(itemIndexList, 1000).stream()
                    .flatMap(batch -> relatedBatchService.list(new LambdaQueryWrapper<StacFormBillFeeRelatedBatch>()
                            .eq(StacFormBillFeeRelatedBatch::getBusinessId, businessId)
                            .in(StacFormBillFeeRelatedBatch::getItemIndex, batch)).stream())
                    .collect(Collectors.groupingBy(StacFormBillFeeRelatedBatch::getItemIndex,
                            Collectors.mapping(
                                    StacFormBillFeeRelatedBatch::getRelatedBatchNo, // 提取字段：batchNo
                                    Collectors.joining(",") // 连接符：英文逗号
                            )
                    ));
            // 查询关联的返还数据：正向（当前行主动关联其他单据） + 反向（当前行被其他单据关联）
            List<BigDecimal> itemIdBdList = itemIdList.stream()
                    .map(BigDecimal::new)
                    .toList();
            // 正向：businessId = 当前单据 且 itemIndex ∈ 当前行itemId集合
            List<DiffFormFeeAssociation> forwardAssocList = ListUtil.partition(itemIdBdList, 1000).stream()
                    .flatMap(batch -> feeAssociationService.list(new LambdaQueryWrapper<DiffFormFeeAssociation>()
                            .eq(DiffFormFeeAssociation::getBusinessId, businessId)
                            .in(DiffFormFeeAssociation::getItemIndex, batch)).stream())
                    .toList();
            // 反向：relationBusId = 当前单据 且 relationItemIndex ∈ 当前行itemId集合
            List<DiffFormFeeAssociation> reverseAssocList = ListUtil.partition(itemIdBdList, 1000).stream()
                    .flatMap(batch -> feeAssociationService.list(new LambdaQueryWrapper<DiffFormFeeAssociation>()
                            .eq(DiffFormFeeAssociation::getRelationBusId, businessId)
                            .in(DiffFormFeeAssociation::getRelationItemIndex, batch)).stream())
                    .toList();
            // 按当前行itemId聚合，值为另一侧的业务单号集合（使用LinkedHashSet去重）
            Map<Long, Set<String>> assocBusIdSetMap = new HashMap<>();
            forwardAssocList.forEach(a -> assocBusIdSetMap
                    .computeIfAbsent(a.getItemIndex().longValue(), k -> new LinkedHashSet<>())
                    .add(a.getRelationBusId()));
            reverseAssocList.forEach(a -> assocBusIdSetMap
                    .computeIfAbsent(a.getRelationItemIndex().longValue(), k -> new LinkedHashSet<>())
                    .add(a.getBusinessId()));
            Map<Long, String> associationMap = assocBusIdSetMap.entrySet().stream()
                    .collect(Collectors.toMap(Map.Entry::getKey, e -> String.join(",", e.getValue())));
            // 查询关联报销单数据
            Map<Long, String> relatedWriteOffMap = ListUtil.partition(itemIdList, 1000).stream()
                    .flatMap(batch -> reimbRelationService.list(new LambdaQueryWrapper<DiffFormBillReimbRelation>()
                            .eq(DiffFormBillReimbRelation::getBillBusinessId, businessId)
                            .in(DiffFormBillReimbRelation::getBillItemId, batch)
                            .eq(DiffFormBillReimbRelation::getRelateType, 1)).stream())
                    .collect(Collectors.groupingBy(DiffFormBillReimbRelation::getBillItemId,
                            Collectors.mapping(DiffFormBillReimbRelation::getReimbBusinessId, Collectors.joining(","))));
            output.forEach(item -> {
                item.setActList(actMap.get(item.getId()));
                // 填充 ACT/CBPA 行项目号：从 actList 中汇聚 actDetailNo，逗号拼接
                List<StacFormBillFeeAct> actDetails = actMap.get(item.getId());
                if (CollUtil.isNotEmpty(actDetails)) {
                    String actDetailNoCombined = actDetails.stream()
                            .map(StacFormBillFeeAct::getActDetailNo)
                            .filter(StringUtils::isNotEmpty)
                            .distinct()
                            .collect(Collectors.joining(","));
                    item.setActDetailNo(actDetailNoCombined);
                }
                item.setWriteOffNo(reimbRelationMap.get(item.getId()));
                item.setRelatedAccountBatchNo(relatedBatchNoMap.get(item.getItemIndex()));
                // 关联核销单号：关联返还和关联报销单，报销单都在一个字段中
                List<String> relatedWriteOffNoList = new ArrayList<>();
                if (relatedWriteOffMap.containsKey(item.getId())) {
                    relatedWriteOffNoList.add(relatedWriteOffMap.get(item.getId()));
                }
                if (associationMap.containsKey(item.getId())) {
                    relatedWriteOffNoList.add(associationMap.get(item.getId()));
                }
                if (CollUtil.isNotEmpty(relatedWriteOffNoList)) {
                    item.setRelatedWriteOffNo(String.join(",", relatedWriteOffNoList));
                }
                // 从凭证表回写初始记账凭证数据（belnrJz/buzeiJz/gjahrJz）
                StacFormBillFeeVoucher initialVoucher = initialVoucherMap.get(item.getId());
                if (initialVoucher != null) {
                    item.setBelnrJz(initialVoucher.getBelnr());
                    item.setBuzeiJz(initialVoucher.getBuzeiDb());
                    item.setGjahrJz(initialVoucher.getGjahr());
                    item.setMsgJz(initialVoucher.getMsg());
                }
                // 账扣凭证和账扣凭证-更新拼接一起
                String belnrJz = item.getBelnrJz();
                String belnrZk = item.getBelnrZk();
                String belnr = Stream.of(belnrJz, belnrZk)
                        .filter(StringUtils::isNotEmpty)
                        .collect(Collectors.joining(","));
                item.setBelnr(belnr);
                // 记账返回消息-前端显示
                String msgJz = item.getMsgJz();
                String msgJzFx = item.getMsgJzFx();
                String msgZk = item.getMsgZk();
                String belnrMsg = Stream.of(msgJz, msgJzFx, msgZk)
                        .filter(StringUtils::isNotEmpty)
                        .collect(Collectors.joining(","));
                item.setBelnrMsg(belnrMsg);
                // 清账返回消息-前端显示
                String msgQzYt = item.getMsgQzYt();
                String msgQzZk = item.getMsgQzZk();
                String msgQz = Stream.of(msgQzYt, msgQzZk)
                        .filter(StringUtils::isNotEmpty)
                        .collect(Collectors.joining(","));
                item.setBelnrQzMsg(msgQz);
                // 扣费差异审批流程的formId
                item.setRelateDeductionFormId(ar07O3FormId);
                // 填充字典描述字段（来源字段为 null 时不赋值）
                if (StringUtils.isNotEmpty(item.getDeductionType())) {
                    item.setDeductionTypeTxt(deductionTypeMap.getOrDefault(item.getDeductionType(), item.getDeductionType()));
                }
                if (StringUtils.isNotEmpty(item.getHandMethod())) {
                    item.setHandMethodTxt(handMethodMap.getOrDefault(item.getHandMethod(), item.getHandMethod()));
                }
                if (StringUtils.isNotEmpty(item.getReasonType())) {
                    item.setReasonTypeTxt(reasonCategoryMap.getOrDefault(item.getReasonType(), item.getReasonType()));
                }
                if (StringUtils.isNotEmpty(item.getCostCategory())) {
                    item.setCostCategoryTxt(costCategoryMap.getOrDefault(item.getCostCategory(), item.getCostCategory()));
                }
            });
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleMqInitAcct(String businessId) {
        CommCcpHead commCcpHead = commCcpHeadService.searchHeadByBusinessId(businessId);
        if (commCcpHead == null) {
            log.error("处理账扣费用初始记账MQ消息：未找到公共表头：{}", businessId);
            return false;
        }
        StacFormBillFeeHead feeHead = stacFormBillFeeHeadService.searchByBusinessId(businessId);
        if (feeHead == null) {
            log.error("处理账扣费用初始记账MQ消息：未找到业务表头：{}", businessId);
            return false;
        }

        Integer zkAcctSuccessFlag = feeHead.getZkAcctSuccessFlag();
        if (zkAcctSuccessFlag != null && zkAcctSuccessFlag == AcrcConstant.OA_TRANSFER_YES) {
            log.info(MessageFormat.format("处理账扣费用初始记账MQ消息：业务单号：{0}，已处理过账扣记账，不再处理", businessId));
            return true;
        }
        // 记录当前等待节点ID
        stacFormBillFeeHeadService.update(new LambdaUpdateWrapper<StacFormBillFeeHead>()
                .eq(StacFormBillFeeHead::getBusinessId, businessId)
                .set(StacFormBillFeeHead::getCurrentWaitNodeId, StacFeeConstant.WAIT_NODE_INIT_FEE_ACCT));
        log.info(MessageFormat.format("处理账扣费用初始记账MQ消息：业务单号：{0}", businessId));
        try {
            // 此处只处理初始记账，在异步接收记账凭证中：更新凭证，相关标识和是否触发清账
            handleInitAcct(commCcpHead);
        } catch (Exception e) {
            log.error("业务单号：{}处理账扣费用初始记账失败", businessId, e);
            // 结束等待节点：校验当前等待节点是否为账扣费用初始记账节点
            StacFormBillFeeHead latestHead = stacFormBillFeeHeadService.searchByBusinessId(businessId);
            if (latestHead == null || !StacFeeConstant.WAIT_NODE_INIT_FEE_ACCT.equals(latestHead.getCurrentWaitNodeId())) {
                log.warn("单据号：{}当前等待节点非[{}]，跳过自动完成流程，当前节点ID={}", businessId, StacFeeConstant.WAIT_NODE_INIT_FEE_ACCT,
                        latestHead == null ? null : latestHead.getCurrentWaitNodeId());
            } else {
                FlowTaskVo taskVo = new FlowTaskVo();
                taskVo.setFlowInstanceId(commCcpHead.getFlowInstanceId());
                // 是否进入FOC任务池, Y-是, N-否
                taskVo.setIsFocPool(CommonConstants.NO_FLAG);
                if (processService.autoCompleteWaitTask(taskVo)) {
                    log.info("单据号：{}处理账扣费用初始记账异常，自动完成流程", businessId);
                    stacFormBillFeeHeadService.update(new LambdaUpdateWrapper<StacFormBillFeeHead>()
                            .eq(StacFormBillFeeHead::getBusinessId, businessId)
                            .set(StacFormBillFeeHead::getCurrentWaitNodeId, null));
                } else {
                    log.error("单据号：{}处理账扣费用初始记账异常，自动完成流程失败", businessId);
                }
            }
        }
        return true;
    }

    @Override
    public boolean handleMqFinalAcctAndClear(String businessId) {
        CommCcpHead commCcpHead = commCcpHeadService.searchHeadByBusinessId(businessId);
        if (commCcpHead == null) {
            log.error("处理账扣费用最终记账清账MQ消息：未找到公共表头：{}", businessId);
            return false;
        }
        StacFormBillFeeHead feeHead = stacFormBillFeeHeadService.searchByBusinessId(businessId);
        if (feeHead == null) {
            log.error("处理账扣费用最终记账清账MQ消息：未找到业务表头：{}", businessId);
            return false;
        }

        Integer ytZkAcctSuccessFlag = feeHead.getYtZkAcctSuccessFlag();
        if (ytZkAcctSuccessFlag != null && ytZkAcctSuccessFlag == AcrcConstant.OA_TRANSFER_YES) {
            log.info(MessageFormat.format("处理账扣费用最终记账清账MQ消息：业务单号：{0}，已处理过账扣记账，不再处理", businessId));
            return true;
        }
        // 记录当前等待节点ID
        stacFormBillFeeHeadService.update(new LambdaUpdateWrapper<StacFormBillFeeHead>()
                .eq(StacFormBillFeeHead::getBusinessId, businessId)
                .set(StacFormBillFeeHead::getCurrentWaitNodeId, StacFeeConstant.WAIT_NODE_FINAL_ACCT_AND_CLEAR));
        log.info(MessageFormat.format("处理账扣费用最终记账清账MQ消息：业务单号：{0}", businessId));
        try {
            // 7.1 预提凭证清账（按需求暂不实现）
            log.info("handleMqFinalAcctAndClear-7.1 单据：{} 预提凭证清账暂未实现", businessId);
            // 7.2 错扣/暂扣款关联返还清账
            handleFinalClear(commCcpHead, StacBillFeeVoucherTypeEnum.ERROR_TEMPORARY_DEDUCTION);
            // 7.3 退货红字清账（同时包含 7.3.1 / 7.3.2，其中 7.3.1 暂以 TODO 形式保留）
            execReturnRedInvoiceClear(commCcpHead);
        } catch (Exception e) {
            log.error("业务单号：{}处理账扣费用最终记账清账失败", businessId, e);
            // 结束等待节点：校验当前等待节点是否为账扣费用记账清账节点
            StacFormBillFeeHead latestHead = stacFormBillFeeHeadService.searchByBusinessId(businessId);
            if (latestHead == null || !StacFeeConstant.WAIT_NODE_FINAL_ACCT_AND_CLEAR.equals(latestHead.getCurrentWaitNodeId())) {
                log.warn("单据号：{}当前等待节点非[{}]，跳过自动完成流程，当前节点ID={}", businessId, StacFeeConstant.WAIT_NODE_FINAL_ACCT_AND_CLEAR,
                        latestHead == null ? null : latestHead.getCurrentWaitNodeId());
            } else {
                FlowTaskVo taskVo = new FlowTaskVo();
                taskVo.setFlowInstanceId(commCcpHead.getFlowInstanceId());
                // 是否进入FOC任务池, Y-是, N-否
                taskVo.setIsFocPool(CommonConstants.NO_FLAG);
                if (processService.autoCompleteWaitTask(taskVo)) {
                    log.info("单据号：{}处理账扣费用最终记账清账异常，自动完成流程", businessId);
                    stacFormBillFeeHeadService.update(new LambdaUpdateWrapper<StacFormBillFeeHead>()
                            .eq(StacFormBillFeeHead::getBusinessId, businessId)
                            .set(StacFormBillFeeHead::getCurrentWaitNodeId, null));
                } else {
                    log.error("单据号：{}处理账扣费用最终记账清账异常，自动完成流程失败", businessId);
                }
            }
        }
        return true;
    }

    private void handleFinalClear(CommCcpHead head, StacBillFeeVoucherTypeEnum voucherType) {
        // 触发清账
        String businessId = head.getBusinessId();
        // 查询非拆分原始行，按行项目序号正序排序，保证数据顺序一致性
        LambdaQueryWrapper<StacFormBillFeeItem> qw = new LambdaQueryWrapper<StacFormBillFeeItem>()
                .eq(StacFormBillFeeItem::getBusinessId, businessId)
                .eq(StacFormBillFeeItem::getHasSplit, 0)
                .orderByAsc(StacFormBillFeeItem::getItemIndex);
        boolean continueFlag = false;
        switch (voucherType) {
            case ERROR_TEMPORARY_DEDUCTION:
                continueFlag = true;
                qw.in(StacFormBillFeeItem::getDeductionType,
                                Arrays.asList(StacBillFeeDeductionTypeEnum.ERROR_DEDUCTION.getCode(),
                                        StacBillFeeDeductionTypeEnum.TEMPORARY_DEDUCTION.getCode()))
                        .isNull(StacFormBillFeeItem::getBelnrQzZk);

            default:
                break;
        }
        if (continueFlag) {
            List<StacFormBillFeeItem> itemData = stacFormBillFeeItemService.list(qw);
            switch (voucherType) {
                case ERROR_TEMPORARY_DEDUCTION:
                    if (CollUtil.isEmpty(itemData)) {
                        // todo 如果数据为空，则触发下个清账场景
                        log.info("单据：{}错扣暂扣款数据为空，进入：下一个清账场景", businessId);
                    } else {
                        log.info("单据：{}错扣暂扣款数据不为空，进入：错扣暂扣款清账场景", businessId);
                        execClearF32(head, itemData);
                    }
                    break;
                default:
                    break;
            }
        }
    }

    /**
     * 执行错扣/暂扣款返还清账
     * <p>
     * 业务规则：
     * 1. 清账接口按 公司代码+客户+会计凭证号+凭证行项目号+会计年度 汇总后的清账金额；
     * 2. 错扣金额在表单上是负数的，接口里传正数；
     * 3. 接口传输的数据，正负相加要等于0；
     * 4. 清账日期取当前系统日期。
     * </p>
     *
     * @param head     公共表头
     * @param itemData 错扣/暂扣款费用明细行列表
     */
    private void execClearF32(CommCcpHead head, List<StacFormBillFeeItem> itemData) {
        String businessId = head.getBusinessId();
        String kunnr = head.getCustomer();// 客户代码
        String bukrs = head.getBukrs();// 公司代码
        String procType = head.getProcType();// 流程类型编码

        // key：客户+会计凭证号+凭证行项目+会计年度， value：待清账行数据
        Map<String, StacBillFeeClearF32ItemDTO> checkMap = new LinkedHashMap<>();
        // 拥有记账凭证号的行，汇总金额，用于校验正负相加=0
        BigDecimal sumAmount = BigDecimal.ZERO;
        // 没有记账凭证号的行项目序号列表
        List<BigDecimal> noBelnrItemIndexList = new ArrayList<>();

        // 收集所有需要查凭证的费用行 id（含拆分原始行 id）
        List<Long> itemIds = itemData.stream().map(StacFormBillFeeItem::getId).toList();
        Set<Long> allFeeItemIdSet = new HashSet<>(itemIds);
        // 若是拆分行（hasSplit=1），还需查拆分原始行的凭证
        itemData.stream()
                .map(StacFormBillFeeItem::getSplitOriginalId)
                .filter(Objects::nonNull)
                .forEach(allFeeItemIdSet::add);
        // 批量查凭证表：feeItemId -> 凭证列表
        Map<Long, List<StacFormBillFeeVoucher>> itemVoucherMap = stacFormBillFeeVoucherService
                .queryByFeeItemIds(new ArrayList<>(allFeeItemIdSet))
                .stream()
                .collect(Collectors.groupingBy(StacFormBillFeeVoucher::getFeeItemId));

        // 处理错扣/暂扣款费用明细行（金额取反：错扣在表单上为负数，接口里传正数）
        for (StacFormBillFeeItem item : itemData) {
            // 收集有效凭证：当前行凭证 + 拆分原始行凭证（若存在）
            List<StacFormBillFeeVoucher> validVouchers = collectValidVouchers(item.getId(), item.getSplitOriginalId(), itemVoucherMap);
            if (CollUtil.isEmpty(validVouchers)) {
                noBelnrItemIndexList.add(item.getItemIndex());
                continue;
            }

            // 错扣金额在表单上是负数，接口里传正数，故将金额取反
            BigDecimal amount = item.getSplitAmount() != null ? item.getSplitAmount() : item.getDeductionAmount();
            if (amount == null) {
                amount = BigDecimal.ZERO;
            }
            BigDecimal clearAmount = amount.negate();

            // 合计待清账总金额
            sumAmount = sumAmount.add(clearAmount);

            // 按 key 汇总：同一凭证行项目只记录一次，金额累加（拆分行与原始行可能共享同一凭证 key）
            for (StacFormBillFeeVoucher voucher : validVouchers) {
                String belnr = voucher.getBelnr();
                // 凭证号需要做3位前导零处理
                String buzeiDb = StringUtils.leftPad(voucher.getBuzeiDb(), 3);
                String gjahr = voucher.getGjahr();
                String key = kunnr + "#" + belnr + "#" + buzeiDb + "#" + gjahr;
                checkMap.computeIfAbsent(key, k -> {
                    StacBillFeeClearF32ItemDTO itemDTO = new StacBillFeeClearF32ItemDTO();
                    itemDTO.setKunnr(kunnr);
                    itemDTO.setBelnr(belnr);
                    itemDTO.setBuzei(buzeiDb);
                    itemDTO.setGjahr(gjahr);
                    itemDTO.setWrbtr(BigDecimal.ZERO);
                    return itemDTO;
                }).setWrbtr(checkMap.get(key).getWrbtr().add(clearAmount));
            }
        }

        if (!noBelnrItemIndexList.isEmpty()) {
            throw new ServiceException("序号" + noBelnrItemIndexList + "没有记账凭证，不能执行错扣/暂扣款返还清账！");
        }

        // 查询关联返还数据：查找已关联到当前单据的前期错扣/暂扣款数据
        // itemData 的 id 就是关联表的 relationItemIndex（字段类型不同但值相同）
        List<BigDecimal> itemIdList = itemIds.stream().map(BigDecimal::new).toList();
        List<DiffFormFeeAssociation> relatedAssocList = feeAssociationService.list(
                new LambdaQueryWrapper<DiffFormFeeAssociation>()
                        .in(DiffFormFeeAssociation::getRelationItemIndex, itemIdList)
        );
        if (CollUtil.isNotEmpty(relatedAssocList)) {
            // 收集关联前期费用行 id（含其拆分原始行 id）
            List<Long> relItemIdList = relatedAssocList.stream()
                    .map(DiffFormFeeAssociation::getItemIndex)
                    .filter(Objects::nonNull)
                    .map(BigDecimal::longValue)
                    .distinct()
                    .toList();
            // 查询前期费用行，用于判断是否有 splitOriginalId
            Map<Long, StacFormBillFeeItem> relItemInfoMap = stacFormBillFeeItemService.list(
                    new LambdaQueryWrapper<StacFormBillFeeItem>()
                            .in(StacFormBillFeeItem::getId, relItemIdList)
            ).stream().collect(Collectors.toMap(StacFormBillFeeItem::getId, i -> i, (a, b) -> a));

            // 收集所有需查凭证的 id（含拆分原始行）
            Set<Long> relAllFeeItemIdSet = new HashSet<>(relItemIdList);
            relItemInfoMap.values().stream()
                    .map(StacFormBillFeeItem::getSplitOriginalId)
                    .filter(Objects::nonNull)
                    .forEach(relAllFeeItemIdSet::add);
            // 批量查前期凭证表
            Map<Long, List<StacFormBillFeeVoucher>> relVoucherMap = stacFormBillFeeVoucherService
                    .queryByFeeItemIds(new ArrayList<>(relAllFeeItemIdSet))
                    .stream()
                    .collect(Collectors.groupingBy(StacFormBillFeeVoucher::getFeeItemId));

            // 将关联返还数据合并入 checkMap
            for (DiffFormFeeAssociation assoc : relatedAssocList) {
                if (assoc.getItemIndex() != null) {
                    Long relItemId = assoc.getItemIndex().longValue();
                    // 收集有效凭证（含拆分原始行凭证）
                    StacFormBillFeeItem relItemInfo = relItemInfoMap.get(relItemId);
                    Long relSplitOriginalId = relItemInfo != null ? relItemInfo.getSplitOriginalId() : null;
                    List<StacFormBillFeeVoucher> relValidVouchers = collectValidVouchers(relItemId, relSplitOriginalId, relVoucherMap);
                    if (CollUtil.isEmpty(relValidVouchers)) {
                        log.error("账扣错扣暂扣款清账：关联行无有效凭证（belnr 未回写），跳过，relItemId={}", relItemId);
                        continue;
                    }
                    // 本次返还金额（直接使用，不取反）
                    BigDecimal currAmount = assoc.getCurrAmount();
                    if (currAmount == null) {
                        currAmount = BigDecimal.ZERO;
                    }
                    // 合计待清账总金额
                    sumAmount = sumAmount.add(currAmount);
                    // 关联返还金额按 key 只记录一次（取第一条有效凭证定位）
                    StacFormBillFeeVoucher voucher = relValidVouchers.getFirst();
                    String belnr = voucher.getBelnr();
                    // 凭证号需要做3位前导零处理
                    String buzeiDb = StringUtils.leftPad(voucher.getBuzeiDb(), 3);
                    String gjahr = voucher.getGjahr();
                    String key = kunnr + "#" + belnr + "#" + buzeiDb + "#" + gjahr;
                    checkMap.computeIfAbsent(key, k -> {
                        StacBillFeeClearF32ItemDTO itemDTO = new StacBillFeeClearF32ItemDTO();
                        itemDTO.setKunnr(kunnr);
                        itemDTO.setBelnr(belnr);
                        itemDTO.setBuzei(buzeiDb);
                        itemDTO.setGjahr(gjahr);
                        itemDTO.setWrbtr(BigDecimal.ZERO);
                        return itemDTO;
                    }).setWrbtr(checkMap.get(key).getWrbtr().add(currAmount));
                }
            }
        }

        if (checkMap.isEmpty()) {
            log.info("单据：{}错扣暂扣款清账，无待清账数据，跳过清账接口调用", businessId);
            return;
        }

        // 校验接口传输的数据，正负相加要等于0
        if (sumAmount.signum() != 0) {
            throw new ServiceException("错扣/暂扣款返还待清账总金额(" + sumAmount + ")不为0，请检查费用明细数据！");
        }

        // 构造清账请求报文
        StacBillFeeClearF32ReqDTO reqDTO = new StacBillFeeClearF32ReqDTO();
        reqDTO.setImNum(businessId);// 申请单号（业务单号）
        reqDTO.setImBudat(DateUtil.format(new Date(), "yyyyMMdd"));// 清账日期取当前日期
        reqDTO.setImBukrs(bukrs);// 公司代码
        reqDTO.setImProctyp(procType);// 流程类型编码
        reqDTO.setItItem(new ArrayList<>(checkMap.values()));

        // 调用 Mule 接口
        String esbAddress = acrcMdmService.getEsbAddress(AcrcMuleRequestUriConstant.MULE_URL_STAC_BILL_FEE_CLEARF32);
        if (StringUtils.isBlank(esbAddress)) {
            throw new ServiceException("未获取到错扣/暂扣款清账接口地址，请检查系统配置！");
        }
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, AcrcMuleRequestUriConstant.SOURCE_SYS_ID_CCP);
        header.put(MuleHeaderContants.TARGET_SYS_ID, AcrcMuleRequestUriConstant.TARGET_SYS_ID_SAP);
        header.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameAcrcEnum.STAC_BILL_FEE_CLEAR_F32.getServiceName());
        String jsonStr = cn.hutool.json.JSONUtil.toJsonStr(reqDTO);
        log.info("账扣错扣暂扣款清账请求 businessId={}, reqDTO={}", businessId, jsonStr);
        String resultStr = muleService.doPost(esbAddress, jsonStr, header, "错扣/暂扣款返还清账接口", InterfaceType.STAC_RV_DATA);
        log.info("账扣错扣暂扣款清账响应 businessId={}, result={}", businessId, resultStr);

        ReturnMsg returnMsg = cn.hutool.json.JSONUtil.toBean(resultStr, ReturnMsg.class);
        if (returnMsg == null || StringUtils.isBlank(returnMsg.getEmType())) {
            throw new ServiceException("调用错扣/暂扣款返还清账接口失败，未收到返回消息");
        }
        if (!"S".equals(returnMsg.getEmType())) {
            throw new ServiceException("错扣/暂扣款返还清账失败：" + returnMsg.getEmMsg());
        }
        log.info("账扣错扣暂扣款清账成功 businessId={}", businessId);
    }

    /**
     * 执行账扣预提凭证、退货红字凭证清账
     * <p>
     * 业务规则：
     * 1. 查询当前单据下凭证类型为预提记账(PROVISION=5)和过度记账(TRANSITION=2)的凭证记录；
     * 2. 按凭证号去重后构造表头(IT_CLEARDATA_HEAD)，每个凭证号对应一条表头记录；
     * 3. 按凭证行项目构造行表(IT_CLEARDATA_ITEM)，借项和贷项行项目分别封装；
     * 4. INTID 使用凭证号(BELNR)作为唯一标识；
     * 5. WAERS 固定传入 CNY；
     * 6. BUDAT 取当前系统日期。
     * </p>
     *
     * @param head 公共表头
     */
    /**
     * 清账行项目内部値对象：一条 ClearSide 对应一个待清账的借/贷项
     * 每对清账由两条 ClearSide 组成（借项 + 贷项）
     */
    private record ClearSide(StacFormBillFeeVoucher voucher, String buzei, boolean isDebit) {}

    /**
     * 公共清账报文构造与下发，6.3 调整凭证清账 / 7.3.2 退货红字清账共享。
     * <p>组装策略：</p>
     * <ol>
     *   <li>按 BELNR 分组：每个 BELNR 生成一条 HEAD，其下全部行项目挂载到该 HEAD</li>
     *   <li>每条 HEAD 的 INTID = UUID.randomUUID() 去连字符</li>
     *   <li>所有 HEAD 一次性装入单个 Mule 请求下发，不做请求级切批</li>
     * </ol>
     *
     * @param head            公共表头
     * @param sides           待下发的借贷项集合（已做 3 位左补零）
     * @param logScene        场景名，用于日志/异常描述，如 "调整凭证清账"
     */
    private void buildAndSendClearRequest(CommCcpHead head, List<ClearSide> sides, String logScene) {
        String businessId = head.getBusinessId();
        String bukrs = head.getBukrs();
        if (CollUtil.isEmpty(sides)) {
            log.info("单据：{} {} 没有待清账的行项目，跳过接口调用", businessId, logScene);
            return;
        }

        // 第一级分组：按 BELNR 分桶，保持插入顺序
        Map<String, List<ClearSide>> belnrBuckets = new LinkedHashMap<>();
        for (ClearSide side : sides) {
            if (side == null || side.voucher() == null) {
                continue;
            }
            String belnr = side.voucher().getBelnr();
            if (StringUtils.isBlank(belnr) || StringUtils.isBlank(side.buzei())) {
                continue;
            }
            belnrBuckets.computeIfAbsent(belnr, k -> new ArrayList<>()).add(side);
        }
        if (belnrBuckets.isEmpty()) {
            log.info("单据：{} {} 无有效 BELNR 行项目，跳过接口调用", businessId, logScene);
            return;
        }

        String budat = DateUtil.format(new Date(), "yyyyMMdd");
        List<StacBillFeeProvisionClearHeadDTO> headList = new ArrayList<>();
        List<StacBillFeeProvisionClearItemDTO> itemList = new ArrayList<>();

        for (Map.Entry<String, List<ClearSide>> entry : belnrBuckets.entrySet()) {
            String belnr = entry.getKey();
            List<ClearSide> bucket = entry.getValue();
            // 每个 BELNR 对应一条 HEAD，其下全部行项目一次性挂载，不做切批
            StacFormBillFeeVoucher sample = bucket.getFirst().voucher();
            String intid = UUID.randomUUID().toString().replace("-", "");
            StacBillFeeProvisionClearHeadDTO headDTO = new StacBillFeeProvisionClearHeadDTO();
            headDTO.setIntid(intid);
            headDTO.setBukrs(bukrs);
            headDTO.setGjahr(sample.getGjahr());
            headDTO.setBelnr(belnr);
            headDTO.setBudat(budat);
            headDTO.setWaers("CNY");
            headList.add(headDTO);
            for (ClearSide side : bucket) {
                StacBillFeeProvisionClearItemDTO itemDTO = new StacBillFeeProvisionClearItemDTO();
                itemDTO.setIntid(intid);
                itemDTO.setBukrs(bukrs);
                itemDTO.setGjahr(side.voucher().getGjahr());
                itemDTO.setBelnr(belnr);
                itemDTO.setBuzei(side.buzei());
                // 特别总账标识：借项取 teshubiaoshiDb，贷项取 teshubiaoshiCr
                itemDTO.setUmskz(side.isDebit()
                        ? side.voucher().getTeshubiaoshiDb()
                        : side.voucher().getTeshubiaoshiCr());
                itemList.add(itemDTO);
            }
        }

        if (headList.isEmpty() || itemList.isEmpty()) {
            log.info("单据：{} {} 构造后报文为空，跳过接口调用", businessId, logScene);
            return;
        }

        StacBillFeeProvisionClearReqDTO reqDTO = new StacBillFeeProvisionClearReqDTO();
        reqDTO.setItCleardataHead(headList);
        reqDTO.setItCleardataItem(itemList);

        doClearRequest(businessId, reqDTO, logScene);
    }

    /**
     * 实际 Mule 清账请求下发与响应校验，复用 MULE_URL_STAC_BILL_FEE_PROVISION_CLEAR 地址。
     *
     * @param businessId 业务单号
     * @param reqDTO     清账请求报文
     * @param logScene   场景名，用于日志与异常描述
     */
    private void doClearRequest(String businessId, StacBillFeeProvisionClearReqDTO reqDTO, String logScene) {
        String esbAddress = acrcMdmService.getEsbAddress(AcrcMuleRequestUriConstant.MULE_URL_STAC_BILL_FEE_PROVISION_CLEAR);
        if (StringUtils.isBlank(esbAddress)) {
            throw new ServiceException("未获取到" + logScene + "接口地址，请检查系统配置！");
        }
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, AcrcMuleRequestUriConstant.SOURCE_SYS_ID_CCP);
        header.put(MuleHeaderContants.TARGET_SYS_ID, AcrcMuleRequestUriConstant.TARGET_SYS_ID_SAP);
        header.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameAcrcEnum.STAC_BILL_FEE_PROVISION_CLEAR.getServiceName());
        String jsonStr = cn.hutool.json.JSONUtil.toJsonStr(reqDTO);
        log.info("账扣{}请求 businessId={}, reqDTO={}", logScene, businessId, jsonStr);
        String resultStr = muleService.doPost(esbAddress, jsonStr, header, logScene + "接口", InterfaceType.STAC_RV_DATA);
        log.info("账扣{}响应 businessId={}, result={}", logScene, businessId, resultStr);
        ReturnMsg returnMsg = cn.hutool.json.JSONUtil.toBean(resultStr, ReturnMsg.class);
        if (returnMsg == null || StringUtils.isBlank(returnMsg.getEmType())) {
            throw new ServiceException("调用" + logScene + "接口失败，未收到返回消息");
        }
        if (!"S".equals(returnMsg.getEmType())) {
            String errMsg = StringUtils.isNotBlank(returnMsg.getEmMessage()) ? returnMsg.getEmMessage() : returnMsg.getEmMsg();
            throw new ServiceException(logScene + "失败：" + errMsg);
        }
        log.info("账扣{}成功 businessId={}", logScene, businessId);
    }

    /**
     * 执行调整凭证清账（需求 6.3）。
     * 数据范围：当前业务单下 is_adjust_voucher = 1 的费用行。
     * 每一行产生一对借/贷项待清账：
     * - 非拆分行：借项 = INITIAL(fee_item_id=当前行).buzeiDb；贷项 = ADJUST(当前行).buzeiCr
     * - 拆分行：  借项 = INITIAL(fee_item_id=splitOriginalId).buzeiDb；贷项 = ADJUST(当前行).buzeiCr
     */
    private void execAdjustClear(CommCcpHead head) {
        String businessId = head.getBusinessId();
        List<StacFormBillFeeItem> itemData = stacFormBillFeeItemService.list(
                new LambdaQueryWrapper<StacFormBillFeeItem>()
                        .eq(StacFormBillFeeItem::getBusinessId, businessId)
                        .eq(StacFormBillFeeItem::getIsAdjustVoucher, 1)
                        .orderByAsc(StacFormBillFeeItem::getItemIndex));
        if (CollUtil.isEmpty(itemData)) {
            log.info("单据：{} 无待清账的调整凭证行，跳过", businessId);
            return;
        }
        // 收集所需 fee_item_id 集合：非拆分行用当前行、拆分行用 splitOriginalId
        Set<Long> initItemIds = new HashSet<>();
        Set<Long> adjustItemIds = new HashSet<>();
        for (StacFormBillFeeItem item : itemData) {
            boolean isSplit = item.getSplitOriginalIndex() != null;
            Long initItemId = isSplit ? item.getSplitOriginalId() : item.getId();
            if (initItemId != null) {
                initItemIds.add(initItemId);
            }
            if (item.getId() != null) {
                adjustItemIds.add(item.getId());
            }
        }
        Map<Long, StacFormBillFeeVoucher> initVoucherMap = queryVoucherMap(initItemIds, StacBillFeeVoucherTypeEnum.INITIAL.getCode());
        Map<Long, StacFormBillFeeVoucher> adjustVoucherMap = queryVoucherMap(adjustItemIds, StacBillFeeVoucherTypeEnum.ADJUST.getCode());

        List<ClearSide> sides = new ArrayList<>();
        for (StacFormBillFeeItem item : itemData) {
            boolean isSplit = item.getSplitOriginalIndex() != null;
            Long initItemId = isSplit ? item.getSplitOriginalId() : item.getId();
            StacFormBillFeeVoucher initVoucher = initItemId == null ? null : initVoucherMap.get(initItemId);
            StacFormBillFeeVoucher adjustVoucher = item.getId() == null ? null : adjustVoucherMap.get(item.getId());
            if (initVoucher == null || adjustVoucher == null) {
                log.warn("单据：{} 费用行id={} 无法配齐初始凭证/调整凭证，跳过清账", businessId, item.getId());
                continue;
            }
            if (StringUtils.isNotBlank(initVoucher.getBuzeiDb())) {
                sides.add(new ClearSide(initVoucher, StringUtils.leftPad(initVoucher.getBuzeiDb(), 3, '0'), true));
            }
            if (StringUtils.isNotBlank(adjustVoucher.getBuzeiCr())) {
                sides.add(new ClearSide(adjustVoucher, StringUtils.leftPad(adjustVoucher.getBuzeiCr(), 3, '0'), false));
            }
        }
        buildAndSendClearRequest(head, sides, "调整凭证清账");
    }

    /**
     * 执行退货红字清账（需求 7.3）。
     * 目前仅实现 7.3.2：过渡凭证 + 账扣凭证。
     * 数据范围：当前业务单下 is_transition_voucher = 1 的费用行。
     */
    private void execReturnRedInvoiceClear(CommCcpHead head) {
        String businessId = head.getBusinessId();
        List<StacFormBillFeeItem> itemData = stacFormBillFeeItemService.list(
                new LambdaQueryWrapper<StacFormBillFeeItem>()
                        .eq(StacFormBillFeeItem::getBusinessId, businessId)
                        .eq(StacFormBillFeeItem::getIsTransitionVoucher, 1)
                        .orderByAsc(StacFormBillFeeItem::getItemIndex));
        if (CollUtil.isEmpty(itemData)) {
            log.info("单据：{} 无需退货红字清账的过渡凭证行，跳过", businessId);
            return;
        }
        // TODO 7.3.1 过渡凭证 + 红字发票凭证清账，待后续需求实现

        // 7.3.2 过渡凭证 + 账扣凭证清账
        Set<Long> initItemIds = new HashSet<>();
        Set<Long> transitionItemIds = new HashSet<>();
        for (StacFormBillFeeItem item : itemData) {
            boolean isSplit = item.getSplitOriginalIndex() != null;
            Long initItemId = isSplit ? item.getSplitOriginalId() : item.getId();
            if (initItemId != null) {
                initItemIds.add(initItemId);
            }
            if (item.getId() != null) {
                transitionItemIds.add(item.getId());
            }
        }
        Map<Long, StacFormBillFeeVoucher> initVoucherMap = queryVoucherMap(initItemIds, StacBillFeeVoucherTypeEnum.INITIAL.getCode());
        Map<Long, StacFormBillFeeVoucher> transitionVoucherMap = queryVoucherMap(transitionItemIds, StacBillFeeVoucherTypeEnum.TRANSITION.getCode());

        List<ClearSide> sides = new ArrayList<>();
        for (StacFormBillFeeItem item : itemData) {
            boolean isSplit = item.getSplitOriginalIndex() != null;
            Long initItemId = isSplit ? item.getSplitOriginalId() : item.getId();
            StacFormBillFeeVoucher initVoucher = initItemId == null ? null : initVoucherMap.get(initItemId);
            StacFormBillFeeVoucher transitionVoucher = item.getId() == null ? null : transitionVoucherMap.get(item.getId());
            if (initVoucher == null || transitionVoucher == null) {
                log.warn("单据：{} 费用行id={} 无法配齐初始凭证/过渡凭证，跳过清账", businessId, item.getId());
                continue;
            }
            if (StringUtils.isNotBlank(initVoucher.getBuzeiDb())) {
                sides.add(new ClearSide(initVoucher, StringUtils.leftPad(initVoucher.getBuzeiDb(), 3, '0'), true));
            }
            if (StringUtils.isNotBlank(transitionVoucher.getBuzeiCr())) {
                sides.add(new ClearSide(transitionVoucher, StringUtils.leftPad(transitionVoucher.getBuzeiCr(), 3, '0'), false));
            }
        }
        buildAndSendClearRequest(head, sides, "退货红字清账");
    }

    /**
     * 批量查询费用行id 对应的指定类型凭证，返回 feeItemId -> Voucher 映射
     */
    private Map<Long, StacFormBillFeeVoucher> queryVoucherMap(Set<Long> feeItemIds, Integer voucherType) {
        if (CollUtil.isEmpty(feeItemIds) || voucherType == null) {
            return Collections.emptyMap();
        }
        List<StacFormBillFeeVoucher> vouchers = new ArrayList<>();
        ListUtil.partition(new ArrayList<>(feeItemIds), 1000).forEach(subIds ->
                vouchers.addAll(stacFormBillFeeVoucherService.list(
                        new LambdaQueryWrapper<StacFormBillFeeVoucher>()
                                .in(StacFormBillFeeVoucher::getFeeItemId, subIds)
                                .eq(StacFormBillFeeVoucher::getVoucherType, voucherType)
                                .isNotNull(StacFormBillFeeVoucher::getBelnr))));
        // 同一费用行+凭证类型通常唯一，重复时取首条
        return vouchers.stream().collect(Collectors.toMap(
                StacFormBillFeeVoucher::getFeeItemId, v -> v, (v1, v2) -> v1));
    }

    /**
     * 执行账扣预提凭证、退货红字凭证清账
     * @deprecated 已被 execReturnRedInvoiceClear 替换，暂保留源码以便回退
     */
    @Deprecated
    private void execProvisionCreditInvoiceClear(CommCcpHead head) {
        String businessId = head.getBusinessId();
        String bukrs = head.getBukrs();

        // 查询当前单据下类型为预提记账(5)和过度记账(2)的凭证记录
        List<StacFormBillFeeVoucher> vouchers = stacFormBillFeeVoucherService.list(
                new LambdaQueryWrapper<StacFormBillFeeVoucher>()
                        .eq(StacFormBillFeeVoucher::getBusinessId, businessId)
                        .in(StacFormBillFeeVoucher::getVoucherType,
                                Arrays.asList(StacBillFeeVoucherTypeEnum.PROVISION.getCode(),
                                        StacBillFeeVoucherTypeEnum.TRANSITION.getCode()))
                        .isNotNull(StacFormBillFeeVoucher::getBelnr)
        );

        if (CollUtil.isEmpty(vouchers)) {
            log.info("单据：{}预提凭证/退货红字凭证数据为空，跳过预提/退货红字清账接口调用", businessId);
            return;
        }

        // 按凭证号去重，构造表头列表(IT_CLEARDATA_HEAD)
        String budat = DateUtil.format(new Date(), "yyyyMMdd");
        // 用 LinkedHashMap 保证顺序，以 belnr 为 key 去重
        Map<String, StacBillFeeProvisionClearHeadDTO> headMap = new LinkedHashMap<>();
        List<StacBillFeeProvisionClearItemDTO> itemList = new ArrayList<>();

        for (StacFormBillFeeVoucher voucher : vouchers) {
            String belnr = voucher.getBelnr();
            String gjahr = voucher.getGjahr();
            if (StringUtils.isBlank(belnr) || StringUtils.isBlank(gjahr)) {
                continue;
            }
            // 表头：每个凭证号对应一条，以 BELNR 为 INTID
            headMap.computeIfAbsent(belnr, k -> {
                StacBillFeeProvisionClearHeadDTO headDTO = new StacBillFeeProvisionClearHeadDTO();
                headDTO.setIntid(belnr);
                headDTO.setBukrs(bukrs);
                headDTO.setGjahr(gjahr);
                headDTO.setBelnr(belnr);
                headDTO.setBudat(budat);
                headDTO.setWaers("CNY");
                return headDTO;
            });

            // 行项目：借项行项目
            if (StringUtils.isNotBlank(voucher.getBuzeiDb())) {
                StacBillFeeProvisionClearItemDTO dbItem = new StacBillFeeProvisionClearItemDTO();
                dbItem.setIntid(belnr);
                dbItem.setBukrs(bukrs);
                dbItem.setGjahr(gjahr);
                dbItem.setBelnr(belnr);
                dbItem.setBuzei(StringUtils.leftPad(voucher.getBuzeiDb(), 3));
                itemList.add(dbItem);
            }
            // 行项目：贷项行项目
            if (StringUtils.isNotBlank(voucher.getBuzeiCr())) {
                StacBillFeeProvisionClearItemDTO crItem = new StacBillFeeProvisionClearItemDTO();
                crItem.setIntid(belnr);
                crItem.setBukrs(bukrs);
                crItem.setGjahr(gjahr);
                crItem.setBelnr(belnr);
                crItem.setBuzei(StringUtils.leftPad(voucher.getBuzeiCr(), 3));
                itemList.add(crItem);
            }
        }

        if (headMap.isEmpty() || itemList.isEmpty()) {
            log.info("单据：{}预提/退货红字清账，有效凭证表头或行项目为空，跳过清账接口调用", businessId);
            return;
        }

        // 构造请求报文
        StacBillFeeProvisionClearReqDTO reqDTO = new StacBillFeeProvisionClearReqDTO();
        reqDTO.setItCleardataHead(new ArrayList<>(headMap.values()));
        reqDTO.setItCleardataItem(itemList);

        // 调用 Mule 接口
        String esbAddress = acrcMdmService.getEsbAddress(AcrcMuleRequestUriConstant.MULE_URL_STAC_BILL_FEE_PROVISION_CLEAR);
        if (StringUtils.isBlank(esbAddress)) {
            throw new ServiceException("未获取到预提凭证/退货红字清账接口地址，请检查系统配置！");
        }
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, AcrcMuleRequestUriConstant.SOURCE_SYS_ID_CCP);
        header.put(MuleHeaderContants.TARGET_SYS_ID, AcrcMuleRequestUriConstant.TARGET_SYS_ID_SAP);
        header.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameAcrcEnum.STAC_BILL_FEE_PROVISION_CLEAR.getServiceName());
        String jsonStr = cn.hutool.json.JSONUtil.toJsonStr(reqDTO);
        log.info("账扣预提/退货红字清账请求 businessId={}, reqDTO={}", businessId, jsonStr);
        String resultStr = muleService.doPost(esbAddress, jsonStr, header, "预提凭证/退货红字凭证清账接口", InterfaceType.STAC_RV_DATA);
        log.info("账扣预提/退货红字清账响应 businessId={}, result={}", businessId, resultStr);

        ReturnMsg returnMsg = cn.hutool.json.JSONUtil.toBean(resultStr, ReturnMsg.class);
        if (returnMsg == null || StringUtils.isBlank(returnMsg.getEmType())) {
            throw new ServiceException("调用预提凭证/退货红字清账接口失败，未收到返回消息");
        }
        if (!"S".equals(returnMsg.getEmType())) {
            String errMsg = StringUtils.isNotBlank(returnMsg.getEmMessage()) ? returnMsg.getEmMessage() : returnMsg.getEmMsg();
            throw new ServiceException("预提凭证/退货红字凭证清账失败：" + errMsg);
        }
        log.info("账扣预提/退货红字清账成功 businessId={}", businessId);
    }

    /**
     * 执行账扣费用修改会计凭证接口调用
     * <p>
     * 对应 RFC: ZRFC_EPM3_DOCUMENT_CHANGE（财务共享的修改会计凭证接口）。
     * </p>
     * <p>财务指定需要回写/修改的字段：</p>
     * <ul>
     *   <li>SGTXT（行项目文本）：根据扣款类型以 "/" 拼接不同字段</li>
     *   <li>ZUONR（分配）：取自账扣费用行第一次记账凭证返回的分配字段</li>
     *   <li>XREF3（外部合同号）：合同条款编号 + "&" + 合同条款附加编号</li>
     * </ul>
     *
     * @param head     公共表头
     * @param itemData 待修改的账扣费用行（需符合需求范围，如无拆分行）
     */
    private void execDocumentChange(CommCcpHead head, List<StacFormBillFeeItem> itemData) {
        String businessId = head.getBusinessId();
        String bukrs = head.getBukrs();
        if (CollUtil.isEmpty(itemData)) {
            log.info("单据：{}修改会计凭证，无待处理费用行，跳过接口调用", businessId);
            return;
        }

        // 批量查询费用行对应的「第一次记账（初始记账）」凭证
        List<Long> itemIds = itemData.stream().map(StacFormBillFeeItem::getId).toList();
        Map<Long, List<StacFormBillFeeVoucher>> itemVoucherMap = stacFormBillFeeVoucherService.list(
                        new LambdaQueryWrapper<StacFormBillFeeVoucher>()
                                .in(StacFormBillFeeVoucher::getFeeItemId, itemIds)
                                .eq(StacFormBillFeeVoucher::getVoucherType, StacBillFeeVoucherTypeEnum.INITIAL.getCode())
                                .isNotNull(StacFormBillFeeVoucher::getBelnr))
                .stream()
                .collect(Collectors.groupingBy(StacFormBillFeeVoucher::getFeeItemId));

        // 加载费用类型字典，用于 SGTXT 中取费用类型名称
        Map<String, Map<String, String>> dictMap = DictUtil.getDictDataMap(false, DiscountConstant.COST_CATEGORY);
        Map<String, String> costCategoryMap = dictMap != null
                ? dictMap.get(com.ruoyi.common.core.utils.StringUtils.toCamelCase(DiscountConstant.COST_CATEGORY))
                : null;

        List<StacBillFeeDocumentChangeItemDTO> reqItems = new ArrayList<>();
        for (StacFormBillFeeItem item : itemData) {
            List<StacFormBillFeeVoucher> vouchers = itemVoucherMap.get(item.getId());
            if (CollUtil.isEmpty(vouchers)) {
                log.warn("单据：{} 费用行id={}无初始记账凭证，跳过修改会计凭证", businessId, item.getId());
                continue;
            }
            String sgtxt = buildDocChangeSgtxt(item, costCategoryMap);
            String xref3 = buildDocChangeXref3(item);
            for (StacFormBillFeeVoucher voucher : vouchers) {
                String belnr = voucher.getBelnr();
                String gjahr = voucher.getGjahr();
                String zuonr = voucher.getZuonr();
                // 借项行项目
                if (StringUtils.isNotBlank(voucher.getBuzeiDb())) {
                    reqItems.add(buildDocChangeItem(belnr, gjahr, voucher.getBuzeiDb(), bukrs, sgtxt, zuonr, xref3));
                }
                // 贷项行项目
                if (StringUtils.isNotBlank(voucher.getBuzeiCr())) {
                    reqItems.add(buildDocChangeItem(belnr, gjahr, voucher.getBuzeiCr(), bukrs, sgtxt, zuonr, xref3));
                }
            }
        }

        if (reqItems.isEmpty()) {
            log.info("单据：{}修改会计凭证，无有效凭证数据，跳过接口调用", businessId);
            return;
        }

        // 构造请求报文
        StacBillFeeDocumentChangeReqDTO reqDTO = new StacBillFeeDocumentChangeReqDTO();
        reqDTO.setInIntid(businessId);
        reqDTO.setItImport(reqItems);

        // 调用 Mule 接口
        String esbAddress = acrcMdmService.getEsbAddress(AcrcMuleRequestUriConstant.MULE_URL_STAC_BILL_FEE_DOCUMENT_CHANGE);
        if (StringUtils.isBlank(esbAddress)) {
            throw new ServiceException("未获取到修改会计凭证接口地址，请检查系统配置！");
        }
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, AcrcMuleRequestUriConstant.SOURCE_SYS_ID_CCP);
        header.put(MuleHeaderContants.TARGET_SYS_ID, AcrcMuleRequestUriConstant.TARGET_SYS_ID_SAP);
        header.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameAcrcEnum.STAC_BILL_FEE_DOCUMENT_CHANGE.getServiceName());
        String jsonStr = cn.hutool.json.JSONUtil.toJsonStr(reqDTO);
        log.info("账扣修改会计凭证请求 businessId={}, reqDTO={}", businessId, jsonStr);
        String resultStr = muleService.doPost(esbAddress, jsonStr, header, "账扣费用-修改会计凭证接口", InterfaceType.STAC_RV_DATA);
        log.info("账扣修改会计凭证响应 businessId={}, result={}", businessId, resultStr);

        ReturnMsg returnMsg = cn.hutool.json.JSONUtil.toBean(resultStr, ReturnMsg.class);
        if (returnMsg == null || StringUtils.isBlank(returnMsg.getEmType())) {
            throw new ServiceException("调用修改会计凭证接口失败，未收到返回消息");
        }
        if (!"S".equals(returnMsg.getEmType())) {
            String errMsg = StringUtils.isNotBlank(returnMsg.getEmMessage()) ? returnMsg.getEmMessage() : returnMsg.getEmMsg();
            throw new ServiceException("修改会计凭证失败：" + errMsg);
        }
        log.info("账扣修改会计凭证成功 businessId={}", businessId);
    }

    /**
     * 构造修改会计凭证接口的行项目文本 SGTXT（按扣款类型拼接）。
     */
    private String buildDocChangeSgtxt(StacFormBillFeeItem item, Map<String, String> costCategoryMap) {
        String deductionType = item.getDeductionType();
        StacBillFeeDeductionTypeEnum dt = StacBillFeeDeductionTypeEnum.getByCode(deductionType);
        String costCategoryTxt = costCategoryMap != null ? costCategoryMap.get(item.getCostCategory()) : null;
        if (StringUtils.isBlank(costCategoryTxt)) {
            costCategoryTxt = item.getCostCategory();
        }
        boolean hasActNo = StringUtils.isNotBlank(item.getActNo());
        String actSuffix = hasActNo
                ? "/" + joinBySlashNonBlank(item.getActCostSubtypeTxt(), item.getActMonth(), item.getActPrdLineCode(), item.getActNo())
                : "";

        if (dt == StacBillFeeDeductionTypeEnum.CONTRACT_FEE) {
            // 合同费用：费用类型/账单扣费名称/合同费用名称 [+ /ACT费用投入小类/月份/产线/活动单号]
            String base = joinBySlashNonBlank(costCategoryTxt, item.getDeductionName(), item.getContractTermsType());
            return base + actSuffix;
        }
        if (dt == StacBillFeeDeductionTypeEnum.NON_CONTRACT_FEE) {
            // 非合同费用：费用类型/账单扣费名称 [+ /ACT费用投入小类/月份/产线/活动单号]
            String base = joinBySlashNonBlank(costCategoryTxt, item.getDeductionName());
            return base + actSuffix;
        }
        // 其他扣款类型：取扣款类型描述
        return dt != null ? dt.getDesc() : deductionType;
    }

    /**
     * 构造外部合同号 XREF3 = 合同条款编号 + "&" + 合同条款附加编号。
     */
    private String buildDocChangeXref3(StacFormBillFeeItem item) {
        String id = item.getContractTermsId();
        String sub = item.getContractTermsSubId();
        if (StringUtils.isBlank(id) && StringUtils.isBlank(sub)) {
            return "";
        }
        return (id == null ? "" : id) + "&" + (sub == null ? "" : sub);
    }

    /**
     * 按 "/" 拼接给定字段，自动过滤空值。
     */
    private String joinBySlashNonBlank(String... parts) {
        return Arrays.stream(parts).filter(StringUtils::isNotBlank).collect(Collectors.joining("/"));
    }

    /**
     * 构造修改会计凭证接口行项目 DTO。INTID 取凭证号 BELNR，BUZEI 前导 3 位。
     */
    private StacBillFeeDocumentChangeItemDTO buildDocChangeItem(String belnr, String gjahr, String buzei,
                                                                String bukrs, String sgtxt, String zuonr, String xref3) {
        StacBillFeeDocumentChangeItemDTO dto = new StacBillFeeDocumentChangeItemDTO();
        dto.setIntid(belnr);
        dto.setBukrs(bukrs);
        dto.setBelnr(belnr);
        dto.setGjahr(gjahr);
        dto.setBuzei(StringUtils.leftPad(buzei, 3));
        dto.setSgtxt(sgtxt);
        dto.setZuonr(zuonr);
        dto.setXref3(xref3);
        return dto;
    }

    /**
     * 收集费用行的有效凭证（belnr 已回写）
     * <p>若存在拆分原始行（splitOriginalId != null），合并其凭证（去重同一 belnr+buzeiDb+gjahr）</p>
     *
     * @param feeItemId      费用行 id
     * @param splitOriginalId 拆分原始行 id，为空表示非拆分行
     * @param voucherMap     feeItemId -> 凭证列表 的映射
     * @return 去重后的有效凭证列表
     */
    private List<StacFormBillFeeVoucher> collectValidVouchers(Long feeItemId, Long splitOriginalId,
                                                              Map<Long, List<StacFormBillFeeVoucher>> voucherMap) {
        // 收集当前行 + 拆分原始行的所有凭证，用 key（belnr+buzeiDb+gjahr）去重
        Map<String, StacFormBillFeeVoucher> resultMap = new LinkedHashMap<>();
        // 先加入拆分原始行凭证（若存在）
        if (splitOriginalId != null) {
            List<StacFormBillFeeVoucher> originVouchers = voucherMap.get(splitOriginalId);
            if (CollUtil.isNotEmpty(originVouchers)) {
                for (StacFormBillFeeVoucher v : originVouchers) {
                    resultMap.putIfAbsent(v.getBelnr() + "#" + v.getBuzeiDb() + "#" + v.getGjahr(), v);
                }
            }
        }
        // 再加入当前行凭证
        List<StacFormBillFeeVoucher> curVouchers = voucherMap.get(feeItemId);
        if (CollUtil.isNotEmpty(curVouchers)) {
            for (StacFormBillFeeVoucher v : curVouchers) {
                resultMap.putIfAbsent(v.getBelnr() + "#" + v.getBuzeiDb() + "#" + v.getGjahr(), v);
            }
        }
        return new ArrayList<>(resultMap.values());
    }

    private void handleFinalAcct(CommCcpHead head, StacBillFeeVoucherTypeEnum voucherType) {
        /*
         * 最终记账，记账范围：所有的拆分原始数据
         */
        String businessId = head.getBusinessId();
        // 查询非拆分原始行，按行项目序号正序排序，保证数据顺序一致性
        LambdaQueryWrapper<StacFormBillFeeItem> qw = new LambdaQueryWrapper<StacFormBillFeeItem>()
                .eq(StacFormBillFeeItem::getBusinessId, businessId)
                .eq(StacFormBillFeeItem::getHasSplit, 0)
                .orderByAsc(StacFormBillFeeItem::getItemIndex);

        // 定义预提条件的构造器
        Consumer<LambdaQueryWrapper<StacFormBillFeeItem>> provisionCondition = w -> w
                // --- 第一组：非合同费用 且 直销费用 ---
                .and(inner -> inner
                        .eq(StacFormBillFeeItem::getDeductionType, StacBillFeeDeductionTypeEnum.NON_CONTRACT_FEE.getCode())
                        .eq(StacFormBillFeeItem::getCostSubtype, StacBillFeeCostCategoryEnum.DIRECT_SALES_FEE.getCode())
                )
                .or()
                // --- 第二组：合同费用 且 合约内 且 直销 ---
                .and(inner -> inner
                        .eq(StacFormBillFeeItem::getDeductionType, StacBillFeeDeductionTypeEnum.CONTRACT_FEE.getCode())
                        .eq(StacFormBillFeeItem::getCostSubtype, StacBillFeeCostCategoryEnum.DIRECT_SALES_FEE.getCode())
                        .eq(StacFormBillFeeItem::getContractTermsSimplify, "01")
                );

        // 定义过渡条件的构造器
        Consumer<LambdaQueryWrapper<StacFormBillFeeItem>> transitionCondition = w ->
                w.eq(StacFormBillFeeItem::getDeductionType, StacBillFeeDeductionTypeEnum.RETURN_RED_INVOICE.getCode());
        // 是否预提过度场景
        int isYtgd = 0;
        switch (voucherType) {
            case PROVISION:
                // 预提记账：扣款类型为非合同费用，且费用类型为直销费用或扣款类型为合同费用，费用分类为合约内费用，且合同条款费用类型为直销费用
                isYtgd = 1;
                qw.and(provisionCondition);
                break;
            case TRANSITION:
                // 过度记账：扣款类型为退货红字
                isYtgd = 1;
                qw.and(transitionCondition);
                break;
            case REDO:
                // 重新记账时【核心】排除掉属于 PROVISION 和 TRANSITION 的数据
                qw.not(w -> w.and(provisionCondition).or().and(transitionCondition));
                break;
            default:
                break;
        }

        List<StacFormBillFeeItem> itemData = stacFormBillFeeItemService.list(qw);
        switch (voucherType) {
            case PROVISION:
                // 预提记账时，如果数据为空，默认触发下一个：反向记账
                if (CollUtil.isEmpty(itemData)) {
                    log.info("单据：{}预提记账数据为空，进入过度记账处理", businessId);
                    handleFinalAcct(head, StacBillFeeVoucherTypeEnum.TRANSITION);
                }
                break;
            case TRANSITION:
                // 过度记账时，如果数据为空，默认触发下一个：重新记账
                if (CollUtil.isEmpty(itemData)) {
                    log.info("单据：{}过度记账数据为空，进入重新记账", businessId);
                    handleFinalAcct(head, StacBillFeeVoucherTypeEnum.REDO);
                }
                break;
            case REDO:
                // 排除预提和过度记账的单据：
                if (CollUtil.isEmpty(itemData)) {
                    // 重新记账时，如果数据为空，默认触发清账
                    log.info("单据：{}重新记账数据为空，进入清账", businessId);
                    // 触发清账
                    handleFinalClear(head, StacBillFeeVoucherTypeEnum.ERROR_TEMPORARY_DEDUCTION);
                }
                break;
            default:
                break;
        }
        if (CollUtil.isEmpty(itemData)) {
            // 此处不能抛出异常
            log.info("handleFinalAcct 单号：{}没有查询到待处理费用数据", businessId);
            return;
        }

        // 使用通用分批记账方法处理
        String uuidPrefix = businessId + "_" + voucherType.name();
        processBatchAccounting(businessId, uuidPrefix, head, itemData, voucherType, isYtgd);
    }

    @Override
    public void exportItems(HttpServletResponse response, String businessId, String dataType, StacFormBillFeeItemExportDto body) {
        List<StacFormBillFeeItem> itemList = body.getData();
        if (CollUtil.isEmpty(itemList)) {
            itemList = queryItems(businessId, dataType, body.getFilter());
        }

        EasyExcelUtil<StacFormBillFeeItem> excelUtil = new EasyExcelUtil<>(StacFormBillFeeItem.class);
        excelUtil.exportEasyExcelWithHeaders(response, itemList, body.getColumns(), "账扣费用行项目数据-" + businessId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createDraft(StacBillFeeDto data) {
        handleCreateData(data);
        CommCcpHead commCcpHead = data.getCommCcpHead();
        // 执行入库
        // 发起流程时，会保存公共表头数据，所以不需要再额外保存
        StacFormBillFeeHead stacFormBillFeeHead = new StacFormBillFeeHead();
        BeanUtils.copyProperties(commCcpHead, stacFormBillFeeHead);
        stacFormBillFeeHead.setTotalAmount(data.getItems().stream()
                .map(StacFormBillFeeItem::getDeductionAmount)
                .filter(Objects::nonNull)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add));
        commCcpHeadService.save(commCcpHead);
        stacFormBillFeeHeadService.save(stacFormBillFeeHead);
        stacFormBillFeeItemService.saveBatch(data.getItems(), 100);
        return commCcpHead.getBusinessId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteItems(List<StacFormBillFeeItem> itemList) {
        // 注意，只允许删除拆分行
        if (CollUtil.isEmpty(itemList)) {
            throw new ServiceException("删除账扣费用数据失败：待删除数据为空");
        }

        if (itemList.stream().anyMatch(item -> item.getSplitOriginalIndex() == null)) {
            throw new ServiceException("删除账扣费用数据失败：只允许删除拆分行");
        }
        String businessId = itemList.getFirst().getBusinessId();
        List<Long> idList = itemList.stream()
                .map(StacFormBillFeeItem::getId)
                .filter(Objects::nonNull)
                .toList();
        // 校验是否有未删除未作废的报销单
        List<DiffFormBillReimbRelation> reimbRelationList = reimbRelationService.list(new LambdaQueryWrapper<DiffFormBillReimbRelation>()
                .eq(DiffFormBillReimbRelation::getBillBusinessId, businessId)
                .and(queryWrapper -> ListUtil.partition(idList, 300)
                        .forEach(subList -> queryWrapper.or().in(DiffFormBillReimbRelation::getBillItemId, subList)))
                .ne(DiffFormBillReimbRelation::getReimbProcType, "作废"));

        if (CollUtil.isNotEmpty(reimbRelationList)) {
            List<Long> feeIdList = reimbRelationList.stream()
                    .map(DiffFormBillReimbRelation::getBillItemId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();
            List<BigDecimal> errorItemIndexList = itemList.stream()
                    .filter(item -> feeIdList.contains(item.getId()))
                    .map(StacFormBillFeeItem::getItemIndex)
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();
            throw new ServiceException(MessageFormat.format("序号：{0}有未删除和未作废的报销单，不允许删除！", errorItemIndexList));
        }

        List<BigDecimal> itemIndexList = itemList.stream()
                .map(StacFormBillFeeItem::getItemIndex)
                .filter(Objects::nonNull)
                .toList();
        ListUtil.partition(idList, 1000)
                .forEach(stacFormBillFeeItemService::removeByIds);
        // 删除关联的：对账批次数据
        relatedBatchService.remove(new LambdaQueryWrapper<StacFormBillFeeRelatedBatch>()
                .eq(StacFormBillFeeRelatedBatch::getBusinessId, businessId)
                .and(queryWrapper -> ListUtil.partition(itemIndexList, 300)
                        .forEach(subList -> queryWrapper.or().in(StacFormBillFeeRelatedBatch::getItemIndex, subList))));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateItems(List<StacFormBillFeeItem> itemList) {
        if (CollUtil.isEmpty(itemList)) {
            throw new ServiceException("新增或更新账扣费用数据失败：待处理数据为空");
        }
        if (itemList.stream().anyMatch(item -> item.getItemIndex() == null)) {
            throw new ServiceException("新增或更新账扣费用数据失败：待处理数据有行序号为空");
        }
        if (itemList.stream().anyMatch(item -> StringUtils.isEmpty(item.getBusinessId()))) {
            throw new ServiceException("新增或更新账扣费用数据失败：待处理数据有业务单号为空");
        }

        String businessId = itemList.getFirst().getBusinessId();
        // 赋値费用类型（saveOrUpdateItems 场景，从 item 自身的 actProcType/actExpenseType 字段取值）
        itemList.forEach(item -> item.setCostCategory(resolveCostCategory(item, item.getActProcType(), item.getActExpenseType())));
        // 处理拆分原始行ID，如果为空需要查询并赋值
        List<BigDecimal> splitOriginalIndexList = itemList.stream()
                .filter(item -> item.getSplitOriginalIndex() != null && item.getSplitOriginalId() == null)
                .map(StacFormBillFeeItem::getSplitOriginalIndex)
                .distinct()
                .toList();
        if (CollUtil.isNotEmpty(splitOriginalIndexList)) {
            Map<BigDecimal, Long> splitOriginalIdMap = stacFormBillFeeItemService.list(new LambdaQueryWrapper<StacFormBillFeeItem>()
                            .eq(StacFormBillFeeItem::getBusinessId, businessId)
                            .in(StacFormBillFeeItem::getItemIndex, splitOriginalIndexList))
                    .stream()
                    .collect(Collectors.toMap(StacFormBillFeeItem::getItemIndex, StacFormBillFeeItem::getId, (v1, v2) -> v1));
            itemList.forEach(item -> {
                if (item.getSplitOriginalIndex() != null && item.getSplitOriginalId() == null) {
                    item.setSplitOriginalId(splitOriginalIdMap.get(item.getSplitOriginalIndex()));
                }
            });
        }
        // 赋值三个凭证标识：是否生成调整凭证 / 是否预提凭证 / 是否过度凭证
        itemList.forEach(this::assignVoucherFlags);
        stacFormBillFeeItemService.saveOrUpdateBatch(itemList, 100);
        
        // 如果活动单为空，清空活动单数据：过滤活动单为空的行，然后根据id删除活动单
        List<Long> emptyActItemIds = itemList.stream()
                .filter(item -> StringUtils.isEmpty(item.getActNo()))
                .map(StacFormBillFeeItem::getId)
                .filter(Objects::nonNull)
                .toList();
        if (CollUtil.isNotEmpty(emptyActItemIds)) {
            ListUtil.partition(emptyActItemIds, 1000).forEach(subIds ->
                    stacFormBillFeeActService.remove(new LambdaQueryWrapper<StacFormBillFeeAct>()
                            .in(StacFormBillFeeAct::getFeeItemId, subIds)));
        }

        List<StacFormBillFeeItem> handleMappingData = itemList.stream()
                .filter(item -> item.getMappingFlag() != null && item.getMappingFlag() == 1)
                .toList();
        if (CollUtil.isNotEmpty(handleMappingData)) {
            // 是否建立映射选择”是“，可将账单扣费名称与合同费用名称或费用投入小类的映射关系加入到映射表中
            CommCcpHead head = commCcpHeadService.searchHeadByBusinessId(businessId);
            String vkorg = head.getSalesOrg();
            String kdgrp = head.getSysCode();
            // 获取现有映射的键集合
            Set<String> existingKeys = feeMappingService.list().stream()
                    .map(CfgDiscountFeeMapping::toKeyString)
                    .collect(Collectors.toSet());
            // 创建需要新增的映射列表
            // 账扣费用没有厂编  mapping.setCscode(item.getCscode());
            List<CfgDiscountFeeMapping> mappingsToAdd = handleMappingData.stream()
                    .map(item -> {
                        CfgDiscountFeeMapping mapping = new CfgDiscountFeeMapping();
                        mapping.setVkorg(vkorg);
                        mapping.setKdgrp(kdgrp);
                        mapping.setDeductionMethod(DiscountConstant.DEDUCTION_METHOD_PZ);
                        mapping.setExpenseName(item.getDeductionName());
                        mapping.setContractTermsType(item.getContractTermsType());
                        mapping.setInvestSubCategory(item.getCostSubtype());
                        return mapping;
                    })
                    .filter(mapping -> !existingKeys.contains(mapping.toKeyString()))
                    .distinct()
                    .toList();

            // 批量保存新映射
            if (CollUtil.isNotEmpty(mappingsToAdd)) {
                feeMappingService.saveOrUpdateBatch(mappingsToAdd);
            }
        }
    }

    @Override
    public List<ContractTermDetailDTO> queryContractTerm(ContractTermFilterVO filter) {
        /*
            ①有合同费用区间的，自动带出合同费用区间并且根据销售组织+系统查询扣款方式为票扣的合同条款，仅展示合同生效日期和结束时间与合同费用区间有交集的合同条款
            优先展示合同生效日期≤合同费用区间开始日期和结束时间≥合同费用区间结束日期的合同条款，存在多个条款时日期最新的排在最前
            其次为日期有交集的合同条款，存在多个条款时日期最新的排在最前
            ②无合同费用区间的，必须先选择合同费用区间，以日历弹框形式选择（将弹框中选择的合同费用区间带到界面相应字段中），根据销售组织+系统查询扣款方式为票扣的合同条款，仅展示合同生效日期和结束时间与合同费用区间有交集的合同条款，逻辑同上
            输入厂编后，可根据厂编精确查询合同条款
        */
        // 查询条件必须有：扣费区间，销售组织，系统
        if (StringUtils.isEmpty(filter.getVkorg())) {
            throw new ServiceException("销售组织不能为空");
        }
        if (StringUtils.isEmpty(filter.getSys())) {
            throw new ServiceException("系统不能为空");
        }
        List<String> dateList = filter.getDateList();
        if (CollUtil.isEmpty(dateList) || dateList.size() != 2) {
            throw new ServiceException("费用区间不能为空且必须有起止日期");
        }
        //扣款方式：账扣
        filter.setDeductType(DiscountConstant.DEDUCTION_TYPE_ACCT);

        List<ContractTermDetailDTO> contractTermList = fssc2Service.queryContractTermDetail(filter);
        if (CollUtil.isEmpty(contractTermList)) {
            return Collections.emptyList();
        }

        // 提取合同费用区间
        Date feeStartDate = DateUtil.parseDate(dateList.get(0));
        Date feeEndDate = DateUtil.parseDate(dateList.get(1));

        // 定义排序比较器：优先完全覆盖的排前面，其次按日期最新排序
        Comparator<ContractTermDetailDTO> comparator = (term1, term2) -> {
            boolean term1FullCover = isFullCover(term1, feeStartDate, feeEndDate);
            boolean term2FullCover = isFullCover(term2, feeStartDate, feeEndDate);

            // 完全覆盖的优先
            if (term1FullCover && !term2FullCover) {
                return -1;
            }
            if (!term1FullCover && term2FullCover) {
                return 1;
            }

            // 同为完全覆盖或同为部分覆盖时，按结束日期降序（日期最新的排最前）
            int endDateCompare = compareEndDateDesc(term1, term2);
            if (endDateCompare != 0) {
                return endDateCompare;
            }

            // 结束日期相同，按开始日期降序
            return compareStartDateDesc(term1, term2);
        };

        return contractTermList.stream()
                .sorted(comparator)
                .toList();
    }

    @Override
    public ContractTermDetailDTO showContractTermDetail(String orderId, String contractTermsId, String contractTermsSubId) {
        ContractTermFilterVO filter = new ContractTermFilterVO();
        filter.setOrderId(orderId);
        filter.setContractTermsId(contractTermsId);
        filter.setContractTermsSubId(contractTermsSubId);
        List<ContractTermDetailDTO> detailList = fssc2Service.queryContractTermDetail(filter);
        if (CollUtil.isEmpty(detailList)) {
            return null;
        }
        return detailList.getFirst();
    }

    @Override
    public List<BillDiscountApplyFormInfoDto> queryActAndCbpaData(BillDiscountApplyFormVO filterVo) {
        // 校验条件
        String salesOrg = filterVo.getSalesOrg();
        String system = filterVo.getSystem();
        String littleClassTxt = filterVo.getLittleClassTxt();

        if (StringUtils.isEmpty(salesOrg)) {
            throw new ServiceException("销售组织不能为空");
        }
        if (StringUtils.isEmpty(system)) {
            throw new ServiceException("系统不能为空");
        }
        if (StringUtils.isEmpty(littleClassTxt)) {
            throw new ServiceException("费用投入小类描述不能为空");
        }

        return fssc2Service.getBillDiscountApplyFormInfo(filterVo);
    }

    @Override
    public List<StacFeeAcrcBatchVo> queryAcctBatchData(String saleOrg, String bu, String cust) {
        /*
            销售组织+事业部+客户维度下未关联账扣明细且结算单含税总金额为负数的对账批次号
            一年内的，结算单含税总金额 = 所有的卖场数据折后含税总金额合计
         */
        StacFormBillFeeItemMapper mapper = (StacFormBillFeeItemMapper) stacFormBillFeeItemService.getBaseMapper();
        return mapper.queryAcctBatchData(saleOrg, bu, cust);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean startReductionDiffProc(String businessId, StacFeeReductionDiffDto data) {
        //触发扣费差异审批流程
        boolean rs = true;
        List<StacFeeReductionDiffItemDto> itemList = data.getItems();
        //校验行项目是否已经触发过扣费差异审批流程
        List<Long> feeItemIdList = itemList.stream()
                .map(StacFeeReductionDiffItemDto::getStacFeeItemId)
                .distinct().toList();
        List<StacFormBillFeeItem> feeItemList = stacFormBillFeeItemService.list(new LambdaQueryWrapper<>(StacFormBillFeeItem.class)
                .eq(StacFormBillFeeItem::getBusinessId, businessId)
                .and(wrapper -> ListUtil.partition(feeItemIdList, 100)
                        .forEach(subList -> wrapper.or().in(StacFormBillFeeItem::getId, subList)))
        );
        List<String> busIdList = feeItemList.stream().map(StacFormBillFeeItem::getRelatedReductionNo)
                .filter(StringUtils::isNotEmpty).toList();
        if (CollUtil.isNotEmpty(busIdList)) {
            Map<String, String> procMap = BatchFormUtils.getProcStatus(busIdList);
            if (CollUtil.isNotEmpty(procMap)) {
                // 1. 过滤出值不是 "1" 或 "3" 的单据
                List<String> invalidKeys = procMap.entrySet().stream()
                        .filter(entry -> !ProcessConstants.Status.COMPLETED.getState().equals(entry.getValue())
                                && !ProcessConstants.Status.CANCELED.getState().equals(entry.getValue()))
                        .map(Map.Entry::getKey)
                        .toList();

                // 2. 如果存在无效条目则抛出异常
                if (CollUtil.isNotEmpty(invalidKeys)) {
                    throw new ServiceException(MessageFormat.format("单据号{0}未审批完成!", invalidKeys));
                }
            }
        }

        CommCcpHead commCcpHead = commCcpHeadService.searchHeadByBusinessId(businessId);

        StacFormBillFeeHead stacFeebusHead = stacFormBillFeeHeadService.searchByBusinessId(businessId);
        // 查询当前单据中 relatedReductionNo 有值的非当前处理行（用于计算 totalBuckleAmount）
        List<StacFormBillFeeItem> otherRelatedItems = stacFormBillFeeItemService.list(
                new LambdaQueryWrapper<>(StacFormBillFeeItem.class)
                        .eq(StacFormBillFeeItem::getBusinessId, businessId)
                        .isNotNull(StacFormBillFeeItem::getRelatedReductionNo)
                        .ne(StacFormBillFeeItem::getRelatedReductionNo, "")
                        .and(wrapper -> ListUtil.partition(feeItemIdList, 100)
                                .forEach(subList -> wrapper.and(w -> w.notIn(StacFormBillFeeItem::getId, subList))))
        );
        //转换数据
        DiffFormReductionVO formVo = convertToDiffReductionFormVo(commCcpHead, stacFeebusHead, itemList, data.getRemark(), otherRelatedItems);
        if (ObjectUtil.isEmpty(formVo)) {
            throw new ServiceException("扣费差异审批流程表单信息为空！");
        }
        CommFormSaveRespDto result = diffFormReductionService.submitFormStacFee(formVo);
        if (ObjectUtil.isNotEmpty(result) && StringUtils.isNotEmpty(result.getBusinessId())) {
            feeItemList.forEach(item -> item.setRelatedReductionNo(result.getBusinessId()));
            stacFormBillFeeItemService.update(new LambdaUpdateWrapper<>(StacFormBillFeeItem.class)
                    .set(StacFormBillFeeItem::getRelatedReductionNo, result.getBusinessId())
                    .and(wrapper -> ListUtil.partition(feeItemIdList, 100)
                            .forEach(subList -> wrapper.or().in(StacFormBillFeeItem::getId, subList)))
            );
            return rs;
        } else {
            throw new ServiceException("扣费差异审批流程提交失败！");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String saveReimburse(String businessId, ReimburseDataVO data) {
        // 校验：注意E18场景没有活动单
        CommCcpHead commCcpHead = commCcpHeadService.searchHeadByBusinessId(businessId);
        if (commCcpHead == null) {
            throw new ServiceException(MessageFormat.format("未找到单据号：{0}的公共表头数据", businessId));
        }

        List<StacFormBillFeeItem> stacBillFeeItems = data.getStacBillFeeItems();
        if (CollUtil.isEmpty(stacBillFeeItems)) {
            throw new ServiceException("费用数据不能为空！");
        }

        // 校验是否有拆分原始行
        if (stacBillFeeItems.stream().anyMatch(item -> item.getHasSplit() == 1)) {
            throw new ServiceException("费用数据有拆分原始行！");
        }

        // 校验是否E18：扣款类型为合同费用且关联的合同条款扣费方式为合约内费用时，自动带出E18报销单
        boolean isE8 = stacBillFeeItems.stream()
                .allMatch(item -> StringUtils.equals(DiscountConstant.SIMPLIFY_CONTRACTUAL_COSTS, item.getContractTermsCostType()));
        // 保存报销关系用
        String actNo = "";
        if (!isE8) {
            // 非E18时，校验活动单
            // 校验是否都有活动单，且是同一个活动单
            List<BigDecimal> noneActNoList = stacBillFeeItems.stream()
                    .filter(o -> StringUtils.isEmpty(o.getActNo()))
                    .map(StacFormBillFeeItem::getItemIndex)
                    .toList();
            if (CollUtil.isNotEmpty(noneActNoList)) {
                throw new ServiceException(MessageFormat.format("序号：{0}没有选择活动单！", noneActNoList));
            }
            // 经前置校验，所有 item 均有 actNo，无需再过滤空值
            List<String> applyNoList = stacBillFeeItems.stream()
                    .map(StacFormBillFeeItem::getActNo)
                    .distinct().toList();
            if (applyNoList.size() > 1) {
                throw new ServiceException("一次报销只能选择同一个活动单的费用数据！");
            }
            // 活动单数据需要实时查询：账扣是先选活动单的，如果查不到说明活动单已经关闭了
            actNo = applyNoList.getFirst();
            BillDiscountApplyFormVO actfilter = new BillDiscountApplyFormVO();
            actfilter.setApplyNo(actNo);
            actfilter.setSalesOrg(commCcpHead.getSalesOrg());
            actfilter.setBu(commCcpHead.getBu());
            actfilter.setSystem(commCcpHead.getSysCode());
            actfilter.setLittleClassTxt(stacBillFeeItems.getFirst().getCostSubtypeTxt());
            List<BillDiscountApplyFormInfoDto> actData = queryActAndCbpaData(actfilter);
            if (CollUtil.isEmpty(actData)) {
                throw new ServiceException(MessageFormat.format("未查询到活动单：{0}数据，请确认活动单是否可用", actNo));
            }
            // 收集所有费用行关联的活动单明细编号
            List<String> actDetailNoList = stacBillFeeItems.stream()
                    .map(StacFormBillFeeItem::getActList)
                    .filter(CollUtil::isNotEmpty)
                    .flatMap(List::stream)
                    .map(StacFormBillFeeAct::getActDetailNo)
                    .toList();
            List<BillDiscountApplyFormInfoDto> handleActData = actData.stream()
                    .filter(o -> actDetailNoList.contains(o.getApplyDetailNo()))
                    .toList();
            if (CollUtil.isEmpty(handleActData)) {
                throw new ServiceException(MessageFormat.format("未查询到活动单明细：{0}数据，请确认活动单是否可用", actDetailNoList));
            }
            data.setActData(handleActData);
        }

        // 获取 procType：从 actData 中取第一条记录的流程类型（E02/E07/E11/E17），用于保存报销关系
        List<BillDiscountApplyFormInfoDto> actData = data.getActData();
        String procType = handlePayProcType(commCcpHead, actData.getFirst().getProcType());
        Fssc2ReturnMessage result = fssc2Service.createMarketingReimbForm(convertReimburseData(commCcpHead, isE8, data));
        if (ObjectUtil.isNotEmpty(result) && CommonConstants.SUCCESS.equals(result.getResult())) {
            String reimburseBizId = result.getBusinessId();
            // 保存关联报销关系
            saveReimbProcInfo(reimburseBizId, procType, actNo, actData, stacBillFeeItems);
            // 生成报销单草稿成功：自动赋值处理方式=费用报销，是否手工关联报销单=否(0)
            stacBillFeeItems.forEach(item -> {
                // 先赋值 isManualRelateReimb，再调用 resolveHandMethod（内部会一起 updateById）
                item.setIsManualRelateReimb(0);
                resolveHandMethod(item, StacBillFeeHandMethodSetTypeEnum.REIMBURSE);
            });
            // 获取草稿地址
            return fssc2FlowService.getReimbUrl(reimburseBizId, AcrcConstant.URL_TYPE_TODO);
        } else {
            if (ObjectUtil.isNotEmpty(result)) {
                throw new ServiceException(result.getResultTxt());
            } else {
                throw new ServiceException("生成报销草稿失败！");
            }
        }
    }

    @Override
    public void checkRelateReimburse(String businessId, StacFormBillFeeItem checkItem) {
        /*
            仅能勾选一行费用明细进行关联，否则报销：请按行关联报销单
            1.1、是否错扣=错扣且扣费金额/拆分金额为负时，错扣审批需审批完成，否则报销
            1.2、若处理方式=结算单返还，报销：序号X处理方式不为费用报销，不可手工关联报销单
            1.3、处理方式=费用报销且是否手工关联报销单=否(0)，报销：需点击[报销]按鈕进行报销
            1.4、是否错扣=非错扣的行，费用投入小类必须有值
            1.5、校验通过后，跳出可选报销单的清单
         */
        String deductionType = checkItem.getDeductionType();
        BigDecimal payAmount = checkItem.getSplitAmount() != null ? checkItem.getSplitAmount() : checkItem.getDeductionAmount();
    
        // 1.1 是否错扣=错扣且金额为负，需审批完成
        if (StringUtils.equals(deductionType, StacBillFeeDeductionTypeEnum.ERROR_DEDUCTION.getCode())
                && payAmount != null && payAmount.signum() < 0) {
            String relatedReductionNo = checkItem.getRelatedReductionNo();
            if (StringUtils.isEmpty(relatedReductionNo)) {
                throw new ServiceException(MessageFormat.format(
                        "序号：{0}扣费差异审批未完成，不可报销！", checkItem.getItemIndex()));
            }
            List<FlowInstance> flowInstanceList = acrcMdmService.queryProcStatusMap(List.of(relatedReductionNo));
            boolean approved = CollUtil.isNotEmpty(flowInstanceList)
                    && flowInstanceList.stream()
                    .anyMatch(fi -> ProcessConstants.Status.COMPLETED.getState().equals(fi.getStatus()));
            if (!approved) {
                throw new ServiceException(MessageFormat.format(
                        "序号：{0}扣费差异审批未完成，不可报销！", checkItem.getItemIndex()));
            }
        }
    
        // 1.2 若处理方式=结算单返还，不可手工关联报销单
        String handMethod = checkItem.getHandMethod();
        if (StringUtils.equals(handMethod, StacBillFeeHandMethodEnum.SETTLEMENT_RETURN.getCode())) {
            throw new ServiceException(MessageFormat.format("序号：{0}处理方式不为费用报销，不可手工关联报销单！", checkItem.getItemIndex()));
        }
    
        // 1.3 处理方式=费用报销且是否手工关联报销单=否(0)，报销：需点击[报销]按鈕进行报销
        if (StringUtils.equals(handMethod, StacBillFeeHandMethodEnum.FEE_PAY.getCode())
                && Integer.valueOf(0).equals(checkItem.getIsManualRelateReimb())) {
            throw new ServiceException(MessageFormat.format(
                    "序号：{0}，需点击[报销]按鈕进行报销！", checkItem.getItemIndex()));
        }
    
        // 1.4 是否错扣=非错扣的行，费用投入小类必须有值
        if (!StringUtils.equals(deductionType, StacBillFeeDeductionTypeEnum.ERROR_DEDUCTION.getCode())
                && StringUtils.isEmpty(checkItem.getCostSubtype())) {
            throw new ServiceException(MessageFormat.format("序号：{0}未选择费用投入小类！", checkItem.getItemIndex()));
        }
    }

    @Override
    public List<EpmReimburseVo> queryEpmRelateReimburseList(String businessId, StacFormBillFeeItem item) {
        // 先执行校验，校验不通过时直接抛异常
        checkRelateReimburse(businessId, item);

        // 获取业务表头信息（公司编码）
        CommCcpHead commCcpHead = commCcpHeadService.searchHeadByBusinessId(businessId);
        if (ObjectUtil.isEmpty(commCcpHead)) {
            throw new ServiceException("未查询到业务表头数据，businessId=" + businessId);
        }

        // 构建查询EPM可关联报销单的入参
        // 凭证号、凭证行项目号、财年取自账扣费用行的账扣凭证信息（belnrJz/buzeiJz/gjahrJz）
        String voucherNo = item.getBelnrJz();
        String voucherItemNo = item.getBuzeiJz();
        String voucherYear = item.getGjahrJz();

        if (StringUtils.isAnyEmpty(voucherNo, voucherItemNo, voucherYear)) {
            log.warn("queryEpmReimburseList 账扣凭证信息不完整，businessId={}，itemId={}，belnrJz={}，buzeiJz={}，gjahrJz={}",
                    businessId, item.getId(), voucherNo, voucherItemNo, voucherYear);
            return Collections.emptyList();
        }

        EpmAccountDeductionFormFilterVO filter = EpmAccountDeductionFormFilterVO.builder()
                .sourceSystem(AcrcMuleRequestUriConstant.SOURCE_SYS_ID_CCP)
                .companyCode(commCcpHead.getBukrs())
                .voucherNo(voucherNo)
                .voucherItemNo(voucherItemNo)
                .voucherYear(voucherYear)
                .build();

        // 调用EPM接口查询可关联报销单
        List<EpmAccountDeductionFormDTO> epmFormList = fssc2Service.getAccountDeductionForm(filter);
        if (CollUtil.isEmpty(epmFormList)) {
            return Collections.emptyList();
        }

        // 查询已关联的报销单，用于标记 isRelated
        List<DiffFormBillReimbRelation> relatedList = reimbRelationService.list(
                new LambdaQueryWrapper<DiffFormBillReimbRelation>()
                        .eq(DiffFormBillReimbRelation::getBillItemId, item.getId())
                        .eq(DiffFormBillReimbRelation::getDeleteFlag, 0));
        Set<String> relatedReimbBizIds = relatedList.stream()
                .map(DiffFormBillReimbRelation::getReimbBusinessId)
                .collect(Collectors.toSet());

        // 转换为 EpmReimburseVo
        return epmFormList.stream()
                .map(form -> convertToEpmReimburseVo(form, relatedReimbBizIds, relatedList))
                .toList();
    }

    /**
     * @Description 将EPM可关联报销单DTO转换为前端展示VO
     * @param form EPM报销单DTO
     * @param relatedReimbBizIds 已关联的报销单ID集合（用于标记isRelated）
     * @param relatedList 已关联记录列表（用于计算已关联金额）
     * @return cn.wilmar.acrc.domain.vo.EpmReimburseVo
     */
    private EpmReimburseVo convertToEpmReimburseVo(EpmAccountDeductionFormDTO form,
                                                   Set<String> relatedReimbBizIds,
                                                   List<DiffFormBillReimbRelation> relatedList) {
        EpmReimburseVo vo = new EpmReimburseVo();
        vo.setReimbBusinessId(form.getBusinessId());
        vo.setPaymentMethod(form.getPaymentMethod());
        vo.setPaymentMethodTxt(form.getPaymentMethodTxt());
        vo.setApplyNo(form.getApplyNo());
        vo.setRelated(relatedReimbBizIds.contains(form.getBusinessId()));
        List<EpmAccountDeductionFormDTO.MeFeeDetail> meFeeDetail = form.getMeFeeDetail();
        vo.setMeFeeList(meFeeDetail);
        if (CollUtil.isNotEmpty(meFeeDetail) && meFeeDetail.size() == 1) {
            EpmAccountDeductionFormDTO.MeFeeDetail first = meFeeDetail.getFirst();
            vo.setApplyDetailNo(first.getApplyDetailNo());
            vo.setProjGroupTxt(first.getProjGroupTxt());
            vo.setPrdLine(first.getPrdLine());
            vo.setPrdLineCode(first.getPrdLineCode());
            vo.setPrdLineTxt(first.getPrdLineTxt());
            vo.setLittleClass(first.getLittleClass());
            vo.setLittleClassTxt(first.getLittleClassTxt());
            vo.setMonth(first.getMonth());
        }

        // 账扣凭证信息转换
        List<EpmAccountDeductionFormDTO.MeOutstandDetail> outstandDetails = form.getMeOutstandDetail();
        if (CollUtil.isNotEmpty(outstandDetails)) {
            List<Fssc2StacDeductionVoucher> voucherList = outstandDetails.stream()
                    .map(detail -> {
                        Fssc2StacDeductionVoucher voucher = new Fssc2StacDeductionVoucher();
                        voucher.setCompanyCode(detail.getCompanyCode());
                        voucher.setVoucherNo(detail.getVoucherNo());
                        voucher.setVoucherItemNo(detail.getVoucherItemNo());
                        voucher.setVoucherYear(detail.getVoucherYear());
                        voucher.setVerAmount(detail.getVerAmount());
                        return voucher;
                    })
                    .toList();
            vo.setMeOutstandDetail(voucherList);

            // 汇总本次核销金额作为报销金额
            BigDecimal totalVerAmount = outstandDetails.stream()
                    .map(EpmAccountDeductionFormDTO.MeOutstandDetail::getVerAmount)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            vo.setAmount(totalVerAmount);

            // 计算剩余可用金额：amount - 当前报销单已被关联的金额合计
            // 查询 diff_form_bill_reimb_relation 中与本报销单关联且未删除的记录，汇总 reimb_amount
            BigDecimal occupiedAmount = relatedList.stream()
                    .filter(r -> form.getBusinessId().equals(r.getReimbBusinessId())
                            && r.getDeleteFlag() == 0
                            && r.getReimbAmount() != null)
                    .map(DiffFormBillReimbRelation::getReimbAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            vo.setAvailableAmount(totalVerAmount.subtract(occupiedAmount));
        }

        return vo;
    }

    @Override
    public Boolean checkTempDeduction(String businessId) {
        // 本节点只查询和检查：扣款类型为：暂扣款 和 押金/保证金的数据
        // 校验非拆分原始行的：押金/保证金数据是否有附件，且附件数量不能为0
        List<StacFormBillFeeItem> checkData = stacFormBillFeeItemService.list(new LambdaQueryWrapper<>(StacFormBillFeeItem.class)
                .select(StacFormBillFeeItem::getItemIndex)
                .eq(StacFormBillFeeItem::getBusinessId, businessId)
                .eq(StacFormBillFeeItem::getDeductionType, StacBillFeeDeductionTypeEnum.DEPOSIT.getCode())
                .eq(StacFormBillFeeItem::getHasSplit, 0)
                .lt(StacFormBillFeeItem::getAttachmentNum, 1));
        if (CollUtil.isNotEmpty(checkData)) {
            throw new ServiceException(
                    MessageFormat.format("序号：{0}扣款类型为押金/保证金，必须上收款单据扫描件！",
                            checkData.stream()
                                    .map(StacFormBillFeeItem::getItemIndex)
                                    .toList()));
        }
        return true;
    }

    @Override
    public Boolean checkRebateLevel(String businessId) {
        // 只校验有条件返利的
        // 校验非拆分原始行的：合同费用，是否有附件，且附件数量不能为0，返利达成坎级是否有值
        List<StacFormBillFeeItem> checkData = stacFormBillFeeItemService.list(new LambdaQueryWrapper<>(StacFormBillFeeItem.class)
                .eq(StacFormBillFeeItem::getBusinessId, businessId)
                .eq(StacFormBillFeeItem::getDeductionType, StacBillFeeDeductionTypeEnum.CONTRACT_FEE.getCode())
                .eq(StacFormBillFeeItem::getHasSplit, 0)
                .eq(StacFormBillFeeItem::getContractTermsCostType, DiscountConstant.CONTRACT_COST_TYPE_01)
                .lt(StacFormBillFeeItem::getAttachmentNum, 1));
        if (CollUtil.isNotEmpty(checkData)) {
            List<BigDecimal> errorAttachList = checkData.stream().filter(item -> NumberUtil.nullToZero(item.getAttachmentNum()) == 0)
                    .map(StacFormBillFeeItem::getItemIndex)
                    .toList();
            if (CollUtil.isNotEmpty(errorAttachList)) {
                throw new ServiceException(
                        MessageFormat.format("序号：{0}为合同费用，必须上传返利达成依据！", errorAttachList));
            }
            List<BigDecimal> errorRebateLevelList = checkData.stream().filter(item -> item.getRebateTier() == null)
                    .map(StacFormBillFeeItem::getItemIndex)
                    .toList();
            if (CollUtil.isNotEmpty(errorRebateLevelList)) {
                throw new ServiceException(
                        MessageFormat.format("序号：{0}为合同费用，返利达成级数不能为空！", errorRebateLevelList));
            }
        }
        return true;
    }

    @Override
    public String confirmContractTerm(Long itemId, ContractTermDetailConfirmDTO termItem) {
        // 校验合同条款
        if (termItem == null) {
            throw new ServiceException("合同条款不能为空！");
        }

        // 赋值字段：
        // 合同条款编号
        String contractTermsId = termItem.getContractTermsId();
        // 合同内部审批单号
        String orderid = termItem.getOrderid();
        // 合同条款附加编号
        String contractTermsSubId = termItem.getContractTermsSubId();
        // 合同费用开始日期
        Date startDate = termItem.getStartDate();
        // 合同费用截止日期
        Date endDate = termItem.getEndDate();
        // 合同费用名称（合同条款内容）
        String contractTermsType = termItem.getContractTermsType();
        // 合同条款扣费方式：01-有条件返利
        String contractTermsCostType = termItem.getCostType();
        // contract_terms_simplify	合同条款费用分类：01-合约内费用 02-合约内标准
        String contractTermsSimplify = termItem.getSimplify();

        // 校验必填字段
        if (StringUtils.isEmpty(contractTermsId)) {
            throw new ServiceException("合同条款编号不能为空！");
        }
        if (StringUtils.isEmpty(orderid)) {
            throw new ServiceException("合同内部审批单号不能为空！");
        }
        if (StringUtils.isEmpty(contractTermsSubId)) {
            throw new ServiceException("合同条款附加编号不能为空！");
        }
        if (startDate == null) {
            throw new ServiceException("合同费用开始日期不能为空！");
        }
        if (endDate == null) {
            throw new ServiceException("合同费用截止日期不能为空！");
        }
        if (StringUtils.isEmpty(contractTermsType)) {
            throw new ServiceException("合同费用名称不能为空！");
        }
        if (StringUtils.isEmpty(contractTermsCostType)) {
            throw new ServiceException("合同条款扣费方式不能为空！");
        }
        if (StringUtils.isEmpty(contractTermsSimplify)) {
            throw new ServiceException("合同条款费用分类不能为空！");
        }

        // 查询
        StacFormBillFeeItem item = stacFormBillFeeItemService.getById(itemId);
        if (item == null) {
            throw new ServiceException("费用数据不存在！");
        }
        CommCcpHead commCcpHead = commCcpHeadService.searchHeadByBusinessId(item.getBusinessId());
        if (commCcpHead == null) {
            throw new ServiceException("单据表头数据不存在！");
        }
        //先删除当前行扣费记录，避免重复计算
        deductDetailService.remove(new LambdaQueryWrapper<AcrcFormContractDeductDetail>()
                .eq(AcrcFormContractDeductDetail::getBusinessId, item.getBusinessId())
                .eq(AcrcFormContractDeductDetail::getItemId, item.getId()));
        // 更新值
        item.setContractTermsId(contractTermsId);
        item.setContractOrderId(orderid);
        item.setContractTermsSubId(contractTermsSubId);
        item.setContractStartDate(startDate);
        item.setContractEndDate(endDate);
        item.setContractTermsType(contractTermsType);
        item.setContractTermsCostType(contractTermsCostType);
        item.setContractTermsSimplify(contractTermsSimplify);
        item.setCsCode(termItem.getCsCode());
        item.setCsName(termItem.getCsText());

        // contract_deductible_amount	合同费用可扣金额
        setContractTermAmount(commCcpHead, item, null);
        // 更新
        stacFormBillFeeItemService.updateById(item);
        // 处理扣费记录
        handleDeductRecords(commCcpHead);
        return "确定合同条款成功";
    }

    private void handleDeductRecords(CommCcpHead commCcpHead) {
        //删除扣费明细
        String businessId = commCcpHead.getBusinessId();
        deductDetailService.remove(new LambdaQueryWrapper<AcrcFormContractDeductDetail>()
                .eq(AcrcFormContractDeductDetail::getBusinessId, businessId));
        //保存最新的扣费记录，查询非拆分原始行的有合同条款的数据
        List<StacFormBillFeeItem> list = stacFormBillFeeItemService.list(new LambdaQueryWrapper<StacFormBillFeeItem>()
                .eq(StacFormBillFeeItem::getBusinessId, businessId)
                .eq(StacFormBillFeeItem::getHasSplit, 0)
                .isNotNull(StacFormBillFeeItem::getContractTermsId));
        if (CollUtil.isNotEmpty(list)) {
            List<AcrcFormContractDeductDetail> recordList = TicketDiscountUtils.convertToDeductRecordsByAr11(commCcpHead, list);
            if (CollUtil.isNotEmpty(recordList)) {
                if (!deductDetailService.saveOrUpdateBatch(recordList)) {
                    throw new ServiceException("保存扣费记录失败！");
                }
            }
        }
    }

    @Override
    public List<RebateAchievementDataDTO> queryContractTermLevel(StacFormBillFeeItem item) {
        // 数据校验
        if (item == null) {
            throw new ServiceException("账扣费用行项目为空！");
        }
        if (StringUtils.isEmpty(item.getContractTermsId())) {
            throw new ServiceException("合同条款编号不能为空");
        }
        String businessId = item.getBusinessId();
        CommCcpHead commCcpHead = commCcpHeadService.searchHeadByBusinessId(businessId);
        List<RebateAchievementDataDTO> list = new ArrayList<>();
        ContractTermFilterVO filter = new ContractTermFilterVO();
        filter.setVkorg(commCcpHead.getSalesOrg());
        filter.setSys(commCcpHead.getSysCode());
        filter.setDateList(CollUtil.toList(DateUtil.format(item.getContractStartDate(), "yyyy-MM-dd"),
                DateUtil.format(item.getContractEndDate(), "yyyy-MM-dd")));
        // /fssc3~service/contract/term/list
        List<ContractTermDetailDTO> contractList = fssc2Service.queryContractTermDetail(filter);
        if (CollUtil.isNotEmpty(contractList)) {
            //合同条款编号+合同条款附加编号+内部审批单号确定唯一值
            String contractTermsId = item.getContractTermsId();
            String contractTermsSubId = item.getContractTermsSubId();
            String orderId = item.getContractOrderId();
            ContractTermDetailDTO contractInfo = contractList.stream().filter(
                            o -> StringUtils.equals(item.getContractTermsId(), contractTermsId)
                                    && StringUtils.equals(o.getContractTermsSubId(), contractTermsSubId)
                                    && StringUtils.equals(o.getOrderid(), orderId))
                    .findFirst().orElse(null);
            if (contractInfo != null) {
                RebateAchievementDataDTO dto1 = new RebateAchievementDataDTO();
                dto1.setRebateTier(contractInfo.getRebateTier1());
                dto1.setRebateTierTxt(contractInfo.getCalcuRule());
                dto1.setRebateRate(contractInfo.getRebateRate1());
                list.add(dto1);
                RebateAchievementDataDTO dto2 = new RebateAchievementDataDTO();
                dto2.setRebateTier(contractInfo.getRebateTier2());
                dto2.setRebateTierTxt(contractInfo.getCalcuRule());
                dto2.setRebateRate(contractInfo.getRebateRate2());
                list.add(dto2);
                RebateAchievementDataDTO dto3 = new RebateAchievementDataDTO();
                dto3.setRebateTier(contractInfo.getRebateTier3());
                dto3.setRebateTierTxt(contractInfo.getCalcuRule());
                dto3.setRebateRate(contractInfo.getRebateRate3());
                list.add(dto3);
                RebateAchievementDataDTO dto4 = new RebateAchievementDataDTO();
                dto4.setRebateTier(contractInfo.getRebateTier4());
                dto4.setRebateTierTxt(contractInfo.getCalcuRule());
                dto4.setRebateRate(contractInfo.getRebateRate4());
                list.add(dto4);
                RebateAchievementDataDTO dto5 = new RebateAchievementDataDTO();
                dto5.setRebateTier(contractInfo.getRebateTier5());
                dto5.setRebateTierTxt(contractInfo.getCalcuRule());
                dto5.setRebateRate(contractInfo.getRebateRate5());
                list.add(dto5);
            }
        }
        return list;
    }

    @Override
    public String confirmRebateAchievement(Long itemId, RebateAchievementDataDTO data) {
        if (itemId == null) {
            throw new ServiceException("账扣费用行项目ID为空！");
        }
        if (data == null) {
            throw new ServiceException("返利达成信息数据为空！");
        }
        // 查询待处理账扣费用行项目数据
        StacFormBillFeeItem item = stacFormBillFeeItemService.getById(itemId);
        if (item == null) {
            throw new ServiceException("账扣费用行项目数据不存在！");
        }
        CommCcpHead commCcpHead = commCcpHeadService.searchHeadByBusinessId(item.getBusinessId());
        if (commCcpHead == null) {
            throw new ServiceException("单据表头信息不存在！");
        }
        // 校验是否有合同条款
        if (StringUtils.isEmpty(item.getContractTermsId())) {
            throw new ServiceException("没有合同条款信息！");
        }
        // 根据达成坎级计算：合同费用可用金额
        // 返利达成比例
        BigDecimal rebateRate = data.getRebateRate();
        if (rebateRate != null && rebateRate.compareTo(BigDecimal.ZERO) > 0) {
            setContractTermAmount(commCcpHead, item, rebateRate);
        }
        item.setRebateTier(data.getRebateTier());
        stacFormBillFeeItemService.updateById(item);
        return "确定返利达成成功";
    }

    /**
     * @Description 赋值合同条款可用金额
     * @param commCcpHead 公共表头
     * @param item 行项目数据
     * @param rebateRate 返利达成比例，系统字段计算时传null，手工确认时按选择的比例
     */
    private void setContractTermAmount(CommCcpHead commCcpHead, StacFormBillFeeItem item, BigDecimal rebateRate) {
        // 合同条款计提信息
        String vkorg = commCcpHead.getSalesOrg();
        String cust = commCcpHead.getCustomer();
        List<ContractTermItemDTO> accrueList = fssc2Service.queryContractAccrueInfo(vkorg, cust, null);
        Map<String, List<ContractTermItemDTO>> accrueMap = new HashMap<>();
        if (ObjectUtil.isNotEmpty(accrueList)) {
            accrueMap = accrueList.stream().collect(
                    Collectors.groupingBy(obj -> String.join(AcrcConstant.STR_CONNECTOR,
                            obj.getContractTermsId(),
                            obj.getContractTermsSubId(),
                            obj.getOrderid())));
        }
        // 获取扣费记录
        Map<String, BigDecimal> deductMap = TicketDiscountUtils.getStacBillFeeDeductionRecords(commCcpHead);
        // 获取合同条款数据
        ContractTermDetailDTO contractTerm = showContractTermDetail(item.getContractOrderId(), item.getContractTermsId(), item.getContractTermsSubId());
        if (contractTerm == null) {
            throw new ServiceException("未查询到合同条款信息！");
        }
        String costType = item.getContractTermsCostType();
        String itemKey = String.join(AcrcConstant.STR_CONNECTOR,
                item.getContractTermsId(),
                item.getContractTermsSubId(),
                item.getContractOrderId());
        BigDecimal deductAmt = NumberUtil.nullToZero(deductMap.get(itemKey));

        if (accrueMap.containsKey(itemKey) && CollUtil.isNotEmpty(accrueMap.get(itemKey))) {
            // 有计提时
            List<ContractTermItemDTO> handleAccrueList = accrueMap.get(itemKey);
            // 计提金额
            BigDecimal accrueAmt = handleAccrueList.stream().map(obj ->
                    NumberUtil.nullToZero(obj.getAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            // 百分比/单位金额
            BigDecimal accrueBaseAmt = handleAccrueList.stream().map(obj ->
                    0 == TicketDiscountUtils.convertPercentToBigDecimal(obj.getAmountUnits(), false).compareTo(BigDecimal.ZERO)
                            ? BigDecimal.ZERO
                            : NumberUtil.div(obj.getAmount(), TicketDiscountUtils.convertPercentToBigDecimal(obj.getAmountUnits(), false), 4)
            ).reduce(BigDecimal.ZERO, BigDecimal::add);
            // 计提比例
            BigDecimal accruePercent = NumberUtil.nullToZero(handleAccrueList.getFirst().getAccruePercent());

            // 创建梯度和对应费率的数组
            BigDecimal[] tiers = {
                    NumberUtil.nullToZero(contractTerm.getRebateTier1()),
                    NumberUtil.nullToZero(contractTerm.getRebateTier2()),
                    NumberUtil.nullToZero(contractTerm.getRebateTier3()),
                    NumberUtil.nullToZero(contractTerm.getRebateTier4()),
                    NumberUtil.nullToZero(contractTerm.getRebateTier5())
            };

            BigDecimal[] rates = {
                    NumberUtil.nullToZero(contractTerm.getRebateRate1()),
                    NumberUtil.nullToZero(contractTerm.getRebateRate2()),
                    NumberUtil.nullToZero(contractTerm.getRebateRate3()),
                    NumberUtil.nullToZero(contractTerm.getRebateRate4()),
                    NumberUtil.nullToZero(contractTerm.getRebateRate5())
            };
            if (rebateRate == null) {
                // 从最高档开始检查
                for (int i = tiers.length - 1; i >= 0; i--) {
                    if (tiers[i].compareTo(BigDecimal.ZERO) > 0 && accrueBaseAmt.compareTo(tiers[i]) >= 0) {
                        rebateRate = rates[i];
                        item.setRebateTier(tiers[i]);
                    }
                }
            }
            BigDecimal contractDeductibleAmount;
            if (DiscountConstant.CONTRACT_COST_TYPE_01.equals(costType)) {
                if (0 == accruePercent.compareTo(rebateRate)) {
                    // 若本期达成比例=计提比例，可扣金额=计提金额剩余金额
                    contractDeductibleAmount = NumberUtil.nullToZero(accrueBaseAmt).multiply(accruePercent).subtract(deductAmt);
                } else {
                    // 若本期达成比例≠计提比例，可扣金额=累计计提基数*本期达成比例-往期扣费合计
                    contractDeductibleAmount = NumberUtil.nullToZero(accrueBaseAmt).multiply(rebateRate).subtract(deductAmt);
                }
            } else {
                //非有条件返利的，可扣金额=计提金额
                contractDeductibleAmount = accrueAmt.subtract(deductAmt);
            }
            // 合同条款可用金额
            item.setContractDeductibleAmount(contractDeductibleAmount);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String confirmAct(Long itemId, List<BillDiscountApplyFormInfoDto> actItemList) {
        StacFormBillFeeItem item = stacFormBillFeeItemService.getById(itemId);
        if (item == null) {
            throw new ServiceException("账扣费用行项目数据不存在！");
        }
        String businessId = item.getBusinessId();
        BillDiscountApplyFormInfoDto first = actItemList.getFirst();
        // 赋値 ACT 单流程类型和费用类型
        item.setActNo(first.getApplyNo());
        item.setActPrdLineCode(first.getPrdLineId());
        item.setActProcType(first.getProcType());
        item.setActExpenseType(first.getExpenseType());

        // 新增字段赋值：活动单费用投入小类编码/名称、CBPA 归属项目组、ACT 月
        item.setActCostSubtype(first.getLittleClassId());
        item.setActCostSubtypeTxt(first.getLittleClassTxt());
        item.setCbpaProjectGroup(first.getDepartmentTxt());

        // 月份处理逻辑：ACT 单取活动开始日期与结束日期的月份，CBPA 单据取 yearMonth
        String monthValue;
        if (StringUtils.isNotEmpty(first.getApplyNo()) && first.getApplyNo().startsWith("ACT")) {
            // ACT 单：比较开始日期和结束日期的月份
            Date startDate = first.getApplyStartDate();
            Date endDate = first.getApplyEndDate();
            if (startDate != null && endDate != null) {
                java.time.LocalDate startLocal = java.time.Instant.ofEpochMilli(startDate.getTime())
                        .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                java.time.LocalDate endLocal = java.time.Instant.ofEpochMilli(endDate.getTime())
                        .atZone(java.time.ZoneId.systemDefault()).toLocalDate();

                int startMonth = startLocal.getMonthValue();
                int endMonth = endLocal.getMonthValue();

                if (startMonth == endMonth) {
                    // 月份相同，取任一值（格式化为两位数字）
                    monthValue = String.format("%02d", startMonth);
                } else {
                    // 月份不同，用 - 连接（如 7 月 -8 月 → "07-08"）
                    monthValue = String.format("%02d-%02d", startMonth, endMonth);
                }
            } else {
                // 日期为空时，默认不填或取当前月份（根据业务需求调整）
                monthValue = null;
            }
        } else {
            // CBPA 单据：直接取 yearMonth
            monthValue = first.getYearMonth();
        }
        item.setActMonth(monthValue);

        // 大类、中类根据 ACT 单号中的产线自动带出，如果只有一个值时，自动带出
        handleBigClassAndMidClass(item);
        // 赋值费用类型
        item.setCostCategory(resolveCostCategory(item, item.getActProcType(), item.getActExpenseType()));
        // 保存关系
        // 先删除后新增

        stacFormBillFeeActService.remove(new LambdaQueryWrapper<StacFormBillFeeAct>()
                .eq(StacFormBillFeeAct::getFeeItemId, itemId));
        stacFormBillFeeActService.saveBatch(actItemList.stream().map(o -> {
            StacFormBillFeeAct act = new StacFormBillFeeAct();
            act.setBusinessId(businessId);
            act.setFeeItemId(itemId);
            act.setActNo(o.getApplyNo());
            act.setActDetailNo(o.getApplyDetailNo());
            return act;
        }).collect(Collectors.toList()));
        stacFormBillFeeItemService.updateById(item);
        return null;
    }

    private void handleBigClassAndMidClass(StacFormBillFeeItem item) {
        if (StringUtils.isNotEmpty(item.getActPrdLineCode())) {
            R<List<MdmMaterialBigClassVo>> materialBigClassBySpart = remoteMdmService.getMaterialBigClassBySpart(item.getActPrdLineCode(), SecurityConstants.INNER);
            if (materialBigClassBySpart != null && materialBigClassBySpart.getData() != null) {
                List<MdmMaterialBigClassVo> bigClassData = materialBigClassBySpart.getData();
                if (bigClassData.size() == 1) {
                    MdmMaterialBigClassVo bigClassDataFirst = bigClassData.getFirst();
                    item.setBigClass(bigClassDataFirst.getCode());
                    item.setBigClassTxt(bigClassDataFirst.getName());
                    List<CodeNameVo> midClassList = bigClassDataFirst.getMidClassList();
                    if (CollUtil.isNotEmpty(midClassList) && midClassList.size() == 1) {
                        CodeNameVo midClassDataFirst = midClassList.getFirst();
                        item.setMidClass(midClassDataFirst.getCode());
                        item.setMidClassTxt(midClassDataFirst.getName());
                    }
                } else {
                    // 物料大类数量不是1时，若当前大类不在清单中，则清空大类和中类
                    boolean bigClassInList = bigClassData.stream()
                            .anyMatch(o -> StringUtils.equals(o.getCode(), item.getBigClass()));
                    if (!bigClassInList) {
                        item.setBigClass(null);
                        item.setBigClassTxt(null);
                        item.setMidClass(null);
                        item.setMidClassTxt(null);
                    }
                }
            }
        }
    }

    @Override
    public List<StacFormBillFeeItem> checkReimburseData(String businessId, List<StacFormBillFeeItem> items) {
        /*
            2.1、是否错扣的判断逻辑是啥？哪种数据允许报销	
                1、非合同费用的（金额肯定为负数），选了活动单
                2、合同费用，无活动单（计提类的合同条款）的走E18，有活动单的走非E18
                3、金额为正数的肯定为错扣。错扣或暂扣款的且处理方式：费用报销
                4、解决状态不为：已解决
         */
        if (CollUtil.isEmpty(items)) {
            throw new ServiceException("校验发起报销数据不能为空");
        }
        // 是否符合报销逻辑，不符合时都会抛异常
        verifyBeforReimburseData(items);
        boolean reimburseE18 = isReimburseE18(items);
        // 查询非当前单据相同逻辑的数据
        CommCcpHead commCcpHead = commCcpHeadService.searchHeadByBusinessId(businessId);
        // 解决状态 0-未解决，1-已解决，3-部分解决
        StacFormBillFeeItemMapper stacBillFeeItemMapper = (StacFormBillFeeItemMapper) stacFormBillFeeItemService.getBaseMapper();
        Map<String, String> deductionTypeMap = DictUtil.getDictDataMap(false, DictConstant.STAC_FEE_TYPE)
                .getOrDefault("arStacFeeDeductionType", Map.of());
        /*
        数据范围：与本单相同销售组织+事业部+客户编码的其他审批中的账扣流程费用明细行项目（非本流程）
        ①是否错扣=非错扣，且费用投入小类包含与本流程所选数据提炼出的费用投入小类
        ②是否错扣≠非错扣，且处理方式=费用报销的行，扣费差异审批流程“流程状态”为已审批
        ③解决状态≠已解决
        ④ACT单号与勾选费用行相同
         */
        List<StacFormBillFeeItem> result;
        if (reimburseE18) {
            result = stacBillFeeItemMapper.searchOtherItemForReimburseE18(commCcpHead, items.getFirst())
                    .stream()
                    .filter(item -> {
                        BigDecimal checkAmount = item.getSplitAmount() == null ? item.getDeductionAmount() : item.getSplitAmount();
                        return checkAmount.abs().compareTo(NumberUtil.nullToZero(item.getWriteOffAmount())) > 0;
                    })
                    .toList();
        } else {
            result = stacBillFeeItemMapper.searchOtherItemForReimburseNoE18(commCcpHead, items.getFirst())
                    .stream()
                    .filter(item -> {
                        BigDecimal checkAmount = item.getSplitAmount() == null ? item.getDeductionAmount() : item.getSplitAmount();
                        return checkAmount.abs().compareTo(NumberUtil.nullToZero(item.getWriteOffAmount())) > 0;
                    })
                    .toList();
        }
        
        if (CollUtil.isNotEmpty(result)) {
            // 是否错扣=错扣，且处理方式=费用报销的行，需校验扣费差异审批流程"流程状态"为已审批，排除不符合条件的数据
            List<StacFormBillFeeItem> needCheckApprovalItems = result.stream()
                    .filter(item -> StringUtils.equals(item.getDeductionType(), StacBillFeeDeductionTypeEnum.ERROR_DEDUCTION.getCode())
                            && StringUtils.equals(item.getHandMethod(), StacBillFeeHandMethodEnum.FEE_PAY.getCode()))
                    .toList();
            if (CollUtil.isNotEmpty(needCheckApprovalItems)) {
                List<String> relatedReductionNoList = needCheckApprovalItems.stream()
                        .map(StacFormBillFeeItem::getRelatedReductionNo)
                        .filter(StringUtils::isNotEmpty)
                        .distinct()
                        .toList();
                List<FlowInstance> flowInstanceList = acrcMdmService.queryProcStatusMap(relatedReductionNoList);
                Set<String> approvedBidSet = CollUtil.isNotEmpty(flowInstanceList)
                        ? flowInstanceList.stream()
                                .filter(fi -> ProcessConstants.Status.COMPLETED.getState().equals(fi.getStatus()))
                                .map(FlowInstance::getBusinessId)
                                .collect(Collectors.toSet())
                        : Set.of();
                result = result.stream()
                        .filter(item -> {
                            if (StringUtils.equals(item.getDeductionType(), StacBillFeeDeductionTypeEnum.ERROR_DEDUCTION.getCode())
                                    && StringUtils.equals(item.getHandMethod(), StacBillFeeHandMethodEnum.FEE_PAY.getCode()))  {
                                // 是否错扣=非错扣，且处理方式=费用报销的行：关联的扣费差异审批流程状态必须为已审批
                                return StringUtils.isNotEmpty(item.getRelatedReductionNo()) && approvedBidSet.contains(item.getRelatedReductionNo());
                            }
                            return true;
                            
                        })
                        .toList();
            }
            // 补充扣款类型名称
            result.forEach(item -> {
                if (StringUtils.isNotEmpty(item.getDeductionType())) {
                    item.setDeductionTypeTxt(deductionTypeMap.getOrDefault(item.getDeductionType(), item.getDeductionType()));
                }
            });
        }
                
        return result;
    }

    private boolean isReimburseE18(List<StacFormBillFeeItem> items) {
        // 调用前，先执行：verifyBeforReimburseData，本方法不再执行
        if (CollUtil.isEmpty(items)) {
            return false;
        }
        // 没有活动单的走E18
        return StringUtils.isEmpty(items.getFirst().getActNo());
    }

    private void verifyBeforReimburseData(List<StacFormBillFeeItem> items) {
        /*
        1.1.1校验：扣款类型=错扣且扣费金额/拆分金额为负的行，是否完成扣费差异审批，未完成或不存在时报错：序号XXX、XXX扣费差异审批未完成，不可报销
        1.1.2校验：处理方式=结算单返还时，报销：序号X处理方式不为费用报销，不可进行报销
        1.1.3校验：处理方式=费用报销且是否手工关联报销单=是，报销：序号X，需手工关联报销单
        1.1.4校验：是否错扣=非合同费用或者是否错扣=合同费用且关联的合同条款中扣费方式≠合约内费用时，ACT必填
        1.1.5校验：选中行 ACT/CBPA 单号必须一致
        1.1.6校验：是否错扣≠错扣的行，费用投入小类是否全部有值
        1.1.7校验：是否错扣≠非错扣的行，费用投入小类能提炼出完全一致的值
         */
            
        // 1.1.1 校验：扣款类型=错扣且扣费金额/拆分金额为负的行，扣费差异审批流程需审批完成方可报销
        List<StacFormBillFeeItem> errorDeductionItems = items.stream()
                .filter(item -> {
                    if (!StringUtils.equals(item.getDeductionType(), StacBillFeeDeductionTypeEnum.ERROR_DEDUCTION.getCode())) {
                        return false;
                    }
                    // 限定金额为负的行
                    BigDecimal payAmount = item.getSplitAmount() != null ? item.getSplitAmount() : item.getDeductionAmount();
                    return payAmount != null && payAmount.signum() < 0;
                })
                .toList();
        if (CollUtil.isNotEmpty(errorDeductionItems)) {
            List<String> relatedReductionNoList = errorDeductionItems.stream()
                    .map(StacFormBillFeeItem::getRelatedReductionNo)
                    .filter(StringUtils::isNotEmpty)
                    .distinct()
                    .toList();
            List<FlowInstance> flowInstanceList = acrcMdmService.queryProcStatusMap(relatedReductionNoList);
            Set<String> approvedBidSet = CollUtil.isNotEmpty(flowInstanceList)
                    ? flowInstanceList.stream()
                            .filter(fi -> ProcessConstants.Status.COMPLETED.getState().equals(fi.getStatus()))
                            .map(FlowInstance::getBusinessId)
                            .collect(Collectors.toSet())
                    : Set.of();
            List<BigDecimal> notApprovedIndexList = errorDeductionItems.stream()
                    .filter(item -> StringUtils.isEmpty(item.getRelatedReductionNo())
                            || !approvedBidSet.contains(item.getRelatedReductionNo()))
                    .map(StacFormBillFeeItem::getItemIndex)
                    .toList();
            if (CollUtil.isNotEmpty(notApprovedIndexList)) {
                throw new ServiceException(
                        MessageFormat.format("序号：{0}扣费差异审批未完成，不可报销！", notApprovedIndexList));
            }
        }
    
        // 1.1.2 校验：处理方式=结算单返还时，不可报销
        List<BigDecimal> settlementReturnIndexList = items.stream()
                .filter(item -> StringUtils.equals(item.getHandMethod(), StacBillFeeHandMethodEnum.SETTLEMENT_RETURN.getCode()))
                .map(StacFormBillFeeItem::getItemIndex)
                .toList();
        if (CollUtil.isNotEmpty(settlementReturnIndexList)) {
            throw new ServiceException(
                    MessageFormat.format("序号{0}处理方式不为费用报销，不可进行报销！", settlementReturnIndexList));
        }
    
        // 1.1.3 校验：处理方式=费用报销且是否手工关联报销单=是，报销：需手工关联报销单
        List<BigDecimal> manualRelateIndexList = items.stream()
                .filter(item -> StringUtils.equals(item.getHandMethod(), StacBillFeeHandMethodEnum.FEE_PAY.getCode())
                        && Integer.valueOf(1).equals(item.getIsManualRelateReimb()))
                .map(StacFormBillFeeItem::getItemIndex)
                .toList();
        if (CollUtil.isNotEmpty(manualRelateIndexList)) {
            throw new ServiceException(
                    MessageFormat.format("序号{0}需手工关联报销单！", manualRelateIndexList));
        }
    
        // 1.1.4 校验：非合同费用、或合同费用且关联合同条款中扣费方式≠合约内费用时，ACT/CBPA必填
        List<BigDecimal> missingActNoIndexList = items.stream()
                .filter(item -> {
                    String deductionType = item.getDeductionType();
                    // 非合同费用：ACT必填
                    if (StringUtils.equals(deductionType, StacBillFeeDeductionTypeEnum.NON_CONTRACT_FEE.getCode())) {
                        return StringUtils.isEmpty(item.getActNo());
                    }
                    // 合同费用且关联的合同条款中扣费方式≠合约内费用时：ACT必填
                    if (StringUtils.equals(deductionType, StacBillFeeDeductionTypeEnum.CONTRACT_FEE.getCode()
                    ) && !isJtContractTerms(item)) {
                        return StringUtils.isEmpty(item.getActNo());
                    }
                    return false;
                })
                .map(StacFormBillFeeItem::getItemIndex)
                .toList();
        if (CollUtil.isNotEmpty(missingActNoIndexList)) {
            throw new ServiceException(
                    MessageFormat.format("序号{0}，请先选择ACT/CBPA单号！", missingActNoIndexList));
        }
            
        // 1.1.2 校验：是否错扣≠错扣的行，费用投入小类必须有值
        List<BigDecimal> missingCostSubtypeIndexList = items.stream()
                .filter(item -> !StringUtils.equals(item.getDeductionType(), StacBillFeeDeductionTypeEnum.ERROR_DEDUCTION.getCode())
                        && StringUtils.isEmpty(item.getCostSubtype()))
                .map(StacFormBillFeeItem::getItemIndex)
                .toList();
        if (CollUtil.isNotEmpty(missingCostSubtypeIndexList)) {
            throw new ServiceException(
                    MessageFormat.format("序号：{0}未选择费用投入小类！", missingCostSubtypeIndexList));
        }
            
        // 1.1.3 校验：是否错扣≠非错扣的行，费用投入小类能提炼出完全一致的值
        List<StacFormBillFeeItem> nonProperDeductionItems = items.stream()
                .filter(item -> !StringUtils.equals(item.getDeductionType(), StacBillFeeDeductionTypeEnum.ERROR_DEDUCTION.getCode()))
                .toList();
        if (CollUtil.isNotEmpty(nonProperDeductionItems)) {
            // 将各行费用投入小类用&拼接后，通过extractCostSubType提炼完全一致的公共部分
            String joinedCostSubtype = nonProperDeductionItems.stream()
                    .map(item -> StringUtils.defaultIfEmpty(item.getCostSubtype(), ""))
                    .collect(Collectors.joining("&"));
            List<String> commonCostSubtypes = TicketDiscountUtils.extractCostSubType(joinedCostSubtype);
            if (CollUtil.isEmpty(commonCostSubtypes)) {
                throw new ServiceException("所选费用明细的费用投入小类不完全一致，请重新确认！");
            }
        }
            
        // 1.1.5 校验：ACT/CBPA单号必须一致（含空和有活动单场景）
        // 将空值统一处理后进行distinct，若结果数量大于1，说明存在不同的活动单号
        List<String> actNoList = items.stream()
                .map(item -> StringUtils.isEmpty(item.getActNo()) ? StringUtils.EMPTY : item.getActNo())
                .distinct()
                .toList();
        // 如果distinct后数量大于1，说明存在既有空又有非空，或者有多个不同活动单号的情况
        if (actNoList.size() > 1) {
            throw new ServiceException("ACT/CBPA单号的值不一致，无法一起报销！");
        }
    
        // 2、解决状态为：已解决，直接抛出异常
        int resolvedStatus = StacBillFeeResolvedStatusEnum.SOLVED.getCode();
        List<BigDecimal> errorResolvedStatus = items.stream()
                .filter(item -> {
                            boolean checkStatus = item.getResolvedStatus() == resolvedStatus;
                            BigDecimal checkAmount = item.getSplitAmount() == null ? item.getDeductionAmount() : item.getSplitAmount();
                            boolean checkedAmount = checkAmount.abs().compareTo(NumberUtil.nullToZero(item.getWriteOffAmount())) <= 0;
                            return checkStatus || checkedAmount;
                        }
                )
                .map(StacFormBillFeeItem::getItemIndex)
                .toList();
        if (CollUtil.isNotEmpty(errorResolvedStatus)) {
            throw new ServiceException(
                    MessageFormat.format("序号：{0}解决状态为已解决或都已提交报销，不能进行报销！", errorResolvedStatus));
        }
    
        // 3、没有活动单的，必须都是：合同费用，无活动单（计提类的合同条款）的走E18
        if (items.stream().allMatch(item -> StringUtils.isEmpty(item.getActNo()))) {
            // E18场景，处理方式：合同费用，无活动单（计提类的合同条款）的
            List<BigDecimal> errorDeductionTypeE18 = items.stream()
                    .filter(item ->
                            !StringUtils.equals(StacBillFeeDeductionTypeEnum.CONTRACT_FEE.getCode(), item.getDeductionType()))
                    .map(StacFormBillFeeItem::getItemIndex)
                    .toList();
            if (CollUtil.isNotEmpty(errorDeductionTypeE18)) {
                throw new ServiceException(
                        MessageFormat.format("序号：{0}无活动单的报销，处理方式不是：合同费用！", errorDeductionTypeE18));
            }
            // 计提的合同条款
            List<BigDecimal> errorContractTerms = items.stream()
                    .filter(item -> !isJtContractTerms(item))
                    .map(StacFormBillFeeItem::getItemIndex)
                    .toList();
            if (CollUtil.isNotEmpty(errorContractTerms)) {
                throw new ServiceException(
                        MessageFormat.format("序号：{0}无活动单的报销，合同条款为非计提（合同条款的费用分类：01-合约内费用）！", errorContractTerms));
            }
    
            // E18的，是否需要其他单据的数据？？？
        } else {
            // 4、相同活动单场景，非E18场景
            // 4.1、 不允许有正数：有效金额（拆分行取splitAmount，普通行取deductionAmount）不能为null或>=0
            List<BigDecimal> errorPositiveAmount = items.stream()
                    .filter(item -> {
                        BigDecimal effectiveAmount = item.getSplitOriginalIndex() != null
                                ? item.getSplitAmount() : item.getDeductionAmount();
                        return effectiveAmount == null || effectiveAmount.compareTo(BigDecimal.ZERO) >= 0;
                    })
                    .map(StacFormBillFeeItem::getItemIndex)
                    .toList();
            if (CollUtil.isNotEmpty(errorPositiveAmount)) {
                throw new ServiceException(
                        MessageFormat.format("序号：{0}报销金额不能为空,0或正数！", errorPositiveAmount));
            }
                
        }
    }

    /**
     * @Description 是否计提类合同条款：
     * @param item 行项目数据
     * @return BillDiscountApplyFormInfoDto
     */
    private boolean isJtContractTerms(StacFormBillFeeItem item) {
        // 合同条款里的费用分类：01-合约内费用 02-合约内标准
        // 01-合约内费用为计提 02-合约内标准为非计提
        return StringUtils.equals(DiscountConstant.SIMPLIFY_CONTRACTUAL_COSTS, item.getContractTermsSimplify());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String saveRelateReimburse(Long itemId, List<EpmReimburseVo> epmReimburseList) {
        if (CollUtil.isEmpty(epmReimburseList)) {
            throw new ServiceException("请选择报销单！");
        }
        StacFormBillFeeItem item = stacFormBillFeeItemService.getById(itemId);
        if (item == null) {
            throw new ServiceException("账扣费用行项目数据不存在！");
        }

        // 1. 收集本次传入的报销单号
        Set<String> incomingReimbIds = epmReimburseList.stream()
                .map(EpmReimburseVo::getReimbBusinessId)
                .filter(StringUtils::isNotEmpty)
                .collect(Collectors.toSet());

        // 2. 查询该行项目下已有的未删除关联记录，避免重复插入
        List<DiffFormBillReimbRelation> existList = reimbRelationService.list(
                new LambdaQueryWrapper<DiffFormBillReimbRelation>()
                        .eq(DiffFormBillReimbRelation::getBillItemId, itemId)
                        .eq(DiffFormBillReimbRelation::getDeleteFlag, 0)
                        .in(DiffFormBillReimbRelation::getReimbBusinessId, incomingReimbIds));
        Set<String> existReimbIds = existList.stream()
                .map(DiffFormBillReimbRelation::getReimbBusinessId)
                .collect(Collectors.toSet());

        // 3. 批量新增不重复的关联记录
        List<DiffFormBillReimbRelation> insertList = epmReimburseList.stream()
                .filter(vo -> StringUtils.isNotEmpty(vo.getReimbBusinessId())
                        && !existReimbIds.contains(vo.getReimbBusinessId()))
                .map(vo -> {
                    DiffFormBillReimbRelation relation = new DiffFormBillReimbRelation();
                    relation.setBillBusinessId(item.getBusinessId());
                    relation.setBillItemId(itemId);
                    relation.setReimbBusinessId(vo.getReimbBusinessId());
                    relation.setActApplyNo(vo.getApplyNo());
                    relation.setReimbAmount(vo.getCurrentAmount());
                    // 状态都为已完成
                    relation.setProcStatus("审批完成");
                    relation.setDeleteFlag(0);
                    // 1-手动关联
                    relation.setRelateType(1);
                    return relation;
                })
                .toList();

        if (CollUtil.isNotEmpty(insertList)) {
            reimbRelationService.saveBatch(insertList, 300);
            log.info("saveRelateReimburse 保存手动关联报销单 itemId={}, count={}", itemId, insertList.size());
        }
        // 赋值行项目数据相关字段 - 根据第一行的报销单为准
        EpmReimburseVo first = epmReimburseList.getFirst();
        // 根据关联的报销单更新活动单号、产品线编码、物料大类、物料中类、费用投入小类、活动开始日期、活动结束日期
        item.setActNo(first.getApplyNo());
        item.setActDetailNo(first.getApplyDetailNo());
        item.setActPrdLineCode(first.getPrdLineCode());
        item.setActCostSubtype(first.getLittleClass());
        item.setActCostSubtypeTxt(first.getLittleClassTxt());
        item.setCbpaProjectGroup(first.getProjGroupTxt());
        // 活动开始日期、活动结束日期 改为存月份
        item.setActMonth(first.getMonth());
        // 4. 手工关联报销单后赋值：是否手工关联报销单=是(1)，处理方式=费用报销（错扣行仅赋值isManualRelateReimb）
        item.setIsManualRelateReimb(1);
        resolveHandMethod(item, StacBillFeeHandMethodSetTypeEnum.REIMBURSE);
        return null;
    }

    @Override
    public List<DiffFormBillReimbRelation> getReimburseInfor(Long itemId) {
        if (itemId == null) {
            return Collections.emptyList();
        }
        return reimbRelationService.list(
                new LambdaQueryWrapper<DiffFormBillReimbRelation>()
                        .eq(DiffFormBillReimbRelation::getBillItemId, itemId)
                        .eq(DiffFormBillReimbRelation::getDeleteFlag, 0)
        );
    }

    @Override
    public String deleteRelateReimburse(List<DiffFormBillReimbRelation> items) {
        // 删除关联报销单逻辑
        if (CollUtil.isEmpty(items)) {
            return null;
        }
        
        // 校验：只允许删除手工关联（relateType=1）的报销单
        List<String> nonManualReimbIds = items.stream()
                .filter(item -> !Integer.valueOf(1).equals(item.getRelateType()))
                .map(DiffFormBillReimbRelation::getReimbBusinessId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (CollUtil.isNotEmpty(nonManualReimbIds)) {
            throw new ServiceException("仅能删除手工关联的报销单");
        }

        // 取受影响的行项目 ID 集合，去重后逐行检查是否需要清空处理方式
        items.stream()
                .map(DiffFormBillReimbRelation::getBillItemId)
                .filter(Objects::nonNull)
                .distinct()
                .forEach(billItemId -> {
                    StacFormBillFeeItem item = stacFormBillFeeItemService.getById(billItemId);
                    if (item != null && StringUtils.isEmpty(item.getRelatedReductionNo())) {
                        // 核销单号全部删除后清空处理方式 - 仅针对非发起扣费差异审批流程的数据
                        resolveHandMethod(item, StacBillFeeHandMethodSetTypeEnum.CLEAR_REIMB);
                    }
                });
        return "删除已关联报销单成功";
    }

    @Override
    public List<StacFormBillFeeItem> queryToRelateReturnList(String businessId, List<StacFormBillFeeItem> items, String bu, String relateBid) {
        /*
            数据范围：与本单相同销售组织+客户编码的账扣流程明细行项目
            ①处理方式=结算单返还且扣费金额/拆分金额为负数时，扣费差异审批流程“流程状态”为已审批；或者处理方式=结算单返还且扣费金额/拆分金额为正数
            ②扣费金额（含税）/拆分金额的正负数属性与本流程勾选数据合计金额相反（例如勾选的账扣流程中金额合计正数则只能选择负数进行关联）
         */
        if (CollUtil.isEmpty(items)) {
            throw new ServiceException("请选择要关联的行项目！");
        }
        // 校验①：处理方式必须为结算单返还
        for (StacFormBillFeeItem item : items) {
            if (!StringUtils.equals(StacBillFeeHandMethodEnum.SETTLEMENT_RETURN.getCode(), item.getHandMethod())) {
                throw new ServiceException(
                        MessageFormat.format("序号：{0}，处理方式不为结算单返还，不可关联返还！", item.getItemIndex()));
            }
        }
        // 校验②：处理方式=结算单返还且金额为负时，扣费差异审批需审批完成
        for (StacFormBillFeeItem item : items) {
            BigDecimal payAmount = item.getSplitAmount() != null ? item.getSplitAmount() : item.getDeductionAmount();
            if (payAmount != null && payAmount.signum() < 0) {
                String relatedReductionNo = item.getRelatedReductionNo();
                if (StringUtils.isEmpty(relatedReductionNo)) {
                    throw new ServiceException(MessageFormat.format(
                            "序号：{0}，扣费差异审批未完成，不可关联返还！", item.getItemIndex()));
                }
                List<FlowInstance> flowInstanceList = acrcMdmService.queryProcStatusMap(List.of(relatedReductionNo));
                boolean approved = CollUtil.isNotEmpty(flowInstanceList)
                        && flowInstanceList.stream()
                        .anyMatch(fi -> ProcessConstants.Status.COMPLETED.getState().equals(fi.getStatus()));
                if (!approved) {
                    throw new ServiceException(MessageFormat.format(
                            "序号：{0}，扣费差异审批未完成，不可关联返还！", item.getItemIndex()));
                }
            }
        }
        // 校验勾选数据没有拆分原始行
        if (items.stream().anyMatch(item -> item.getHasSplit() == 1)) {
            throw new ServiceException(MessageFormat.format("序号：{0}有拆分行！", items.stream()
                    .filter(item -> item.getHasSplit() == 1)
                    .map(StacFormBillFeeItem::getItemIndex)
                    .toList()));
        }
        // 校验：拆分行是否维护了拆分金额
        if (items.stream().anyMatch(item -> item.getSplitOriginalIndex() != null && item.getSplitAmount() == null)) {
            throw new ServiceException("请先维护选择行的拆分金额");
        }
        CommCcpHead commCcpHead = commCcpHeadService.searchHeadByBusinessId(businessId);
        if (commCcpHead == null) {
            throw new ServiceException(MessageFormat.format("未查到单据：{0}的公共业务表头", businessId));
        }
        // 合计扣费金额
        BigDecimal totalAmount = items.stream()
                .map(item -> item.getSplitOriginalIndex() == null ? item.getDeductionAmount() : item.getSplitAmount())
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        // 取合计金额的相反数
        int sign = totalAmount.negate().signum();

        StacFormBillFeeItemMapper mapper = (StacFormBillFeeItemMapper) stacFormBillFeeItemService.getBaseMapper();
        // 处理方式：结算单返还
        String handleMethod = StacBillFeeHandMethodEnum.SETTLEMENT_RETURN.getCode();
        // 已勾选行的ID列表，查询同单时需排除
        List<Long> excludeIds = items.stream().map(StacFormBillFeeItem::getId).filter(Objects::nonNull).toList();
        return mapper.queryToRelateReturnList(commCcpHead, sign, handleMethod, bu, relateBid, excludeIds);
    }

    @Override
    public List<DiffFormFeeAssociation> queryRelatedReturnList(StacFormBillFeeItem item) {
        if (item == null) {
            throw new ServiceException("账扣费用行项目不能为空！");
        }
        String businessId = item.getBusinessId();
        Long itemId = item.getId();
        if (StringUtils.isEmpty(businessId)) {
            throw new ServiceException("行项目数据中业务单号为空！");
        }
        if (itemId == null) {
            throw new ServiceException("行项目数据中行项目id为空！");
        }
        Map<String, String> buMap = acrcMdmService.queryBuMap();
        BigDecimal itemIdBd = new BigDecimal(itemId);
        // 正向：当前行主动关联其他单据
        List<DiffFormFeeAssociation> forwardList = feeAssociationService.list(new LambdaQueryWrapper<DiffFormFeeAssociation>()
                .eq(DiffFormFeeAssociation::getBusinessId, businessId)
                .eq(DiffFormFeeAssociation::getItemIndex, itemIdBd));
        // 反向：当前行被其他单据关联，需做字段转换使前端展示语义统一
        List<DiffFormFeeAssociation> reverseList = feeAssociationService.list(new LambdaQueryWrapper<DiffFormFeeAssociation>()
                        .eq(DiffFormFeeAssociation::getRelationBusId, businessId)
                        .eq(DiffFormFeeAssociation::getRelationItemIndex, itemIdBd))
                .stream()
                .map(this::swapAssociationSides)
                .toList();
        List<DiffFormFeeAssociation> output = new ArrayList<>(forwardList.size() + reverseList.size());
        output.addAll(forwardList);
        output.addAll(reverseList);
        output.forEach(o -> o.setRelationBuTxt(o.getRelationBu() + "-" + buMap.get(o.getRelationBu())));
        return output;
    }

    /**
     * 将反向查出的关联记录做字段转换：将原“关联侧”字段移至主侧，原“主侧”字段移至关联侧，
     * 使前端展示时语义与正向一致。保留 id、salesOrg、cust、paidAmount、currAmount 等关系元数据不变。
     */
    private DiffFormFeeAssociation swapAssociationSides(DiffFormFeeAssociation src) {
        DiffFormFeeAssociation dst = new DiffFormFeeAssociation();
        // 保留不变字段（关系元数据）
        dst.setId(src.getId());
        dst.setSalesOrg(src.getSalesOrg());
        dst.setCust(src.getCust());
        dst.setPaidAmount(src.getPaidAmount());
        dst.setCurrAmount(src.getCurrAmount());
        // 主侧 ← 原关联侧
        dst.setBusinessId(src.getRelationBusId());
        dst.setItemIndex(src.getRelationItemIndex());
        dst.setItemSeq(src.getRelationItemSeq());
        dst.setBu(src.getRelationBu());
        dst.setExpenseName(src.getRelationExpenseName());
        dst.setBuckleAmountNotax(src.getRelationBuckleAmountNotax());
        dst.setBuckleAmount(src.getRelationBuckleAmount());
        dst.setSplitAmount(src.getRelationSplitAmount());
        dst.setFeeAmount(src.getReFeeAmount());
        // 关联侧 ← 原主侧
        dst.setRelationBusId(src.getBusinessId());
        dst.setRelationItemIndex(src.getItemIndex());
        dst.setRelationItemSeq(src.getItemSeq());
        dst.setRelationBu(src.getBu());
        dst.setRelationExpenseName(src.getExpenseName());
        dst.setRelationBuckleAmountNotax(src.getBuckleAmountNotax());
        dst.setRelationBuckleAmount(src.getBuckleAmount());
        dst.setRelationSplitAmount(src.getSplitAmount());
        dst.setReFeeAmount(src.getFeeAmount());
        return dst;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String deleteRelateReturn(List<DiffFormFeeAssociation> items) {
        if (CollUtil.isEmpty(items)) {
            throw new ServiceException("待删除的关联数据不能为空");
        }
        // 收集待删除的 id
        List<Long> deleteIds = items.stream()
                .map(DiffFormFeeAssociation::getId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (CollUtil.isEmpty(deleteIds)) {
            throw new ServiceException("待删除的关联数据 id 不能为空");
        }
        // 删除前先查询完整数据，用于后续确定受影响的行项目
        List<DiffFormFeeAssociation> toDelete = feeAssociationService.listByIds(deleteIds);
        if (CollUtil.isEmpty(toDelete)) {
            return "删除成功";
        }
        // 执行删除
        feeAssociationService.removeByIds(deleteIds);
        // 收集受影响的行项目（主动关联侧：itemIndex；被关联侧：relationItemIndex），
        // 两侧都需要重新计算解决金额和解决状态
        // key: itemId (Long)，value 取自 itemIndex 字段（即 StacFormBillFeeItem.id）
        Set<Long> affectedItemIds = new HashSet<>();
        for (DiffFormFeeAssociation assoc : toDelete) {
            if (assoc.getItemIndex() != null) {
                affectedItemIds.add(assoc.getItemIndex().longValue());
            }
            if (assoc.getRelationItemIndex() != null) {
                affectedItemIds.add(assoc.getRelationItemIndex().longValue());
            }
        }
        // 逐行重新计算解决状态和解决金额，若该行已无任何关联记录则清空处理方式
        for (Long itemId : affectedItemIds) {
            StacFormBillFeeItem item = stacFormBillFeeItemService.getById(itemId);
            if (item == null) {
                continue;
            }
            // 判断该行是否还有剩余关联返还记录（主动关联 or 被关联）
            long remainCount = feeAssociationService.count(
                    new LambdaQueryWrapper<DiffFormFeeAssociation>()
                            .eq(DiffFormFeeAssociation::getItemIndex, new BigDecimal(itemId))
                            .or()
                            .eq(DiffFormFeeAssociation::getRelationItemIndex, new BigDecimal(itemId))
            );
            // #10329	【账扣处理测试问题】删除关联返还数据后，处理方式被清空了
            /*if (remainCount == 0
                    && StacBillFeeHandMethodEnum.SETTLEMENT_RETURN.getCode().equals(item.getHandMethod())) {
                // 关联返还全部删除后清空处理方式
                item.setHandMethod(null);
            }*/
            resolveStatusAndAmount(item);
            stacFormBillFeeItemService.updateById(item);
        }
        return "删除成功";
    }

    @Override
    public Boolean checkAgree(String businessId) {
        CommCcpHead commCcpHead = commCcpHeadService.searchHeadByBusinessId(businessId);
        if (commCcpHead == null) {
            throw new ServiceException(MessageFormat.format("未找到单据号：{0}的公共表头数据", businessId));
        }
        List<StacFormBillFeeItem> items = stacFormBillFeeItemService.list(
                new LambdaQueryWrapper<StacFormBillFeeItem>()
                        .eq(StacFormBillFeeItem::getBusinessId, businessId));
        if (CollUtil.isEmpty(items)) {
            throw new ServiceException("账扣费用明细数据不能为空！");
        }

        // 1、所有行解决状态必须为已解决
        List<BigDecimal> unsolvedIndexList = items.stream()
                .filter(item -> item.getResolvedStatus() != StacBillFeeResolvedStatusEnum.SOLVED.getCode())
                .map(StacFormBillFeeItem::getItemIndex)
                .toList();
        if (CollUtil.isNotEmpty(unsolvedIndexList)) {
            throw new ServiceException(MessageFormat.format(
                    "序号：{0} 解决状态未完成，请处理后再提交！", unsolvedIndexList));
        }

        // 2、附件校验
        checkAttachment(commCcpHead, items);

        return true;
    }

    /**
     * 业务（确认费用）节点提交时校验
     * <pre>
     * 1、扣款类型必填，不允许存在暂扣（未匹配）；
     * 2、扣款类型=非合同费用 或 （合同费用 且 合同条款费用分类=合约内标准），必须选择ACT单号；
     * 3、费用类型必填；费用类型=直销费用时大类、中类必填；
     * 4、扣款类型=合同费用时，合同条款编号必填；
     * 5、附件校验（复用 {@link #checkAttachment}）。
     * </pre>
     * 校验有效行：跳过已拆分的原始行（hasSplit=1），只校验未拆分原始行和拆分子行。
     */
    @Override
    public Boolean checkConfirmFee(String businessId) {
        CommCcpHead commCcpHead = commCcpHeadService.searchHeadByBusinessId(businessId);
        if (commCcpHead == null) {
            throw new ServiceException(MessageFormat.format("未找到单据号：{0}的公共表头数据", businessId));
        }
        List<StacFormBillFeeItem> allItems = stacFormBillFeeItemService.list(
                new LambdaQueryWrapper<StacFormBillFeeItem>()
                        .eq(StacFormBillFeeItem::getBusinessId, businessId));
        if (CollUtil.isEmpty(allItems)) {
            throw new ServiceException("账扣费用明细数据不能为空！");
        }
        // 有效行：排除已被拆分的原始行（hasSplit=1）
        List<StacFormBillFeeItem> items = allItems.stream()
                .filter(it -> it.getHasSplit() != 1)
                .toList();
        if (CollUtil.isEmpty(items)) {
            return true;
        }

        // 1、扣款类型必填，不允许存在暂扣（未匹配）
        List<BigDecimal> deductionTypeErrorIdxList = items.stream()
                .filter(it -> StringUtils.isEmpty(it.getDeductionType())
                        || StacBillFeeDeductionTypeEnum.NOT_MATCHED.getCode().equals(it.getDeductionType()))
                .map(StacFormBillFeeItem::getItemIndex)
                .toList();
        if (CollUtil.isNotEmpty(deductionTypeErrorIdxList)) {
            throw new ServiceException(MessageFormat.format(
                    "序号：{0}，请重新确认扣款类型！", deductionTypeErrorIdxList));
        }

        // 2、扣款类型=非合同费用 或 （合同费用 且 合同条款费用分类=合约内标准(02)），必须选择ACT单号
        List<Long> needActItemIds = items.stream()
                .filter(this::needSelectActForConfirmFee)
                .map(StacFormBillFeeItem::getId)
                .toList();
        if (CollUtil.isNotEmpty(needActItemIds)) {
            // 查询已关联的 ACT 单明细
            Set<Long> hasActItemIdSet;
            List<StacFormBillFeeAct> relatedActList = new ArrayList<>();
            for (List<Long> part : ListUtil.partition(needActItemIds, 500)) {
                relatedActList.addAll(stacFormBillFeeActService.list(new LambdaQueryWrapper<StacFormBillFeeAct>()
                        .in(StacFormBillFeeAct::getFeeItemId, part)
                        .isNotNull(StacFormBillFeeAct::getActNo)
                        .ne(StacFormBillFeeAct::getActNo, "")));
            }
            hasActItemIdSet = relatedActList.stream()
                    .map(StacFormBillFeeAct::getFeeItemId)
                    .collect(Collectors.toSet());
            List<BigDecimal> missActIdxList = items.stream()
                    .filter(this::needSelectActForConfirmFee)
                    .filter(it -> !hasActItemIdSet.contains(it.getId())
                            && StringUtils.isEmpty(it.getActNo()))
                    .map(StacFormBillFeeItem::getItemIndex)
                    .toList();
            if (CollUtil.isNotEmpty(missActIdxList)) {
                throw new ServiceException(MessageFormat.format(
                        "序号：{0}，请选择ACT单！", missActIdxList));
            }
        }

        // 3、费用类型必填；费用类型=直销费用时大类、中类必填
        List<BigDecimal> missCostCategoryIdxList = items.stream()
                .filter(it -> StringUtils.isEmpty(it.getCostCategory()))
                .map(StacFormBillFeeItem::getItemIndex)
                .toList();
        if (CollUtil.isNotEmpty(missCostCategoryIdxList)) {
            throw new ServiceException(MessageFormat.format(
                    "序号：{0}，请选择费用类型！", missCostCategoryIdxList));
        }
        List<BigDecimal> missBigMidIdxList = items.stream()
                .filter(it -> StacBillFeeCostCategoryEnum.DIRECT_SALES_FEE.getCode().equals(it.getCostCategory())
                        && (StringUtils.isEmpty(it.getBigClass()) || StringUtils.isEmpty(it.getMidClass())))
                .map(StacFormBillFeeItem::getItemIndex)
                .toList();
        if (CollUtil.isNotEmpty(missBigMidIdxList)) {
            throw new ServiceException(MessageFormat.format(
                    "序号：{0}为直销费用，请选择大类、中类！", missBigMidIdxList));
        }

        // 4、扣款类型=合同费用时，合同条款编号必填
        List<BigDecimal> missContractTermsIdxList = items.stream()
                .filter(it -> StacBillFeeDeductionTypeEnum.CONTRACT_FEE.getCode().equals(it.getDeductionType())
                        && StringUtils.isEmpty(it.getContractTermsId()))
                .map(StacFormBillFeeItem::getItemIndex)
                .toList();
        if (CollUtil.isNotEmpty(missContractTermsIdxList)) {
            throw new ServiceException(MessageFormat.format(
                    "序号：{0}，请选择合同条款编号！", missContractTermsIdxList));
        }

        // 5、附件校验（有条件返利需人工确认、押金保证金）
        checkAttachment(commCcpHead, items);

        return true;
    }

    /**
     * 判断行项在确认费用节点是否必须选择 ACT 单号。
     * 判定条件：
     * ① 扣款类型=非合同费用；
     * ② 扣款类型=合同费用 且 合同条款费用分类=合约内标准(02)。
     */
    private boolean needSelectActForConfirmFee(StacFormBillFeeItem item) {
        String deductionType = item.getDeductionType();
        if (StacBillFeeDeductionTypeEnum.NON_CONTRACT_FEE.getCode().equals(deductionType)) {
            return true;
        }
        return StacBillFeeDeductionTypeEnum.CONTRACT_FEE.getCode().equals(deductionType)
                && DiscountConstant.SIMPLIFY_CONTRACTUAL_STANDARDS.equals(item.getContractTermsSimplify());
    }

    /**
     * 业务（处理费用）节点提交时校验
     * <pre>
     * 1、扣款类型≠押金/保证金 且 ≠手续费时，处理方式必填；
     * 2、扣款类型=错扣时，关联错扣审批单号必填；
     * 3、扣款类型=退货红字时，关联对账批次号必填；
     * 4、处理方式=报销时，关联核销单号必填，解决金额必须=扣费金额/拆分金额；
     * 5、处理方式=报销 且 关联核销单号中支付方式=开具红字发票时，特殊红字单号必填；
     * 6、处理方式=结算单返还时，待关联金额必须为 0。
     * </pre>
     */
    @Override
    public Boolean checkHandleFee(String businessId) {
        CommCcpHead commCcpHead = commCcpHeadService.searchHeadByBusinessId(businessId);
        if (commCcpHead == null) {
            throw new ServiceException(MessageFormat.format("未找到单据号：{0}的公共表头数据", businessId));
        }
        List<StacFormBillFeeItem> allItems = stacFormBillFeeItemService.list(
                new LambdaQueryWrapper<StacFormBillFeeItem>()
                        .eq(StacFormBillFeeItem::getBusinessId, businessId));
        if (CollUtil.isEmpty(allItems)) {
            throw new ServiceException("账扣费用明细数据不能为空！");
        }
        // 有效行：排除已被拆分的原始行（hasSplit=1）
        List<StacFormBillFeeItem> items = allItems.stream()
                .filter(it -> it.getHasSplit() != 1)
                .toList();
        if (CollUtil.isEmpty(items)) {
            return true;
        }

        // 1、扣款类型≠押金/保证金 且 ≠手续费，处理方式必填
        List<BigDecimal> missHandMethodIdxList = items.stream()
                .filter(it -> !StacBillFeeDeductionTypeEnum.DEPOSIT.getCode().equals(it.getDeductionType())
                        && !StacBillFeeDeductionTypeEnum.FEE_CHARGE.getCode().equals(it.getDeductionType())
                        && StringUtils.isEmpty(it.getHandMethod()))
                .map(StacFormBillFeeItem::getItemIndex)
                .toList();
        if (CollUtil.isNotEmpty(missHandMethodIdxList)) {
            throw new ServiceException(MessageFormat.format(
                    "序号：{0}，未处理完成，请确认是否需核销、返还或开具红字！", missHandMethodIdxList));
        }

        // 2、扣款类型=错扣，关联错扣审批单号必填
        List<BigDecimal> missReductionNoIdxList = items.stream()
                .filter(it -> StacBillFeeDeductionTypeEnum.ERROR_DEDUCTION.getCode().equals(it.getDeductionType())
                        && StringUtils.isEmpty(it.getRelatedReductionNo()))
                .map(StacFormBillFeeItem::getItemIndex)
                .toList();
        if (CollUtil.isNotEmpty(missReductionNoIdxList)) {
            throw new ServiceException(MessageFormat.format(
                    "序号：{0}，扣款方式为错扣，未发起扣费差异审批流程！", missReductionNoIdxList));
        }

        // 3、扣款类型=退货红字，关联对账批次号必填
        List<StacFormBillFeeItem> returnRedItems = items.stream()
                .filter(it -> StacBillFeeDeductionTypeEnum.RETURN_RED_INVOICE.getCode().equals(it.getDeductionType()))
                .toList();
        if (CollUtil.isNotEmpty(returnRedItems)) {
            List<BigDecimal> returnRedIdxList = returnRedItems.stream()
                    .map(StacFormBillFeeItem::getItemIndex)
                    .toList();
            List<StacFormBillFeeRelatedBatch> relatedBatchList = relatedBatchService.list(
                    new LambdaQueryWrapper<StacFormBillFeeRelatedBatch>()
                            .eq(StacFormBillFeeRelatedBatch::getBusinessId, businessId)
                            .in(StacFormBillFeeRelatedBatch::getItemIndex, returnRedIdxList));
            Set<BigDecimal> hasBatchIdxSet = relatedBatchList.stream()
                    .map(StacFormBillFeeRelatedBatch::getItemIndex)
                    .collect(Collectors.toSet());
            List<BigDecimal> missBatchIdxList = returnRedIdxList.stream()
                    .filter(idx -> !hasBatchIdxSet.contains(idx))
                    .toList();
            if (CollUtil.isNotEmpty(missBatchIdxList)) {
                throw new ServiceException(MessageFormat.format(
                        "序号：{0}，扣款方式为退货红字，未关联退货对账批次号！", missBatchIdxList));
            }
        }

        // 4、5、处理方式=费用报销相关校验
        List<StacFormBillFeeItem> reimburseItems = items.stream()
                .filter(it -> StacBillFeeHandMethodEnum.FEE_PAY.getCode().equals(it.getHandMethod()))
                .toList();
        if (CollUtil.isNotEmpty(reimburseItems)) {
            List<Long> reimburseItemIds = reimburseItems.stream()
                    .map(StacFormBillFeeItem::getId)
                    .toList();
            // 查询本单报销关联信息
            List<DiffFormBillReimbRelation> reimbRelationList = new ArrayList<>();
            for (List<Long> part : ListUtil.partition(reimburseItemIds, 500)) {
                reimbRelationList.addAll(reimbRelationService.list(new LambdaQueryWrapper<DiffFormBillReimbRelation>()
                        .eq(DiffFormBillReimbRelation::getBillBusinessId, businessId)
                        .in(DiffFormBillReimbRelation::getBillItemId, part)
                        .eq(DiffFormBillReimbRelation::getDeleteFlag, 0)));
            }
            Map<Long, List<DiffFormBillReimbRelation>> relationMap = reimbRelationList.stream()
                    .collect(Collectors.groupingBy(DiffFormBillReimbRelation::getBillItemId));

            for (StacFormBillFeeItem item : reimburseItems) {
                BigDecimal itemIndex = item.getItemIndex();
                List<DiffFormBillReimbRelation> rels = relationMap.getOrDefault(item.getId(), Collections.emptyList());

                // 4、关联核销单号必填
                if (CollUtil.isEmpty(rels)) {
                    throw new ServiceException(MessageFormat.format(
                            "序号：{0}，未处理完成，请确认是否需报销/返还！", itemIndex));
                }
                // 4、解决金额必须=扣费金额/拆分金额
                BigDecimal targetAmount = item.getSplitAmount() != null ? item.getSplitAmount() : item.getDeductionAmount();
                BigDecimal resolvedAmount = NumberUtil.nullToZero(item.getResolvedAmount());
                if (NumberUtil.nullToZero(targetAmount).compareTo(resolvedAmount) != 0) {
                    throw new ServiceException(MessageFormat.format(
                            "序号：{0}，未处理完成，请确认是否需报销/返还！", itemIndex));
                }
                // 5、关联核销单号中支付方式=开具红字发票，特殊红字单号必填
                boolean existIssueRedInvoice = rels.stream().anyMatch(this::isIssueRedInvoicePayMethod);
                if (existIssueRedInvoice && StringUtils.isEmpty(item.getRelatedCreditInvoiceNo())) {
                    throw new ServiceException(MessageFormat.format(
                            "序号：{0}，支付方式为开具红字，未发起特殊红字流程！", itemIndex));
                }
            }
        }

        // 6、处理方式=结算单返还，待关联金额必须为 0
        List<BigDecimal> pendingAmountIdxList = items.stream()
                .filter(it -> StacBillFeeHandMethodEnum.SETTLEMENT_RETURN.getCode().equals(it.getHandMethod()))
                .filter(it -> {
                    BigDecimal targetAmount = it.getSplitAmount() != null ? it.getSplitAmount() : it.getDeductionAmount();
                    BigDecimal pending = NumberUtil.nullToZero(targetAmount).subtract(NumberUtil.nullToZero(it.getResolvedAmount()));
                    return pending.compareTo(BigDecimal.ZERO) != 0;
                })
                .map(StacFormBillFeeItem::getItemIndex)
                .toList();
        if (CollUtil.isNotEmpty(pendingAmountIdxList)) {
            throw new ServiceException(MessageFormat.format(
                    "序号：{0}，未处理完成，请关联返还数据！", pendingAmountIdxList));
        }

        return true;
    }

    /**
     * 判断关联核销单的支付方式是否为“开具红字发票”。
     * 识别策略：
     * 1、paymentMethod 编码包含 "I"/"RED" 前缀或关键字；
     * 2、paymentMethodTxt 描述中包含“红字”。
     */
    private boolean isIssueRedInvoicePayMethod(DiffFormBillReimbRelation relation) {
        if (relation == null) {
            return false;
        }
        String methodTxt = relation.getPaymentMethodTxt();
        if (StringUtils.isNotEmpty(methodTxt) && methodTxt.contains("红字")) {
            return true;
        }
        String method = relation.getPaymentMethod();
        return StringUtils.isNotEmpty(method)
                && (method.startsWith("I") || method.contains("RED") || method.contains("red"));
    }

    /**
     * 附件控制校验
     * <p>
     * 校验规则：
     * <pre>
     * 2.1 合同费用 且 合同条款扣费方式=有条件返利（01）且 达成条件需人工确认（01-是）时，
     *     必须上传返利达成依据（附件编码不为空 且 附件数量 > 0）
     *
     * 2.2 扣款类型=押金/保证金时，
     *     必须上传收款单据扫描件（附件编码不为空 且 附件数量 > 0）
     *     注：AI识别扫描件中客户名称一致、金额一致的校验为预留逻辑，当前由人工保证
     * </pre>
     *
     * @param commCcpHead 业务表头（含客户信息）
     * @param items       费用明细列表
     */
    private void checkAttachment(CommCcpHead commCcpHead, List<StacFormBillFeeItem> items) {
        for (StacFormBillFeeItem item : items) {
            BigDecimal itemIndex = item.getItemIndex();
            String deductionType = item.getDeductionType();

            // 2.1 合同费用 + 有条件返利(01) + 达成条件需人工确认(01)
            boolean isContractFee = StacBillFeeDeductionTypeEnum.CONTRACT_FEE.getCode().equals(deductionType);
            boolean isConditionalRebate = DiscountConstant.CONTRACT_COST_TYPE_01.equals(item.getContractTermsCostType());
            boolean needManualConfirm = "01".equals(item.getRebateNeedConfirm());
            if (isContractFee && isConditionalRebate && needManualConfirm) {
                if (StringUtils.isEmpty(item.getAttachmentId())
                        || item.getAttachmentNum() == null
                        || item.getAttachmentNum() <= 0) {
                    throw new ServiceException(MessageFormat.format(
                            "序号：{0} 合同费用有条件返利需人工确认达成，请上传返利达成依据附件！", itemIndex));
                }
            }

            // 2.2 扣款类型=押金/保证金
            boolean isDeposit = StacBillFeeDeductionTypeEnum.DEPOSIT.getCode().equals(deductionType);
            if (isDeposit) {
                if (StringUtils.isEmpty(item.getAttachmentId())
                        || item.getAttachmentNum() == null
                        || item.getAttachmentNum() <= 0) {
                    throw new ServiceException(MessageFormat.format(
                            "序号：{0} 扣款类型为押金/保证金，请上传收款单据扫描件附件！", itemIndex));
                }
                // TODO: AI识别预留占位
                // 当前由人工上传保证，后续可集成AI识别服务对扫描件中的客户名称（commCcpHead.getCustomer()）
                // 和金额（item.getSplitAmount() != null ? item.getSplitAmount() : item.getDeductionAmount()）进行自动核验
                log.info("押金/保证金附件已上传，序号={}，客户={}，金额={}，待AI识别核验",
                        itemIndex,
                        commCcpHead.getCustomer(),
                        item.getSplitAmount() != null ? item.getSplitAmount() : item.getDeductionAmount());
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean receiveContractWriteOffResult(PushBussSysDataDto data) {
        log.info("账扣流程接收记账凭证返回结果：{}", data);
        if (ObjectUtil.isEmpty(data) || ObjectUtil.isEmpty(data.getBody())) {
            log.error("账扣流程接收记账凭证返回结果为空！");
            return false;
        }
        PushBussSysDataDto.Result result = data.getBody();
        String businessId = result.getBusinessId();
        if (StringUtils.isEmpty(businessId)) {
            log.error("账扣流程接收记账凭证结果，业务单号为空！");
            return false;
        }
        String voucherStatus = result.getVoucherStatus();
        String uuid = result.getUuid();

        // NON_PUSH：已生成未推送，通知记账引擎可以推送 SAP
        if (VoucherConstant.VOUCHER_STATUS_NON_PUSH.equals(voucherStatus)) {
            remoteVoucherService.revBussOpr(new BussOperatorDto(uuid, businessId,
                    VoucherConstant.VOUCHER_TYPE_GL, VoucherConstant.OPERATE_TYPE_PUSH));
            return true;
        }

        // Step1：回写凭证表（belnr、gjahr、buzeiDb、buzeiCr、voucherCreateTime、msg）
        writeBackVoucherRecords(businessId, uuid, result);

        // Step2：解析当前凭证类型，初始记账时推进审批节点
        StacBillFeeVoucherTypeEnum currentType = resolveVoucherType(businessId, uuid);
        if (currentType == StacBillFeeVoucherTypeEnum.INITIAL) {
            completeInitialAcctNode(businessId, uuid, voucherStatus, result.getVoucherCode(), result.getVoucherYear());
        }

        // Step3：记账成功则判断是否触发下一阶段记账
        if (StringUtils.equals(VoucherConstant.VOUCHER_STATUS_ACCOUNT_SUCCESS, voucherStatus)
                && stacFormBillFeeVoucherService.isAllVouchersWrittenBack(businessId, currentType.getCode())) {
            // 多批次幂等保护：当前类型全部批次均已回写 belnr 才触发链式记账
            triggerNextAcctStage(businessId, currentType);
        }
        return true;
    }

    /**
     * 初始记账成功后，将账扣凭证信息回写至回款明细获取流程（acrc_form_payment_collection_zk）
     * <p>
     * 严控回写范围：仅回写本次凭证（uuid）实际涉及的 feeItemId 对应的 parentId，
     * 而非整个 businessId 下所有行项目的 parentId，避免多批次场景下误覆盖其他批次数据。
     * <ol>
     *   <li>通过 uuid 精确查出本次凭证记录，提取其 feeItemId 集合</li>
     *   <li>查询这些 feeItemId 对应的账扣费用明细中含 parentId 的行</li>
     *   <li>仅用这些 parentId 更新 acrc_form_payment_collection_zk</li>
     * </ol>
     *
     * @param businessId  账扣费用处理流程业务单号
     * @param uuid        本次记账申请uuid（精确定位本批次凭证记录）
     * @param voucherCode 账扣凭证编号
     * @param voucherYear 账扣凭证会计年度
     */
    private void writeBackZkVoucherToPaymentCollection(String businessId, String uuid,
                                                        String voucherCode, String voucherYear) {
        if (StringUtils.isEmpty(voucherCode) && StringUtils.isEmpty(voucherYear)) {
            log.warn("writeBackZkVoucherToPaymentCollection: 凭证编号和会计年度均为空，跳过回写，businessId={}", businessId);
            return;
        }
        // Step1：通过 uuid 精确查出本次批次凭证记录，提取关联的 feeItemId 集合
        List<StacFormBillFeeVoucher> voucherRecords = stacFormBillFeeVoucherService.queryByBusinessId(businessId, uuid);
        if (CollUtil.isEmpty(voucherRecords)) {
            log.info("writeBackZkVoucherToPaymentCollection: 未找到本次凭证记录，跳过回写，businessId={}, uuid={}", businessId, uuid);
            return;
        }
        List<Long> feeItemIds = voucherRecords.stream()
                .map(StacFormBillFeeVoucher::getFeeItemId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (CollUtil.isEmpty(feeItemIds)) {
            log.info("writeBackZkVoucherToPaymentCollection: 本次凭证记录均无 feeItemId，跳过回写，businessId={}, uuid={}", businessId, uuid);
            return;
        }
        // Step2：查询这些 feeItemId 对应的账扣费用明细中含 parentId 的行
        List<StacFormBillFeeItem> items = stacFormBillFeeItemService.list(
                new LambdaQueryWrapper<StacFormBillFeeItem>()
                        .in(StacFormBillFeeItem::getId, feeItemIds)
                        .isNotNull(StacFormBillFeeItem::getParentId));
        if (CollUtil.isEmpty(items)) {
            log.info("writeBackZkVoucherToPaymentCollection: 本次涉及行项目均无 parentId，跳过回写，businessId={}, uuid={}", businessId, uuid);
            return;
        }
        // Step3：严控 parentId 范围，仅更新本次凭证实际关联的回款明细获取流程账扣行
        List<Long> parentIds = items.stream()
                .map(StacFormBillFeeItem::getParentId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (CollUtil.isEmpty(parentIds)) {
            log.info("writeBackZkVoucherToPaymentCollection: parentIds 为空，跳过回写，businessId={}, uuid={}", businessId, uuid);
            return;
        }
        // 分批更新，每批不超过 1000 个，防止 Oracle IN 超限报错
        ListUtil.partition(parentIds, 1000).forEach(batch ->
                acrcFormPaymentCollectionZkService.update(
                        new LambdaUpdateWrapper<AcrcFormPaymentCollectionZk>()
                                .in(AcrcFormPaymentCollectionZk::getId, batch)
                                .set(AcrcFormPaymentCollectionZk::getBelnrZk, voucherCode)
                                .set(AcrcFormPaymentCollectionZk::getGjahrZk, voucherYear)));
        log.info("writeBackZkVoucherToPaymentCollection 完成，businessId={}, uuid={}, belnrZk={}, gjahrZk={}, 涉及 parentIds={}",
                businessId, uuid, voucherCode, voucherYear, parentIds);
    }

    /**
     * 回写账扣费用凭证表：将借贷项行项目号、分配、特别总账标识及公共字段写入预写凭证记录
     */
    private void writeBackVoucherRecords(String businessId, String uuid, PushBussSysDataDto.Result result) {
        List<StacFormBillFeeVoucher> voucherRecords = stacFormBillFeeVoucherService.queryByBusinessId(businessId, uuid);
        if (CollUtil.isEmpty(voucherRecords)) {
            return;
        }
        String voucherCode = result.getVoucherCode();
        String voucherYear = result.getVoucherYear();
        String errMsg = result.getErrMsg();
        String truncatedMsg = StringUtils.isNotEmpty(errMsg) ? StringUtils.substring(errMsg, 0, 200) : null;

        // 以 acctSeqNo 为 key 构建凭证记录索引（acctSeqNo 与推送时的 sourceItemId 一一对应）
        Map<Integer, StacFormBillFeeVoucher> voucherMap = voucherRecords.stream()
                .collect(Collectors.toMap(StacFormBillFeeVoucher::getAcctSeqNo, v -> v, (a, b) -> a));

        // 从借方明细提取 sourceItemId -> buzeiDb
        fillBuzei(voucherMap, result.getDebitDetailList(), true, truncatedMsg);
        // 从贷方明细提取 sourceItemId -> buzeiCr
        fillBuzei(voucherMap, result.getCreditDetailList(), false, truncatedMsg);

        // 统一回写公共字段
        Date now = new Date();
        voucherRecords.forEach(v -> {
            v.setBelnr(voucherCode);
            v.setGjahr(voucherYear);
            v.setVoucherCreateTime(now);
        });
        stacFormBillFeeVoucherService.updateBatchById(voucherRecords, 300);
        log.info("writeBackVoucherRecords 完成，businessId={}, belnr={}, gjahr={}, size={}",
                businessId, voucherCode, voucherYear, voucherRecords.size());
    }

    /**
     * 从借方/贷方明细列表中填充行项目号（buzeiDb 或 buzeiCr）、分配（zuonr）及特别总账标识（teshubiaoshiDb 或 teshubiaoshiCr）
     *
     * @param voucherMap  acctSeqNo -> 凭证记录
     * @param detailList  借方或贷方明细列表
     * @param isDebit     true=借方（写 buzeiDb 和 teshubiaoshiDb），false=贷方（写 buzeiCr 和 teshubiaoshiCr）
     * @param truncatedMsg 截断后的错误消息（null 表示无错误）
     */
    private void fillBuzei(Map<Integer, StacFormBillFeeVoucher> voucherMap,
                           List<Map<String, Object>> detailList,
                           boolean isDebit, String truncatedMsg) {
        if (CollUtil.isEmpty(detailList)) {
            return;
        }
        detailList.forEach(row -> {
            Object sourceItemIdVal = row.get("sourceItemId");
            Object itemNoVal = row.get("itemNo");
            if (sourceItemIdVal == null || itemNoVal == null) {
                return;
            }
            // sourceItemId 可能是逗号分隔的多个 id（汇总分录合并多行时）
            String[] sourceItemIds = sourceItemIdVal.toString().split(",");
            for (String sourceItemId : sourceItemIds) {
                String trimmedId = sourceItemId.trim();
                if (trimmedId.isEmpty()) {
                    continue;
                }
                StacFormBillFeeVoucher voucher = voucherMap.get(Integer.parseInt(trimmedId));
                if (voucher == null) {
                    continue;
                }
                if (isDebit) {
                    voucher.setBuzeiDb(itemNoVal.toString());
                } else {
                    voucher.setBuzeiCr(itemNoVal.toString());
                }
            // 回写分配（zuonr）
            Object zuonrVal = row.get("zuonr");
            if (zuonrVal != null) {
                voucher.setZuonr(zuonrVal.toString());
            }
            // 回写特别总账标识：借项 -> teshubiaoshiDb，贷项 -> teshubiaoshiCr
            Object teshubiaoshiVal = row.get("teshubiaoshi");
            if (teshubiaoshiVal != null) {
                if (isDebit) {
                    voucher.setTeshubiaoshiDb(teshubiaoshiVal.toString());
                } else {
                    voucher.setTeshubiaoshiCr(teshubiaoshiVal.toString());
                }
            }
                voucher.setMsg(truncatedMsg);
            }
        });
    }

    /**
     * 初始记账完成后：更新表头记账状态，推进审批流程等待节点，并严控地将本次凭证对应的账扣凭证信息回写至回款明细获取流程
     *
     * @param businessId  账扣费用处理流程业务单号
     * @param uuid        本次记账申请uuid（用于精确定位本批次凭证记录）
     * @param voucherStatus 记账结果状态
     * @param voucherCode 账扣凭证编号
     * @param voucherYear 账扣凭证会计年度
     */
    private void completeInitialAcctNode(String businessId, String uuid, String voucherStatus,
                                         String voucherCode, String voucherYear) {
        int acctSuccessFlag = StringUtils.equals(voucherStatus, VoucherConstant.VOUCHER_STATUS_ACCOUNT_SUCCESS) ? 1 : 0;
        stacFormBillFeeHeadService.update(new LambdaUpdateWrapper<StacFormBillFeeHead>()
                .eq(StacFormBillFeeHead::getBusinessId, businessId)
                .set(StacFormBillFeeHead::getZkAcctSuccessFlag, acctSuccessFlag));

        // 记账成功后，严控id地将本次凭证信息回写至回款明细获取流程（节点推进状态不影响回写）
        if (acctSuccessFlag == 1) {
            writeBackZkVoucherToPaymentCollection(businessId, uuid, voucherCode, voucherYear);
        }

        // 校验当前等待节点是否为账扣费用初始记账节点
        StacFormBillFeeHead latestHead = stacFormBillFeeHeadService.searchByBusinessId(businessId);
        if (latestHead == null || !StacFeeConstant.WAIT_NODE_INIT_FEE_ACCT.equals(latestHead.getCurrentWaitNodeId())) {
            log.warn("completeInitialAcctNode 当前等待节点非[{}]，跳过自动完成记账节点，businessId={}，当前节点ID={}",
                    StacFeeConstant.WAIT_NODE_INIT_FEE_ACCT, businessId,
                    latestHead == null ? null : latestHead.getCurrentWaitNodeId());
            return;
        }

        CommCcpHead ccpHead = commCcpHeadService.searchHeadByBusinessId(businessId);
        FlowTaskVo taskVo = new FlowTaskVo();
        taskVo.setFlowInstanceId(ccpHead.getFlowInstanceId());
        // 记账成功不进入 FOC 任务池，失败则进入
        taskVo.setIsFocPool(acctSuccessFlag == 1 ? CommonConstants.NO_FLAG : CommonConstants.YES_FLAG);
        try {
            if (processService.autoCompleteWaitTask(taskVo)) {
                log.info("completeInitialAcctNode 自动完成记账节点，businessId={}", businessId);
                stacFormBillFeeHeadService.update(new LambdaUpdateWrapper<StacFormBillFeeHead>()
                        .eq(StacFormBillFeeHead::getBusinessId, businessId)
                        .set(StacFormBillFeeHead::getCurrentWaitNodeId, null));
            } else {
                log.error("completeInitialAcctNode 自动完成记账节点失败，businessId={}", businessId);
            }
        } catch (Exception e) {
            log.error("completeInitialAcctNode 自动完成记账节点异常，businessId={}", businessId, e);
        }
    }

    /**
     * 记账成功且全部批次回写完毕后，按凭证类型触发下一阶段记账
     */
    private void triggerNextAcctStage(String businessId, StacBillFeeVoucherTypeEnum currentType) {
        switch (currentType) {
            case INITIAL:
                // 初始记账完成，无需触发后续记账（审批节点已在 completeInitialAcctNode 推进）
                break;
            case PROVISION:
                List<StacFormBillFeeItem> allItems = stacFormBillFeeItemService.list(
                        new LambdaQueryWrapper<StacFormBillFeeItem>()
                                .eq(StacFormBillFeeItem::getBusinessId, businessId)
                                .eq(StacFormBillFeeItem::getHasSplit, 0));
                if (needReverseRedoAcct(allItems)) {
                    log.info("triggerNextAcctStage 预提完成，触发过度记账，businessId={}", businessId);
                    handleFinalAcct(commCcpHeadService.searchHeadByBusinessId(businessId), StacBillFeeVoucherTypeEnum.TRANSITION);
                }
                break;
            case TRANSITION:
                log.info("triggerNextAcctStage 过度完成，触发重新记账，businessId={}", businessId);
                handleFinalAcct(commCcpHeadService.searchHeadByBusinessId(businessId), StacBillFeeVoucherTypeEnum.REDO);
                break;
            case REDO:
                // 全部记账完成，触发清账
                log.info("triggerNextAcctStage 所有记账阶段已完成，触发清账。businessId={}", businessId);
                handleFinalClear(commCcpHeadService.searchHeadByBusinessId(businessId), StacBillFeeVoucherTypeEnum.ERROR_TEMPORARY_DEDUCTION);
                break;
            default:
                break;
        }
    }

    @Override
    public List<StacFormBillFeeItem> queryReductionDiffBillFeeData(String businessId) {
        // 根据业务单号查询需发起扣费差异审批流程的数据（仅查询未发起过扣费差异审批流程的数据）
        // 扣款类型：错扣、暂扣款2种，且金额为负数
        List<StacFormBillFeeItem> output = stacFormBillFeeItemService.list(new LambdaQueryWrapper<StacFormBillFeeItem>()
                .eq(StacFormBillFeeItem::getBusinessId, businessId)
                .eq(StacFormBillFeeItem::getHasSplit, 0)
                .in(StacFormBillFeeItem::getDeductionType, StacFeeConstant.REDUCTION_DIFF_DEDUCTION_TYPE)
                .and(w -> w.isNull(StacFormBillFeeItem::getRelatedReductionNo)
                        .or(o -> o.eq(StacFormBillFeeItem::getRelatedReductionNo, "")))
                .and(w -> w.and(o ->
                                o.isNull(StacFormBillFeeItem::getSplitOriginalIndex)
                                        .lt(StacFormBillFeeItem::getDeductionAmount, 0))
                        .or(o -> o.isNotNull(StacFormBillFeeItem::getSplitOriginalIndex)
                                .lt(StacFormBillFeeItem::getSplitAmount, 0))
                )
                .orderByAsc(StacFormBillFeeItem::getItemIndex));
        if (CollUtil.isNotEmpty(output)) {
            // 清空：处理方式和原因分类
            output.forEach(o -> {
                o.setHandMethod(null);
                o.setHandMethodTxt(null);
                o.setReasonType(null);
                o.setReasonTypeTxt(null);
            });
        }
        return output;
    }

    @Override
    public Boolean checkReductionDiffData(List<StacFormBillFeeItem> items) {
        if (CollUtil.isEmpty(items)) {
            throw new ServiceException("校验数据为空！");
        }
        // 基础校验：扣款类型：错扣、暂扣款2种，且金额为负数
        List<BigDecimal> errorIndexList = items.stream()
                .filter(item -> !StacFeeConstant.REDUCTION_DIFF_DEDUCTION_TYPE.contains(item.getDeductionType()))
                .map(StacFormBillFeeItem::getItemIndex)
                .toList();
        if (CollUtil.isNotEmpty(errorIndexList)) {
            throw new ServiceException(MessageFormat.format("序号{0}扣款类型不符合发起扣费差异审批流程！", errorIndexList));
        }
        // 有审批完成的，返还true，有审批中的500错误。
        boolean output = false;
        // 过滤出：扣费差异审批流程单据号，并查询单据的流程状态
        List<String> relatedReductionNoList = items.stream()
                .map(StacFormBillFeeItem::getRelatedReductionNo).filter(StringUtils::isNotEmpty).toList();
        if (CollUtil.isNotEmpty(relatedReductionNoList)) {
            List<FlowInstance> flowInstances = acrcMdmService.queryProcStatusMap(relatedReductionNoList);
            if (CollUtil.isNotEmpty(flowInstances)) {
                // 按流程状态转换为MAP，key:流程状态编码，value:业务单号清单
                Map<String, List<String>> statusMap = flowInstances.stream()
                        .collect(Collectors.groupingBy(
                                FlowInstance::getStatus,
                                Collectors.mapping(FlowInstance::getBusinessId, Collectors.toList())
                        ));

                // 检查是否有审批中的流程  ProcessConstants.Status.IN_PROCESS.getState(),
                List<String> processingBusinessIds = statusMap.entrySet().stream()
                        .filter(entry -> StringUtils.equals(entry.getKey(), ProcessConstants.Status.IN_PROCESS.getState()))
                        .flatMap(entry -> entry.getValue().stream())
                        .toList();

                if (CollUtil.isNotEmpty(processingBusinessIds)) {
                    // 报错:序号XXX存在审批中的扣费差异审批流程
                    List<BigDecimal> errorReductionDiffIndexList = items.stream()
                            .filter(item -> processingBusinessIds.contains(item.getRelatedReductionNo()))
                            .map(StacFormBillFeeItem::getItemIndex)
                            .toList();
                    throw new ServiceException(MessageFormat.format("序号{0}存在审批中的扣费差异审批流程!", errorReductionDiffIndexList));
                }

                // 是否有审批完成的
                List<String> completedBusinessIds = statusMap.entrySet().stream()
                        .filter(entry -> StringUtils.equals(entry.getKey(), ProcessConstants.Status.COMPLETED.getState()))
                        .flatMap(entry -> entry.getValue().stream())
                        .toList();
                if (CollUtil.isNotEmpty(completedBusinessIds)) {
                    // 存在审批完成的，返回true
                    output = true;
                }
            }
        }
        return output;
    }

    @Override
    public StacFormBillFeeHead queryBusHead(String businessId) {
        return stacFormBillFeeHeadService.searchByBusinessId(businessId);
    }

    @Override
    public Boolean checkSplit(String checkType, StacFormBillFeeItem item) {
        // 解决状态 = 已解决时，不允许拆分
        if (item.getResolvedStatus() == 1) {
            throw new ServiceException("当前行为：已解决状态，不可拆分或删除拆分！");
        }
        //1、有扣费差异审批流，不允许拆分/删除，否则报错：存在错扣审批单号，不可拆分或删除
        if (StringUtils.isNotEmpty(item.getRelatedReductionNo())) {
            throw new ServiceException("存在错扣审批单号，不可拆分或删除！");
        }
        // 2、有关联报销单号时，不允许拆分
        if (StringUtils.isNotEmpty(item.getRelatedWriteOffNo())) {
            throw new ServiceException("关联核销单号时，不可拆分或删除！");
        }
        // 3、关联对账批次号有值时，不允许拆分
        if (StringUtils.isNotEmpty(item.getRelatedAccountBatchNo())) {
            throw new ServiceException("关联对账批次号有值时，不可拆分或删除！");
        }
        // 4、关联特殊红字单号
        if (StringUtils.isNotEmpty(item.getRelatedCreditInvoiceNo())) {
            throw new ServiceException("关联特殊红字单号有值时，不可拆分或删除！");
        }
        // 5、处理方式=关联返还且解决金额有值时，不可拆分/删除，报错：存在关联返还的数据，不可拆分或删除
        BigDecimal resolvedAmount = item.getResolvedAmount();
        if (StringUtils.equals(item.getHandMethod(), StacBillFeeHandMethodEnum.SETTLEMENT_RETURN.getCode())
                && resolvedAmount != null && resolvedAmount.compareTo(BigDecimal.ZERO) != 0) {
            throw new ServiceException("存在关联返还的数据，不可拆分或删除！");
        }
        // 6、有报销单时，不允许删除拆分
        if (StringUtils.equals(checkType, AcrcConstant.OP_TYPE_DELE)
                && StringUtils.isNotEmpty(item.getWriteOffNo())) {
            throw new ServiceException("存在报销单时，不可删除！");
        }
        // 7、存在报销单时，报销单状态全部为审批完成，可以拆分，否则报错：报销未完成，不可拆分
        if (StringUtils.isNotEmpty(item.getWriteOffNo())) {
            String businessId = item.getBusinessId();
            List<DiffFormBillReimbRelation> reimbList = reimbRelationService.list(new LambdaQueryWrapper<DiffFormBillReimbRelation>()
                    .eq(DiffFormBillReimbRelation::getBillBusinessId, businessId)
                    .eq(DiffFormBillReimbRelation::getBillItemId, item.getId())
                    .eq(DiffFormBillReimbRelation::getRelateType, 0));

            if (CollUtil.isNotEmpty(reimbList)
                    && !reimbList.stream().allMatch(x -> StringUtils.equals("审批完成", x.getProcStatus()))) {
                throw new ServiceException("报销未完成，不可拆分或删除!");
            }
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean confirmAcctBatch(Long itemId, List<StacFeeAcrcBatchVo> acctBatchData) {
        /*
            勾选后，点击确定，校验结算单含税金额是否与扣费金额一致，不一致则报错，一致将该对账批次号与该行费用建立关联关系									
            提交流程时，校验关联的对账批次号是否已开具红字发票，若已开具红字发票，自动清账；若未开具红字发票，则等待开具发票后再清账									
         */
        // 点击确定，校验结算单含税金额是否与扣费金额一致，不一致则报错
        if (CollUtil.isEmpty(acctBatchData)) {
            throw new ServiceException("请选择要关联的对账批次数据！");
        }
        StacFormBillFeeItem item = stacFormBillFeeItemService.getById(itemId);
        if (item == null) {
            throw new ServiceException("账扣费用明细行不存在！");
        }
        // 拆分原始行，不允许关联
        if (item.getHasSplit() == 1) {
            throw new ServiceException("该行已进行拆分，不允许关联！");
        }
        BigDecimal checkAmount = item.getSplitOriginalIndex() == null ? item.getDeductionAmount() : item.getSplitAmount();
        BigDecimal totalAmount = acctBatchData.stream()
                .map(StacFeeAcrcBatchVo::getStmtAmt)
                .filter(Objects::nonNull)
                .reduce(BigDecimal::add)
                .orElse(BigDecimal.ZERO);
        if (NumberUtil.nullToZero(checkAmount).compareTo(totalAmount) != 0) {
            throw new ServiceException("扣费金额与结算单含税金额不一致！");
        }
        // 入库：考虑有勾选后取消勾选的场景
        List<StacFormBillFeeRelatedBatch> relatedBatchList = relatedBatchService.list(new LambdaQueryWrapper<StacFormBillFeeRelatedBatch>()
                .eq(StacFormBillFeeRelatedBatch::getBusinessId, item.getBusinessId())
                .eq(StacFormBillFeeRelatedBatch::getItemIndex, item.getItemIndex()));
        if (CollUtil.isEmpty(relatedBatchList)) {
            List<StacFormBillFeeRelatedBatch> handleData = acctBatchData.stream()
                    .map(o -> {
                        StacFormBillFeeRelatedBatch relatedBatch = new StacFormBillFeeRelatedBatch();
                        relatedBatch.setBusinessId(item.getBusinessId());
                        relatedBatch.setItemIndex(item.getItemIndex());
                        relatedBatch.setRelatedBatchNo(o.getBatchNo());
                        relatedBatch.setDocNo(o.getDocNo());
                        relatedBatch.setStmtAmt(o.getStmtAmt());
                        return relatedBatch;
                    })
                    .toList();
            relatedBatchService.saveBatch(handleData, 300);
        } else {
            List<StacFormBillFeeRelatedBatch> handleData = new ArrayList<>();
            List<Long> deleteIds = new ArrayList<>();
            List<String> relatedBatchNoList = relatedBatchList.stream()
                    .map(StacFormBillFeeRelatedBatch::getRelatedBatchNo)
                    .filter(Objects::nonNull)
                    .toList();
            List<String> handleBatchNoList = acctBatchData.stream()
                    .map(StacFeeAcrcBatchVo::getBatchNo)
                    .toList();
            // 本次处理的对账批次，不含已存在的对账批次，删除
            relatedBatchList.forEach(o -> {
                if (!handleBatchNoList.contains(o.getRelatedBatchNo())) {
                    deleteIds.add(o.getId());
                }
            });
            // 本次处理的对账批次，已经存在的，不处理，只新增不存在的
            acctBatchData.forEach(o -> {
                if (!relatedBatchNoList.contains(o.getBatchNo())) {
                    StacFormBillFeeRelatedBatch relatedBatch = new StacFormBillFeeRelatedBatch();
                    relatedBatch.setBusinessId(item.getBusinessId());
                    relatedBatch.setItemIndex(item.getItemIndex());
                    relatedBatch.setRelatedBatchNo(o.getBatchNo());
                    relatedBatch.setDocNo(o.getDocNo());
                    relatedBatch.setStmtAmt(o.getStmtAmt());
                    handleData.add(relatedBatch);
                }
            });

            if (CollUtil.isNotEmpty(handleData)) {
                relatedBatchService.saveBatch(handleData, 300);
            }

            if (CollUtil.isNotEmpty(deleteIds)) {
                relatedBatchService.removeByIds(deleteIds);
            }
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String deleteContractTerm(Long itemId) {
        // 清空合同相关字段
        stacFormBillFeeItemService.update(new LambdaUpdateWrapper<StacFormBillFeeItem>()
                .eq(StacFormBillFeeItem::getId, itemId)
                .set(StacFormBillFeeItem::getContractTermsId, null)
                .set(StacFormBillFeeItem::getContractOrderId, null)
                .set(StacFormBillFeeItem::getContractTermsSubId, null)
                .set(StacFormBillFeeItem::getContractStartDate, null)
                .set(StacFormBillFeeItem::getContractEndDate, null)
                .set(StacFormBillFeeItem::getContractTermsType, null)
                .set(StacFormBillFeeItem::getContractTermsCostType, null)
                .set(StacFormBillFeeItem::getContractTermsSimplify, null)
                .set(StacFormBillFeeItem::getCsCode, null)
                .set(StacFormBillFeeItem::getCsName, null)
        );
        // 删除扣费数据
        StacFormBillFeeItem item = stacFormBillFeeItemService.getById(itemId);
        if (item != null) {
            deductDetailService.remove(new LambdaQueryWrapper<AcrcFormContractDeductDetail>()
                    .eq(AcrcFormContractDeductDetail::getBusinessId, item.getBusinessId())
                    .eq(AcrcFormContractDeductDetail::getItemId, itemId)
            );
        }
        return "删除合同条款成功";
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteAcctBatch(Long itemId) {
        StacFormBillFeeItem item = stacFormBillFeeItemService.getById(itemId);
        if (item == null) {
            throw new ServiceException("费用数据不存在");
        }
        return relatedBatchService.remove(new LambdaQueryWrapper<StacFormBillFeeRelatedBatch>()
                .eq(StacFormBillFeeRelatedBatch::getBusinessId, item.getBusinessId())
                .eq(StacFormBillFeeRelatedBatch::getItemIndex, item.getItemIndex()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String startCreditInvoice(List<StacFormBillFeeItem> items) {
        if (CollUtil.isEmpty(items)) {
            throw new ServiceException("请勾选费用行！");
        }
        // TODO: 校验费用行发起特殊红字流程的前置条件
        // 1、合同费用且费用类型为返利费用（deductionType=contractFee 且 costSubtype=01），无需校验
        // 2、其他费用需校验：报销单付款方式为开具红字发票，且已发起报销且报销单审批状态为审批完成，报销金额与扣费金额一致
        // for (StacFormBillFeeItem item : items) {
        //     boolean isContractFee = StacBillFeeDeductionTypeEnum.CONTRACT_FEE.getCode().equals(item.getDeductionType());
        //     boolean isRebateCost = "01".equals(item.getCostSubtype()); // 01-返利费用
        //     if (!isContractFee || !isRebateCost) {
        //         // 非合同费用+返利费用，需校验报销单条件
        //         // 校验逻辑待实现：查询关联报销单，校验付款方式、审批状态、金额一致性
        //     }
        // }
        // 校验是否存在已发起且未作废的特殊红字流程
        List<String> existCreditInvoiceNos = items.stream()
                .map(StacFormBillFeeItem::getRelatedCreditInvoiceNo)
                .filter(StringUtils::isNotEmpty)
                .distinct()
                .toList();
        if (CollUtil.isNotEmpty(existCreditInvoiceNos)) {
            Map<String, String> procStatusMap = BatchFormUtils.getProcStatus(existCreditInvoiceNos);
            for (StacFormBillFeeItem item : items) {
                String creditInvoiceNo = item.getRelatedCreditInvoiceNo();
                if (StringUtils.isNotEmpty(creditInvoiceNo)) {
                    StacFormCreditInvoiceHead creditInvoiceHead = stacFormCreditInvoiceHeadService.getBusinessHeadData(creditInvoiceNo);
                    if (creditInvoiceHead != null) {
                        String procStatus = procStatusMap.get(creditInvoiceNo);
                        if (!ProcessConstants.Status.CANCELED.getState().equals(procStatus)) {
                            throw new ServiceException("该行费用已发起过特殊红字流程，不可重复发起");
                        }
                    }
                }
            }
        }
        // 先批量更新明细数据
        stacFormBillFeeItemService.updateBatchById(items);
        // 将所有勾选行一起发起特殊红字流程
        String creditInvoiceNo = startNewCreditInvoiceProc(items);
        // 批量更新关联特殊红字单号，并赋值处理方式
        for (StacFormBillFeeItem item : items) {
            item.setRelatedCreditInvoiceNo(creditInvoiceNo);
            resolveHandMethod(item, StacBillFeeHandMethodSetTypeEnum.CONTRACT_JT);
        }
        stacFormBillFeeItemService.updateBatchById(items);
        return creditInvoiceNo;
    }

    /**
     * @Description 根据多行账扣费用行构建并发起特殊红字流程
     * @param items 账扣费用行列表
     * @return java.lang.String 新建的特殊红字流程单据号
     */
    private String startNewCreditInvoiceProc(List<StacFormBillFeeItem> items) {
        StacFormBillFeeItem first = items.getFirst();
        CommCcpHead billFeeHead = commCcpHeadService.searchHeadByBusinessId(first.getBusinessId());
        if (billFeeHead == null) {
            throw new ServiceException(MessageFormat.format("未找到账扣费用单据号{0}的公共表头数据", first.getBusinessId()));
        }
        // 构建特殊红字流程的公共表头（继承账扣费用单的销售组织/事业部/客户等维度信息）
        CommCcpHead creditHead = new CommCcpHead();
        creditHead.setSalesOrg(billFeeHead.getSalesOrg());
        creditHead.setSalesOrgTxt(billFeeHead.getSalesOrgTxt());
        creditHead.setBu(billFeeHead.getBu());
        creditHead.setBuTxt(billFeeHead.getBuTxt());
        creditHead.setCustomer(billFeeHead.getCustomer());
        creditHead.setCustomerTxt(billFeeHead.getCustomerTxt());
        creditHead.setBukrs(billFeeHead.getBukrs());
        creditHead.setBukrsTxt(billFeeHead.getBukrsTxt());
        creditHead.setParentBusinessId(first.getBusinessId());
        // 设置申请人信息（取当前账号信息）
        SysUser sysUser = null;
        RemoteUserService userService = SpringUtils.getBean(RemoteUserService.class);
        R<SysUser> userByAd = userService.getUserByAd(SecurityUtils.getUsername(), SecurityConstants.INNER);
        if (ObjectUtil.isNotEmpty(userByAd.getData())) {
            sysUser = userByAd.getData();
        }
        if (sysUser != null) {
            creditHead.setDepartment(sysUser.getDeptId());
            creditHead.setDepartmentTxt(sysUser.getDeptName());
            creditHead.setApplicant(sysUser.getUserHrId());
            creditHead.setApplicantTxt(sysUser.getUserFullName());
            creditHead.setCreateBy(sysUser.getUserName());
            creditHead.setCreateByTxt(sysUser.getUserFullName());
        }
        // 构建所有行的账扣信息行
        List<StacFormCreditInvoiceDeduction> deductionList = items.stream().map(item -> {
            StacFormCreditInvoiceDeduction deduction = new StacFormCreditInvoiceDeduction();
            deduction.setBillingDeductionName(item.getDeductionName());
            deduction.setDeductionAmountInclTax(item.getDeductionAmount());
            deduction.setDeductionBillNo(item.getDeductionNo());
            deduction.setSettlementNo(item.getDocNo());
            deduction.setDeductionRemarks(item.getDeductionRemark());
            deduction.setCsCode(item.getCsCode());
            deduction.setCsText(item.getCsName());
            deduction.setContractTermsId(item.getContractTermsId());
            deduction.setContractTermsSubId(item.getContractTermsSubId());
            deduction.setContractOrderId(item.getContractOrderId());
            deduction.setLittleBudgetId(item.getCostSubtype());
            deduction.setLittleBudgetTxt(item.getCostSubtypeTxt());
            deduction.setKkber(item.getKkber());
            return deduction;
        }).toList();
        // 构建特殊红字流程DTO并发起
        StacFormCreditInvoiceDto dto = new StacFormCreditInvoiceDto();
        dto.setHeadData(creditHead);
        dto.setDeductionData(deductionList);
        return stacCreditInvoiceService.create(dto);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String deleteCreditInvoice(Long itemId) {
        StacFormBillFeeItem item = stacFormBillFeeItemService.getById(itemId);
        if (item == null) {
            throw new ServiceException("账扣费用行项目数据不存在！");
        }
        // 清空特殊红字单号
        item.setRelatedCreditInvoiceNo(null);
        stacFormBillFeeItemService.updateById(item);
        // 特殊红字单号全部删除后清空处理方式
        resolveHandMethod(item, StacBillFeeHandMethodSetTypeEnum.CLEAR_CREDIT);
        return null;
    }

    @Override
    public String relateReturnConfirm(String businessId, StacFeeRelateReturnDto data) {
        List<StacFormBillFeeItem> items = data.getItems();
        List<StacFormBillFeeItem> relateItems = data.getRelateItems();
        if (CollUtil.isEmpty(items)) {
            throw new ServiceException("费用数据不能为空");
        }
        if (CollUtil.isEmpty(relateItems)) {
            throw new ServiceException("关联数据不能为空");
        }
        int itemSize = items.size();
        int relateItemSize = relateItems.size();
        if (itemSize > 1 && relateItemSize > 1) {
            throw new ServiceException("只能多行费用关联一行返还，或者一行费用关联多行返还");
        }
        CommCcpHead head = commCcpHeadService.searchHeadByBusinessId(businessId);
        if (head == null) {
            throw new ServiceException("未找到对应的业务单");
        }

        // 实时从 DB 加载并刷新 resolvedAmount，确保剩余可关联金额准确（避免使用前端旧数据）
        List<StacFormBillFeeItem> freshItems = reloadAndRefreshItems(items);
        List<StacFormBillFeeItem> freshRelateItems = reloadAndRefreshItems(relateItems);

        // 按需求规则进行分摊/占用计算
        List<DiffFormFeeAssociation> handleData = new ArrayList<>();
        if (itemSize > 1 && relateItemSize == 1) {
            // 多行关联一行：和合计未解决金额相同符号的行排上面，按顺序分摊关联行的可用金额
            handleData.addAll(allotMultiItemsToOneRelate(head, freshItems, freshRelateItems.getFirst()));
        } else if (itemSize == 1 && relateItemSize > 1) {
            // 一行关联多行：先占用绝对值小的关联行
            handleData.addAll(allotOneItemToMultiRelates(head, freshItems.getFirst(), freshRelateItems));
        } else {
            // 一行关联一行
            DiffFormFeeAssociation single = allotOneToOne(head, freshItems.getFirst(), freshRelateItems.getFirst());
            if (single != null) {
                handleData.add(single);
            }
        }
        if (CollUtil.isNotEmpty(handleData)) {
            feeAssociationService.saveBatch(handleData, 300);
        }
        return "处理成功";
    }

    /**
     * 重新加载行项目并刷新解决金额（resolvedAmount），保证剩余可关联金额计算准确。
     */
    private List<StacFormBillFeeItem> reloadAndRefreshItems(List<StacFormBillFeeItem> items) {
        List<Long> ids = items.stream()
                .map(StacFormBillFeeItem::getId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (CollUtil.isEmpty(ids)) {
            throw new ServiceException("行项目数据缺少 id");
        }
        Map<Long, StacFormBillFeeItem> dbMap = stacFormBillFeeItemService.listByIds(ids).stream()
                .peek(this::resolveStatusAndAmount)
                .collect(Collectors.toMap(StacFormBillFeeItem::getId, Function.identity()));
        return items.stream()
                .map(it -> {
                    StacFormBillFeeItem fresh = dbMap.get(it.getId());
                    if (fresh == null) {
                        throw new ServiceException(MessageFormat.format("行项目（id={0}）不存在", it.getId()));
                    }
                    fresh.setBu(it.getBu());
                    return fresh;
                })
                .toList();
    }

    /**
     * 多行费用关联一行返还：
     * 1) 计算每行剩余未解决金额、合计未解决金额；
     * 2) 按 “和合计未解决金额相同符号” 排在上面排序；
     * 3) 关联行可用金额取相反数后按顺序分摊给费用行。
     */
    private List<DiffFormFeeAssociation> allotMultiItemsToOneRelate(CommCcpHead head,
                                                                    List<StacFormBillFeeItem> items,
                                                                    StacFormBillFeeItem relItem) {
        List<DiffFormFeeAssociation> result = new ArrayList<>();
        BigDecimal totalUnresolved = items.stream()
                .map(this::calcRestAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int totalSign = totalUnresolved.signum();
        // 同合计符号的行排上面；同符号组内按绝对值从大到小排，更利于消化
        List<StacFormBillFeeItem> sortedItems = items.stream()
                .sorted((a, b) -> {
                    int sa = calcRestAmount(a).signum();
                    int sb = calcRestAmount(b).signum();
                    boolean aMatch = totalSign != 0 && sa == totalSign;
                    boolean bMatch = totalSign != 0 && sb == totalSign;
                    if (aMatch && !bMatch) {
                        return -1;
                    }
                    if (!aMatch && bMatch) {
                        return 1;
                    }
                    return calcRestAmount(b).abs().compareTo(calcRestAmount(a).abs());
                })
                .toList();

        // 关联行可用金额（取相反数：要把它分摊给和扣费符号一致的费用行）
        BigDecimal remainAvailable = calcRestAmount(relItem).negate();
        for (StacFormBillFeeItem fee : sortedItems) {
            if (remainAvailable.signum() == 0) {
                break;
            }
            BigDecimal restAmt = calcRestAmount(fee);
            BigDecimal allot = computeAllot(restAmt, remainAvailable);
            if (allot.signum() != 0) {
                result.add(buildAssociation(head, fee, relItem, allot));
                remainAvailable = remainAvailable.subtract(allot);
            }
        }
        return result;
    }

    /**
     * 一行费用关联多行返还：先占用绝对值小的关联行。
     */
    private List<DiffFormFeeAssociation> allotOneItemToMultiRelates(CommCcpHead head,
                                                                    StacFormBillFeeItem fee,
                                                                    List<StacFormBillFeeItem> relateItems) {
        List<DiffFormFeeAssociation> result = new ArrayList<>();
        // 关联行按可用金额绝对值升序排序：先占用绝对值小的行
        List<StacFormBillFeeItem> sortedRelates = relateItems.stream()
                .sorted(Comparator.comparing(it -> calcRestAmount(it).abs()))
                .toList();
        BigDecimal feeRest = calcRestAmount(fee);
        for (StacFormBillFeeItem rel : sortedRelates) {
            if (feeRest.signum() != 0) {
                BigDecimal relAvailableForFee = calcRestAmount(rel).negate();
                if (relAvailableForFee.signum() != 0) {
                    BigDecimal allot = computeAllot(feeRest, relAvailableForFee);
                    if (allot.signum() != 0) {
                        result.add(buildAssociation(head, fee, rel, allot));
                        feeRest = feeRest.subtract(allot);
                    }
                }
            } else {
                break;
            }
        }
        return result;
    }

    /**
     * 一行关联一行。
     */
    private DiffFormFeeAssociation allotOneToOne(CommCcpHead head,
                                                 StacFormBillFeeItem fee,
                                                 StacFormBillFeeItem rel) {
        BigDecimal feeRest = calcRestAmount(fee);
        BigDecimal relAvailableForFee = calcRestAmount(rel).negate();
        if (feeRest.signum() == 0 || relAvailableForFee.signum() == 0) {
            return null;
        }
        BigDecimal allot = computeAllot(feeRest, relAvailableForFee);
        if (allot.signum() == 0) {
            return null;
        }
        return buildAssociation(head, fee, rel, allot);
    }

    /**
     * 计算行项目剩余未解决金额：有效金额（拆分金额优先，否则扣费金额）- 已解决金额。
     */
    private BigDecimal calcRestAmount(StacFormBillFeeItem item) {
        BigDecimal base = item.getSplitOriginalIndex() == null
                ? NumberUtil.nullToZero(item.getDeductionAmount())
                : NumberUtil.nullToZero(item.getSplitAmount());
        BigDecimal resolved = NumberUtil.nullToZero(item.getResolvedAmount());
        return base.subtract(resolved);
    }

    /**
     * 在费用行剩余金额(restAmt)和待分配金额(remainAvailable)之间计算本次实际分摊金额。
     * 二者必须同符号才有可分摊量；分摊方向取 restAmt 的符号，金额取两者绝对值的较小值。
     */
    private BigDecimal computeAllot(BigDecimal restAmt, BigDecimal remainAvailable) {
        if (restAmt.signum() == 0 || remainAvailable.signum() == 0) {
            return BigDecimal.ZERO;
        }
        if (restAmt.signum() != remainAvailable.signum()) {
            // 符号不一致，无法分摊给当前行
            return BigDecimal.ZERO;
        }
        BigDecimal allotAbs = restAmt.abs().min(remainAvailable.abs());
        return restAmt.signum() > 0 ? allotAbs : allotAbs.negate();
    }

    /**
     * 构建一条关联返还记录。currAmount 为本次实际分摊金额。
     */
    private DiffFormFeeAssociation buildAssociation(CommCcpHead head,
                                                    StacFormBillFeeItem item,
                                                    StacFormBillFeeItem relItem,
                                                    BigDecimal currAmount) {
        DiffFormFeeAssociation association = new DiffFormFeeAssociation();
        // 销售组织代码，事业部代码，客户代码，业务单号，行项目序号，费用金额
        association.setSalesOrg(head.getSalesOrg());
        association.setBu(head.getBu());
        association.setCust(head.getCustomer());
        association.setBusinessId(head.getBusinessId());
        association.setItemIndex(new BigDecimal(item.getId()));
        association.setFeeAmount(item.getDeductionAmount());

        // 关联业务单号，关联行项目序号，关联行的费用金额，当前已被关联金额，本次返还金额
        association.setRelationBusId(relItem.getBusinessId());
        association.setRelationItemIndex(new BigDecimal(relItem.getId()));
        association.setReFeeAmount(relItem.getDeductionAmount());
        association.setPaidAmount(BigDecimal.ZERO);
        association.setCurrAmount(currAmount);

        // 关联侧：事业部、行项目序号、费用名称、扣费金额含税、拆分金额
        association.setRelationBu(relItem.getBu());
        association.setRelationItemSeq(relItem.getItemIndex());
        association.setRelationExpenseName(relItem.getDeductionName());
        association.setRelationBuckleAmount(relItem.getDeductionAmount());
        association.setRelationSplitAmount(relItem.getSplitAmount());

        // 主侧：行项目序号、费用名称、扣费金额含税、拆分金额
        association.setItemSeq(item.getItemIndex());
        association.setExpenseName(item.getDeductionName());
        association.setBuckleAmount(item.getDeductionAmount());
        association.setSplitAmount(item.getSplitAmount());
        return association;
    }

    private void saveReimbProcInfo(String reimburseBizId, String procType, String actApplyNo,
                                   List<BillDiscountApplyFormInfoDto> actDataList,
                                   List<StacFormBillFeeItem> items) {
        List<DiffFormBillReimbRelation> list = new ArrayList<>();
        // E02/E17 下取第一条 actData 的 expenseType，用于判断直销费还是营销费用
        String actExpenseType = CollUtil.isNotEmpty(actDataList) ? actDataList.getFirst().getExpenseType() : null;
        for (StacFormBillFeeItem billItem : items) {
            DiffFormBillReimbRelation relation = new DiffFormBillReimbRelation();
            relation.setBillBusinessId(billItem.getBusinessId());
            relation.setBillItemId(billItem.getId());
            relation.setReimbBusinessId(reimburseBizId);
            relation.setReimbProcType(procType);
            relation.setDeleteFlag(0);
            relation.setProcStatus("草稿");
            relation.setActApplyNo(actApplyNo);
            // 赋値费用类型
            billItem.setCostCategory(resolveCostCategory(billItem, procType, actExpenseType));
            list.add(relation);
        }
        reimbRelationService.saveOrUpdateBatch(list);
        log.info("报销成功，更新行项目信息{}", items);
        stacFormBillFeeItemService.saveOrUpdateBatch(items);
    }

    private Fssc2ProcessFormVO convertReimburseData(CommCcpHead head, boolean isE8, ReimburseDataVO data) {
        Fssc2ProcessFormVO formVO = new Fssc2ProcessFormVO();
        formVO.setSourceSystem(SystemIdConstants.CCP3);
        formVO.setOperationType("0");
        formVO.setBusinessId(null);
        // 费用数据
        List<StacFormBillFeeItem> stacBillFeeItems = data.getStacBillFeeItems();
        StacFormBillFeeItem stacBillFeeFirstItem = stacBillFeeItems.getFirst();
        BigDecimal totalAmount = stacBillFeeItems.stream()
                .map(i -> i.getSplitOriginalIndex() != null ? i.getSplitAmount() : i.getDeductionAmount())
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        // 重新查询：凭证号
        List<Long> voucherItemIdList = stacBillFeeItems.stream()
                .map(item -> item.getSplitOriginalId() == null ? item.getId() : item.getSplitOriginalId())
                .distinct().toList();
        Map<Long, StacFormBillFeeVoucher> voucherMap = stacFormBillFeeVoucherService.list(new LambdaQueryWrapper<StacFormBillFeeVoucher>()
                        .eq(StacFormBillFeeVoucher::getVoucherType, 1)
                        .in(StacFormBillFeeVoucher::getFeeItemId, voucherItemIdList))
                .stream()
                .collect(Collectors.toMap(StacFormBillFeeVoucher::getFeeItemId, Function.identity(), (v1, v2) -> v1));
        //通用单据抬头数据
        Fssc2ProcessFormHead formHead = getFssc2ProcessFormHead(totalAmount, head, stacBillFeeFirstItem);
        formVO.setFormHead(formHead);
        // 付款方式都默认：01-账扣
        formHead.setPaymentMethod(DiscountConstant.PAYMENT_METHOD_O1);
        //付款明细
        List<Fssc2ProcessPayment> paymentDetail = new ArrayList<>();
        paymentDetail.add(getFssc2ProcessPayment(head, totalAmount));
        formVO.setPaymentDetail(paymentDetail);
        // 账扣凭证信息
        List<Fssc2StacDeductionVoucher> meOutstandDetail = new ArrayList<>();
        stacBillFeeItems.forEach(item -> {
            Fssc2StacDeductionVoucher deductionVoucher = new Fssc2StacDeductionVoucher();
            // 公司编码
            deductionVoucher.setCompanyCode(head.getBukrs());
            // 供应商/客户编码
            deductionVoucher.setVendor(head.getCustomer());
            // 凭证信息
            StacFormBillFeeVoucher voucher = voucherMap.get(item.getSplitOriginalId() == null ? item.getId() : item.getSplitOriginalId());
            if (voucher != null) {
                deductionVoucher.setVoucherNo(voucher.getBelnr());
                // 凭证行项目号-借项凭证号：需要处理下，3位数不够补齐前导零
                if (StringUtils.isNotEmpty(voucher.getBuzeiDb())) {
                    deductionVoucher.setVoucherItemNo(StringUtils.leftPad(voucher.getBuzeiDb(), 3, "0"));
                }
                // 财年
                deductionVoucher.setVoucherYear(voucher.getGjahr());
            }
            // 本次核销金额
            deductionVoucher.setVerAmount(getItemEffectiveAmount(item));
            meOutstandDetail.add(deductionVoucher);
        });

        if (isE8) {
            // E18没有活动单
            formHead.setProcType("E18");
            //单据明细(动态节点)
            Fssc2ProcessFormDetail formDetail = new Fssc2ProcessFormDetail();
            formDetail.setMeOutstandDetail(meOutstandDetail);
            formVO.setFormDetail(formDetail);
        } else {
            // 首行活动单
            BillDiscountApplyFormInfoDto actData = data.getActData().getFirst();
            String procType = handlePayProcType(head, actData.getProcType());
            formHead.setProcType(procType);

            //个性化抬头字段
            Fssc2ProcessFormHeadEx additionalHead = new Fssc2ProcessFormHeadEx();
            Fssc2ProcessMeHead meHead = new Fssc2ProcessMeHead();
            meHead.setApplyNo(actData.getApplyNo());
            additionalHead.setMeHead(meHead);
            formVO.setAdditionalHead(additionalHead);

            //单据明细(动态节点)
            Fssc2ProcessFormDetail formDetail = getReimbDetail(data.getStacBillFeeItems(), head, data.getActData());
            // 账扣凭证信息
            formDetail.setMeOutstandDetail(meOutstandDetail);
            formVO.setFormDetail(formDetail);
        }
        return formVO;
    }

    private Fssc2ProcessFormDetail getReimbDetail(List<StacFormBillFeeItem> billItems,
                                                  CommCcpHead head,
                                                  List<BillDiscountApplyFormInfoDto> actList) {
        BillDiscountApplyFormInfoDto actFirst = actList.getFirst();
        StacFormBillFeeItem itemfirst = billItems.getFirst();
        Fssc2ProcessFormDetail formDetail = new Fssc2ProcessFormDetail();

        //报销明细信息
        String reimbProcType = actFirst.getProcType();
        String expenseType = actFirst.getExpenseType();
        if (DiscountConstant.FSSC2_PROC_TYPE_E07.equals(reimbProcType)) {
            List<Fssc2PromReimbDetail> promReimbDetails = new ArrayList<>();
            int seqNo = 1;
            for (BillDiscountApplyFormInfoDto actData : actList) {
                Fssc2PromReimbDetail reimbDetail = buildPromReimbDetail(head, itemfirst, actData);
                reimbDetail.setSeqNo("" + seqNo++);
                promReimbDetails.add(reimbDetail);
            }
            // 基本促销费明细(E07)
            formDetail.setPromReimbDetails(promReimbDetails);
        } else if (DiscountConstant.FSSC2_PROC_TYPE_E11.equals(reimbProcType)) {
            List<Fssc2MkActvDetail> mkActvDetails = new ArrayList<>();
            for (BillDiscountApplyFormInfoDto actData : actList) {
                Fssc2MkActvDetail mkActvDetail = buildMkActvDetail(head, actData);
                mkActvDetails.add(mkActvDetail);
            }
            // E11营销活动明细
            formDetail.setMkActvDetails(mkActvDetails);
        } else if (DiscountConstant.FSSC2_PROC_TYPE_E02.equals(reimbProcType) ||
                DiscountConstant.FSSC2_PROC_TYPE_E17.equals(reimbProcType)) {
            if (DiscountConstant.FSSC2_EXPENSE_TYPE_DS.equals(expenseType)) {
                List<Fssc2DirectSaleDetail> directSaleDetails = new ArrayList<>();
                int seqNo = 1;
                for (BillDiscountApplyFormInfoDto actData : actList) {
                    Fssc2DirectSaleDetail saleDetail = buildDirectSaleDetail(head, itemfirst, actData);
                    saleDetail.setSeqNo("" + seqNo++);
                    directSaleDetails.add(saleDetail);
                }
                // 直销费明细(E02/E17)
                formDetail.setDirectSaleDetails(directSaleDetails);
            } else if (DiscountConstant.FSSC2_EXPENSE_TYPE_PT.equals(expenseType)) {
                List<Fssc2PromDetail> promptDetails = new ArrayList<>();
                for (BillDiscountApplyFormInfoDto actData : actList) {
                    Fssc2PromDetail promptDetail = buildPromDetail(head, actData);
                    promptDetails.add(promptDetail);
                }
                // 促销费明细(E02/E17)
                formDetail.setPromptDetails(promptDetails);
            }
        }
        return formDetail;
    }

    private static Fssc2PromDetail buildPromDetail(CommCcpHead head,
                                                   BillDiscountApplyFormInfoDto actData) {
        Fssc2PromDetail detail = new Fssc2PromDetail();
        //单据号
        detail.setBusinessId(null);
        //流程类型
        detail.setProcType(null);
        //业务线
        detail.setBusinessLineCode(null);
        //业务线描述
        detail.setBusinessLineTxt(null);
        //kmis活动申请单ID
        detail.setActvApplyId(actData.getApplyId());
        //kmis活动申请单号
        detail.setActvApplyNo(actData.getApplyNo());
        //kmis促销费明细ID
        detail.setActvPromDetailId(actData.getApplyDetailId());
        //kmis促销费明细编号
        detail.setActvPromDetailNo(actData.getApplyDetailNo());
        //产线
        detail.setPrdLine(null);
        //产线描述
        detail.setPrdLineTxt(null);
        //品牌
        detail.setBrand(null);
        //品牌描述
        detail.setBrandTxt(null);
        //品种
        detail.setVariety(null);
        //品种描述
        detail.setVarietyTxt(null);
        //规格
        detail.setSpec(null);
        //规格描述
        detail.setSpecTxt(null);
        //终端促销价
        detail.setPromPrice(null);
        //A（我司承担金额）
        detail.setAppoAmount(null);
        //维度
        detail.setDimension(null);
        //维度描述
        detail.setDimensionTxt(null);
        //渠道
        detail.setChannel(null);
        //渠道描述
        detail.setChannelTxt(null);
        //归属项目组
        detail.setProjGroup(null);
        //归属项目组描述
        detail.setProjGroupTxt(null);
        //标准系统
        detail.setSystem(null);
        //标准系统描述
        detail.setSystemTxt(null);
        //费用分摊类型
        detail.setAppoType(null);
        //费用分摊类型描述
        detail.setAppoTypeTxt(null);
        //分摊比例
        detail.setAppoInfo(null);
        //预算金额
        detail.setBudgetAmount(null);
        //收款人类型
        detail.setVendorType(null);
        //收款人
        detail.setVendor(head.getCustomer());
        //收款人描述
        detail.setVendorTxt(head.getCustomerTxt());
        //费用投入大类
        detail.setBigClass(null);
        //费用投入大类描述
        detail.setBigClassTxt(null);
        //费用投入中类
        detail.setMiddleClass(null);
        //费用投入中类描述
        detail.setMiddleClassTxt(null);
        //费用投入小类
        detail.setLittleClass(null);
        //费用投入小类描述
        detail.setLittleClassTxt(null);
        //活动开始日期
        detail.setActvStartDate(actData.getApplyStartDate());
        //活动结束日期
        detail.setActvEndDate(actData.getApplyEndDate());
        //实际开始日期
        detail.setActualStartDate(null);
        //实际结束日期
        detail.setActualEndDate(null);
        //报销说明
        detail.setReimbDesc(null);
        //数量
        detail.setQuantity(null);
        //单价
        detail.setUnitPrice(null);
        //报销金额
        detail.setReimbAmount(null);
        //税率
        detail.setTaxRate(null);
        //税率描述
        detail.setTaxRateTxt(null);
        //税码
        detail.setTaxCode(null);
        //税额
        detail.setTaxAmount(null);
        //报销金额（不含税）
        detail.setReimbAmountNoTax(null);
        //促销品领用方式
        detail.setReceiveMethod(null);
        //促销品领用方式描述
        detail.setReceiveMethodTxt(null);
        //保存的活动变更单ID
        detail.setRefActvApplyId(null);
        //保存的活动变更单号
        detail.setRefActvApplyNo(null);
        //票税金额
        detail.setVirtualInvoiceTaxAmount(null);
        //表单类型
        detail.setActPromReimbType(null);
        //赠品物料ID
        detail.setGiftMaterialID(null);
        //赠品物料Code
        detail.setGiftMaterialCode(null);
        //赠品物料描述
        detail.setGiftMaterialDesc(null);
        //数量
        detail.setGiftNumber(null);
        //标准单价
        detail.setStandardPrice(null);
        //纠偏金额
        detail.setCorrectionAmount(null);
        //打包营销费用投入类型标识
        detail.setRefIDLastYear(null);
        //产线编码
        detail.setPrdLineCode(null);
        //品牌Code
        detail.setBrandCode(null);
        //品种Code
        detail.setVarietyCode(null);
        //归属项目组Code
        detail.setProjGroupCode(null);
        //促销项目类型ID
        detail.setSpItemTypeID(null);
        //促销项目类型名称
        detail.setSpItemTypeName(null);
        //子单单号
        detail.setSubBusinessId(null);
        //业务线ID
        detail.setBusinessLineId(null);
        //原始报销金额
        detail.setOrgReimbAmount(null);
        return detail;
    }

    private static Fssc2DirectSaleDetail buildDirectSaleDetail(CommCcpHead head,
                                                               StacFormBillFeeItem item,
                                                               BillDiscountApplyFormInfoDto actData) {
        Fssc2DirectSaleDetail detail = new Fssc2DirectSaleDetail();
        //单据号
        detail.setBusinessId(null);
        //流程类型
        detail.setProcType(null);
        //业务线
        detail.setBusinessLineCode(null);
        //业务线
        detail.setBusinessLineTxt(null);
        //kmis活动申请单ID
        detail.setActvApplyId(actData.getApplyId());
        //kmis活动申请单号
        detail.setActvApplyNo(actData.getApplyNo());
        //kmis直销费明细ID
        detail.setActvDsDetailId(actData.getApplyDetailId());
        //kmis直销费明细编号
        detail.setActvDsDetailNo(actData.getApplyDetailNo());
        //产线
        detail.setPrdLine(null);
        //产线描述
        detail.setPrdLineTxt(null);
        //标准系统
        detail.setSystem(null);
        //标准系统描述
        detail.setSystemTxt(null);
        //预算金额
        detail.setBudgetAmount(null);
        //收款人类型
        detail.setVendorType(null);
        //收款人
        detail.setVendor(head.getCustomer());
        //收款人描述
        detail.setVendorTxt(head.getCustomerTxt());
        //费用投入大类
        detail.setBigClass(null);
        //费用投入大类描述
        detail.setBigClassTxt(null);
        //费用投入中类
        detail.setMiddleClass(null);
        //费用投入中类描述
        detail.setMiddleClassTxt(null);
        //费用投入小类
        detail.setLittleClass(null);
        //费用投入小类描述
        detail.setLittleClassTxt(null);
        //活动开始日期
        detail.setActvStartDate(actData.getApplyStartDate());
        //活动结束日期
        detail.setActvEndDate(actData.getApplyEndDate());
        //门店
        detail.setStore(null);
        //门店描述
        detail.setStoreTxt(null);
        //实际开始日期
        detail.setActualStartDate(null);
        //实际结束日期
        detail.setActualEndDate(null);
        //报销金额
        detail.setReimbAmount(null);
        //税率
        detail.setTaxRate(null);
        //税率描述
        detail.setTaxRateTxt(null);
        //税码
        detail.setTaxCode(null);
        //税额
        detail.setTaxAmount(null);
        //报销金额（不含税）
        detail.setReimbAmountNoTax(null);
        //收款人SAP CODE（费用投入小类为677直销佣金时，需存客户号）
        detail.setVendorSapCode(null);
        //票税金额
        detail.setVirtualInvoiceTaxAmount(null);
        //促销品领用方式
        detail.setReceiveMethod(null);
        //促销品领用方式描述
        detail.setReceiveMethodTxt(null);
        //赠品物料ID
        detail.setGiftMaterialID(null);
        //赠品物料Code
        detail.setGiftMaterialCode(null);
        //赠品物料描述
        detail.setGiftMaterialDesc(null);
        //数量
        detail.setGiftNumber(null);
        //标准单价
        detail.setStandardPrice(null);
        //摘要
        detail.setDescription(null);
        //成本中心
        detail.setCostCenter(item.getCostCenter());
        //成本中心描述
        detail.setCostCenterTxt(item.getCostCenterTxt());
        //纠偏金额
        detail.setCorrectionAmount(null);
        //信贷范围编码
        detail.setKkber(null);
        //信贷范围描述
        detail.setKkbtx(null);
        return detail;
    }

    private static Fssc2MkActvDetail buildMkActvDetail(CommCcpHead head,
                                                       BillDiscountApplyFormInfoDto actData) {
        Fssc2MkActvDetail detail = new Fssc2MkActvDetail();
        //单据号
        detail.setBusinessId(null);
        //流程类型
        detail.setProcType(null);
        //业务线
        detail.setBusinessLineCode(null);
        //业务线描述
        detail.setBusinessLineTxt(null);
        //kmis活动申请单ID
        detail.setActvApplyId(actData.getApplyId());
        //kmis活动申请单号
        detail.setActvApplyNo(actData.getApplyNo());
        //kmis营销活动费明细ID
        detail.setActvMkActvDetailId(actData.getApplyDetailId());
        //kmis营销活动费明细编号
        detail.setActvMkActvDetailNo(actData.getApplyDetailNo());
        //城市
        detail.setCity(null);
        //城市描述
        detail.setCityTxt(null);
        //实际开展城市
        detail.setActualCity(null);
        //实际开展城市描述
        detail.setActualCityTxt(null);
        //费用投入大类
        detail.setBigClass(null);
        //费用投入大类描述
        detail.setBigClassTxt(null);
        //费用投入中类
        detail.setMiddleClass(null);
        //费用投入中类描述
        detail.setMiddleClassTxt(null);
        //费用投入小类
        detail.setLittleClass(null);
        //费用投入小类描述
        detail.setLittleClassTxt(null);
        //产线
        detail.setPrdLine(null);
        //产线描述
        detail.setPrdLineTxt(null);
        //品牌
        detail.setBrand(null);
        //品牌描述
        detail.setBrandTxt(null);
        //客户类型
        detail.setCustomerType(null);
        //客户类型描述
        detail.setCustomerTypeTxt(null);
        //产品线
        detail.setSapTyxl(null);
        //产品线描述
        detail.setSapTyxlTxt(null);
        //收款人类型
        detail.setVendorType(null);
        //收款人
        detail.setVendor(head.getCustomer());
        //收款人描述
        detail.setVendorTxt(head.getCustomerTxt());
        //活动开始日期
        detail.setActvStartDate(actData.getApplyStartDate());
        //活动结束日期
        detail.setActvEndDate(actData.getApplyEndDate());
        //实际开始日期
        detail.setActualStartDate(null);
        //实际结束日期
        detail.setActualEndDate(null);
        //预算金额
        detail.setBudgetAmount(null);
        //报销说明
        detail.setReimbDesc(null);
        //报销金额
        detail.setReimbAmount(null);
        //税率
        detail.setTaxRate(null);
        //税率描述
        detail.setTaxRateTxt(null);
        //税码
        detail.setTaxCode(null);
        //税额
        detail.setTaxAmount(null);
        //报销金额（不含税）
        detail.setReimbAmountNoTax(null);
        //促销品领用方式
        detail.setReceiveMethod(null);
        //促销品领用方式描述
        detail.setReceiveMethodTxt(null);
        //产品类别
        detail.setProductType(null);
        //产品类别描述
        detail.setProductTypeTxt(null);
        //票税金额
        detail.setVirtualInvoiceTaxAmount(null);

        //20200221 餐饮经销商 shimin
        //客户分摊明细ID
        detail.setCustDetailId(null);
        //20220829 增加业务项目 shimin
        //业务项目ID
        detail.setBusinessItemID(null);
        //业务项目名称
        detail.setBusinessItemName(null);
        return detail;
    }

    private static Fssc2PromReimbDetail buildPromReimbDetail(CommCcpHead head,
                                                             StacFormBillFeeItem itemfirst,
                                                             BillDiscountApplyFormInfoDto actData) {
        Fssc2PromReimbDetail detail = new Fssc2PromReimbDetail();
        //单据编号
        detail.setBusinessId(null);
        //流程类型
        detail.setProcType(null);
        //费用申请单ID
        detail.setApplyId(actData.getApplyId());
        //费用单编号
        detail.setApplyNo(actData.getApplyNo());
        //费用单明细编号
        detail.setItemFeeNo(actData.getApplyDetailNo());
        //费用预算类型
        detail.setBudgetCostId(null);
        //费用预算类型描述
        detail.setBudgetCostTxt(null);
        //分公司
        detail.setBranchCompanyId(null);
        //分公司描述
        detail.setBranchCompanyTxt(null);
        //渠道类型
        detail.setChannelTypeId(null);
        //渠道类型描述
        detail.setChannelTypeTxt(null);
        //年
        detail.setYear(null);
        //月
        detail.setMonth(null);
        //直销部
        detail.setDirectMarkDepId(null);
        //直销部描述
        detail.setDirectMarkDepTxt(null);
        //产品线
        detail.setProductLineId(null);
        //产品线描述
        detail.setProductLineTxt(null);
        //归属项目组
        detail.setProjGroupId(null);
        //归属项目组描述
        detail.setProjGroupTxt(null);
        //标准系统
        detail.setSystemId(null);
        //标准系统描述
        detail.setSystemTxt(null);
        //门店
        detail.setStore(null);
        //门店描述
        detail.setStoreTxt(null);
        //收款人
        detail.setVendor(head.getCustomer());
        //收款人描述
        detail.setVendorTxt(head.getCustomerTxt());
        //收款人类型
        detail.setVendorType(null);
        //核准A（营销公司承担）金额
        detail.setCheckAmountA(null);
        //核准B（经销商/直销部承担）金额
        detail.setCheckAmountB(null);
        //费用可支付A（营销公司承担）金额
        detail.setPayAmountA(null);
        //费用可支付B（经销商/直销部承担）金额
        detail.setPayAmountB(null);
        //本次报销营销公司承担金额
        detail.setUndtkAmountA(null);
        //本次报销直销部承担金额
        detail.setUndtkAmountB(null);
        //本次报销金额
        detail.setReimbAmount(null);
        //税率
        detail.setTaxRate(null);
        //税率描述
        detail.setTaxRateTxt(null);
        //税额
        detail.setTaxAmount(null);
        //本次报销金额（不含税）
        detail.setReimbAmountNotax(null);
        //城市级别
        detail.setCityLevel(null);
        //城市级别描述
        detail.setCityLevelTxt(null);
        //业务员类型
        detail.setSalesmanType(null);
        //成本中心
        detail.setCostCenter(itemfirst.getCostCenter());
        //成本中心描述
        detail.setCostCenterTxt(itemfirst.getCostCenterTxt());
        //关联费用申请单ID
        detail.setRefApplyId(null);
        //关联费用申请单号
        detail.setRefApplyNo(null);
        //费用明细单ID
        detail.setItemFeeId(null);
        //票税金额
        detail.setInvTaxAmount(null);
        //营销公司承担票税金额
        detail.setUndtkTaxAmountA(null);
        //直销部承担票税金额
        detail.setUndtkTaxAmountB(null);
        //品牌ID
        detail.setBrandId(null);
        //品牌
        detail.setBrandTxt(null);
        //品种ID
        detail.setVarietyId(null);
        //品种
        detail.setVarietyTxt(null);
        //促销目录类别
        detail.setSalesCategoryId(null);
        //经销/直销标识ID
        detail.setSaleTypeId(null);
        //经销/直销标识NAME
        detail.setSaleTypeName(null);
        //产品线Code
        detail.setProductLineCode(null);
        //品牌Code
        detail.setBrandCode(null);
        //品种Code
        detail.setVarietyCode(null);
        //归属项目组Code
        detail.setProjGroupCode(null);
        return detail;
    }

    private Fssc2ProcessPayment getFssc2ProcessPayment(CommCcpHead commHead, BigDecimal totalAmount) {
        Fssc2ProcessPayment payment = new Fssc2ProcessPayment();
        payment.setPayee(commHead.getCustomer());
        payment.setPayeeTxt(commHead.getCustomerTxt());
        payment.setPaymentAmount(totalAmount);
        payment.setSeqNo("1");
        return payment;
    }

    private String handlePayProcType(CommCcpHead head, String actProcType) {
        // todo 如何判断E18???
        if (ObjectUtil.isEmpty(head) || StringUtils.isEmpty(actProcType)) {
            return StringUtils.EMPTY;
        }
        if (actProcType.length() > 4) {
            //活动单流程类型是E02E17的情况
            if (StringUtils.equalsIgnoreCase(DiscountConstant.SALES_ORG_KELLOGG, head.getSalesOrg())) {
                actProcType = DiscountConstant.FSSC2_PROC_TYPE_E17;
            }
            actProcType = DiscountConstant.FSSC2_PROC_TYPE_E02;
        }
        return actProcType;
    }

    private String getPaymentMethod(List<StacFormBillFeeItem> billItems) {
        /*
         * 根据扣费方式判断：
         * 有条件返利和无条件返利  传合同折扣，  固定金额和固定单价 传促销折让
         */
        // todo
        /*
        if (billItems.stream().allMatch(item ->
                StringUtils.equals(DiscountConstant.CONTRACT_COST_TYPE_01, item.getContractCostType())
                        || StringUtils.equals(DiscountConstant.CONTRACT_COST_TYPE_02, item.getContractCostType()))) {
            return DiscountConstant.PAYMENT_METHOD_O5;
        }

        if (billItems.stream().allMatch(item ->
                StringUtils.equals(DiscountConstant.CONTRACT_COST_TYPE_03, item.getContractCostType())
                        || StringUtils.equals(DiscountConstant.CONTRACT_COST_TYPE_04, item.getContractCostType()))) {
            return DiscountConstant.PAYMENT_METHOD_O4;
        }*/

        return null;
    }

    private Fssc2ProcessFormHead getFssc2ProcessFormHead(BigDecimal paymentAmount,
                                                         CommCcpHead commHead,
                                                         StacFormBillFeeItem stacBillFeeFirstItem) {
        Fssc2ProcessFormHead head = new Fssc2ProcessFormHead();
        //原系统唯一的单据号
        head.setBillNo(commHead.getBusinessId());
        //源系统类型
        head.setBillType(commHead.getProcType());
        //EPM流程类型(固定值，由EPM提供)
        head.setProcType(null);
        //EPM业务类型(固定值，由EPM提供)
        head.setBusinessType(null);
        //公司代码
        head.setCompanyCode(commHead.getBukrs());
        //公司名称
        head.setCompanyTxt(commHead.getBukrsTxt());
        //获取当前人
        SysUser sysUser = null;
        RemoteUserService userService = SpringUtils.getBean(RemoteUserService.class);
        R<SysUser> userByAd = userService.getUserByAd(SecurityUtils.getUsername(), SecurityConstants.INNER);
        if (ObjectUtil.isNotEmpty(userByAd.getData())) {
            sysUser = userByAd.getData();
        }
        //如果当前人的HrUserId不为空，获取HR表中员工信息
        if (sysUser != null) {
            //HR部门ID
            head.setDepartment(sysUser.getDeptId());
            //HR部门名称
            head.setDepartmentTxt(sysUser.getDeptName());
            //申请人域账号
            head.setApplicantAd(sysUser.getUserName());
            //申请人HR工号
            head.setApplicant(sysUser.getUserHrId());
            //申请人姓名
            head.setApplicantTxt(sysUser.getUserFullName());
            //提单人
            head.setCreateBy(sysUser.getUserName());
            //提单人姓名
            head.setCreateByTxt(sysUser.getUserFullName());
        }
        //本次付款金额
        head.setPaymentAmount(paymentAmount);
        //期望付款日
        head.setExpectPayDate(null);
        //付款方式(不传值默认T 银行转账)
        head.setPaymentMethod(null);
        //报销事由
        head.setDescription(null);
        //成本中心
        head.setCostCenter(stacBillFeeFirstItem.getCostCenter());
        //成本中心描述
        head.setCostCenterTxt(stacBillFeeFirstItem.getCostCenterTxt());
        //币种(不传值默认CNY)
        head.setCurrency("CNY");
        //币种描述
        head.setCurrencyTxt("人民币");
        return head;
    }

    private DiffFormReductionVO convertToDiffReductionFormVo(CommCcpHead commCcpHead,
                                                             StacFormBillFeeHead stacFeebusHead,
                                                             List<StacFeeReductionDiffItemDto> itemList,
                                                             String remark,
                                                             List<StacFormBillFeeItem> otherRelatedItems) {
        if (ObjectUtil.isEmpty(commCcpHead) || ObjectUtil.isEmpty(stacFeebusHead) || CollUtil.isEmpty(itemList)) {
            return null;
        }
        // 处理扣费金额
        itemList.forEach(item -> 
                item.setAmount(item.getDeductionAmount() == null ? item.getSplitAmount() : item.getDeductionAmount()));

        DiffFormReductionVO formVo = new DiffFormReductionVO();
        //1、公共表头
        CommCcpHead commHead = new CommCcpHead();
        commHead.setId(null);
        commHead.setBusinessId(null);
        commHead.setAttachNum(null);
        commHead.setAttachmentId(null);
        commHead.setParentBusinessId(commCcpHead.getBusinessId());
        commHead.setParentProcessId(commCcpHead.getFlowInstanceId());
        commHead.setSalesOrg(commCcpHead.getSalesOrg());
        commHead.setSalesOrgTxt(commCcpHead.getSalesOrgTxt());
        commHead.setBukrs(commCcpHead.getBukrs());
        commHead.setBukrsTxt(commCcpHead.getBukrsTxt());
        commHead.setGrpDesc(commCcpHead.getGrpDesc());
        commHead.setSysCode(commCcpHead.getSysCode());
        commHead.setSysTxt(commCcpHead.getSysTxt());
        commHead.setBu(commCcpHead.getBu());
        commHead.setBuTxt(commCcpHead.getBuTxt());
        commHead.setCustomer(commCcpHead.getCustomer());
        commHead.setCustomerTxt(commCcpHead.getCustomerTxt());
        commHead.setProcStatus(null);
        commHead.setRemarks(remark);
        commHead.setAdvance(0);
        commHead.setSaleEmployees(BatchFormUtils.getSaleEmployees(commHead.getSalesOrg(), commHead.getCustomer(), commHead.getBu()));
        //补全申请人信息
        commCcpHeadService.fillUpCommonFields(commHead);
        //补全公司性质（1营销公司），HR组织编码，HR组织描述，集团，系统，客户组3 编码，销售区域信息
        commCcpHeadService.completeHead(commHead);
        //补全开票方式信息
        BatchFormUtils.fillOutInvoiceMethod(commHead);
        formVo.setCommCcpHead(commHead);

        //2、业务表头
        DiffFormReductionHead reductionHead = new DiffFormReductionHead();
        //单据号
        reductionHead.setBusinessId(null);
        //账扣费用流程业务单号
        reductionHead.setDiffBillBusinessId(commCcpHead.getBusinessId());
        //账扣费用流程整体扣费金额合计：当前单据 totalAmount + otherRelatedItems 所在其他单据 totalAmount 之和
        BigDecimal totalAmt = NumberUtil.nullToZero(stacFeebusHead.getTotalAmount());
        if (CollUtil.isNotEmpty(otherRelatedItems)) {
            // 取 otherRelatedItems 中所有业务单号（去重，排除当前单据），查询各自业务表头的 totalAmount 累加
            List<String> otherBusinessIds = otherRelatedItems.stream()
                    .map(StacFormBillFeeItem::getBusinessId)
                    .filter(StringUtils::isNotBlank)
                    .filter(id -> !StringUtils.equals(id,stacFeebusHead.getBusinessId()))
                    .distinct()
                    .toList();
            if (CollUtil.isNotEmpty(otherBusinessIds)) {
                BigDecimal otherBillTotalAmt = ListUtil.partition(otherBusinessIds, 1000).stream()
                        .flatMap(batch -> stacFormBillFeeHeadService.list(
                                new LambdaQueryWrapper<>(StacFormBillFeeHead.class)
                                        .in(StacFormBillFeeHead::getBusinessId, batch)
                                        .isNotNull(StacFormBillFeeHead::getTotalAmount)).stream())
                        .map(StacFormBillFeeHead::getTotalAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                totalAmt = NumberUtil.add(totalAmt, otherBillTotalAmt);
            }
        }
        //扣费金额合计：账扣流程中所有行的扣费金额合计（有扣费金额取扣费金额，有拆分金额取拆分金额）当前单据 StacFormBillFeeHead 的 totalAmount-合计金额
        reductionHead.setTotalBuckleAmount(totalAmt);
        //扣费差异金额合计：relatedReductionNo 有值的非当前处理行业务金额合计（非拆分行取账扣金额，拆分行取拆分金额） + 当前要发起扣费差异审批流程的业务金额合计
        BigDecimal otherRelatedAmt = CollUtil.isEmpty(otherRelatedItems) ? BigDecimal.ZERO
                : otherRelatedItems.stream()
                        .map(HandleStacBillFeeServiceImpl::getItemEffectiveAmount)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal currentProcAmt = itemList.stream()
                .map(StacFeeReductionDiffItemDto::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        reductionHead.setTotalBuckleDiffAmount(NumberUtil.add(otherRelatedAmt, currentProcAmt));
        //扣费差异金额占比 = 扣费差异累计金额/扣费金额合计
        reductionHead.setTotalBuckleDiffAmountPercentage(totalAmt.signum() == 0 ? BigDecimal.ZERO
                : NumberUtil.div(NumberUtil.mul(reductionHead.getTotalBuckleDiffAmount(), new BigDecimal("100")), totalAmt, 2, RoundingMode.HALF_UP));
        // 分类汇总错扣金额和暂扣款金额
        BigDecimal ckAmount = itemList.stream()
                .filter(item -> StringUtils.equals(StacBillFeeDeductionTypeEnum.ERROR_DEDUCTION.getCode(), item.getDeductionType()))
                .map(StacFeeReductionDiffItemDto::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal zkAmount = itemList.stream()
                .filter(item -> StringUtils.equals(StacBillFeeDeductionTypeEnum.TEMPORARY_DEDUCTION.getCode(), item.getDeductionType()))
                .map(StacFeeReductionDiffItemDto::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        reductionHead.setTotalBuckleIncorrectAmount(ckAmount);
        //错扣差异金额占比
        reductionHead.setTotalBuckleIncorrectAmountPercentage(0 == totalAmt.compareTo(BigDecimal.ZERO) ? BigDecimal.ZERO
                : NumberUtil.div(NumberUtil.mul(ckAmount, new BigDecimal("100")), totalAmt, 2, RoundingMode.HALF_UP));

        reductionHead.setTotalBuckleTempAmount(zkAmount);
        //暂扣差异金额占比
        reductionHead.setTotalBuckleTempAmountPercentage(0 == totalAmt.compareTo(BigDecimal.ZERO) ? BigDecimal.ZERO
                : NumberUtil.div(NumberUtil.mul(zkAmount, new BigDecimal("100")), totalAmt, 2, RoundingMode.HALF_UP));
        formVo.setReductionHead(reductionHead);

        //3、行项目明细
        List<DiffFormReductionDetail> reductionDetails = new ArrayList<>();
        for (StacFeeReductionDiffItemDto item : itemList) {
            DiffFormReductionDetail reductionDetail = getDiffFormReductionDetail(item);
            reductionDetails.add(reductionDetail);
        }

        formVo.setReductionDetails(reductionDetails);
        return formVo;
    }

    @NotNull
    private static DiffFormReductionDetail getDiffFormReductionDetail(StacFeeReductionDiffItemDto item) {
        DiffFormReductionDetail reductionDetail = new DiffFormReductionDetail();
        //业务单号
        reductionDetail.setBusinessId(null);
        //账单扣费名称
        reductionDetail.setExpenseName(item.getDeductionName());
        //扣费金额(含税)
        reductionDetail.setBuckleAmount(item.getAmount());
        //处理方式
        StacBillFeeHandMethodEnum handMethodEnum = StacBillFeeHandMethodEnum.getByCode(item.getHandleType());
        reductionDetail.setRefundType(handMethodEnum != null ? handMethodEnum.getProcessCode() : null);
        //原因分类
        reductionDetail.setReasonType(item.getReasonCategory());
        // 扣款类型转换：errorDeduction → 01-错扣，其他 → 03-暂扣
        String convertedDeductionType = StacBillFeeDeductionTypeEnum.ERROR_DEDUCTION.getCode().equals(item.getDeductionType())
                ? DiffReductionConstant.REDUCTION_TYPE_INCORRECT
                : DiffReductionConstant.REDUCTION_TYPE_TEMP;
        reductionDetail.setDeductionType(convertedDeductionType);
        //备注
        reductionDetail.setRemarks(item.getRemark());
        //父流程行项目ID
        reductionDetail.setParentItemId(item.getStacFeeItemId());
        return reductionDetail;
    }


    /**
     * 反向+重新记账触发条件：initDeductionType 属于手续费场景或押金/保证金场景的扣款类型集合
     * 手续费：notMatched/contractFee/nonContractFee/errorDeduction/temporaryDeduction/returnRedInvoice/feeCharge
     * 押金/保证金：notMatched/contractFee/nonContractFee/errorDeduction/returnRedInvoice/deposit
     * 合并去重后为以下8种
     */
    private static final List<String> REVERSE_REDO_DEDUCTION_TYPES = Arrays.asList(
            StacBillFeeDeductionTypeEnum.NOT_MATCHED.getCode(),
            StacBillFeeDeductionTypeEnum.CONTRACT_FEE.getCode(),
            StacBillFeeDeductionTypeEnum.NON_CONTRACT_FEE.getCode(),
            StacBillFeeDeductionTypeEnum.ERROR_DEDUCTION.getCode(),
            StacBillFeeDeductionTypeEnum.TEMPORARY_DEDUCTION.getCode(),
            StacBillFeeDeductionTypeEnum.RETURN_RED_INVOICE.getCode(),
            StacBillFeeDeductionTypeEnum.FEE_CHARGE.getCode(),
            StacBillFeeDeductionTypeEnum.DEPOSIT.getCode()
    );

    /**
     * 扣款类型分组-业务类（组1）：合同费用/非合同费用/错扣/暂扣款/暂扣（未匹配）/退货红字
     */
    private static final Set<String> DEDUCTION_GROUP_BUSINESS = Set.of(
            StacBillFeeDeductionTypeEnum.CONTRACT_FEE.getCode(),
            StacBillFeeDeductionTypeEnum.NON_CONTRACT_FEE.getCode(),
            StacBillFeeDeductionTypeEnum.ERROR_DEDUCTION.getCode(),
            StacBillFeeDeductionTypeEnum.TEMPORARY_DEDUCTION.getCode(),
            StacBillFeeDeductionTypeEnum.NOT_MATCHED.getCode(),
            StacBillFeeDeductionTypeEnum.RETURN_RED_INVOICE.getCode()
    );

    /**
     * 根据扣款类型解析分组：1-业务类, 2-手续费, 3-压金/保证金, 0-未知
     */
    private static int resolveDeductionGroup(String code) {
        if (StringUtils.isBlank(code)) {
            return 0;
        }
        if (DEDUCTION_GROUP_BUSINESS.contains(code)) {
            return 1;
        }
        if (StacBillFeeDeductionTypeEnum.FEE_CHARGE.getCode().equals(code)) {
            return 2;
        }
        if (StacBillFeeDeductionTypeEnum.DEPOSIT.getCode().equals(code)) {
            return 3;
        }
        return 0;
    }

    /**
     * 赋值三个凭证标识：isAdjustVoucher / isProvisionVoucher / isTransitionVoucher
     *
     * @param item 账扣费用明细行
     */
    private void assignVoucherFlags(StacFormBillFeeItem item) {
        if (item == null) {
            return;
        }
        // 1) 是否生成调整凭证
        boolean isSplit = item.getSplitOriginalIndex() != null || item.getHasSplit() == 1;
        int adjustFlag;
        if (isSplit) {
            adjustFlag = 1;
        } else {
            int curGroup = resolveDeductionGroup(item.getDeductionType());
            int initGroup = resolveDeductionGroup(item.getInitDeductionType());
            adjustFlag = (curGroup != initGroup) ? 1 : 0;
        }
        item.setIsAdjustVoucher(adjustFlag);

        // 2) 是否预提凭证：非合同费用+直销费用 或 合同费用+合约内+直销费用
        String deductionType = item.getDeductionType();
        String costCategory = item.getCostCategory();
        int provisionFlag = 0;
        boolean isDirectSalesFee = StacBillFeeCostCategoryEnum.DIRECT_SALES_FEE.getCode().equals(costCategory);
        if (StacBillFeeDeductionTypeEnum.NON_CONTRACT_FEE.getCode().equals(deductionType) && isDirectSalesFee) {
            provisionFlag = 1;
        } else if (StacBillFeeDeductionTypeEnum.CONTRACT_FEE.getCode().equals(deductionType)
                && "01".equals(item.getContractTermsSimplify())
                && isDirectSalesFee) {
            provisionFlag = 1;
        }
        item.setIsProvisionVoucher(provisionFlag);

        // 3) 是否过度凭证：扣款类型 = 退货红字
        int transitionFlag = StacBillFeeDeductionTypeEnum.RETURN_RED_INVOICE.getCode().equals(deductionType) ? 1 : 0;
        item.setIsTransitionVoucher(transitionFlag);
    }

    /**
     * 判断是否需要触发预提记账（PROVISION）
     * 条件：存在扣款类型为非合同费用或合同费用，且费用类型为直销费用（02）的明细行
     *
     * @param itemData 账扣费用明细行列表
     * @return true-需要触发预提记账
     */
    /**
     * 获取账扣费用行项目的业务金额：拆分行取拆分金额，非拆分行取账扣金额
     *
     * @param item 账扣费用行项目
     * @return 业务金额
     */
    private static BigDecimal getItemEffectiveAmount(StacFormBillFeeItem item) {
        return item.getSplitOriginalIndex() != null ? item.getSplitAmount() : item.getDeductionAmount();
    }

    private boolean needProvisionAcct(List<StacFormBillFeeItem> itemData) {
        return itemData.stream().anyMatch(item ->
                "02".equals(item.getCostCategory()) &&
                        (StacBillFeeDeductionTypeEnum.NON_CONTRACT_FEE.getCode().equals(item.getDeductionType())
                                || StacBillFeeDeductionTypeEnum.CONTRACT_FEE.getCode().equals(item.getDeductionType()))
        );
    }

    /**
     * 判断是否需要触发反向+重新记账（REVERSE → REDO）
     * 条件：存在 initDeductionType 属于手续费场景或押金/保证金场景的明细行
     *
     * @param itemData 账扣费用明细行列表
     * @return true-需要触发反向+重新记账
     */
    private boolean needReverseRedoAcct(List<StacFormBillFeeItem> itemData) {
        return itemData.stream().anyMatch(item ->
                REVERSE_REDO_DEDUCTION_TYPES.contains(item.getInitDeductionType())
        );
    }

    /**
     * 从 uuid 中解析凭证类型枚举
     * <p>
     * uuid 格式：{businessId}_{枚举name}[批次序号]
     * 示例：SD202603AR11000010_INITIAL、SD202603AR11000010_INITIAL1
     * 解析策略：取最后一个下划线之后的部分，去掉末尾数字（批次序号），
     * 再匹配枚举的 Java name()，不依赖 businessId 字符串替换以避免精确匹配失败。
     *
     * @param businessId 业务单号（保留参数，供日志追踪）
     * @param uuid       记账唯一标识
     * @return 匹配到的凭证类型枚举，未匹配时降级返回 INITIAL
     */
    private StacBillFeeVoucherTypeEnum resolveVoucherType(String businessId, String uuid) {
        if (StringUtils.isBlank(uuid)) {
            log.warn("resolveVoucherType: uuid 为空，businessId={}，降级返回 INITIAL", businessId);
            return StacBillFeeVoucherTypeEnum.INITIAL;
        }
        // 取最后一个下划线之后的内容，格式：枚举name[批次序号]
        int lastUnderscoreIdx = uuid.lastIndexOf('_');
        if (lastUnderscoreIdx < 0 || lastUnderscoreIdx == uuid.length() - 1) {
            log.warn("resolveVoucherType: uuid 格式异常，uuid={}，降级返回 INITIAL", uuid);
            return StacBillFeeVoucherTypeEnum.INITIAL;
        }
        // 去掉末尾的数字批次序号（多批次时如 INITIAL1 -> INITIAL）
        String typeName = uuid.substring(lastUnderscoreIdx + 1).replaceAll("\\d+$", "");
        for (StacBillFeeVoucherTypeEnum type : StacBillFeeVoucherTypeEnum.values()) {
            if (type.name().equals(typeName)) {
                return type;
            }
        }
        log.warn("resolveVoucherType: 未匹配到枚举，uuid={}，typeName={}，降级返回 INITIAL", uuid, typeName);
        return StacBillFeeVoucherTypeEnum.INITIAL;
    }

    /**
     * 通用分批记账处理方法
     * 对接记账引擎：每次记账不能超过 490 行，超过则分批记账
     *
     * @param businessId 业务单号
     * @param uuidPrefix UUID 前缀（用于生成批次 UUID）
     * @param head 公共表头
     * @param itemData 待记账的费用明细数据
     * @param voucherType 凭证类型
     * @param isYtgd 是否预提/过度场景（0-否，1-是）
     */
    private void processBatchAccounting(String businessId, String uuidPrefix, CommCcpHead head,
                                        List<StacFormBillFeeItem> itemData, StacBillFeeVoucherTypeEnum voucherType,
                                        int isYtgd) {
        if (CollUtil.isEmpty(itemData)) {
            log.info("processBatchAccounting 单号：{}没有待处理费用数据", businessId);
            return;
        }

        // 对接记账引擎：每次记账不能超过 490 行，超过则分批记账
        // uuid = 业务单号 + "_" + 凭证类型名称 + (多批次时加批次序号)，用于区分批次和记账阶段
        final int MAX_ACCT_ROWS = 490;
        List<List<StacFormBillFeeItem>> batches = ListUtil.partition(itemData, MAX_ACCT_ROWS);

        for (int batchIndex = 0; batchIndex < batches.size(); batchIndex++) {
            List<StacFormBillFeeItem> batch = batches.get(batchIndex);
            String uuid = batches.size() == 1
                    ? uuidPrefix
                    : uuidPrefix + (batchIndex + 1);

            BussDataBase input = convertToZkVoucherInput(businessId, uuid, head, batch, isYtgd,
                    voucherType == StacBillFeeVoucherTypeEnum.ADJUST);
            if (ObjectUtil.isEmpty(input)) {
                throw new ServiceException("账扣费用记账数据转换失败：转换后为空，batchIndex=" + batchIndex);
            }

            log.info("handleAcctZk input businessId={}, uuid={}, batchIndex={}, voucherType={}",
                    businessId, uuid, batchIndex, voucherType.getDesc());
            log.info("handleAcctZk input {}", input);

            remoteVoucherService.revBussData(input);

            // 记录推送记账信息到账扣费用凭证表，acctSeqNo 与推送记账入参中的 sourceItemId 保持一致（批次内行序号，从 1 开始）
            List<StacFormBillFeeVoucher> voucherList = buildVoucherList(businessId, batch, voucherType, uuid);

            // 保存前先删除，避免重复保存（仅 handleInitAcct 需要）
            stacFormBillFeeVoucherService.remove(new LambdaQueryWrapper<StacFormBillFeeVoucher>()
                    .eq(StacFormBillFeeVoucher::getBusinessId, businessId)
                    .eq(StacFormBillFeeVoucher::getVoucherType, voucherType.getCode()));

            stacFormBillFeeVoucherService.saveVoucherList(voucherList);
            log.info("handleAcctZk 记录凭证表完成，businessId={}, batchIndex={}, voucherType={}, size={}",
                    businessId, batchIndex, voucherType.getDesc(), voucherList.size());
        }
    }

    /**
     * 构建凭证列表
     *
     * @param businessId 业务单号
     * @param batch 批次数据
     * @param voucherType 凭证类型
     * @param uuid 记账申请 UUID
     * @return 凭证列表
     */
    private List<StacFormBillFeeVoucher> buildVoucherList(String businessId, List<StacFormBillFeeItem> batch,
                                                          StacBillFeeVoucherTypeEnum voucherType, String uuid) {
        List<StacFormBillFeeVoucher> voucherList = new ArrayList<>();
        for (int i = 0; i < batch.size(); i++) {
            StacFormBillFeeItem item = batch.get(i);
            StacFormBillFeeVoucher voucher = new StacFormBillFeeVoucher();
            voucher.setBusinessId(businessId);
            voucher.setFeeItemId(item.getId());
            // setAcctSeqNo 与推送记账引擎的业务序号保持一致
            voucher.setAcctSeqNo(i + 1);
            voucher.setVoucherType(voucherType.getCode());
            // 记账申请 uuid
            voucher.setApplyUuid(uuid);
            voucherList.add(voucher);
        }
        return voucherList;
    }

    @Override
    public boolean handleMqAdjustAcct(String businessId) {
        CommCcpHead commCcpHead = commCcpHeadService.searchHeadByBusinessId(businessId);
        if (commCcpHead == null) {
            log.error("处理账扣费用调整凭证记账MQ消息：未找到公共表头：{}", businessId);
            return false;
        }
        log.info("处理账扣费用调整凭证记账MQ消息：业务单号：{}", businessId);
        try {
            handleAdjustAcct(commCcpHead);
        } catch (Exception e) {
            log.error("业务单号：{}处理账扣费用调整凭证记账失败", businessId, e);
            throw e;
        }
        return true;
    }

    /**
     * 调整凭证等待节点（需求 6.1~6.5）：
     * <ol>
     *   <li>6.1 修改会计凭证：无拆分行的费用行</li>
     *   <li>6.2 生成调整凭证：is_adjust_voucher=1</li>
     *   <li>6.3 调整凭证清账</li>
     *   <li>6.4 预提凭证记账：is_provision_voucher=1 且 has_split=0</li>
     *   <li>6.5 过度凭证记账：is_transition_voucher=1 且 has_split=0</li>
     * </ol>
     *
     * @param head 公共表头
     */
    private void handleAdjustAcct(CommCcpHead head) {
        String businessId = head.getBusinessId();

        // 6.1 修改会计凭证：范围 has_split=0 且 splitOriginalIndex 为空（无拆分行的账扣费用行）
        log.info("handleAdjustAcct-6.1 单号：{} 修改会计凭证开始", businessId);
        List<StacFormBillFeeItem> docChangeItems = stacFormBillFeeItemService.list(
                new LambdaQueryWrapper<StacFormBillFeeItem>()
                        .eq(StacFormBillFeeItem::getBusinessId, businessId)
                        .eq(StacFormBillFeeItem::getHasSplit, 0)
                        .isNull(StacFormBillFeeItem::getSplitOriginalIndex)
                        .orderByAsc(StacFormBillFeeItem::getItemIndex));
        if (CollUtil.isEmpty(docChangeItems)) {
            log.info("handleAdjustAcct-6.1 单号：{} 无需修改会计凭证的行，跳过", businessId);
        } else {
            execDocumentChange(head, docChangeItems);
        }

        // 6.2 生成调整凭证：is_adjust_voucher = 1
        log.info("handleAdjustAcct-6.2 单号：{} 生成调整凭证开始", businessId);
        List<StacFormBillFeeItem> adjustItems = stacFormBillFeeItemService.list(
                new LambdaQueryWrapper<StacFormBillFeeItem>()
                        .eq(StacFormBillFeeItem::getBusinessId, businessId)
                        .eq(StacFormBillFeeItem::getIsAdjustVoucher, 1)
                        .orderByAsc(StacFormBillFeeItem::getItemIndex));
        if (CollUtil.isEmpty(adjustItems)) {
            log.info("handleAdjustAcct-6.2 单号：{} 无需生成调整凭证的行，跳过", businessId);
        } else {
            String adjustUuidPrefix = businessId + "_" + StacBillFeeVoucherTypeEnum.ADJUST.name();
            processBatchAccounting(businessId, adjustUuidPrefix, head, adjustItems, StacBillFeeVoucherTypeEnum.ADJUST, 0);
        }

        // 6.3 调整凭证清账
        log.info("handleAdjustAcct-6.3 单号：{} 调整凭证清账开始", businessId);
        execAdjustClear(head);

        // 6.4 预提凭证记账：is_provision_voucher=1 且 has_split=0
        log.info("handleAdjustAcct-6.4 单号：{} 预提凭证记账开始", businessId);
        List<StacFormBillFeeItem> provisionItems = stacFormBillFeeItemService.list(
                new LambdaQueryWrapper<StacFormBillFeeItem>()
                        .eq(StacFormBillFeeItem::getBusinessId, businessId)
                        .eq(StacFormBillFeeItem::getHasSplit, 0)
                        .eq(StacFormBillFeeItem::getIsProvisionVoucher, 1)
                        .orderByAsc(StacFormBillFeeItem::getItemIndex));
        if (CollUtil.isEmpty(provisionItems)) {
            log.info("handleAdjustAcct-6.4 单号：{} 无需预提凭证记账的行，跳过", businessId);
        } else {
            String provisionUuidPrefix = businessId + "_" + StacBillFeeVoucherTypeEnum.PROVISION.name();
            processBatchAccounting(businessId, provisionUuidPrefix, head, provisionItems, StacBillFeeVoucherTypeEnum.PROVISION, 1);
        }

        // 6.5 过度凭证记账：is_transition_voucher=1 且 has_split=0
        log.info("handleAdjustAcct-6.5 单号：{} 过度凭证记账开始", businessId);
        List<StacFormBillFeeItem> transitionItems = stacFormBillFeeItemService.list(
                new LambdaQueryWrapper<StacFormBillFeeItem>()
                        .eq(StacFormBillFeeItem::getBusinessId, businessId)
                        .eq(StacFormBillFeeItem::getHasSplit, 0)
                        .eq(StacFormBillFeeItem::getIsTransitionVoucher, 1)
                        .orderByAsc(StacFormBillFeeItem::getItemIndex));
        if (CollUtil.isEmpty(transitionItems)) {
            log.info("handleAdjustAcct-6.5 单号：{} 无需过度凭证记账的行，跳过", businessId);
        } else {
            String transitionUuidPrefix = businessId + "_" + StacBillFeeVoucherTypeEnum.TRANSITION.name();
            processBatchAccounting(businessId, transitionUuidPrefix, head, transitionItems, StacBillFeeVoucherTypeEnum.TRANSITION, 1);
        }
    }

    private void handleInitAcct(CommCcpHead head) {
        /*
         * 初始记账，记账范围：所有的拆分原始数据
         */
        String businessId = head.getBusinessId();
        // 查询非拆分原始行，按行项目序号正序排序，保证数据顺序一致性
        List<StacFormBillFeeItem> itemData = stacFormBillFeeItemService.list(new LambdaQueryWrapper<StacFormBillFeeItem>()
                .eq(StacFormBillFeeItem::getBusinessId, businessId)
                .eq(StacFormBillFeeItem::getHasSplit, 0)
                .orderByAsc(StacFormBillFeeItem::getItemIndex));

        if (CollUtil.isEmpty(itemData)) {
            throw new ServiceException("账扣费用明细数据为空");
        }

        // 使用通用分批记账方法处理
        String uuidPrefix = businessId + "_" + StacBillFeeVoucherTypeEnum.INITIAL.name();
        processBatchAccounting(businessId, uuidPrefix, head, itemData,
                StacBillFeeVoucherTypeEnum.INITIAL, 0);
    }

    private BussDataBase convertToZkVoucherInput(String businessId, String uuid, CommCcpHead commCcpHead, List<StacFormBillFeeItem> accountList, int isYtgd) {
        return convertToZkVoucherInput(businessId, uuid, commCcpHead, accountList, isYtgd, false);
    }

    /**
     * 转换账扣费用记账入参
     *
     * @param businessId   业务单号
     * @param uuid         记账申请 UUID
     * @param commCcpHead  公共表头
     * @param accountList  待记账行项目列表
     * @param isYtgd       是否预提/过度凭证（0-否，1-是）
     * @param isAdjust     是否调整凭证（true 时将为每行额外传入 initDeductionType）
     */
    private BussDataBase convertToZkVoucherInput(String businessId, String uuid, CommCcpHead commCcpHead, List<StacFormBillFeeItem> accountList, int isYtgd, boolean isAdjust) {
        BussDataBase input = new BussDataBase();
        if (ObjectUtil.isEmpty(commCcpHead) || CollUtil.isEmpty(accountList)) {
            return null;
        }
        StacFormBillFeeItem firstItem = accountList.getFirst();
        input.setBusinessId(businessId);
        //凭证类型(0-应付、1-实付、2-暂估、6-总账凭证)
        input.setVoucherType(VoucherConstant.VOUCHER_TYPE_GL);
        input.setFormCode(commCcpHead.getProcType());
        input.setSourceSys(MuleHeaderContants.SYS_CCP);
        input.setAccountingSys(MuleHeaderContants.SYS_SAP);
        input.setBusinessName(commCcpHead.getProcTypeTxt());
        input.setCreator(null);
        input.setFlowScope(null);
        input.setBusinessApplicationDate(DateUtil.format(commCcpHead.getCreateTime(), AcrcConstant.DATE_FORMAT_PART1));
        input.setUuid(uuid);
        // 记账后立刻推SAP
        input.setPushSapAfterGen(true);

        Map<String, Object> detail = new HashMap<>();
        AcrcVoucherHeadDTO voucherHead = new AcrcVoucherHeadDTO();
        voucherHead.setCompanyCode(commCcpHead.getBukrs());
        voucherHead.setAuditDate(null);
        voucherHead.setAuditName(null);
        voucherHead.setApplicant(null);
        voucherHead.setApplicantTxt(commCcpHead.getApplicantTxt());
        voucherHead.setApplicantAd(commCcpHead.getApplicant());
        voucherHead.setCostCenter(firstItem.getCostCenter());
        voucherHead.setCostCenterTxt(firstItem.getCostCenterTxt());
        voucherHead.setBusinessScope(null);
        voucherHead.setCurrency(null);
        voucherHead.setCurrencyTxt(null);
        voucherHead.setDescription(null);
        voucherHead.setCompanyTxt(commCcpHead.getBukrsTxt());
        voucherHead.setSalesOrg(commCcpHead.getSalesOrg());
        voucherHead.setPaymentAmount(null);
        voucherHead.setPaymentMethod(null);
        voucherHead.setExpectPayDate(null);
        voucherHead.setDepartmentTxt(commCcpHead.getDepartmentTxt());
        voucherHead.setBusinessType(commCcpHead.getBusinessType());
        voucherHead.setDepartment(commCcpHead.getDepartment());
        voucherHead.setBillNo(commCcpHead.getBusinessId());
        voucherHead.setProcType(commCcpHead.getProcType());
        voucherHead.setCustomer(commCcpHead.getCustomer());
        detail.put("head", voucherHead);
        Map<String, Map<String, String>> output = DictUtil.getDictDataMap(false, DiscountConstant.COST_CATEGORY);
        Map<String, String> ccMap = output.get(com.ruoyi.common.core.utils.StringUtils.toCamelCase(DiscountConstant.COST_CATEGORY));
        List<StacFeeVoucherExpenseDTO> voucherExpenseList = new ArrayList<>();
        // 1、记账要传的信息就是扣款类型、扣费金额/拆分金额，行项目凭证文本对应的字段、合同条款编号、合同条款附加编号
        for (int i = 0; i < accountList.size(); i++) {
            StacFormBillFeeItem acctItem = accountList.get(i);
            StacFeeVoucherExpenseDTO expense = new StacFeeVoucherExpenseDTO();
            expense.setProductLine(acctItem.getActPrdLineCode());
            BigDecimal amount = acctItem.getSplitAmount() == null ? acctItem.getDeductionAmount() : acctItem.getSplitAmount();
            expense.setAmount(NumberUtil.toStr(amount));
            expense.setExpenseType(ccMap.getOrDefault(acctItem.getCostCategory(), AcrcConstant.EMPTY_STRING));
            expense.setContractTermsSubId(acctItem.getContractTermsSubId());
            expense.setCostCenter(acctItem.getCostCenter());
            expense.setContractTermsId(acctItem.getContractTermsId());
            expense.setContractTermsType(acctItem.getContractTermsType());
            expense.setMateriaBigClass(acctItem.getBigClass());
            expense.setMaterialMidClass(acctItem.getMidClass());
            expense.setPeriodCost(acctItem.getDeductionInterval());
            // 账单扣费名称
            expense.setDeductionName(acctItem.getDeductionName());
            // 扣款类型
            expense.setDeductionType(acctItem.getDeductionType());
            // ACT 月：直接从行项目获取（ACT 单已预处理为"07"或"07-08"格式，CBPA 单为 yearMonth）
            expense.setBizMonth(acctItem.getActMonth());
            // ACT 单号
            expense.setActNo(acctItem.getActNo());
            // 费用投入小类
            expense.setCostSubtype(acctItem.getCostSubtype());
            // 信贷控制范围：根据销售组织、事业部、客户编码查询开票对账规则中 rule_status='A' 的 kkber
            expense.setKkber(acctItem.getKkber());
            // 业务序号：用于记账凭证回写，规则为行序号（从1开始）
            expense.setSourceItemId(String.valueOf(i + 1));
            // 是否预提/过度凭证（0-否，1-是）
            expense.setIsYtgd(isYtgd);
            // 项目组
            expense.setProjGroupTxt(acctItem.getCbpaProjectGroup());
            // 调整凭证时额外传入原扣款类型
            if (isAdjust) {
                expense.setOldDeductionType(acctItem.getInitDeductionType());
            }
            voucherExpenseList.add(expense);
        }
        detail.put("arExpense", voucherExpenseList);
        input.setDetail(detail);

        return input;
    }

    /**
     * 根据销售组织、事业部、客户编码查询开票对账规则中生效的信贷控制范围
     *
     * @param salesOrg     销售组织
     * @param bu           事业部
     * @param customerCode 客户编码
     * @return 信贷控制范围，未查询到时返回 null
     */
    private String queryKkberByRule(String salesOrg, String bu, String customerCode) {
        if (StringUtils.isEmpty(salesOrg) || StringUtils.isEmpty(bu) || StringUtils.isEmpty(customerCode)) {
            log.warn("查询信贷控制范围：销售组织、事业部、客户编码不能为空，salesOrg={},bu={},customer={}", salesOrg, bu, customerCode);
            return null;
        }
        AcrcFormRuleBasis ruleBasis = ruleBasisService.getOne(
                new LambdaQueryWrapper<AcrcFormRuleBasis>()
                        .eq(AcrcFormRuleBasis::getSalesOrg, salesOrg)
                        .eq(AcrcFormRuleBasis::getBu, bu)
                        .eq(AcrcFormRuleBasis::getCustomer, customerCode)
                        .eq(AcrcFormRuleBasis::getRuleStatus, "A")
                        .last("LIMIT 1"));
        if (ruleBasis == null) {
            log.warn("查询信贷控制范围：未找到匹配的开票对账规则，salesOrg={},bu={},customer={}", salesOrg, bu, customerCode);
            return null;
        }
        return ruleBasis.getKkber();
    }

    /**
     * @Description 发起流程时，补充业务数据
     * @param businessId 业务单号
     * @param data 业务数据
     */
    private void completeBusiData(String businessId, StacBillFeeDto data, AcrcRuleForm acrcRuleForm) {
        /*
            1、账单扣费名称、扣费金额（含税）、结算单号、账扣单号、账扣备注、门店、扣费区间为客户原始数据，取自直连/商联/回款数据获取流程
            2、费用投入小类、合同费用名称根据费用映射表自动带出，未自动带出的为空，人工选择
            3、扣款类型根据映射表判断：
            3.1 能够映射出合同费用名称，则扣款类型为合同费用
            3.2 能够映射出费用投入小类，则扣款类型为非合同费用
            3.3 未映射出的，扣款类型后台记录为暂扣（未匹配），前台显示为空，需人工编辑 ，人工编辑后更新扣款类型
         */
        CommCcpHead commCcpHead = data.getCommCcpHead();
        List<StacFormBillFeeItem> items = data.getItems();
        String vkorg = commCcpHead.getSalesOrg();
        String kdgrp = commCcpHead.getBu();
        String costCenter = acrcRuleForm.getCostCenter();
        String constCenterTxt = acrcRuleForm.getCostCenterTxt();
        // 查询费用映射表
        CfgDiscountFeeMapping filter = new CfgDiscountFeeMapping();
        filter.setVkorg(vkorg);
        filter.setKdgrp(commCcpHead.getSysCode());
        filter.setDeductionMethod(DiscountConstant.DEDUCTION_METHOD_ZK);
        List<CfgDiscountFeeMapping> feeMappingList = feeMappingService.queryBillFeeMapping(filter);

        //匹配维度
        String mtchDimension = null;
        // 合同条款匹配配置表
        CfgMatchContractTerm cfgMatchFilter = new CfgMatchContractTerm();
        cfgMatchFilter.setVkorg(vkorg);
        cfgMatchFilter.setKdgrp(kdgrp);
        List<CfgMatchContractTerm> cfgMtchContrList = matchContractTermService.queryMtchContract(cfgMatchFilter);
        if (CollUtil.isNotEmpty(cfgMtchContrList)) {
            mtchDimension = cfgMtchContrList.getFirst().getMatchDimension();
        }
        Map<String, List<CfgDiscountFeeMapping>> feeMap = new HashMap<>();
        if (CollUtil.isNotEmpty(feeMappingList)) {
            feeMap.putAll(feeMappingList.stream().collect(Collectors.groupingBy(CfgDiscountFeeMapping::getExpenseName)));
        }
        if (CollUtil.isNotEmpty(items)) {
            int index = 1;
            for (StacFormBillFeeItem item : items) {
                // 序号
                item.setItemIndex(new BigDecimal(index++));
                // 成本中心
                item.setCostCenter(costCenter);
                // 成本中心描述
                item.setCostCenterTxt(constCenterTxt);
                List<CfgDiscountFeeMapping> mappingList = feeMap.get(item.getDeductionName());
                if (CollUtil.isNotEmpty(mappingList)) {
                    // 2、费用投入小类、合同费用名称根据费用映射表自动带出，未自动带出的为空，人工选择
                    // 费用投入小类
                    item.setCostSubtype(String.join(",", mappingList.stream().map(
                            CfgDiscountFeeMapping::getInvestSubCategory).filter(StringUtils::isNotEmpty).distinct().toList()));
                    // 合同费用名称
                    item.setContractTermsType(String.join(",", mappingList.stream().map(
                            CfgDiscountFeeMapping::getContractTermsType).filter(StringUtils::isNotEmpty).distinct().toList()));

                    if (StringUtils.isNotEmpty(item.getContractTermsType())) {
                        // 能够映射出合同费用名称，则扣款类型为合同费用
                        item.setDeductionType(StacBillFeeDeductionTypeEnum.CONTRACT_FEE.getCode());
                    } else if (StringUtils.isNotEmpty(item.getCostSubtype())) {
                        // 能够映射出费用投入小类，则扣款类型为非合同费用
                        item.setDeductionType(StacBillFeeDeductionTypeEnum.NON_CONTRACT_FEE.getCode());
                    } else {
                        // 未映射出的，扣款类型后台记录为暂扣（未匹配）
                        item.setDeductionType(StacBillFeeDeductionTypeEnum.NOT_MATCHED.getCode());
                    }
                } else {
                    // 默认：扣款类型后台记录为暂扣（未匹配）
                    item.setDeductionType(StacBillFeeDeductionTypeEnum.NOT_MATCHED.getCode());
                }
                // 初始的扣款类型
                item.setInitDeductionType(item.getDeductionType());
                item.setBusinessId(businessId);
            }
            /*
                5、根据合同条款匹配基本逻辑（销售组织+系统+账单扣费名称+合同扣费区间）及匹配逻辑配置表匹配合同条款编号：
                ①根据票折流程中销售组织+系统在合同条款报表中找相同销售组织+系统的数据
                ②账单扣费名称或映射的费用名称与合同条款内容一致
                ③合同条款的生效日期和结束时间完全覆盖合同费用区间：生效日期≤合同费用区间开始日期，结束时间≥合同费用区间截止日期
                5.1若匹配到唯一合同条款，则自动带出该合同条款的合同条款编号（后台记录key值：合同条款编号+合同条款附加编号+内部审批单号）
                5.2若不能匹配到合同条款或者匹配到2个及以上合同条款，则不自动带出合同条款，需人工选择
             */
            if (items.stream().anyMatch(item -> StringUtils.equals(StacBillFeeDeductionTypeEnum.CONTRACT_FEE.getCode(), item.getDeductionType()))) {
                // 查询2.0的账扣合同条款
                ContractTermFilterVO contractFilter = new ContractTermFilterVO();
                contractFilter.setVkorg(vkorg);
                contractFilter.setSys(kdgrp);
                contractFilter.setDeductType(DiscountConstant.DEDUCTION_TYPE_ACCT);
                List<ContractTermDetailDTO> contractTermList = fssc2Service.queryContractTermDetail(contractFilter);
                for (StacFormBillFeeItem item : items) {
                    if (StringUtils.equals(StacBillFeeDeductionTypeEnum.CONTRACT_FEE.getCode(), item.getDeductionType())) {
                        ContractTermDetailDTO contractTerm = getMtchedContractTerm(mtchDimension, item, contractTermList);
                        if (contractTerm != null) {
                            // 若匹配到唯一合同条款，则自动带出该合同条款的合同条款编号（后台记录key值：合同条款编号+合同条款附加编号+内部审批单号）
                            item.setContractTermsId(contractTerm.getContractTermsId());
                            item.setContractTermsSubId(contractTerm.getContractTermsSubId());
                            item.setContractOrderId(contractTerm.getOrderid());
                            item.setContractTermsType(contractTerm.getContractTermsType());
                            // 计算合同条款可用金额
                            setContractTermAmount(commCcpHead, item, null);
                        }
                    }
                }
            }
        }
        // 赋值展示顺序：按业务排序规则计算 display_order 并持久化
        assignDisplayOrder(items);
    }

    /**
     * 按业务排序规则为明细行赋值 display_order
     * <p>
     * 排序规则（优先级由高到低）：
     * <pre>
     * 1. 费用映射表无法自动带出（mappingFlag = null 或 0）的行排在最前
     * 2. 已带出的行按扣款类型优先级排序：
     *    非合同费用 > 合同费用 > 错扣 > 暂扣款 > 手续费 > 退货红字 > 押金/保证金
     * 3. 同优先级内按 itemIndex 升序
     * </pre>
     *
     * @param items 明细行列表（原地修改 displayOrder 字段）
     */
    private void assignDisplayOrder(List<StacFormBillFeeItem> items) {
        if (CollUtil.isEmpty(items)) {
            return;
        }
        // 扣款类型优先级 Map（值越小排越前；未带出行 mappingFlag=0 优先级最高，直接在排序键中处理）
        Map<String, Integer> deductionTypePriority = new LinkedHashMap<>(16);
        deductionTypePriority.put(StacBillFeeDeductionTypeEnum.NON_CONTRACT_FEE.getCode(), 1);
        deductionTypePriority.put(StacBillFeeDeductionTypeEnum.CONTRACT_FEE.getCode(), 2);
        deductionTypePriority.put(StacBillFeeDeductionTypeEnum.ERROR_DEDUCTION.getCode(), 3);
        deductionTypePriority.put(StacBillFeeDeductionTypeEnum.TEMPORARY_DEDUCTION.getCode(), 4);
        deductionTypePriority.put(StacBillFeeDeductionTypeEnum.FEE_CHARGE.getCode(), 5);
        deductionTypePriority.put(StacBillFeeDeductionTypeEnum.RETURN_RED_INVOICE.getCode(), 6);
        deductionTypePriority.put(StacBillFeeDeductionTypeEnum.DEPOSIT.getCode(), 7);

        List<StacFormBillFeeItem> sorted = new ArrayList<>(items);
        sorted.sort(Comparator
                // 规则1：未带出（mappingFlag 为 null 或 0）排最前
                .comparingInt((StacFormBillFeeItem item) ->
                        (item.getMappingFlag() == null || item.getMappingFlag() == 0) ? 0 : 1)
                // 规则2：按扣款类型优先级
                .thenComparingInt(item ->
                        deductionTypePriority.getOrDefault(item.getDeductionType(), 0))
                // 规则3：同类型内按 itemIndex 升序
                .thenComparing(item ->
                        item.getItemIndex() != null ? item.getItemIndex() : BigDecimal.ZERO));

        for (int i = 0; i < sorted.size(); i++) {
            sorted.get(i).setDisplayOrder(i + 1);
        }
    }

    /**
     * @Description 获取合同数据匹配
     * @param mtchDimension 匹配维度
     * @param item 账扣费用行项目
     * @param list 合同条款清单
     * @return cn.wilmar.acrc.domain.dto.ContractTermDetailDTO
     * @Author xinpu
     * @Date 2026-03-03 8:34
     */
    private ContractTermDetailDTO getMtchedContractTerm(String mtchDimension, StacFormBillFeeItem item, List<ContractTermDetailDTO> list) {
        /*
            5、根据合同条款匹配基本逻辑（销售组织+系统+账单扣费名称+合同扣费区间）及匹配逻辑配置表匹配合同条款编号：
            ①根据票折流程中销售组织+系统在合同条款报表中找相同销售组织+系统的数据
            ②账单扣费名称或映射的费用名称与合同条款内容一致
            ③合同条款的生效日期和结束时间完全覆盖合同费用区间：生效日期≤合同费用区间开始日期，结束时间≥合同费用区间截止日期
            5.1若匹配到唯一合同条款，则自动带出该合同条款的合同条款编号（后台记录key值：合同条款编号+合同条款附加编号+内部审批单号）
            5.2若不能匹配到合同条款或者匹配到2个及以上合同条款，则不自动带出合同条款，需人工选择
         */
        if (CollUtil.isEmpty(list)) {
            return null;
        }
        // 提取账单项关键信息
        String expenseName = item.getDeductionName();
        String contractTermsType = item.getContractTermsType();
        Date startDate = item.getContractStartDate();
        Date endDate = item.getContractEndDate();
        //如果合同费用区间为空，则不匹配，留待前端选择
        if (null == startDate || null == endDate) {
            return null;
        }
        List<ContractTermDetailDTO> result = list.stream()
                .filter(term -> {
                    // 1. 维度匹配检查
                    if (StringUtils.isNotEmpty(mtchDimension)) {
                        String itemKey = TicketDiscountUtils.genMtchContractKey(mtchDimension, item);
                        String termKey = TicketDiscountUtils.getContractTermKey(mtchDimension, term);
                        if (!StringUtils.equals(itemKey, termKey)) {
                            return false;
                        }
                    }

                    // 2. 费用名称匹配检查
                    String termContractTermsType = term.getContractTermsType();
                    boolean isNameMatched = StringUtils.equals(expenseName, termContractTermsType)
                            || StringUtils.contains(contractTermsType, termContractTermsType);
                    if (!isNameMatched) {
                        return false;
                    }

                    // 3. 日期范围匹配检查：生效日期≤合同费用区间开始日期，结束时间≥合同费用区间截止日期
                    // startDate >= termStartDate
                    boolean isStartDateValid = DateUtil.compare(startDate, term.getStartDate()) >= 0;
                    // endDate <= termEndDate
                    boolean isEndDateValid = DateUtil.compare(endDate, term.getEndDate()) <= 0;

                    return isStartDateValid && isEndDateValid;
                })
                .toList();

        // 若不能匹配到合同条款或者匹配到2个及以上合同条款，则不自动带出合同条款，需人工选择
        return CollUtil.isNotEmpty(result) && result.size() == 1 ? result.getFirst() : null;
    }

    /**
     * 赋値费用类型（costCategory）
     * <p>
     * 10.1 扣款类型为合同费用：取合同条款中的费用类型（costCategory）。<br/>
     * 10.2 扣款类型为非合同费用：根据 ACT 单的 procType + actExpenseType 判断。<br/>
     * - E02 / E17： actExpenseType = DS → 直销费用；其余 → 营销费用。<br/>
     * - E11：营销费用。<br/>
     * - E07：不自动带出，保持原有值。<br/>
     * 10.3 扣款类型为错扣/按金保证金/暂扣款/手续费/退货红字：费用类型 = 扣款类型。
     *
     * @param item           账扣费用明细行
     * @param procType       ACT 单流程类型（E02/E07/E11/E17），非合同费用场景传入，其余传 null
     * @param actExpenseType ACT 单费用类型（DS/PT），E02/E17 场景传入，其余传 null
     * @return 费用类型 code
     */
    private String resolveCostCategory(StacFormBillFeeItem item, String procType, String actExpenseType) {
        String deductionType = item.getDeductionType();
        if (StacBillFeeDeductionTypeEnum.CONTRACT_FEE.getCode().equals(deductionType)) {
            // 10.1 合同费用：取合同条款带出的费用类型
            return item.getCostCategory();
        } else if (StacBillFeeDeductionTypeEnum.NON_CONTRACT_FEE.getCode().equals(deductionType)) {
            // 10.2 非合同费用：根据 ACT 单流程类型和费用类型判断
            if (DiscountConstant.FSSC2_PROC_TYPE_E02.equals(procType)
                    || DiscountConstant.FSSC2_PROC_TYPE_E17.equals(procType)) {
                // E02/E17： DS-直销费用；其余（PT）-营销费用
                return DiscountConstant.FSSC2_EXPENSE_TYPE_DS.equals(actExpenseType)
                        ? StacBillFeeCostCategoryEnum.DIRECT_SALES_FEE.getCode()
                        : StacBillFeeCostCategoryEnum.MARKETING_FEE.getCode();
            } else if (DiscountConstant.FSSC2_PROC_TYPE_E11.equals(procType)) {
                // E11：营销费用
                return StacBillFeeCostCategoryEnum.MARKETING_FEE.getCode();
            } else {
                // E07 及其他：不自动带出，保持原有值
                return item.getCostCategory();
            }
        } else if (StacBillFeeDeductionTypeEnum.ERROR_DEDUCTION.getCode().equals(deductionType)
                || StacBillFeeDeductionTypeEnum.DEPOSIT.getCode().equals(deductionType)
                || StacBillFeeDeductionTypeEnum.TEMPORARY_DEDUCTION.getCode().equals(deductionType)
                || StacBillFeeDeductionTypeEnum.FEE_CHARGE.getCode().equals(deductionType)
                || StacBillFeeDeductionTypeEnum.RETURN_RED_INVOICE.getCode().equals(deductionType)) {
            // 10.3 错扣/按金保证金/暂扣款/手续费/退货红字：费用类型 = 扣款类型
            return deductionType;
        } else {
            return item.getCostCategory();
        }
    }

    /**
     * 判断合同条款是否完全覆盖费用区间
     * 完全覆盖条件：合同生效日 ≤ 费用区间开始日 且 合同结束日 ≥ 费用区间结束日
     *
     * @param term         合同条款
     * @param feeStartDate 费用区间开始日（可为 null）
     * @param feeEndDate   费用区间结束日（可为 null）
     * @return true-完全覆盖，false-仅部分覆盖或无区间信息
     */
    private boolean isFullCover(ContractTermDetailDTO term, Date feeStartDate, Date feeEndDate) {
        if (feeStartDate == null || feeEndDate == null) {
            return false;
        }
        Date termStart = term.getStartDate();
        Date termEnd = term.getEndDate();
        if (termStart == null || termEnd == null) {
            return false;
        }
        return !termStart.after(feeStartDate) && !termEnd.before(feeEndDate);
    }

    /**
     * 按结束日期降序比较两个合同条款（日期越新排越前）
     *
     * @return 负数表示 term1 排在 term2 前，正数表示 term1 排在 term2 后，0 表示相同
     */
    private int compareEndDateDesc(ContractTermDetailDTO term1, ContractTermDetailDTO term2) {
        Date end1 = term1.getEndDate();
        Date end2 = term2.getEndDate();
        if (end1 == null && end2 == null) {
            return 0;
        }
        if (end1 == null) {
            return 1;
        }
        if (end2 == null) {
            return -1;
        }
        // 降序：end2 和 end1 比较（越新排越前）
        return end2.compareTo(end1);
    }

    /**
     * 自动赋值处理方式，并持久化
     * <p>
     * 赋值规则：
     * <pre>
     * SET（赋值场景）
     *   1.1 生成报销单草稿 / 1.2 关联核销单号确定：处理方式 = 费用报销
     *   1.3 发起特殊红字流程（扣款类型=合同费用 且 合同条款费用分类=合约内费用）：处理方式 = 合同费用（计提）
     *
     * CLEAR（清空场景）
     *   1.1/1.2 关联的核销单号全部删除后：处理方式清空
     *   1.3    关联的特殊红字单号全部删除后：处理方式清空
     * </pre>
     *
     * @param item      账扣费用行项目（已持有最新字段值）
     * @param setType   赋值类型：REIMBURSE-费用报销赋值, CONTRACT_JT-合同费用计提赋值,
     *                           CLEAR_REIMB-核销单全部删除清空, CLEAR_CREDIT-红字单全部删除清空
     */
    private void resolveHandMethod(StacFormBillFeeItem item, StacBillFeeHandMethodSetTypeEnum setType) {
        switch (setType) {
            case REIMBURSE:
                // 1.1 生成报销单草稿 / 1.2 关联核销单号：处理方式 = 费用报销
                item.setHandMethod(StacBillFeeHandMethodEnum.FEE_PAY.getCode());
                break;
            case CONTRACT_JT:
                // 1.3 发起特殊红字：扣款类型=合同费用 且 合同条款费用分类=合约内费用 时赋值处理方式=合同费用（计提）
                boolean isContractFee = StacBillFeeDeductionTypeEnum.CONTRACT_FEE.getCode()
                        .equals(item.getDeductionType());
                boolean isContractualCost = DiscountConstant.SIMPLIFY_CONTRACTUAL_COSTS
                        .equals(item.getContractTermsSimplify());
                if (isContractFee && isContractualCost) {
                    item.setHandMethod(StacBillFeeHandMethodEnum.CONTRACT_FEE_JT.getCode());
                }
                break;
            case CLEAR_REIMB:
                // 核销单号全部删除 → 处理方式清空（仅清空费用报销场景）
                long reimbCount = reimbRelationService.count(new LambdaQueryWrapper<DiffFormBillReimbRelation>()
                        .eq(DiffFormBillReimbRelation::getBillItemId, item.getId())
                        .eq(DiffFormBillReimbRelation::getDeleteFlag, 0));
                if (reimbCount == 0) {
                    item.setHandMethod(null);
                    // 关联核销单号全部删除后，是否手工关联报销单恢复空值
                    item.setIsManualRelateReimb(null);
                }
                break;
            case CLEAR_CREDIT:
                // 特殊红字单号全部删除 → 处理方式清空（仅清空合同费用计提场景）
                if (StringUtils.isEmpty(item.getRelatedCreditInvoiceNo())) {
                    item.setHandMethod(null);
                }
                break;
        }
        resolveStatusAndAmount(item);
        stacFormBillFeeItemService.updateById(item);
    }

    /**
     * 计算账扣费用行项目的解决状态和解决金额，并回写至 item
     * <p>
     * 规则说明：
     * <pre>
     * 1.1 扣款类型 = 押金/保证金 or 手续费
     *     解决状态 = 已解决
     *     解决金额 = splitAmount 有值取 splitAmount，否则取 deductionAmount
     *
     * 1.2 扣款类型 ≠ 押金/保证金 and 手续费
     *   1.2.1 处理方式 = 费用报销
     *         解决金额 = writeOffAmount（本次报销金额合计）
     *         当解决金额 == 扣费金额/拆分金额 且 belnrQzZk 有值 → 已解决，否则 → 未解决
     *   1.2.2 处理方式 = 合同费用（计提）
     *         解决金额 = 扣费金额/拆分金额
     *         belnrQzZk 有值 → 已解决，否则 → 未解决
     *   1.2.3 处理方式 = 结算单返还
     *         解决金额 = 实时查询 diff_form_fee_association 关联返还金额之和
     *           场景1（主动关联）：取 relationSplitAmount，无值取 relationBuckleAmount
     *           场景2（被关联）：取 splitAmount，无值取 buckleAmount
     *         清账凭证号有值 → 已解决，否则 → 未解决
     * </pre>
     *
     * @param item 账扣费用行项目
     */
    private void resolveStatusAndAmount(StacFormBillFeeItem item) {
        String deductionType = item.getDeductionType();
        // 有效扣费金额：拆分金额有值取拆分金额，否则取扣费金额（含税）
        BigDecimal effectiveAmount = item.getSplitAmount() != null ? item.getSplitAmount() : item.getDeductionAmount();

        // 1.1 扣款类型 = 押金/保证金 or 手续费
        boolean isDepositOrFeeCharge = StacBillFeeDeductionTypeEnum.DEPOSIT.getCode().equals(deductionType)
                || StacBillFeeDeductionTypeEnum.FEE_CHARGE.getCode().equals(deductionType);
        if (isDepositOrFeeCharge) {
            item.setResolvedAmount(effectiveAmount);
            item.setResolvedStatus(StacBillFeeResolvedStatusEnum.SOLVED.getCode());
            return;
        }

        // 1.2 扣款类型 ≠ 押金/保证金 and 手续费
        String handMethod = item.getHandMethod();
        if (StacBillFeeHandMethodEnum.FEE_PAY.getCode().equals(handMethod)) {
            // 1.2.1 处理方式 = 费用报销
            BigDecimal writeOffAmount = item.getWriteOffAmount() != null ? item.getWriteOffAmount() : BigDecimal.ZERO;
            item.setResolvedAmount(writeOffAmount);
            boolean isFullPaid = writeOffAmount.compareTo(effectiveAmount) == 0;
            boolean hasClearDoc = StringUtils.isNotEmpty(item.getBelnrQzZk());
            item.setResolvedStatus(isFullPaid && hasClearDoc
                    ? StacBillFeeResolvedStatusEnum.SOLVED.getCode()
                    : StacBillFeeResolvedStatusEnum.UNSOLVED.getCode());
        } else if (StacBillFeeHandMethodEnum.CONTRACT_FEE_JT.getCode().equals(handMethod)) {
            // 1.2.2 处理方式 = 合同费用（计提）
            item.setResolvedAmount(effectiveAmount);
            boolean hasClearDoc = StringUtils.isNotEmpty(item.getBelnrQzZk());
            item.setResolvedStatus(hasClearDoc
                    ? StacBillFeeResolvedStatusEnum.SOLVED.getCode()
                    : StacBillFeeResolvedStatusEnum.UNSOLVED.getCode());
        } else if (StacBillFeeHandMethodEnum.SETTLEMENT_RETURN.getCode().equals(handMethod)) {
            // 1.2.3 处理方式 = 结算单返还
            // 实时查询关联返还数据，涵盖两种场景：
            //   场景1：本行主动关联其他数据（businessId = item.businessId）
            //   场景2：本行被其他数据关联（relationBusId = item.businessId）
            String businessId = item.getBusinessId();
            List<DiffFormFeeAssociation> asscList = feeAssociationService.list(
                    new LambdaQueryWrapper<DiffFormFeeAssociation>()
                            .eq(DiffFormFeeAssociation::getBusinessId, businessId)
                            .eq(DiffFormFeeAssociation::getItemIndex, item.getItemIndex())
                            .or()
                            .eq(DiffFormFeeAssociation::getRelationBusId, businessId)
                            .eq(DiffFormFeeAssociation::getRelationItemIndex, item.getItemIndex())
            );
            BigDecimal returnAmount = BigDecimal.ZERO;
            if (CollUtil.isNotEmpty(asscList)) {
                for (DiffFormFeeAssociation assc : asscList) {
                    boolean isOwner = StringUtils.equals(businessId, assc.getBusinessId())
                            && (item.getItemIndex() == null ? assc.getItemIndex() == null
                            : item.getItemIndex().compareTo(NumberUtil.nullToZero(assc.getItemIndex())) == 0);
                    if (isOwner) {
                        // 场景1：本行是主动关联方，取关联行的金额（relationSplitAmount 有值取之，否则取 relationBuckleAmount）
                        BigDecimal amt = assc.getRelationSplitAmount() != null
                                ? assc.getRelationSplitAmount() : assc.getRelationBuckleAmount();
                        returnAmount = returnAmount.add(amt != null ? amt : BigDecimal.ZERO);
                    } else {
                        // 场景2：本行是被关联方，取本行侧的金额（splitAmount 有值取之，否则取 buckleAmount）
                        BigDecimal amt = assc.getSplitAmount() != null
                                ? assc.getSplitAmount() : assc.getBuckleAmount();
                        returnAmount = returnAmount.add(amt != null ? amt : BigDecimal.ZERO);
                    }
                }
            }
            item.setResolvedAmount(returnAmount);
            boolean hasClearDoc = StringUtils.isNotEmpty(item.getBelnrQzZk());
            item.setResolvedStatus(hasClearDoc
                    ? StacBillFeeResolvedStatusEnum.SOLVED.getCode()
                    : StacBillFeeResolvedStatusEnum.UNSOLVED.getCode());
        }
    }

    /**
     * 按开始日期降序比较两个合同条款（日期越新排越前）
     *
     * @return 负数表示 term1 排在 term2 前，正数表示 term1 排在 term2 后，0 表示相同
     */
    private int compareStartDateDesc(ContractTermDetailDTO term1, ContractTermDetailDTO term2) {
        Date start1 = term1.getStartDate();
        Date start2 = term2.getStartDate();
        if (start1 == null && start2 == null) {
            return 0;
        }
        if (start1 == null) {
            return 1;
        }
        if (start2 == null) {
            return -1;
        }
        // 降序：start2 和 start1 比较（越新排越前）
        return start2.compareTo(start1);
    }

    /**
     * 接收SAP返回的错扣暂扣款清账结果
     * <p>
     * 处理逻辑：
     * 1. 入参为空则直接返回成功；
     * 2. 取第一条记录的 businessId（流程单号）和 vbeln（清账凭证号）；
     * 3. 更新行项目号中的错扣暂扣款清账凭证（belnrQzZk / msgQzZk）；
     * 4. 更新关联返还数据对应的行项目清账凭证（通过 relationBusId 查 DiffFormFeeAssociation，再更新对应 item）。
     * </p>
     *
     * @param input SAP返回的清账结果行项目列表
     * @return ClearResultReturnMsg 处理结果报文
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public EsbReturnMsg receiveStacBillFeeClearResult(List<VbelnItemDTO> input) {
        // 经与SAP确认，一单清账申请只创建1个凭证号
        VbelnItemDTO item = input.getFirst();
        String procId = item.getBusinessId();// 申请单号-流程单号
        String vbeln = item.getVbeln();// 清账凭证号
        String vbelnMsg = item.getVbelnMsg();
        if (vbelnMsg != null && vbelnMsg.length() > 200) {
            vbelnMsg = vbelnMsg.substring(0, 200);
        }
        log.info("接收SAP错扣暂扣款清账结果 procId={}, vbeln={}, vbelnMsg={}", procId, vbeln, vbelnMsg);

        try {
            // 1、更新：行项目号中的错扣暂扣款清账凭证
            List<StacFormBillFeeItem> billFeeItems = stacFormBillFeeItemService.list(
                    new LambdaQueryWrapper<StacFormBillFeeItem>()
                            .eq(StacFormBillFeeItem::getBusinessId, procId)
                            .in(StacFormBillFeeItem::getDeductionType,
                                    Arrays.asList(StacBillFeeDeductionTypeEnum.ERROR_DEDUCTION.getCode(),
                                            StacBillFeeDeductionTypeEnum.TEMPORARY_DEDUCTION.getCode()))
            );
            if (CollUtil.isNotEmpty(billFeeItems)) {
                final String finalVbelnMsg = vbelnMsg;
                billFeeItems.forEach(i -> {
                    i.setBelnrQzZk(vbeln);
                    i.setMsgQzZk(finalVbelnMsg);
                });
                stacFormBillFeeItemService.updateBatchById(billFeeItems, 300);
                log.info("更新行项目清账凭证完成 procId={}, vbeln={}, count={}", procId, vbeln, billFeeItems.size());
            }

            // 2、更新：关联返还数据的错扣暂扣款清账凭证
            // 与 execClearF32 查询关联返还数据的逻辑对称：
            // 用当前单的费用行 id 匹配 DiffFormFeeAssociation.relationItemIndex，
            // 再取 itemIndex（前期单费用行 id）去回写前期单行的清账凭证
            if (CollUtil.isNotEmpty(billFeeItems)) {
                List<BigDecimal> currentItemIdList = billFeeItems.stream()
                        .map(i -> new BigDecimal(i.getId()))
                        .toList();
                List<DiffFormFeeAssociation> assocList = feeAssociationService.list(
                        new LambdaQueryWrapper<DiffFormFeeAssociation>()
                                .in(DiffFormFeeAssociation::getRelationItemIndex, currentItemIdList)
                );
                if (CollUtil.isNotEmpty(assocList)) {
                    // 收集关联前期费用行 id（itemIndex 字段，对应 stac_form_bill_fee_item.id）
                    List<Long> relItemIdList = assocList.stream()
                            .map(DiffFormFeeAssociation::getItemIndex)
                            .filter(Objects::nonNull)
                            .map(BigDecimal::longValue)
                            .distinct()
                            .toList();
                    if (CollUtil.isNotEmpty(relItemIdList)) {
                        List<StacFormBillFeeItem> relItems = stacFormBillFeeItemService.list(
                                new LambdaQueryWrapper<StacFormBillFeeItem>()
                                        .in(StacFormBillFeeItem::getId, relItemIdList)
                        );
                        if (CollUtil.isNotEmpty(relItems)) {
                            final String finalVbelnMsg2 = vbelnMsg;
                            relItems.forEach(i -> {
                                i.setBelnrQzZk(vbeln);
                                i.setMsgQzZk(finalVbelnMsg2);
                            });
                            stacFormBillFeeItemService.updateBatchById(relItems, 300);
                            log.info("更新关联返还行项目清账凭证完成 procId={}, vbeln={}, count={}", procId, vbeln, relItems.size());
                        }
                    }
                }
            }
            EsbReturnMsg msg = new EsbReturnMsg();
            ResponseResult result = new ResponseResult();
            result.setResponseCode(AcrcConstant.CUST_DATA_MSG_TYPE_SUCCESS);
            result.setResponseDesc("清账回写成功");
            // 3、更新账扣费用表头清账是否成功标志：凭证号不为空即视为清账成功
            int clearSuccessFlag = StringUtils.isNotEmpty(vbeln) ? 1 : 0;
            stacFormBillFeeHeadService.update(new LambdaUpdateWrapper<StacFormBillFeeHead>()
                    .eq(StacFormBillFeeHead::getBusinessId, procId)
                    .set(StacFormBillFeeHead::getZkClearSuccessFlag, clearSuccessFlag));
            log.info("更新清账成功标志完成 procId={}, zkClearSuccessFlag={}", procId, clearSuccessFlag);
            msg.setRspRslt(result);
            return msg;
        } catch (Exception e) {
            log.error("接收SAP错扣暂扣款清账结果处理失败 procId={}", procId, e);
            throw e;
        }
    }
}
