package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.wilmar.acrc.api.domain.*;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.constant.SpreadConstant;
import cn.wilmar.acrc.domain.*;
import cn.wilmar.acrc.domain.dto.DicDataDto;
import cn.wilmar.acrc.domain.dto.SpreadRppiErrorResultDto;
import cn.wilmar.acrc.domain.dto.SpreadValidationResultDto;
import cn.wilmar.acrc.domain.vo.SpreadVo;
import cn.wilmar.acrc.mapper.DiffFormSpreadRppiMapper;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.acrc.util.DictUtil;
import cn.wilmar.acrc.util.MatchUtil;
import cn.wilmar.acrc.util.SpreadUtil;
import cn.wilmar.diff.api.RemoteDiffService;
import cn.wilmar.diff.api.domain.MdmKmisPs;
import cn.wilmar.diff.api.domain.vo.SpreadPsFilterVo;
import cn.wilmar.flowable.api.domain.FlowInstance;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.Constants;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.security.utils.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Description: 价差处理实现类
 * @Author: xinpu
 * @Date: 2024-01-30 17:33
 * @Version: v1.0
 **/
@Service
@Slf4j
public class HandleSpreadServiceImpl implements IHandleSpreadService {
    private final IDiffFormBatchHeadService diffFormBatchHeadService;
    private final IDiffFormSpreadBatchService spreadBatchService;
    private final IDiffFormSpreadProcService spreadProcService;
    private final IDiffFormLoanService loanService;
    private final IMdmLoanInvoiceTypeService loanInvoiceTypeService;
    private final ICommCcpHeadService headService;
    private final IAcrcFormItemProcessService itemProcessService;
    private final IProcessService processService;
    private final IDiffCfgMrtlMapService mrtlMapService;
    private final IAcrcFormRuleService ruleService;
    private final ICfgRppiRelationService rppiRelationService;
    private final ICfgSpreadTailService cfgSpreadTailService;
    private final IAcrcFormBatchHeadService formBatchHeadService;
    private final IAcrcFormMarketDataService formMarketDataService;
    private final IAcrcFormSapDataService formSapDataService;
    private final ICfgSpreadBearDiffreasonService cfgSpreadBearDiffreasonService;
    private final IDiffFormSpreadRppiService spreadRppiService;
    private final IAcrcMdmService acrcMdmService;
    private final RemoteDiffService remoteDiffService;

    @Autowired
    public HandleSpreadServiceImpl(IDiffFormBatchHeadService diffFormBatchHeadService,
                                   IDiffFormSpreadBatchService spreadBatchService,
                                   IDiffFormSpreadProcService spreadProcService,
                                   IDiffFormLoanService loanService,
                                   IMdmLoanInvoiceTypeService loanInvoiceTypeService,
                                   ICommCcpHeadService headService,
                                   IAcrcFormItemProcessService itemProcessService,
                                   IProcessService processService,
                                   IDiffCfgMrtlMapService mrtlMapService,
                                   IAcrcFormRuleService ruleService,
                                   ICfgRppiRelationService rppiRelationService,
                                   ICfgSpreadTailService cfgSpreadTailService,
                                   IAcrcFormBatchHeadService formBatchHeadService,
                                   IAcrcFormMarketDataService formMarketDataService,
                                   IAcrcFormSapDataService formSapDataService,
                                   ICfgSpreadBearDiffreasonService cfgSpreadBearDiffreasonService,
                                   IDiffFormSpreadRppiService spreadRppiService,
                                   IAcrcMdmService acrcMdmService,
                                   RemoteDiffService remoteDiffService) {
        this.diffFormBatchHeadService = diffFormBatchHeadService;
        this.spreadBatchService = spreadBatchService;
        this.spreadProcService = spreadProcService;
        this.loanService = loanService;
        this.loanInvoiceTypeService = loanInvoiceTypeService;
        this.headService = headService;
        this.itemProcessService = itemProcessService;
        this.processService = processService;
        this.mrtlMapService = mrtlMapService;
        this.ruleService = ruleService;
        this.rppiRelationService = rppiRelationService;
        this.cfgSpreadTailService = cfgSpreadTailService;
        this.formBatchHeadService = formBatchHeadService;
        this.formMarketDataService = formMarketDataService;
        this.formSapDataService = formSapDataService;
        this.cfgSpreadBearDiffreasonService = cfgSpreadBearDiffreasonService;
        this.spreadRppiService = spreadRppiService;
        this.acrcMdmService = acrcMdmService;
        this.remoteDiffService = remoteDiffService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createForm(SpreadVo data) throws Exception {
        try {
            // 根据开票对账规则判断是否前置流程
            CommCcpHead head = data.getHead();
            List<AcrcFormItemProcess> itemProcesslist = data.getItemProcesslist();
            DiffFormBatchHead formBatchHead = data.getFormBatchHead();
            List<DiffFormSpreadBatch> items = data.getItems();
            // 根据销售组织，事业部，客户编码查询对账规则
            AcrcRuleForm acrcRuleForm = searchRuleForm(formBatchHead.getSalesOrg(), formBatchHead.getBu(), formBatchHead.getCust());
            // 处理对账规则相关：是否前置流程，业务员
            if (ObjectUtil.isNotNull(acrcRuleForm)) {
                // 是否前置流程
                head.setAdvance(acrcRuleForm.getPreInvoice());
                formBatchHead.setAdvance(acrcRuleForm.getPreInvoice());
            }

            // 赋值业务表头数据的业务员
            String saleEmployees = BatchFormUtils.getSaleEmployees(formBatchHead.getSalesOrg(), formBatchHead.getCust(), formBatchHead.getBu());
            if (StringUtils.isNotEmpty(saleEmployees)) {
                formBatchHead.setSaleEmployees(saleEmployees);
                // 表头赋值业务员
                head.setSaleEmployees(saleEmployees);
            }else{
                // 判断是否存在业务员
                log.error("根据对账规则没有找到业务员");
                return false;
            }

            // 赋值流程类型和业务类型
            assignProcTypeAndBusinessType(head);
            // 根据销售组织对应的公司编码，流程类型编码获取业务单号
            final String businessId = processService.generateBusinessId(head);
            // 补齐表头数据：待补齐字段：公司性质（1营销公司），HR组织编码，HR组织描述，集团，系统，客户组3编码，销售区域信息
            headService.completeHead(head);
            // 赋值业务表头数据：业务单号，客户组3和客户小类
            formBatchHead.setBusinessId(businessId);
            formBatchHead.setKvgr3(head.getKvgr3());
            formBatchHead.setZkhxldm(head.getZkhxldm());
            // 赋值业务单号
            itemProcesslist.forEach(item -> {
                item.setBusinessId(businessId);
                item.setProcType(head.getProcType());
            });
            items.forEach(item -> item.setBusinessId(businessId));
            // 查询对账批次表头
            AcrcFormBatchHead acrcFormBatchHead = formBatchHeadService.queryFormBatchHead(formBatchHead.getBatchNo());
            // 根据销售组织+事业部+客户编码查询物料映射表
            List<DiffCfgMrtlMap> mrtlMaps = mrtlMapService.searchMrtlMap(formBatchHead.getSalesOrg(), formBatchHead.getBu(), formBatchHead.getCust());
            // 查询尾差配置
            List<CfgSpreadTail> cfgSpreadTails = cfgSpreadTailService.searchCfgSpreadTail(formBatchHead.getBu(), formBatchHead.getKvgr3(), formBatchHead.getZkhxldm());
            // 是否关联价策不再取配置表
            List<DiffFormSpreadProc> procData = SpreadUtil.convertProcData(acrcFormBatchHead, items, mrtlMaps, isMustRppiRelation(head), cfgSpreadTails);
            // 处理业务表头流程相关字段
            handleBusiHeadProcData(procData, formBatchHead);
            //默认借贷项信息是完整的 2025-7-10 13:53:50-ymr
            formBatchHead.setLoanIntegrityFlag(1);
            //校验借贷项信息必输字段 2025-7-10 11:15:49-ymr
            checkLoanDataIntegrity(formBatchHead, items);
            // 转换借贷项数据
            List<DiffFormSpreadRppi> rppiData = new ArrayList<>();
            if (CollUtil.isNotEmpty(procData) && procData.stream().anyMatch(item -> item.getRppiFlag() != null && item.getRppiFlag()== 1)) {
                rppiData.addAll(convertProcToRpppiData(head, procData));
            }
            // 执行入库
            boolean isSaveHead = headService.completeAndSaveHead(head);
            boolean isSaveItemProcessList = itemProcessService.saveBatch(itemProcesslist);
            boolean isSaveBatchHead = diffFormBatchHeadService.save(formBatchHead);
            boolean isSaveSpreadBatch = spreadBatchService.saveBatch(items);
            boolean isSaveSpreadProc = spreadProcService.saveBatch(procData);
            if (CollUtil.isNotEmpty(rppiData)) {
                DiffFormSpreadRppiMapper rppiMapper = (DiffFormSpreadRppiMapper) spreadRppiService.getBaseMapper();
                // 存在时忽略，不存在时新增
                rppiMapper.insertIgnoreRppiData(rppiData);
            }
            // 更新卖场和我方的虚拟单号=分组号
            String batchNo = head.getBatchNo();
            List<Integer> groupNoList = items.stream()
                    .map(DiffFormSpreadBatch::getGroupNo).distinct().toList();
            formSapDataService.update(new UpdateWrapper<AcrcFormSapData>()
                    .setSql("virtual_no=group_no")
                    .setSql("mtch_key=group_no")
                    .lambda()
                    .set(AcrcFormSapData::getMtchMode, AcrcConstant.MATCH_TYPE_HAND)
                    .eq(AcrcFormSapData::getBatchNo, batchNo)
                    .and(wrapper -> ListUtil.partition(groupNoList, 1000)
                            .forEach(subList -> wrapper.or().in(AcrcFormSapData::getGroupNo, subList))));
            formMarketDataService.update(new UpdateWrapper<AcrcFormMarketData>()
                    .setSql("virtual_no=group_no")
                    .setSql("mtch_key=group_no")
                    .lambda()
                    .set(AcrcFormMarketData::getMtchMode, AcrcConstant.MATCH_TYPE_HAND)
                    .eq(AcrcFormMarketData::getBatchNo, batchNo)
                    .and(wrapper -> ListUtil.partition(groupNoList, 1000)
                            .forEach(subList -> wrapper.or().in(AcrcFormMarketData::getGroupNo, subList))));
            // 生成借贷项数据，统一由等待节点触发
            if (isSaveHead && isSaveItemProcessList && isSaveBatchHead && isSaveSpreadBatch && isSaveSpreadProc) {
                // 发起流程
                List<String> approvers = new ArrayList<>();
                approvers.add(saleEmployees);
                head.setDiffFormBatchHead(formBatchHead);
                return processService.startProc(head, approvers);
            } else {
                // 标记事务为回滚
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                return false;
            }
        } catch (Exception e) {
            // 标记事务为回滚
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            throw e;
        }
    }

    /**
     * @Description 差异数据转换价策数据
     * @param procData 差异数据
     * @return java.util.Collection<? extends cn.wilmar.acrc.domain.DiffFormSpreadRppi>
     * @Author xinpu
     * @Date 2026-01-05 13:32
     */
    private List<DiffFormSpreadRppi> convertProcToRpppiData(CommCcpHead head, List<DiffFormSpreadProc> procData) {
        if (CollUtil.isEmpty(procData)) {
            return new ArrayList<>();
        }
        List<DiffFormSpreadRppi> output= new ArrayList<>();
        // 增加条件：差异承担方，业务原因，差异原因都有值,且价策单号为空
        procData.stream()
                .filter(item -> StringUtils.isNotEmpty(item.getBearer()) 
                        && StringUtils.isNotEmpty(item.getBusiReason()) 
                        && StringUtils.isNotEmpty(item.getDiffReason()) 
                        && item.getRppiFlag() != null && item.getRppiFlag() == 1
                        && StringUtils.isEmpty(item.getPriceNo()))
                .collect(Collectors.groupingBy(SpreadUtil::getProcRppiKey))
                .forEach((key, value) -> {
                    // 按第一行转换价策数据
                    DiffFormSpreadProc firstItem = value.getFirst();
                    DiffFormSpreadRppi rppiItem = new DiffFormSpreadRppi();
                    rppiItem.setBusinessId(firstItem.getBusinessId());
                    rppiItem.setItemNum(0);
                    rppiItem.setGroupNo(firstItem.getGroupNo());
                    rppiItem.setProcMrtl(StringUtils.isNotEmpty(firstItem.getPmatnr()) ? firstItem.getPmatnr() : firstItem.getMrtl());
                    //本次占用数量 = 外包装数量
                    rppiItem.setCurrentQuantity(firstItem.getSumNumPackUnit());

                    // 销售订单创建日期清单
                    List<Date> salesOrderDateList = value.stream()
                            .map(DiffFormSpreadProc::getSalesOrderDate)
                            .filter(Objects::nonNull).toList();
                    value.forEach(item -> item.setSalesOrderDateList(salesOrderDateList));
                    output.add(rppiItem);
                });
        // 查询价策并自动分摊价策
        List<String> mrtlList = output.stream().map(DiffFormSpreadRppi::getProcMrtl).distinct().toList();
        SpreadPsFilterVo filter = new SpreadPsFilterVo();
        filter.setVkorg(head.getSalesOrg());
        filter.setKdgrp(head.getSysCode());
        filter.setCust(head.getCustomer());
        filter.setMrtlList(mrtlList);
        List<MdmKmisPs> mdmKmisPsData = searchSpreadPriceStratege(head.getBusinessId(), filter);
        if (CollUtil.isNotEmpty(mdmKmisPsData) && CollUtil.isNotEmpty(output)) {
            // 自动分摊价策
            autoAssignRppi(output, mdmKmisPsData, procData);
        }
        // 只返回有价策单号的
        return output.stream().filter(item -> StringUtils.isNotEmpty(item.getPriceNo())).toList();
    }

    /***
     * @Description 自动分摊价策
     * @param rppiData 价策清单
     * @param mdmKmisPsData 价策数据
     * @return void
     * @Author xinpu
     * @Date 2026-01-05 13:32
     */
    private void autoAssignRppi(List<DiffFormSpreadRppi> rppiData, List<MdmKmisPs> mdmKmisPsData, List<DiffFormSpreadProc> procData) {
        if (CollUtil.isNotEmpty(rppiData) && CollUtil.isNotEmpty(mdmKmisPsData) && CollUtil.isNotEmpty(procData)) {
            // 增加条件：差异承担方，业务原因，差异原因都有值
            Map<String, List<DiffFormSpreadProc>> procMap = procData.stream()
                    .filter(item -> StringUtils.isNotEmpty(item.getBearer())
                            && StringUtils.isNotEmpty(item.getBusiReason())
                            && StringUtils.isNotEmpty(item.getDiffReason())
                            && item.getRppiFlag() != null && item.getRppiFlag() == 1)
                    .collect(Collectors.groupingBy(SpreadUtil::getProcRppiKey));
            rppiData.forEach(rppiItem -> { 
                String key = SpreadUtil.getRppiProcKey(rppiItem);
                List<DiffFormSpreadProc> procItemList = procMap.get(key);
                if (CollUtil.isNotEmpty(procItemList)) {
                    MdmKmisPs psItem = getAutoMatchPs(mdmKmisPsData, rppiItem, procItemList.getFirst());
                    if (psItem != null) {
                        SpreadUtil.assignmentRppiFromKmisPs(psItem, rppiItem);
                        // 更新可用数量
                        psItem.setAvailableNum(NumberUtil.sub(psItem.getAvailableNum(), rppiItem.getCurrentQuantity()));
                        // 分配价策单号
                        procItemList.forEach(item -> item.setPriceNo(rppiItem.getPriceNo()));
                    }
                }
            });
        }
    }

    /**
     * @Description 获取自动分摊价策
     * @param mdmKmisPsData 价策数据
     * @param rppiItem 价差价策数据
     * @param procItem 差异数据
     * @return cn.wilmar.diff.api.domain.MdmKmisPs
     * @Author xinpu
     * @Date 2026-01-05 14:50
     */
    private MdmKmisPs getAutoMatchPs(List<MdmKmisPs> mdmKmisPsData, DiffFormSpreadRppi rppiItem, DiffFormSpreadProc procItem) {
        if (rppiItem == null || procItem == null) {
            return  null;
        }
        List<Date> salesOrderDateList = procItem.getSalesOrderDateList();
        if (CollUtil.isEmpty(salesOrderDateList)) {
            // 没有销售订单时间的，不自动匹配
            return null;
        }
        // 根据销售订单创建日期取开始日期和结束日期
        List<Date> noNoneDateList = salesOrderDateList.stream().filter(Objects::nonNull).toList();
        if (CollUtil.isEmpty(noNoneDateList)) {
            return null;
        }
        Date startDate = salesOrderDateList.stream().min(Date::compareTo).orElse(null);
        Date endDate = salesOrderDateList.stream().max(Date::compareTo).orElse(null);
        // 物料
        String mrtl = rppiItem.getProcMrtl();
        // 本次数量
        BigDecimal currentQuantity = NumberUtil.nullToZero(rppiItem.getCurrentQuantity());
        // 特供KA价（箱）≤客户箱价
        BigDecimal unitBprice = NumberUtil.nullToZero(procItem.getMktPackUnitPricePbd());
        // 获取物料匹配和时间匹配的价策清单
        List<MdmKmisPs> handleData = mdmKmisPsData.stream()
                .filter(item -> {
                    if (endDate != null) {
                        return StringUtils.equals(mrtl, item.getMatnr())
                                && !item.getStartDate().after(startDate) && !endDate.after(item.getEndDate())
                                && NumberUtil.nullToZero(item.getAvailableNum()).signum() > 0
                                && currentQuantity.compareTo(NumberUtil.nullToZero(item.getAvailableNum())) <= 0
                                && unitBprice.compareTo(NumberUtil.nullToZero(item.getKaSpecialBox())) > -1;
                    }
                    return false;
                }).toList();
        if (CollUtil.isEmpty(handleData)) {
            return null;
        }
        if (handleData.size() == 1) {
            return handleData.getFirst();
        }
        // 多值时，不自动匹配
        return null;
    }

    @Override
    public List<MdmKmisPs> searchSpreadPriceStratege(String businessId, SpreadPsFilterVo filter) {
        List<MdmKmisPs> output = new ArrayList<>();
        R<List<MdmKmisPs>> listR = remoteDiffService.searchSpreadPriceStrategy(filter, ServiceNameConstants.ACRC_SERVICE);
        List<MdmKmisPs> data = listR.getData();
        if (CollUtil.isNotEmpty(data)) {
            Integer currGroupNo = filter.getCurrGroupNo();
            List<String> appNoList = data.stream().map(MdmKmisPs::getAppNo).distinct().toList();
            // 查询价策单已占用数量
            List<DiffFormSpreadRppi> rppiList = spreadRppiService.list(new LambdaQueryWrapper<DiffFormSpreadRppi>()
                    .eq(DiffFormSpreadRppi::getDeleteFlag, SpreadConstant.RPPI_NO_DELETE_FLAG)
                    .in(DiffFormSpreadRppi::getPriceNo, appNoList)
                    .not(o -> o.eq(DiffFormSpreadRppi::getBusinessId, businessId)
                            .eq(currGroupNo != null, DiffFormSpreadRppi::getGroupNo, currGroupNo)));
            Map<String, BigDecimal> rppiMap = new HashMap<>();
            if (CollUtil.isNotEmpty(rppiList)) {
                Map<String, String> procStatusMap = new HashMap<>();
                // 查询出的价策数据，需要排除作废的占用
                List<String> rppiBusinessIdList = rppiList.stream()
                        .map(DiffFormSpreadRppi::getBusinessId)
                        .distinct().toList();
                List<FlowInstance> flowInstanceList = acrcMdmService.queryProcStatusMap(rppiBusinessIdList);
                if (CollUtil.isNotEmpty(flowInstanceList)) {
                    procStatusMap.putAll(flowInstanceList.stream()
                            .collect(Collectors.toMap(FlowInstance::getBusinessId, FlowInstance::getStatus, (k, v) -> v)));
                }
                // 按价策单号，客户编码和物料编码转map，value 合计本次占用数量
                rppiMap.putAll(rppiList.stream()
                                .filter(item -> !StringUtils.equals(ProcessConstants.Status.CANCELED.getState(), 
                                        procStatusMap.getOrDefault(item.getBusinessId(), "")))
                        .collect(Collectors.groupingBy(SpreadUtil::getRppiPsKey,
                        Collectors.mapping(
                                item -> NumberUtil.nullToZero(item.getCurrentQuantity()),Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
                        ))));
            }
            // 计算可用数量和CCP已占用数量，客户数量和占用数量
            data.forEach(item -> {
                // CCP已占用数量
                item.setSumUsedNum(rppiMap.getOrDefault(SpreadUtil.getPsKey(item), BigDecimal.ZERO));
                // 可用数量 = 限量-已使用数量-本单已使用数量
                item.setAvailableNum(NumberUtil.nullToZero(item.getPsLimit().subtract(NumberUtil.nullToZero(item.getSumUsedNum()))));
            });
            // 过滤金额和数量大于0的数据
            output.addAll(data.stream().filter(item -> item.getAvailableNum().compareTo(BigDecimal.ZERO) > 0).toList());
        }
        
        return output;
    }

    @Override
    public void autoMatchPrice(String businessId) {
        /*
            1、只处理：差异承担方，业务原因，差异原因有值，价策单号为空，且强制关联价策的数据
         */
        CommCcpHead commCcpHead = headService.searchHeadByBusinessId(businessId);
        List<DiffFormSpreadProc> procData = spreadProcService.list(new LambdaQueryWrapper<DiffFormSpreadProc>()
                .eq(DiffFormSpreadProc::getBusinessId, businessId)
                .eq(DiffFormSpreadProc::getRppiFlag, SpreadConstant.YES_RPPI)
                .isNotNull(DiffFormSpreadProc::getBearer)
                .isNotNull(DiffFormSpreadProc::getBusiReason)
                .isNotNull(DiffFormSpreadProc::getDiffReason)
                .and(o -> o.isNull(DiffFormSpreadProc::getPriceNo).or().eq(DiffFormSpreadProc::getPriceNo, "")));
        if (CollUtil.isNotEmpty(procData)) {
            List<DiffFormSpreadRppi> rppiList = convertProcToRpppiData(commCcpHead, procData);
            if (CollUtil.isNotEmpty(rppiList)) {
                // 保存价策单数据
                spreadRppiService.saveOrUpdateBatch(rppiList);
                // 更新价策单号
                List<DiffFormSpreadProc> handleProcData = procData.stream().filter(item -> StringUtils.isNotEmpty(item.getPriceNo())).toList();
                spreadProcService.updateBatchById(handleProcData);
            }
        }
    }

    private void handleBusiHeadProcData(List<DiffFormSpreadProc> procData, DiffFormBatchHead formBatchHead) {
        // 处理是否都为尾差
        handleAllTail(procData, formBatchHead);
        // 合计：差异总金额，低验总金额，尾差外低验总金额
        countDiffBaseAmount(procData, formBatchHead);
        // 是否需要关联价策：0-false,1-true
        formBatchHead.setRppiFlag(procData.stream().anyMatch(o -> o.getRppiFlag() == SpreadConstant.YES_RPPI) ? SpreadConstant.YES_RPPI : SpreadConstant.NOT_RPPI);
        // 汇总卖场结算总金额
        List<AcrcFormMarketData> marketAmountData = formMarketDataService.list(new LambdaQueryWrapper<AcrcFormMarketData>()
                .select(AcrcFormMarketData::getPriceBefDisc,
                        AcrcFormMarketData::getPriceAftDisc,
                        AcrcFormMarketData::getPriceBefDiscExtax,
                        AcrcFormMarketData::getPriceAftDiscExtax)
                .eq(AcrcFormMarketData::getBatchNo, formBatchHead.getBatchNo()));
        if (CollUtil.isNotEmpty(marketAmountData)) {
            // 合计对账金额
            formBatchHead.setTotalMatchAmount(marketAmountData.stream()
                    .map(item -> SpreadUtil.getMatchBalanceAmount(item, formBatchHead.getBalanceAmountType()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
        }
        // USER STORY 137099 TASK 138450
        // 是否需要调借贷项（0-false, 1-true），逻辑：整单差异承担方包含我司承担=1，否则=0
        formBatchHead.setLoanFlag(procData.stream().anyMatch(item -> SpreadConstant.BEARER_OUR.equals(item.getBearer())));
        //判断是否包含客户承担-不改结算（我方为准）的行
        formBatchHead.setBearNoModifyFlag(procData.stream().anyMatch(
                item -> SpreadConstant.BEARER_CUSTOM_NOT_MODIFY.equals(item.getBearer())));
        //判断是否包含客户承担-修改结算
        formBatchHead.setBearModifyFlag(procData.stream().anyMatch(
                item -> SpreadConstant.BEARER_CUSTOM_MODIFY.equals(item.getBearer())));
        //判断是否包含客户承担-重出结算
        formBatchHead.setResettlementFlag(procData.stream().anyMatch(
                item -> SpreadConstant.BEARER_CUSTOM_RESETTLEMENT.equals(item.getBearer())));
    }

    @Override
    public boolean reSubmitForm(String businessId) {
        return processService.resubmit(businessId);
    }

    /**
     * @Description 处理是否都为尾差
     * @param procData 差异数据
     * @param formBatchHead 业务表头数据
     * @Author xinpu
     * @Date 2024-06-13 15:40
     */
    private static void handleAllTail(List<DiffFormSpreadProc> procData, DiffFormBatchHead formBatchHead) {
        boolean isAllTail = procData.stream().allMatch(o -> o.getTailFlag() == SpreadConstant.YES_TAIL);
        if (isAllTail) {
            // 都为尾差，赋值业务表头是否都为尾差字段
            formBatchHead.setAllTailFlag(SpreadConstant.YES_TAIL);
            // 1、自动赋值：差异承担方为“我司承担”、业务原因为“YW0039“、差异原因：settlement_tail-结算尾差
            // 2、系统直接创建借贷项订单，不过企业和审批节点
            // 3、价差流程默认只带出“xxx-发票折扣不显示”（前置+非前置）
            String defaultOrderType = SpreadConstant.ORDER_TYPE_013;
            String defaultOrderTypeTxt = SpreadConstant.ORDER_TYPE_013_TXT;
            String defaultBusiReason = SpreadConstant.BUSI_REASON_YW0039;
            String defaultBusiReasonTxt = SpreadConstant.BUSI_REASON_YW0039_TXT;
            procData.forEach(item -> {
                // 差异承担方
                item.setBearer(SpreadConstant.BEARER_OUR);
                // 订单原因
                item.setOrderReason(defaultOrderType);
                item.setOrderReasonTxt(defaultOrderTypeTxt);
                // 业务原因
                item.setBusiReason(defaultBusiReason);
                item.setBusiReasonTxt(defaultBusiReasonTxt);
                // 差异原因
                item.setDiffReason(SpreadConstant.DIFF_REASON_SETTLEMENT_TAIL);
                item.setDiffReasonTxt(SpreadConstant.DIFF_REASON_SETTLEMENT_TAIL_TXT);
            });
        }
    }

    /**
     * @Description 计算业务表头基本的差异金额
     * @param procData 差异数据
     * @param formBatchHead 业务表头
     * @Author xinpu
     * @Date 2024-05-21 11:07
     */
    private static void countDiffBaseAmount(List<DiffFormSpreadProc> procData, DiffFormBatchHead formBatchHead) {
        // 合计：差异总金额，低验总金额，尾差外低验总金额，尾差外低验总金额-非客诉
        BigDecimal totalDiff = BigDecimal.ZERO;
        BigDecimal totalDiffLow = BigDecimal.ZERO;
        BigDecimal totalDiffLowNotail = BigDecimal.ZERO;
        BigDecimal totalDiffLowNotailNks = BigDecimal.ZERO;
        BigDecimal totalAmountKs = BigDecimal.ZERO;
        ICommCcpHeadService commCcpHeadService = SpringUtil.getBean(ICommCcpHeadService.class);
        CommCcpHead commHead = commCcpHeadService.searchHeadByBusinessId(formBatchHead.getBusinessId());
        String businessType = ObjectUtil.isNotEmpty(commHead) ? commHead.getBusinessType() : StringUtils.EMPTY;
        // 按分组号,物料编码分组
        Map<Integer, Map<String, List<DiffFormSpreadProc>>> handleMap = procData.stream()
                .collect(Collectors.groupingBy(DiffFormSpreadProc::getGroupNo, Collectors.groupingBy(DiffFormSpreadProc::getMrtl)));
        for (Map<String, List<DiffFormSpreadProc>> mrtlMap : handleMap.values()) {
            Set<String> mrtlKeySet = mrtlMap.keySet();
            for (String key : mrtlKeySet) {
                List<DiffFormSpreadProc> tempProcList = mrtlMap.get(key);
                // 尾差外低验总金额：取首行的
                DiffFormSpreadProc firstItem = tempProcList.getFirst();
                String diffReason = firstItem.getDiffReason();
                Integer tailFlag = NumberUtil.nullToZero(firstItem.getTailFlag());
                BigDecimal tempDiffAmount = firstItem.getDiffAmount();
                totalDiff = totalDiff.add(tempDiffAmount);
                if (tempDiffAmount.signum() == -1) {
                    totalDiffLow = totalDiffLow.add(tempDiffAmount);
                }
                //尾差外低验总金额
                if (tempDiffAmount.signum() == -1 && tailFlag == SpreadConstant.NOT_TAIL) {
                    totalDiffLowNotail = totalDiffLowNotail.add(tempDiffAmount);
                }

                if (SpreadConstant.BUSINESS_TYPE_NORMAL.equals(businessType)) {
                    //尾差外低验总金额-非客诉 金额差为负数时，去掉尾差部分，差异原因为客诉以外的行项目汇总金额（差异原因为空的不包含在内）
                    if (tempDiffAmount.signum() == -1 && tailFlag == SpreadConstant.NOT_TAIL
                            && StringUtils.isNotEmpty(diffReason) && !SpreadConstant.DIFF_REASON_CUSTOM_COMPLAINT.equals(diffReason)) {
                        totalDiffLowNotailNks = totalDiffLowNotailNks.add(tempDiffAmount);
                    }

                    //客诉总金额:差异原因为客诉且差异金额为负数的行项目汇总金额
                    if(tempDiffAmount.signum() == -1 && StringUtils.isNotEmpty(diffReason)
                            && SpreadConstant.DIFF_REASON_CUSTOM_COMPLAINT.equals(diffReason)){
                        totalAmountKs = totalAmountKs.add(tempDiffAmount);
                    }
                }

            }
        }

        //差异原因是否存在客诉
        boolean existKs = CollUtil.isNotEmpty(procData)  && procData.stream().anyMatch(
                item -> StringUtils.isNotEmpty(item.getDiffReason())
                && SpreadConstant.DIFF_REASON_CUSTOM_COMPLAINT.equals(item.getDiffReason()));

        formBatchHead.setTotalDiff(totalDiff);
        formBatchHead.setTotalDiffLow(totalDiffLow);
        formBatchHead.setTotalDiffLowNotail(totalDiffLowNotail);
        formBatchHead.setTotalDiffLowNotailNks(totalDiffLowNotailNks);
        formBatchHead.setTotalAmountKs(totalAmountKs);
        formBatchHead.setKsFlag(existKs ? 1 : 0);
        // 都为尾差时：赋值settlement_tail-结算尾差=差异总金额
        if (formBatchHead.getAllTailFlag() == 1) {
            formBatchHead.setTotalSettlementTail(totalDiff);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteByBusinessId(String businessId) {
        return headService.remove(new LambdaQueryWrapper<CommCcpHead>().eq(CommCcpHead::getBusinessId, businessId))
                && itemProcessService.remove(new LambdaQueryWrapper<AcrcFormItemProcess>().eq(AcrcFormItemProcess::getBusinessId, businessId))
                && diffFormBatchHeadService.remove(new LambdaQueryWrapper<DiffFormBatchHead>().eq(DiffFormBatchHead::getBusinessId, businessId))
                && spreadBatchService.remove(new LambdaQueryWrapper<DiffFormSpreadBatch>().eq(DiffFormSpreadBatch::getBusinessId, businessId))
                && spreadProcService.remove(new LambdaQueryWrapper<DiffFormSpreadProc>().eq(DiffFormSpreadProc::getBusinessId, businessId));
    }

    @Override
    public R generateSoData(String businessId) {
        // 先查询是否已经有借贷项数据
        if (CollUtil.isNotEmpty(loanService.list(new LambdaQueryWrapper<DiffFormLoan>()
                .select(DiffFormLoan::getId)
                .eq(DiffFormLoan::getBusinessId, businessId)))) {
            return R.fail(null, "该业务单号已存在借贷项数据，请勿重复推送");
        }
        // 生成对账数据
        R<List<DiffFormLoan>> loanDataR = convertSoData(businessId);
        if (Constants.FAIL == loanDataR.getCode()) {
            return R.fail(loanDataR.getMsg());
        }
        List<DiffFormLoan> loanData = loanDataR.getData();
        if (CollUtil.isNotEmpty(loanData)) {
            if (loanService.saveBatch(loanData)) {
                // 触发推送借贷项
                if (Constants.SUCCESS == loanService.sentToSap(businessId).getCode()) {
                    return R.ok(null, "生成借贷项数据成功，推送借贷项项数到SAP系统成功！");
                } else {
                    return R.fail("生成借贷项数据成功，推送借贷项数到SAP系统据失败");
                }
            }
            return R.fail("保存借贷项数据失败");
        } else {
            return R.fail("没有合法的我司承担差异数据，不能生成借贷项数据！");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleMqSpreadLoanItem(String businessId) {
        /*
        1、判断是否有借贷项数据：有转2；没有转1.1
            1.2、前置流程，无转换借贷项的差异数据时，进共享任务池
            1.3、非前置流程，无转换借贷项的差异数据时，结束流程
            1.3.1、价差流程整单差异承担方=客户承担-不改结算（我方为准），赋值：否需要调借贷项=0，结束流程，并进入回写对账批次状态
            1.4、转借贷项数据失败时，进共享任务池
            1.5、转换成功，等待借贷项创建结果回写处理
        2、判断是否都生成了vf01发票，都生成了，结束流程，否则转3
        3、判断是否都收到了借贷项凭证，都收到了，推送生成vf01发票，否则转4
        4、未都收到借贷项凭证，推送借贷项
            4.1、推送成功，等待借贷项创建结果回写处理
            4.2、推送失败，消息写入SAP借贷项返回消息，进入foc任务池
        5、借贷项和vf01发票创建结果回写
            5.1、借贷项或vf01创建失败，进入foc任务池
            5.2、借贷项和vf01发票都收到凭证号，都成功结束流程
        6、借贷项创建失败逻辑：vf01发票空，vf01发票消息有值
         */
        // 查询价差业务表头数据
        DiffFormBatchHead diffFormBatchHead = diffFormBatchHeadService.searchBatchHeadFromMaster(businessId);
        if (diffFormBatchHead == null) {
            log.error("价差业务表头数据不存在，业务单号：{}", businessId);
            return false;
        }

        //借贷项回写5次失败，就会到共享节点，期间如果job继续执行成功，BackBatchFlag有可能是2-已回写，就不需要再次执行后续处理逻辑
        if(SpreadConstant.BACK_BATCH_FLAG_YES == diffFormBatchHead.getBackBatchFlag()){
            log.info("价差借贷项回写已完成，业务单号：{}", businessId);
            return completeWaitTask(businessId, AcrcConstant.OA_TRANSFER_NO, CommonConstants.NO_FLAG);
        }
        //重置job尝试次数
        diffFormBatchHeadService.update(new LambdaUpdateWrapper<DiffFormBatchHead>()
                .set(DiffFormBatchHead::getAttemptNum, 0)
                .eq(DiffFormBatchHead::getBusinessId, businessId));

        // 查询借贷项数据
        List<DiffFormLoan> loanList = loanService.list(new LambdaQueryWrapper<DiffFormLoan>()
                .select(DiffFormLoan::getId, DiffFormLoan::getYhsoVbeln, DiffFormLoan::getVf01Invoice)
                .eq(DiffFormLoan::getBusinessId, businessId));
        // 1、不存在借贷项数据时，转换和推送借贷项数据，等待回写后结束等待节点
        if (CollUtil.isEmpty(loanList)) {
            boolean isAdvance = SpreadConstant.ADVANCE_FLAG == diffFormBatchHead.getAdvance();
            // 查询转换借贷项的差异数据
            List<DiffFormSpreadProc> procData = spreadProcService.searchOurProcByBusinessId(businessId);
            if (CollUtil.isEmpty(procData)) {
                // 无转换借贷项的差异数据时
                if (isAdvance) {
                    // 前置流程，进共享任务池
                    updateCommCcpHeadRemarks(businessId, "无转换借贷项的差异数据！");
                    return completeWaitTask(businessId, AcrcConstant.OA_TRANSFER_NO, CommonConstants.YES_FLAG);
                } else {
                    // 价差流程整单差异承担方=客户承担-不改结算（我方为准），赋值：否需要调借贷项=0，结束流程，并进入回写对账批次状态 USER STORY 137099 TASK 138450
                    procData = spreadProcService.searchByBusinessId(businessId);
                    if (procData.stream().allMatch(item -> SpreadConstant.BEARER_CUSTOM_NOT_MODIFY.equals(item.getBearer()))) {
                        // 更改业务表头：回写对账批次标识：0-不回写,1-准备回写，2-已回写
                        diffFormBatchHead.setBackBatchFlag(SpreadConstant.BACK_BATCH_FLAG_PREPARE);
                    }
                    diffFormBatchHeadService.updateById(diffFormBatchHead);
                    // 回写对账批次标识设置为1-准备回写的，不能结束当前节点，需要job回写完成结束
//                    return completeWaitTask(businessId, AcrcConstant.OA_TRANSFER_YES, CommonConstants.NO_FLAG);
                    return true;
                }
            }
            // 转换借贷项数据
            // 根据销售组织查询开票类型
            Map<String, List<String>> mdmLoanInvoiceTypeMap = loanInvoiceTypeService.getMdmLoanInvoiceTypeList(diffFormBatchHead.getSalesOrg());
            loanList = SpreadUtil.convertSoData(spreadProcService, diffFormBatchHead, procData, mdmLoanInvoiceTypeMap);
            if (CollUtil.isNotEmpty(loanList)) {
                // 赋值当前处理人
                String currUsername = SecurityUtils.getUsername();
                loanList.forEach(item -> {
                    item.setCreateBy(currUsername);
                    item.setUpdateBy(currUsername);
                });
                // 保存借贷项数据
                if (loanService.saveBatch(loanList)) {
                    // 保存成功，推送借贷项
                    if (Constants.SUCCESS == loanService.sentToSap(businessId).getCode()) {
                        // 推送借贷项项数到SAP系统成功
                        return true;
                    } else {
                        // 推送借贷项数到SAP系统据失败：消息写入SAP借贷项返回消息，进入foc任务池
                        updateCommCcpHeadRemarks(businessId, "推送失败，SAP未接收到数据");
                        return completeWaitTask(businessId, AcrcConstant.OA_TRANSFER_NO, CommonConstants.YES_FLAG);
                    }
                } else {
                    // 保存借贷项数据失败，进共享任务池
                    updateCommCcpHeadRemarks(businessId, "保存借贷项数据失败！");
                    return completeWaitTask(businessId, AcrcConstant.OA_TRANSFER_NO, CommonConstants.YES_FLAG);
                }
            } else {
                // 转换借贷项数据失败，进共享任务池
                updateCommCcpHeadRemarks(businessId, "转换借贷项数据失败！");
                return completeWaitTask(businessId, AcrcConstant.OA_TRANSFER_NO, CommonConstants.YES_FLAG);
            }
        }
        // 2、判断是否都生成了vf01发票，都生成了，结束流程，否则转3
        if (loanList.stream().allMatch(item -> StringUtils.isNotEmpty(item.getVf01Invoice()))) {
            // 结束流程，还有情况是借贷项，系统发票都创建成功，但是job回写借贷项到对账批次失败，不能直接结束流程，需要job回写完成结束
            if (SpreadConstant.BACK_BATCH_FLAG_YES == diffFormBatchHead.getBackBatchFlag()) {
                return completeWaitTask(businessId, AcrcConstant.OA_TRANSFER_YES, CommonConstants.NO_FLAG);
            }
        }
        // 3、判断是否都收到了借贷项凭证，都收到了，推送生成vf01发票，等待回写后结束等待节点，否则转4
        if (loanList.stream().allMatch(item -> StringUtils.isNotEmpty(item.getYhsoVbeln()))) {
            // 推送生成vf01发票
            if (loanService.createYhInvoice(businessId).getCode() == Constants.SUCCESS) {
                // 推送成功，等待借贷项创建结果回写处理
                return true;
            } else {
                // 推送vf01数据到SAP系统据失败：消息写入SAP借贷项返回消息，进入foc任务池
                updateCommCcpHeadRemarks(businessId, "推送失败，SAP未接收到数据");
                return completeWaitTask(businessId, AcrcConstant.OA_TRANSFER_NO, CommonConstants.YES_FLAG);
            }
        }
        // 4、未都收到借贷项凭证，推送借贷项，等待回写后结束等待节点
        if (Constants.SUCCESS == loanService.sentToSap(businessId).getCode()) {
            // 推送借贷项项数到SAP系统成功
            return true;
        } else {
            // 推送借贷项数到SAP系统据失败：消息写入SAP借贷项返回消息，进入foc任务池
            updateCommCcpHeadRemarks(businessId, "推送失败，SAP未接收到数据");
            return completeWaitTask(businessId, AcrcConstant.OA_TRANSFER_NO, CommonConstants.YES_FLAG);
        }
    }

    /**
     * @Description 更新CCP表头的备注字段
     * @param businessId 业务单号
     * @param msgTxt 备注消息
     * @Author xinpu
     * @Date 2024-09-20 17:21
     */
    private void updateCommCcpHeadRemarks(String businessId, String msgTxt) {
        headService.updateCommCcpHeadRemarks(businessId, msgTxt);
    }

    private boolean completeWaitTask(String businessId, int loanStatus, String isFocPool) {
        // 调用流程引擎结束等待节点
        return processService.completeLoanWaitTask(businessId,loanStatus, isFocPool);
    }

    @Override
    public R generateProcData(String businessId) {
        // 判断差异数据是否已存在
        if (CollUtil.isNotEmpty(spreadProcService.list(new LambdaQueryWrapper<DiffFormSpreadProc>()
                .select(DiffFormSpreadProc::getId)
                .eq(DiffFormSpreadProc::getBusinessId, businessId)))) {
            return R.fail(null, "该业务单号已存在差异项数据，请勿重复生成");
        }
        CommCcpHead head = headService.searchHeadByBusinessId(businessId);
        DiffFormBatchHead formBatchHead = diffFormBatchHeadService.searchBatchHead(businessId);
        List<DiffFormSpreadBatch> items = spreadBatchService.list(new LambdaQueryWrapper<DiffFormSpreadBatch>()
                .eq(DiffFormSpreadBatch::getBusinessId, businessId));
        // 根据销售组织，事业部，客户编码查询对账规则，判断借贷项改价-发票折扣不显示/显示，值有：null, 0-不显示，1-显示
        AcrcRuleForm acrcRuleForm = searchRuleForm(head.getSalesOrg(), head.getBu(), head.getCustomer());
        if (ObjectUtil.isNotNull(acrcRuleForm)) {
            // 是否前置流程
            head.setAdvance(acrcRuleForm.getPreInvoice());
        }
        // 查询对账批次表头
        AcrcFormBatchHead acrcFormBatchHead = formBatchHeadService.queryFormBatchHead(head.getBatchNo());
        // 根据销售组织+事业部+客户编码查询物料映射表
        List<DiffCfgMrtlMap> mrtlMaps = mrtlMapService.searchMrtlMap(head.getSalesOrg(), head.getBu(), head.getCustomer());
        // 判断是否必须关联价策 不再取配置表，都必须关联-xinpu20260105
        boolean beMustRppi = isMustRppiRelation(head);
        // 查询尾差配置
        List<CfgSpreadTail> cfgSpreadTails = cfgSpreadTailService.searchCfgSpreadTail(head.getBu(), head.getKvgr3(), head.getZkhxldm());
        List<DiffFormSpreadProc> procData = SpreadUtil.convertProcData(acrcFormBatchHead, items, mrtlMaps, beMustRppi, cfgSpreadTails);
        // 处理业务表头流程相关字段
        handleBusiHeadProcData(procData, formBatchHead);
        // 保存业务表头
        diffFormBatchHeadService.updateById(formBatchHead);
        if (spreadProcService.saveBatch(procData)) {
            // 转换借贷项数据
            List<DiffFormSpreadRppi> rppiData = new ArrayList<>();
            if (CollUtil.isNotEmpty(procData) && procData.stream().anyMatch(item -> item.getRppiFlag() != null && item.getRppiFlag()== 1)) {
                rppiData.addAll(convertProcToRpppiData(head, procData));
            }
            if (CollUtil.isNotEmpty(rppiData)) {
                spreadRppiService.saveAndUpdateRppiData(rppiData);
            }
            return R.ok(null, "生成差异项数据成功");
        } else {
            return R.fail("生成差异项数据失败");
        }
    }

    /**
     * @Description 是否必须关联价策
     * @param head 表头数据
     * @return boolean
     * @Author xinpu
     * @Date `2024-05-27` 14:42
     */
    @Override
    public boolean isMustRppiRelation(CommCcpHead head) {
        boolean isAdvance = SpreadConstant.ADVANCE_FLAG == head.getAdvance();
        return rppiRelationService.isRppiRelation(head.getSalesOrg(),
                head.getBu(),
                isAdvance ? SpreadConstant.STR_ADVANCE : SpreadConstant.STR_NO_ADVANCE,
                head.getKvgr3(),
                head.getZkhxldm());
    }

    @Override
    public Map<String, Object> initPageData(String businessId) {
        // 根据业务单号获取业务表头
        DiffFormBatchHead diffFormBatchHead = searchDiffFormBatchHead(businessId);
        if (diffFormBatchHead == null) {
            return new HashMap<>();
        }
        boolean isAdvance = diffFormBatchHead.getAdvance() == SpreadConstant.ADVANCE_FLAG;
        // 获取差异承担方业务原因配置表，根据是否前置查询可选业务选项
        List<CfgSpreadBearDiffreason> cfgSpreadBearDiffreasonList = cfgSpreadBearDiffreasonService.list(new LambdaQueryWrapper<CfgSpreadBearDiffreason>()
                .eq(isAdvance, CfgSpreadBearDiffreason::getAdvance, AcrcConstant.OA_TRANSFER_YES)
                .eq(!isAdvance, CfgSpreadBearDiffreason::getNoAdvance, AcrcConstant.OA_TRANSFER_YES));
        // 价差：差异承担方和价差：匹配原因
        Map<String, List<DicDataDto>> dicMap = DictUtil.getDicData(
                DictConstant.ARCR_YES_NO,
                DictConstant.SPREAD_DIFF_BEARER,
                DictConstant.SPREAD_DIFF_REASONS);
        Map<String, Object> output = new HashMap<>(dicMap);
        // 增加：差异承担方-差异原因关系数据
        output.put("cfgSpreadBearDiffreason", cfgSpreadBearDiffreasonList.stream()
                .collect(Collectors.groupingBy(CfgSpreadBearDiffreason::getBear,
                        Collectors.mapping(CfgSpreadBearDiffreason::getDiffReason, Collectors.toList()))));
        // 差异承担方根据配置表处理字典码
        List<String> cfgBearList = cfgSpreadBearDiffreasonList
                .stream()
                .map(CfgSpreadBearDiffreason::getBear)
                .distinct().toList();
        dicMap.get(StringUtils.toCamelCase(DictConstant.SPREAD_DIFF_BEARER))
                .removeIf(dicDataDto -> !cfgBearList.contains(dicDataDto.getValue()));
        return output;
    }

    @Override
    public boolean handleSpreadResettlement(String businessId) {
        // 查询公共表头
        CommCcpHead head = headService.searchHeadByBusinessId(businessId);
        // 查询对账业务表头信息
        DiffFormBatchHead formBatchHead = diffFormBatchHeadService.searchBatchHead(businessId);
        // 查询差异数据
        //价差重出结算处理：业务原因、差异原因均为空且不可编辑，其他行差异承担方均赋值为“客户承担-重出结算”
        spreadProcService.update(new LambdaUpdateWrapper<DiffFormSpreadProc>()
                .set(DiffFormSpreadProc::getBearer, SpreadConstant.BEARER_CUSTOM_RESETTLEMENT)
                .set(DiffFormSpreadProc::getDiffReason, null)
                .set(DiffFormSpreadProc::getBusiReason, null)
                .set(DiffFormSpreadProc::getBusiReasonTxt, null)
                .set(DiffFormSpreadProc::getOrderReason, null)
                .set(DiffFormSpreadProc::getOrderReasonTxt, null)
                .eq(DiffFormSpreadProc::getBusinessId, businessId)
        );

        List<DiffFormSpreadProc> procData = spreadProcService.searchByBusinessIdFromMaster(businessId);
        // 计算业务表头基本的差异金额，合计：差异总金额，低验总金额，尾差外低验总金额
        countDiffBaseAmount(procData, formBatchHead);
        // 获取待合计金额类型Map
        Map<String, BigDecimal> countAmountMap = getSpreadCountAmountMap();
        // 以分组号和物料号分组差异数据
        Map<Integer, Map<String, List<DiffFormSpreadProc>>> handleMap = procData.stream()
                .collect(Collectors.groupingBy(DiffFormSpreadProc::getGroupNo, Collectors.groupingBy(DiffFormSpreadProc::getMrtl)));
        Set<Integer> handleKeySet = handleMap.keySet();
        for (Integer groupNo : handleKeySet) {
            Map<String, List<DiffFormSpreadProc>> mrtlMap = handleMap.get(groupNo);
            Set<String> mrtlKeyset = mrtlMap.keySet();
            for (String mrtl : mrtlKeyset) {
                List<DiffFormSpreadProc> tempProcList = mrtlMap.get(mrtl);
                // tempProcList至少有一个元素
                DiffFormSpreadProc firstProc = tempProcList.getFirst();
                String diffReason = firstProc.getDiffReason();
                // 检查diffReason是否在映射中，并更新对应的BigDecimal值
                countAmountMap.computeIfPresent(diffReason, (k, v) -> v.add(firstProc.getDiffAmount()));
            }
        }

        formBatchHead.setTotalDiffSotime(countAmountMap.get(SpreadConstant.DIFF_REASON_SPECIAL_OFFER_TIME_DIFF));
        formBatchHead.setTotalDiffReturn(countAmountMap.get(SpreadConstant.DIFF_REASON_RETURN_DIFF));
        formBatchHead.setTotalDiffErrOrder(countAmountMap.get(SpreadConstant.DIFF_REASON_OUR_ORDER_ERROR));
        formBatchHead.setTotalDiffErrPrice(countAmountMap.get(SpreadConstant.DIFF_REASON_STORE_PRICE_ERROR));
        formBatchHead.setTotalDiffRealError(countAmountMap.get(SpreadConstant.DIFF_REASON_REAL_ERROR));
        formBatchHead.setTotalSettlementTail(countAmountMap.get(SpreadConstant.DIFF_REASON_SETTLEMENT_TAIL));
        // 处理客户名称
        formBatchHead.setCustTxt(head.getCustomerTxt());



        //清空价策信息
        spreadRppiService.remove(new LambdaUpdateWrapper<DiffFormSpreadRppi>()
                .eq(DiffFormSpreadRppi::getBusinessId, businessId));

        // 是否需要调借贷项（0-false, 1-true），逻辑：整单差异承担方包含我司承担=1，否则=0
        formBatchHead.setLoanFlag(false);
        formBatchHead.setLoanStatus(0);
        formBatchHead.setBackBatchFlag(SpreadConstant.BACK_BATCH_FLAG_NO);
        //判断是否包含客户承担-不改结算（我方为准）的行
        formBatchHead.setBearNoModifyFlag(false);
        //判断是否包含客户承担-修改结算
        formBatchHead.setBearModifyFlag(false);
        //判断是否包含客户承担-重出结算
        formBatchHead.setResettlementFlag(true);
        diffFormBatchHeadService.updateById(formBatchHead);
        // 更新流程公共表头
        head.setDiffFormBatchHead(formBatchHead);
        processService.updateDraft(head, ProcessConstants.Status.IN_PROCESS.getState());
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void refreshSpreadLoanData(String businessId) {
        // 1. 参数校验
        if (StringUtils.isEmpty(businessId)) {
            return;
        }

        // 4. 获取批次号
        DiffFormBatchHead diffBatchHead = diffFormBatchHeadService.searchBatchHead(businessId);
        if (diffBatchHead == null || StringUtils.isEmpty(diffBatchHead.getBatchNo())) {
            return;
        }


        // 2. 查询批次数据
        List<DiffFormSpreadBatch> batchData = spreadBatchService.list(
                new LambdaQueryWrapper<DiffFormSpreadBatch>()
                        .eq(DiffFormSpreadBatch::getBusinessId, businessId)
        );
        if (CollUtil.isEmpty(batchData)) {
            return;
        }

        // 3. 构建需要更新的发票集合
        Set<String> invoiceSet = new HashSet<>();
        String bu = diffBatchHead.getBu();
        for (DiffFormSpreadBatch item : batchData) {
            if (item.getDataType() == 0 && !checkLoanFields(bu, item).isEmpty()) {
                invoiceSet.add(item.getSysInvoice() + AcrcRuleConstant.SPLIT_DELIMITER + item.getInvoiceItem());
            }
        }
        if (CollUtil.isEmpty(invoiceSet)) {
            return;
        }

        String batchNo = diffBatchHead.getBatchNo();

        // 5. 查询SAP数据
        List<AcrcFormSapData> sapList = formSapDataService.queryFormSapData(
                batchNo,
                AcrcConstant.ACCT_DATA_SOURCE_UNMATCH
        );
        if (CollUtil.isEmpty(sapList)) {
            return;
        }

        // 6. 筛选需要更新的数据
        List<AcrcFormSapData> needUpdateList = sapList.stream()
                .filter(item -> invoiceSet.contains(
                        item.getSysInvoice() + AcrcRuleConstant.SPLIT_DELIMITER + item.getInvoiceItem()
                ))
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(needUpdateList)) {
            return;
        }

        // 7. 获取最新数据
        AcrcFormBatchHead batchHead = formBatchHeadService.queryFormBatchHead(batchNo);
        if (batchHead == null) {
            return;
        }

        List<AcrcFormSapData> latestList = formSapDataService.querySapBasisDataByBatch(batchHead, needUpdateList);
        if (CollUtil.isEmpty(latestList)) {
            return;
        }

        //从客户主数据销售试图获取价格组
        String priceGrp = SpreadUtil.getPricGrp(diffBatchHead);

        //8. 构建发票键到最新数据的映射
        Map<String, AcrcFormSapData> latestMap = latestList.stream()
                .collect(Collectors.toMap(
                        item -> item.getSysInvoice() + AcrcRuleConstant.SPLIT_DELIMITER + item.getInvoiceItem(),
                        item -> item,
                        (existing, replacement) -> existing
                ));

        //9. 更新批次数据
        List<DiffFormSpreadBatch> changeList = new ArrayList<>();
        for (DiffFormSpreadBatch item : batchData) {
            if (item.getDataType() != 0) {
                continue;
            }

            String invoiceKey = item.getSysInvoice() + AcrcRuleConstant.SPLIT_DELIMITER + item.getInvoiceItem();
            AcrcFormSapData sapData = latestMap.get(invoiceKey);
            if (sapData != null) {
                coverBatchLoanFields(diffBatchHead.getBalanceCompareNumberType(), item, sapData, priceGrp);
            }
            //handlePriceDiffConvertFactor中需要重新刷新转换系数，所以都要放入changeList
            changeList.add(item);
        }

        //10. 更新数据入库
        if (CollUtil.isNotEmpty(changeList)) {
            //重新获取转化系数
            BatchFormUtils.handlePriceDiffConvertFactor(changeList);
            spreadBatchService.saveOrUpdateBatch(changeList);
        }

        //11. 删除差异明细，根据价差对账批次数据重新生成
        spreadProcService.remove(new LambdaQueryWrapper<DiffFormSpreadProc>().eq(DiffFormSpreadProc::getBusinessId, businessId));

        //12. 重新生成业务差异明细
        //公共表头
        CommCcpHead head = headService.searchHeadByBusinessId(businessId);
        // 根据销售组织+事业部+客户编码查询物料映射表
        List<DiffCfgMrtlMap> mrtlMaps = mrtlMapService.searchMrtlMap(
                diffBatchHead.getSalesOrg(), diffBatchHead.getBu(), diffBatchHead.getCust());
        // 查询尾差配置
        List<CfgSpreadTail> cfgSpreadTails = cfgSpreadTailService.searchCfgSpreadTail(
                diffBatchHead.getBu(), diffBatchHead.getKvgr3(), diffBatchHead.getZkhxldm());
        //查询最新的数据 不再取配置表，都必须关联-xinpu20260105
        List<DiffFormSpreadBatch> newBatchList = spreadBatchService.list(
                new LambdaQueryWrapper<DiffFormSpreadBatch>().eq(DiffFormSpreadBatch::getBusinessId, businessId));
        List<DiffFormSpreadProc> newProcList = SpreadUtil.convertProcData(
                batchHead, newBatchList, mrtlMaps, isMustRppiRelation(head), cfgSpreadTails);
        // 处理业务表头流程相关字段
        diffBatchHead.setAllTailFlag(SpreadConstant.NOT_TAIL);
        handleBusiHeadProcData(newProcList, diffBatchHead);
        // 保存业务表头
        //校验借贷项信息必输字段 2025-7-10 11:15:49-ymr
        checkLoanDataIntegrity(diffBatchHead, newBatchList);
        diffFormBatchHeadService.updateById(diffBatchHead);
        spreadProcService.saveOrUpdateBatch(newProcList);

    }

    /**
     * @MethodName: coverBatchLoanFields
     * @Description: 覆盖数据
     * @Author: yangmingrui
     * @Date: 2025/7/10 16:43
     * @param: item
     * @param: sapData
     */
    private static void coverBatchLoanFields(String compareNumType, DiffFormSpreadBatch item, AcrcFormSapData sapData,  String priceGrp){
        //开票类型
        item.setInvoiceType(sapData.getInvoiceType());
        //客户代码（售达方）
        item.setCust(sapData.getSaleTo());
        //客户名称
        item.setCustTxt(sapData.getSaleToTxt());
        //客户采购订单号
        item.setPoNo(sapData.getPoNo());
        //客户新采购订单号
        item.setNewPoNo(sapData.getNewPoNo());
        //销售订单
        item.setSalesOrder(sapData.getSalesOrder());
        item.setSalesOrderItem(sapData.getSalesOrderItem());
        //提单号
        item.setBolNo(sapData.getBolNo());
        //提单行项目号
        item.setBolNoItem(sapData.getBolItemNo());
        //收货号
        item.setMrNo(sapData.getMrNo());
        //商品编码
        item.setGoods(sapData.getGoods());
        //条码号
        item.setBarCode(sapData.getBarCode());
        //销售单位
        item.setSalesUnit(sapData.getSalesUnit());
        //销售数量
        item.setSalesAmt(sapData.getSalesAmt());
        //规格
        item.setSpec(sapData.getSpec());
        //吨数
        item.setTonAmt(sapData.getTonAmt());
        //重量单位
        item.setUnit(sapData.getUnit());
        //含税单价
        item.setUnitPrice(sapData.getUnitPrice());
        //pgi日期
        item.setPgiDate(sapData.getPgiDate());
        //zdf日期
        item.setZdfDate(sapData.getZdfDate());
        //开票日期
        item.setInvoiceDate(sapData.getInvoiceDate());
        //折前未税金额
        item.setPriceBefDiscExtax(sapData.getPriceBefDiscExtax());
        //折后未税金额
        item.setPriceAftDiscExtax(sapData.getPriceAftDiscExtax());
        //折前含税金额
        item.setPriceBefDisc(sapData.getPriceBefDisc());
        //折后含税金额
        item.setPriceAftDisc(sapData.getPriceAftDisc());
        //物料中类代码
        item.setMrtlClassCode(sapData.getMrtlClassCode());
        //物料中类
        item.setMrtlClass(sapData.getMrtlClass());
        //装运类型
        item.setShipType(sapData.getShipType());
        //装运条件
        item.setShipCond(sapData.getShipCond());
        //工厂
        item.setPlant(sapData.getPlant());
        //装运点/接收点
        item.setShipPoint(sapData.getShippingPoint());
        // 数据类型标识 TZ-调整单 TH-退货
        item.setDataTypeFlag(sapData.getDataTypeFlag());
        item.setBoxNum(sapData.getBoxNum());
        item.setTonNum(sapData.getTonNum());
        item.setMinUnitNum(sapData.getMinUnitNum());
        item.setBolUnitNum(sapData.getBolUnitNum());
        item.setPackUnitNum(sapData.getPackUnitNum());

        //对账数量
        item.setBatchAmt(MatchUtil.getSapBatchAmt(compareNumType, sapData));
        //对账单位
        item.setBatchUnit(sapData.getAcctUnit());
        //在凭证中的条件单位
        item.setKmein(sapData.getKmein());


        //分销渠道
        item.setVtweg(sapData.getSaleChannel());
        item.setVtwegTxt(sapData.getSaleChannelTxt());
        //送达方
        item.setSendTo(sapData.getSendTo());
        //送达方名称
        item.setSendToTxt(sapData.getSendToTxt());
        //信贷控制范围
        item.setKkber(sapData.getCreditArea());
        item.setKkberTxt(sapData.getCreditAreaTxt());
        //生产线
        item.setProdLine(sapData.getProdLine());
        //生产线描述
        item.setProdLineTxt(sapData.getProdLineTxt());
        //系统发票
        item.setSysInvoice(sapData.getSysInvoice());
        //发票行项目
        item.setInvoiceItem(sapData.getInvoiceItem());
        //物料
        item.setMrtl(sapData.getMrtl());
        //物料描述
        item.setMrtlTxt(sapData.getMrtlTxt());
        //税率
        item.setTax(sapData.getTax());
        //sap扣点比例
        item.setDeductPoint(sapData.getSapDeductPoint());
        //折扣金额
        item.setDiscountAmount(sapData.getKbetr());
        //币种
        item.setCurrency(sapData.getCrcy());
        //国际贸易条款 (部分1)
        item.setIncoterms1(sapData.getIncoterms1());
        //厂商编码
        item.setCscode(sapData.getCscode());
        //厂商编码描述
        item.setCstext(sapData.getCstext());
        //是否贸易订单：01-正常厂编；02-非贸易厂编
        item.setMydd(sapData.getMydd());
        //价格组
        item.setPriceGrp(sapData.getPriceGrp());
        //
        if(StringUtils.isEmpty(item.getPriceGrp())){
            log.info("价格组为空，使用默认价格组{}", priceGrp);
            item.setPriceGrp(priceGrp);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public String checkLoanData(String businessId) {
        if (StringUtils.isEmpty(businessId)) {
            return "单据号不能为空！";
        }
        //刷新销售订单信息
        List<DiffFormSpreadBatch> itemList = spreadBatchService.list(new LambdaQueryWrapper<DiffFormSpreadBatch>()
                .eq(DiffFormSpreadBatch::getBusinessId, businessId));
        if (CollUtil.isEmpty(itemList)) {
            return "价差流程对账批次信息为空！";
        }
        //过滤我司数据
        List<DiffFormSpreadBatch> sapList = itemList.stream().filter(item -> 0 == item.getDataType()).toList();
        if (CollUtil.isEmpty(sapList)) {
            return "价差流程对账批次信息不包含我司数据!";
        }

        //校验借贷项信息完整性
        CommCcpHead ccpHead = headService.searchHeadByBusinessId(businessId);
        String bu = ccpHead.getBu();
        String msgFormat = "我司数据提单{0}对应借贷项字段{1}为空；";
        StringBuilder sbd = new StringBuilder();
        boolean isDataIntegrity = true;
        for (DiffFormSpreadBatch item : sapList) {
            List<String> nullFieldList  = checkLoanFields(bu, item);
            if (CollUtil.isNotEmpty(nullFieldList)) {
                isDataIntegrity = false;
                String bolInfo = String.join(AcrcRuleConstant.SPECIAL_SHORT_LINE, item.getBolNo(), item.getBolNoItem());
                sbd.append(MessageFormat.format(msgFormat, bolInfo, String.join(AcrcRuleConstant.DELIMITER_CN, nullFieldList)));
            }
        }

        int dataIntegrityFlag = isDataIntegrity ? 1 : 0;
        diffFormBatchHeadService.update(new LambdaUpdateWrapper<DiffFormBatchHead>()
                .set(DiffFormBatchHead::getLoanIntegrityFlag, dataIntegrityFlag)
                .eq(DiffFormBatchHead::getBusinessId, businessId));


        processService.saveDraft(ccpHead, ProcessConstants.Status.IN_PROCESS.getState());

        return sbd.toString();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public R reGenerateProcData(String businessId) {
        if(StringUtils.isEmpty(businessId)){
            return R.fail(null, "单据号不能为空!");
        }
        DiffFormBatchHead formBatchHead = diffFormBatchHeadService.searchBatchHead(businessId);
        AcrcFormBatchHead acrcFormBatchHead = formBatchHeadService.queryFormBatchHead(formBatchHead.getBatchNo());
        CommCcpHead head = headService.searchHeadByBusinessId(businessId);
        List<DiffFormSpreadBatch> items = spreadBatchService.list(new LambdaQueryWrapper<DiffFormSpreadBatch>()
                .eq(DiffFormSpreadBatch::getBusinessId, businessId));
        // 根据销售组织+事业部+客户编码查询物料映射表
        List<DiffCfgMrtlMap> mrtlMaps = mrtlMapService.searchMrtlMap(formBatchHead.getSalesOrg(),
                formBatchHead.getBu(), formBatchHead.getCust());
        // 查询尾差配置 
        List<CfgSpreadTail> cfgSpreadTails = cfgSpreadTailService.searchCfgSpreadTail(formBatchHead.getBu(), formBatchHead.getKvgr3(), formBatchHead.getZkhxldm());
        List<DiffFormSpreadProc> procData = SpreadUtil.convertProcData(acrcFormBatchHead, items, mrtlMaps, isMustRppiRelation(head), cfgSpreadTails);
        // 处理业务表头流程相关字段
        handleBusiHeadProcData(procData, formBatchHead);
        // 保存业务表头
        diffFormBatchHeadService.updateById(formBatchHead);
        //根据businessId删除数据
        spreadProcService.remove(new LambdaQueryWrapper<DiffFormSpreadProc>()
                .eq(DiffFormSpreadProc::getBusinessId, businessId));
        if (spreadProcService.saveBatch(procData)) {
            return R.ok(null, "生成差异项数据成功!");
        } else {
            return R.fail("生成差异项数据失败!");
        }
    }

    @Override
    public void searchProcRppiData(String businessId, List<DiffFormSpreadProc> procData) {
        if (CollUtil.isEmpty(procData)) {
            return;
        }
        List<Integer> groupNoList = procData.stream().map(DiffFormSpreadProc::getGroupNo)
                .filter(Objects::nonNull)
                .distinct().toList();
        // 查询价策数据
        List<DiffFormSpreadRppi> rppiData = spreadRppiService.list(new LambdaQueryWrapper<>(DiffFormSpreadRppi.class)
                .eq(DiffFormSpreadRppi::getBusinessId, businessId)
                .and(wrapper -> ListUtil.partition(groupNoList, 100)
                        .forEach(subList -> wrapper.or().in(DiffFormSpreadRppi::getGroupNo, subList))));
        if (CollUtil.isNotEmpty(rppiData)) {
            Map<String, DiffFormSpreadRppi> rppiMap = rppiData.stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.toMap(
                            SpreadUtil::getRppiProcKey,
                            Function.identity(),
                            (old, newItem) -> newItem));
            procData.forEach(item -> {
                String key = SpreadUtil.getProcRppiKey(item);
                DiffFormSpreadRppi rppi = rppiMap.get(key);
                if (rppi != null && StringUtils.isNotEmpty(rppi.getPriceNo())) {
                    // 分配了价策单号时，才返回价策数据
                    item.setRppi(rppi);
                    item.setPriceNo(rppi.getPriceNo());
                }
            });
        }
    }

    @Override
    public DiffFormBatchHead countSpreadAmount(String businessId) {
        // 查询公共表头
        CommCcpHead head = headService.searchHeadByBusinessId(businessId);
        // 查询对账业务表头信息
        DiffFormBatchHead formBatchHead = diffFormBatchHeadService.searchBatchHead(businessId);
        // 查询差异数据
        List<DiffFormSpreadProc> procData = spreadProcService.searchByBusinessId(businessId);
        // 计算业务表头基本的差异金额，合计：差异总金额，低验总金额，尾差外低验总金额
        countDiffBaseAmount(procData, formBatchHead);
        // 获取待合计金额类型Map
        Map<String, BigDecimal> countAmountMap = getSpreadCountAmountMap();
        // 以分组号和物料号分组差异数据
        Map<Integer, Map<String, List<DiffFormSpreadProc>>> handleMap = procData.stream()
                .collect(Collectors.groupingBy(DiffFormSpreadProc::getGroupNo, Collectors.groupingBy(DiffFormSpreadProc::getMrtl)));
        Set<Integer> handleKeySet = handleMap.keySet();
        for (Integer groupNo : handleKeySet) {
            Map<String, List<DiffFormSpreadProc>> mrtlMap = handleMap.get(groupNo);
            Set<String> mrtlKeyset = mrtlMap.keySet();
            for (String mrtl : mrtlKeyset) {
                List<DiffFormSpreadProc> tempProcList = mrtlMap.get(mrtl);
                // tempProcList至少有一个元素
                DiffFormSpreadProc firstProc = tempProcList.getFirst();
                String diffReason = firstProc.getDiffReason();
                // 检查diffReason是否在映射中，并更新对应的BigDecimal值
                countAmountMap.computeIfPresent(diffReason, (k, v) -> v.add(firstProc.getDiffAmount()));
            }
        }

        formBatchHead.setTotalDiffSotime(countAmountMap.get(SpreadConstant.DIFF_REASON_SPECIAL_OFFER_TIME_DIFF));
        formBatchHead.setTotalDiffReturn(countAmountMap.get(SpreadConstant.DIFF_REASON_RETURN_DIFF));
        formBatchHead.setTotalDiffErrOrder(countAmountMap.get(SpreadConstant.DIFF_REASON_OUR_ORDER_ERROR));
        formBatchHead.setTotalDiffErrPrice(countAmountMap.get(SpreadConstant.DIFF_REASON_STORE_PRICE_ERROR));
        formBatchHead.setTotalDiffRealError(countAmountMap.get(SpreadConstant.DIFF_REASON_REAL_ERROR));
        formBatchHead.setTotalSettlementTail(countAmountMap.get(SpreadConstant.DIFF_REASON_SETTLEMENT_TAIL));
        // 处理客户名称
        formBatchHead.setCustTxt(head.getCustomerTxt());
        // USER STORY 137099 TASK 138450
        // 是否需要调借贷项（0-false, 1-true），逻辑：整单差异承担方包含我司承担=1，否则=0
        formBatchHead.setLoanFlag(procData.stream().anyMatch(item -> SpreadConstant.BEARER_OUR.equals(item.getBearer())));
        //判断是否包含客户承担-不改结算（我方为准）的行
        formBatchHead.setBearNoModifyFlag(procData.stream().anyMatch(
                item -> SpreadConstant.BEARER_CUSTOM_NOT_MODIFY.equals(item.getBearer())));
        //判断是否包含客户承担-修改结算
        formBatchHead.setBearModifyFlag(procData.stream().anyMatch(
                item -> SpreadConstant.BEARER_CUSTOM_MODIFY.equals(item.getBearer())));
        //判断是否包含客户承担-重出结算
        formBatchHead.setResettlementFlag(procData.stream().anyMatch(
                item -> SpreadConstant.BEARER_CUSTOM_RESETTLEMENT.equals(item.getBearer())));
        diffFormBatchHeadService.updateById(formBatchHead);
        // 更新流程公共表头
        head.setDiffFormBatchHead(formBatchHead);
        processService.updateDraft(head, ProcessConstants.Status.IN_PROCESS.getState());
        return formBatchHead;
    }

    @Override
    public Map<String, Boolean> checkDisabled(String businessId) {
        // 默认都是true-只读
        Map<String, Boolean> output = new HashMap<>();
        output.put(SpreadConstant.DISABLED_FIELD_BEARER, true);
        output.put(SpreadConstant.DISABLED_FIELD_BUSI_REASON, true);
        // 1、前置流程：业务原因非只读
        DiffFormBatchHead batchHead = diffFormBatchHeadService.searchBatchHead(businessId);
        if (batchHead.getAdvance() != AcrcRuleConstant.ACRC_RULE_PRE_INVOICE) {
            // 前置流程，有借贷项数据时，业务原因可修改（订单原因按借贷项数据第一行的订单原因查询业务原因）
            output.put(SpreadConstant.DISABLED_FIELD_BUSI_REASON, false);
        } else {
            // 非前置流程，差异承担方可修改
            output.put(SpreadConstant.DISABLED_FIELD_BEARER, false);
        }
        // 2、无借贷项数据，差异承担方和业务原因非只读
        List<DiffFormLoan> loanData = loanService.list(new LambdaQueryWrapper<DiffFormLoan>()
                .select(DiffFormLoan::getBusinessId)
                .eq(DiffFormLoan::getBusinessId, businessId)
                .groupBy(DiffFormLoan::getBusinessId));
        if (CollUtil.isEmpty(loanData)) {
            // 无借贷项数据时，可修改
            output.put(SpreadConstant.DISABLED_FIELD_BEARER, false);
        }
        return output;
    }

    /**
     * @Description 获取价差分类合计金额Map
     * @return java.util.Map<java.lang.String, java.math.BigDecimal>
     * @Author xinpu
     * @Date 2024-03-22 18:06
     */
    private static Map<String, BigDecimal> getSpreadCountAmountMap() {
        Map<String, BigDecimal> countAmountMap = new HashMap<>();
        // 差异原因-特价时间差
        countAmountMap.put(SpreadConstant.DIFF_REASON_SPECIAL_OFFER_TIME_DIFF, BigDecimal.ZERO);
        // 差异原因-退货
        countAmountMap.put(SpreadConstant.DIFF_REASON_RETURN_DIFF, BigDecimal.ZERO);
        // 差异原因-做单有误
        countAmountMap.put(SpreadConstant.DIFF_REASON_OUR_ORDER_ERROR, BigDecimal.ZERO);
        // 差异原因-价格有误
        countAmountMap.put(SpreadConstant.DIFF_REASON_STORE_PRICE_ERROR, BigDecimal.ZERO);
        // 真实错扣
        countAmountMap.put(SpreadConstant.DIFF_REASON_REAL_ERROR, BigDecimal.ZERO);
        // 结算尾差
        countAmountMap.put(SpreadConstant.DIFF_REASON_SETTLEMENT_TAIL, BigDecimal.ZERO);
        return countAmountMap;
    }


    /**
     * @Description 根据业务单号，转换借贷项数据
     * @param businessId 业务单号
     * @return java.util.List<cn.wilmar.diff.domain.DiffFormLoan>
     * @Author xinpu
     * @Date 2024-03-13 9:37
     */
    public R<List<DiffFormLoan>> convertSoData(@NotBlank String businessId) {
        // 先根据业务单号查询价差数据
        // 查询价差差异数据
        List<DiffFormSpreadProc> procData = spreadProcService.searchOurProcByBusinessId(businessId);
        if (CollUtil.isEmpty(procData)) {
            return R.fail("没有我司承担的差异数据！");
        }
        // 以分组号维度校验业务原因和订单原因
        Map<Integer, List<DiffFormSpreadProc>> checkBusinessReasonMap = procData.stream()
                .collect(Collectors.groupingBy(DiffFormSpreadProc::getGroupNo));
        List<Integer> errorGroupList = new ArrayList<>();
        checkBusinessReasonMap.forEach((k, v) -> {
            if (CollUtil.isNotEmpty(v)) {
                DiffFormSpreadProc firstProc = v.getFirst();
                // 存在分组号相同的数据，则校验业务原因和订单原因
                if (StringUtils.isEmpty(firstProc.getOrderReason())) {
                    errorGroupList.add(k);
                }
            }
        });
        if (CollUtil.isNotEmpty(errorGroupList)) {
            return R.fail("分组号：" + errorGroupList + "的订单原因不能为空！");
        }

        // 查询价差业务表头数据：销售组织，对账批次号
        DiffFormBatchHead batchHead = diffFormBatchHeadService.searchBatchHeadFromMaster(businessId);
        // 根据销售组织查询开票类型
        Map<String, List<String>> mdmLoanInvoiceTypeMap = loanInvoiceTypeService.getMdmLoanInvoiceTypeList(batchHead.getSalesOrg());
        return R.ok(SpreadUtil.convertSoData(spreadProcService, batchHead, procData, mdmLoanInvoiceTypeMap));
    }

    /**
     * 处理流程类型和业务类型
     *
     * @param head 表头数据
     */
    private static void assignProcTypeAndBusinessType(CommCcpHead head) {
        // 赋值流程类型和业务类型
        head.setProcType(SpreadConstant.PROC_TYPE);
        head.setProcTypeTxt(SpreadConstant.PROC_TYPE_TXT);
        if (SpreadConstant.ADVANCE_FLAG == head.getAdvance()) {
            // 前置流程
            head.setBusinessType(SpreadConstant.BUSINESS_TYPE_ADVANCE);
            head.setBusinessTypeTxt(SpreadConstant.BUSINESS_TYPE_ADVANCE_TXT);
        } else {
            // 正常流程
            head.setBusinessType(SpreadConstant.BUSINESS_TYPE_NORMAL);
            head.setBusinessTypeTxt(SpreadConstant.BUSINESS_TYPE_NORMAL_TXT);
        }
    }

    @Override
    public AcrcRuleForm searchRuleForm(String vkorg, String bu, String cust) {
        return ruleService.queryRuleFormByBusKey(vkorg, bu, cust);
    }

    @Override
    public R<SpreadValidationResultDto> verifyProcData(String businessId, List<DiffFormSpreadRppi> rppiList) {
        SpreadValidationResultDto result = new SpreadValidationResultDto();
        // 获取业务表头数据
        DiffFormBatchHead diffFormBatchHead = diffFormBatchHeadService.searchBatchHeadFromMaster(businessId);
        /*
        1、差异承担方、差异原因、业务原因必填
        2、若明细行项目是否关联价策存在为”是“的行，则校验已关联价策，并且，每个价策中物料的本次占用金额合计>=差异明细行项目中每个物料的差异金额合计
        */
        List<String> errorList = new ArrayList<>();
        // 获取行项目数据
        List<DiffFormSpreadProc> procData = spreadProcService.searchByBusinessId(businessId);
        if (CollUtil.isNotEmpty(procData)) {
            // 校验差异数据必填项
            checkProcData(diffFormBatchHead, procData, errorList);
        }
        //判断是否包含客户承担-重出结算，重出结算时，不校验价策
        if (!diffFormBatchHead.isResettlementFlag() && CollUtil.isNotEmpty(rppiList)) {
            // 校验价策数据
            checkRppiAmount(businessId, rppiList, errorList, result);
        }
        
        if (CollUtil.isNotEmpty(errorList)) {
            result.setSuccess(false);
            String errorMsg = String.join(AcrcRuleConstant.SEMICOLON_CN, errorList);
            return R.ok(result, errorMsg);
        }
        result.setSuccess(true);
        // 如果没有错误信息，校验是否有不需要强制价策的数据
        List<String> warningList = new ArrayList<>(
                procData.stream().filter(item -> NumberUtil.nullToZero(item.getRppiFlag()) == SpreadConstant.NOT_RPPI
                        && StringUtils.isNotEmpty(item.getPriceNo()))
                .map(item -> "分组号：" + item.getGroupNo() + "物料：" + item.getMrtl())
                .distinct().toList());
        if (CollUtil.isNotEmpty(warningList)) {
            String warningMsg = String.join(AcrcRuleConstant.SEMICOLON_CN, warningList);
            return R.ok(result, MessageFormat.format("{0}非必须关联价策，请确认是否继续提交？", warningMsg));
        }
        // 注意：成功且消息有值时，前端确认弹窗
        return R.ok(result);
    }

    @Override
    public DiffFormBatchHead searchDiffFormBatchHead(String businessId) {
        return diffFormBatchHeadService.searchBatchHead(businessId);
    }

    /**
     * @Description 校验差异数据必填项
     * @param diffFormBatchHead 业务表头数据
     * @param procData 差异数据
     * @param errorList 错误消息清单
     * @Author xinpu
     * @Date 2024-05-31 9:02
     */
    private void checkProcData(@NotNull DiffFormBatchHead diffFormBatchHead, @NotNull List<DiffFormSpreadProc> procData, @NotNull List<String> errorList) {
        checkBearOurData(procData, errorList);
        // 校验“差异承担方”、“业务原因”、“差异原因”的对应关系 USER STORY 137099 TASK 138450
        // 获取关系配置表
        boolean isAdvance = diffFormBatchHead.getAdvance() == SpreadConstant.ADVANCE_FLAG;
        List<CfgSpreadBearDiffreason> bearDiffreasonList = cfgSpreadBearDiffreasonService.list(new LambdaQueryWrapper<CfgSpreadBearDiffreason>()
                .eq(isAdvance, CfgSpreadBearDiffreason::getAdvance, AcrcConstant.OA_TRANSFER_YES)
                .eq(!isAdvance, CfgSpreadBearDiffreason::getNoAdvance, AcrcConstant.OA_TRANSFER_YES));
        if(CollUtil.isEmpty(bearDiffreasonList)){
            throw new ServiceException("未获取差异承担方差异原因配置表数据，请联系管理员！");
        }
        Map<String, List<String>> bearDiffreasonMap = bearDiffreasonList.stream()
                .collect(Collectors.groupingBy(CfgSpreadBearDiffreason::getBear, Collectors.mapping(CfgSpreadBearDiffreason::getDiffReason, Collectors.toList())));
        Set<String> errorRelationSet = new HashSet<>();
        procData.forEach(item -> {
            String bearer = item.getBearer();
            String diffReason = item.getDiffReason();
            List<String> diffReasionList = bearDiffreasonMap.get(bearer);
            if (diffReasionList == null || !diffReasionList.contains(diffReason)) {
                errorRelationSet.add(item.getGroupId());
            }
        });

        if (CollUtil.isNotEmpty(errorRelationSet)) {
            errorList.add(MessageFormat.format("分组号：{0}，差异原因选择有误，请重新确认", errorRelationSet));
        }
        // 校验是否必须关联价策
        List<String> nonePriceNoList = procData.stream()
                .filter(item -> NumberUtil.nullToZero(item.getRppiFlag()) == AcrcConstant.OA_TRANSFER_YES 
                        && StringUtils.isEmpty(item.getPriceNo()))
                .map(DiffFormSpreadProc::getGroupId)
                .distinct()
                .toList();
        if (CollUtil.isNotEmpty(nonePriceNoList)) {
            errorList.add(MessageFormat.format("分组号：{0}，请关联价策", nonePriceNoList));
        }
    }

    /**
     * @Description 检查我司承担数据必填项
     * @param procData 业务数据
     * @param errorList 错误消息列表
     * @Author xinpu
     * @Date 2024-11-05 14:09
     */
    private static void checkBearOurData(List<DiffFormSpreadProc> procData, List<String> errorList) {
        Set<String> errorBearSet = new HashSet<>();
        Set<String> errorDiffReasonSet = new HashSet<>();
        Set<String> errorBusiReasonSet = new HashSet<>();
        // 按差异承担方分别校验，并校验校验“差异承担方”、“业务原因”、“差异原因”的对应关系 USER STORY 137099 TASK 138450
        // 我司承担数据校验
        List<DiffFormSpreadProc> ourProcList = procData.stream()
                .filter(item -> SpreadConstant.BEARER_OUR.equals(item.getBearer()))
                .toList();
        if (CollUtil.isNotEmpty(ourProcList)) {
            // 1、差异承担方、差异原因、业务原因必填
            for (DiffFormSpreadProc item : ourProcList) {
                if (StringUtils.isEmpty(item.getBearer())) {
                    // 差异承担方为空
                    errorBearSet.add(item.getGroupId());
                }
                if (StringUtils.isEmpty(item.getDiffReason())) {
                    // 差异原因为空
                    errorDiffReasonSet.add(item.getGroupId());
                }
                if (StringUtils.isEmpty(item.getBusiReason())) {
                    // 业务原因为空
                    errorBusiReasonSet.add(item.getGroupId());
                }
            }
        }
        if (CollUtil.isNotEmpty(errorBearSet)) {
            List<String> errorBearList = new ArrayList<>(errorBearSet.stream().toList());
            errorBearList.sort(String::compareTo);
            errorList.add(MessageFormat.format("分组号：{0}差异承担方为空", errorBearList));
        }
        if (CollUtil.isNotEmpty(errorDiffReasonSet)) {
            List<String> errorDiffReasonList = new ArrayList<>(errorDiffReasonSet.stream().toList());
            errorDiffReasonList.sort(String::compareTo);
            errorList.add(MessageFormat.format("分组号：{0}差异原因为空", errorDiffReasonList));
        }
        if (CollUtil.isNotEmpty(errorBusiReasonSet)) {
            List<String> errorBusiReasonList = new ArrayList<>(errorBusiReasonSet.stream().toList());
            errorBusiReasonList.sort(String::compareTo);
            errorList.add(MessageFormat.format("分组号：{0}业务原因为空", errorBusiReasonList));
        }
    }

    private void checkRppiAmount(String businessId, List<DiffFormSpreadRppi> rppiList, 
                                        List<String> errorList,
                                        SpreadValidationResultDto result) {
        if (rppiList == null) {
            rppiList = new ArrayList<>();
        }
        // 获取价策单清单
        List<String> priceNoList = rppiList.stream()
                .map(DiffFormSpreadRppi::getPriceNo)
                .filter(StringUtils::isNotEmpty)
                .distinct()
                .toList();
        Map<String, BigDecimal> usedMap = new HashMap<>();
        if (CollUtil.isNotEmpty(priceNoList)) {
            // 查询除当前单价外的已占用金额
            usedMap.putAll(spreadRppiService.list(new LambdaQueryWrapper<DiffFormSpreadRppi>()
                            .and(q -> ListUtil.partition(priceNoList, 200)
                                    .forEach(sublist -> q.in(DiffFormSpreadRppi::getPriceNo, sublist)))
                            .ne(DiffFormSpreadRppi::getBusinessId, businessId))
                    .stream()
                    .collect(Collectors.groupingBy(
                            SpreadUtil::getRppiPsKey,
                            Collectors.reducing(BigDecimal.ZERO, DiffFormSpreadRppi::getCurrentQuantity, BigDecimal::add)
                    )));
        }
        
        // 检查和分类合计价策数据
        Map<String, DiffFormSpreadRppi> psMap = new HashMap<>();
        Map<String, BigDecimal> rppiNumMap = new HashMap<>();
        rppiList.forEach(item -> {
            String priceNo = item.getPriceNo();
            if (StringUtils.isEmpty(priceNo)) {
                errorList.add(MessageFormat.format("分组号：{0}，物料：{1}需维护价策", item.getGroupNo(), item.getProcMrtl()));
            } else {
                String rppiPsKey = SpreadUtil.getRppiPsKey(item);
                psMap.putIfAbsent(rppiPsKey, item);
                rppiNumMap.merge(rppiPsKey, item.getCurrentQuantity(), BigDecimal::add);
            }
        });

        // 按价策单号+产品SAP代码维度合计本次占用数量，校验本次占用数量合计≤可用数量，否则报错：价策单号XXX，物料XXX本次占用数量超出剩余可用数量，请重新选择价策单
        List<SpreadRppiErrorResultDto> rppiErrorResult = new ArrayList<>();
        psMap.forEach((rppiPsKey, item) -> {
            DiffFormSpreadRppi psItem = psMap.get(rppiPsKey);
            if (psItem != null) {
                BigDecimal usedNum = usedMap.getOrDefault(rppiPsKey, BigDecimal.ZERO);
                BigDecimal sumRppiNum = rppiNumMap.get(rppiPsKey);
                BigDecimal checkNum = psItem.getY601().subtract(usedNum);
                if (sumRppiNum.compareTo(checkNum) > 0) {
                    SpreadRppiErrorResultDto dto = new SpreadRppiErrorResultDto();
                    dto.setGroup("");
                    dto.setPriceNo(psItem.getPriceNo());
                    dto.setMrtl(psItem.getMatnr());
                    rppiErrorResult.add(dto);
                }
            }
        });
        if (CollUtil.isNotEmpty(errorList) || CollUtil.isNotEmpty(rppiErrorResult)) {
            result.setSuccess(false);
            result.setRppiErrorResult(rppiErrorResult);
        }
    }

    /**
     * @MethodName: checkLoanDataIntegrity
     * @Description: 校验借贷项信息完整性
     * @Author: yangmingrui
     * @Date: 2025/7/10 10:37
     * @param: diffBatchHead
     * @param: itemList
     */
    private static void checkLoanDataIntegrity(DiffFormBatchHead diffBatchHead, List<DiffFormSpreadBatch> itemList) {
        List<DiffFormSpreadBatch> sapList = itemList.stream().filter(
                item -> 0 == item.getDataType()).toList();
        if (CollUtil.isNotEmpty(sapList)) {
            boolean isDataIntegrity = true;
            String msgFormat = "我司数据提单{0}对应借贷项字段{1}为空；";
            StringBuilder sbd = new StringBuilder();
            String bu = diffBatchHead.getBu();
            for (DiffFormSpreadBatch item : sapList) {
                List<String> nullFieldList  = checkLoanFields(bu, item);
                if (CollUtil.isNotEmpty(nullFieldList)) {
                    isDataIntegrity = false;
                    String bolInfo = String.join(AcrcRuleConstant.SPECIAL_SHORT_LINE, item.getBolNo(), item.getBolNoItem());
                    sbd.append(MessageFormat.format(msgFormat, bolInfo, String.join(AcrcRuleConstant.DELIMITER_CN, nullFieldList)));
                }
            }
            diffBatchHead.setLoanIntegrityFlag(isDataIntegrity ? 1 : 0);
            //记录日志
            if(!isDataIntegrity){
                String batchNo = diffBatchHead.getBatchNo();
                String businessId = diffBatchHead.getBusinessId();
                BatchFormUtils.saveAcctLog(batchNo, businessId,
                        AcrcConstant.LOG_OP_TYPE_CHECK_LOAN_DATA,sbd.toString(), AcrcConstant.MSG_TYPE_INFO);
            }
        }
    }

    /**
     * @MethodName: checkLoanFields
     * @Description: 检查借贷项字段
     * @Author: yangmingrui
     * @Date: 2025/7/10 10:59
     * @param: bu
     * @param: data
     * @return: java.util.List<java.lang.String>
     */
    private static List<String> checkLoanFields(String bu, DiffFormSpreadBatch data){
        Map<String, String> checkRequestFieldMap = new HashMap<>();
        boolean existDiscountAmt = 0 != NumberUtil.nullToZero(data.getDiscountAmount()).compareTo(BigDecimal.ZERO);

        List<String> nullFieldList = new ArrayList<>();
        checkRequestFieldMap.put("分销渠道", data.getVtweg());
        checkRequestFieldMap.put("送达方", data.getSendTo());
        checkRequestFieldMap.put("信用控制范围", data.getKkber());
        checkRequestFieldMap.put("产品组", data.getProdLine());
        checkRequestFieldMap.put("参考系统发票号", data.getSysInvoice());
        checkRequestFieldMap.put("参考发票行项目", data.getInvoiceItem());
        checkRequestFieldMap.put("物料号", data.getMrtl());
        checkRequestFieldMap.put("币种", data.getCurrency());
        checkRequestFieldMap.put("国际贸易条款", data.getIncoterms1());
//        checkRequestFieldMap.put("厂商编码", data.getCscode());
//        checkRequestFieldMap.put("厂编类型", data.getMydd());
        checkRequestFieldMap.put("扣点", null == data.getDeductPoint() ? "" : data.getDeductPoint().toString());
        if (StringUtils.equals("81", bu)) {
            //81事业部才校验价格组
            checkRequestFieldMap.put("价格组", data.getPriceGrp());
        }
        checkRequestFieldMap.put("税率", null == data.getTax() ? "" : data.getTax().toString());
        checkRequestFieldMap.put("折扣金额", null == data.getDiscountAmount() ? "" : data.getDiscountAmount().toString());
        //有折扣金额才校验转换系数
        if (existDiscountAmt) {
            checkRequestFieldMap.put("折扣金额-销售单位转换系数", 0==BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(data.getConvertFactor()))
                    ? "" : NumberUtil.nullToZero(data.getConvertFactor()).toString());
            checkRequestFieldMap.put("折扣金额-对账单位转换系数", 0==BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(data.getAcctConvertFactor()))
                    ? "" : NumberUtil.nullToZero(data.getAcctConvertFactor()).toString());
        }
        BatchFormUtils.checkRequiredField(checkRequestFieldMap, nullFieldList);
        return nullFieldList;
    }
}