package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.*;
import cn.wilmar.acrc.constant.*;
import cn.wilmar.acrc.domain.*;
import cn.wilmar.acrc.domain.dto.CompareDataDTO;
import cn.wilmar.acrc.domain.dto.CompareDataDetailDTO;
import cn.wilmar.acrc.domain.dto.DicDataDto;
import cn.wilmar.acrc.domain.dto.DiffFormMatchDisDto;
import cn.wilmar.acrc.domain.dto.MatchDataResultDto;
import cn.wilmar.acrc.domain.vo.*;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.mapper.AcrcFormMarketDataMapper;
import cn.wilmar.acrc.mapper.DiffFormInventoryItemMapper;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.acrc.util.DictUtil;
import cn.wilmar.acrc.util.MatchUtil;
import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.flowable.api.domain.vo.FlowPreviewVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.Constants;
import com.ruoyi.common.core.constant.MultiVauleFilterConstant;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.MultiVauleFilterUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.bean.FieldUtils;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.domain.MdmSapMaterialHead;
import com.ruoyi.system.api.domain.SysUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static cn.wilmar.acrc.util.MatchUtil.convertMarketDataToDisplayData;
import static cn.wilmar.acrc.util.MatchUtil.handleNewRuleByMatchReason;

/**
 * @Description: 处理无法匹配流程实现类
 * @Author: xinpu
 * @Date: 2024-01-16 17:25
 * @Version: v1.0
 **/
@Service
@Slf4j
public class HandleMatchImpl implements IHandleMatchService {
    private final ICommCcpHeadService headService;
    private final IDiffFormBatchHeadService diffBatchHeadService;
    private final IDiffCfgMrtlMapService mrtlMapService;
    private final IDiffFormMatchUpdateService matchUpdateService;
    private final IAcrcFormSapDataService sapDataService;
    private final IAcrcFormMarketDataService marketDataService;
    private final IAcrcBatchFormService acrcBatchFormService;
    private final IProcessService processService;
    private final IAcrcFormBatchHeadService formBatchHeadService;
    private final IDiffFormSapdataSplitService diffSapdataSplitService;
    private final IDiffFormInventoryService inventoryService;
    private final IDiffFormInventoryItemService inventoryItemService;
    private final IAcrcBatchBizLogicService batchBizLogicService;
    private final IAcrcMdmService acrcMdmService;
    private final IAcrcFormMarketDataDeleService marketDataDeleService;
    private final IAcrcFormOperationLogService operationLogService;
    private final IAcrcFormSapDataDeleService sapDataDeleService;

    @Autowired
    public HandleMatchImpl(ICommCcpHeadService headService,
                           IDiffFormBatchHeadService diffBatchHeadService,
                           IDiffCfgMrtlMapService mrtlMapService,
                           IDiffFormMatchUpdateService matchUpdateService,
                           IAcrcFormSapDataService sapDataService,
                           IAcrcFormMarketDataService marketDataService,
                           IAcrcBatchFormService acrcBatchFormService,
                           IProcessService processService,
                           IAcrcFormBatchHeadService formBatchHeadService,
                           IDiffFormSapdataSplitService diffSapdataSplitService,
                           IDiffFormInventoryService inventoryService,
                           IDiffFormInventoryItemService inventoryItemService,
                           IAcrcBatchBizLogicService batchBizLogicService,
                           IAcrcMdmService acrcMdmService,
                           IAcrcFormMarketDataDeleService marketDataDeleService,
                           IAcrcFormOperationLogService operationLogService, IAcrcFormSapDataDeleService sapDataDeleService) {
        this.headService = headService;
        this.diffBatchHeadService = diffBatchHeadService;
        this.mrtlMapService = mrtlMapService;
        this.matchUpdateService = matchUpdateService;
        this.sapDataService = sapDataService;
        this.marketDataService = marketDataService;
        this.acrcBatchFormService = acrcBatchFormService;
        this.processService = processService;
        this.formBatchHeadService = formBatchHeadService;
        this.diffSapdataSplitService = diffSapdataSplitService;
        this.inventoryService = inventoryService;
        this.inventoryItemService = inventoryItemService;
        this.batchBizLogicService = batchBizLogicService;
        this.acrcMdmService = acrcMdmService;
        this.marketDataDeleService = marketDataDeleService;
        this.operationLogService = operationLogService;
        this.sapDataDeleService = sapDataDeleService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createForm(MatchVo data) throws Exception {
        try {
            CommCcpHead head = data.getHead();
            // 赋值流程类型和业务类型，描述统一在公共表头服务中处理
            head.setProcType(AcrcConstant.PROC_TYPE_MATCH);
            head.setBusinessType(AcrcConstant.BUSINESS_TYPE_MATCH);
            String saleEmployees = BatchFormUtils.getSaleEmployees(head.getSalesOrg(), head.getCustomer(), head.getBu());
            head.setSaleEmployees(BatchFormUtils.getSaleEmployees(
                    head.getSalesOrg(), head.getCustomer(), head.getBu()));
            if (StringUtils.isNotEmpty(saleEmployees)) {
                // 表头赋值业务员
                head.setSaleEmployees(saleEmployees);
            } else {
                // 判断是否存在业务员
                log.error("根据对账规则没有找到业务员");
                return false;
            }

            // 根据销售组织对应的公司编码，流程类型编码获取业务单号
            final String businessId = processService.generateBusinessId(head);

            // 赋值业务单号
            DiffFormBatchHead formBatchHead = data.getFormBatchHead();
            formBatchHead.setBusinessId(businessId);
            formBatchHead.setSaleEmployees(saleEmployees);
            // 入库
            if (headService.completeAndSaveHead(head) && diffBatchHeadService.save(formBatchHead)) {
                // 发起流程
                List<String> approvers = new ArrayList<>();
                approvers.add(saleEmployees);
                head.setDiffFormBatchHead(formBatchHead);
                //有业务员触发流程的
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteByBusinessId(String businessId) {
        headService.remove(new LambdaQueryWrapper<CommCcpHead>().eq(CommCcpHead::getBusinessId, businessId));
        diffBatchHeadService.remove(new LambdaQueryWrapper<DiffFormBatchHead>().eq(DiffFormBatchHead::getBusinessId, businessId));
        matchUpdateService.remove(new LambdaQueryWrapper<DiffFormMatchUpdate>().eq(DiffFormMatchUpdate::getBusinessId, businessId));
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelMatch(CancelMatchVo data) {
        // 自动匹配数据人工取消匹配后，解除匹配关系，返回至未匹配页签
        // 已取消需求：不进行自动的对账逻辑校验，需人工勾选后建立匹配关系，改为：刷新匹配时，系统根据对账规则重新匹配
        // 根据业务单号查询对账批次号
        AcrcFormBatchHead acrcFormBatchHead = searchBatchHead(data.getBusinessId());
        String batchNo = acrcFormBatchHead.getBatchNo();
        String balanceCompareNumberType = acrcFormBatchHead.getBalanceCompareNumberType();
        // 是否按箱对账
        boolean isBox = MatchUtil.isBoxBatch(balanceCompareNumberType);
        // 查询当前最大分组号
        Integer maxGroupNo = getNewGroupNo(batchNo);
        // 变更卖场数据：mtch_mode	匹配方式：1-手工匹配；source_type 数据来源：U-未匹配
        List<AcrcFormMarketData> marketData = getMarketDataByGroupNo(batchNo, data.getGroupNoList());
        List<AcrcFormSapData> sapData = getSapDataByGroupNo(batchNo, data.getGroupNoList());

        //取消物料映射判断,如果是物料映射匹配的取消时也要删除物料映射
        List<String> mrtlList = Stream.concat(
                        CollUtil.isEmpty(marketData) ? Stream.empty() :
                                marketData.stream()
                                        .filter(item -> item.getMtchReason() != null && item.getMtchReason().contains(MatchConstant.MATCHING_REASON_03))
                                        .map(AcrcFormMarketData::getMrtl),

                        CollUtil.isEmpty(sapData) ? Stream.empty() :
                                sapData.stream()
                                        .filter(item -> item.getMtchReason() != null && item.getMtchReason().contains(MatchConstant.MATCHING_REASON_03))
                                        .map(AcrcFormSapData::getMrtl)
                )
                .filter(StringUtils::isNotEmpty)
                .distinct()
                .collect(Collectors.toList());

        // #7000 容差回滚：取消匹配时，根据分组的卖场第一行 quantityTolerance 回滚已用容差，并清空所有行的 quantityTolerance
        if (acrcFormBatchHead.getQuantityTolerance() == 1 && CollUtil.isNotEmpty(marketData)) {
            Map<Integer, List<AcrcFormMarketData>> mktGroupMap = marketData.stream()
                    .collect(Collectors.groupingBy(AcrcFormMarketData::getGroupNo));
            BigDecimal rollbackTotal = BigDecimal.ZERO;
            for (List<AcrcFormMarketData> groupItems : mktGroupMap.values()) {
                BigDecimal usedTolerance = NumberUtil.nullToZero(groupItems.getFirst().getQuantityTolerance());
                if (usedTolerance.signum() != 0) {
                    rollbackTotal = rollbackTotal.add(usedTolerance);
                }
            }
            if (rollbackTotal.signum() != 0) {
                BigDecimal newUsedQt = NumberUtil.nullToZero(acrcFormBatchHead.getUsedQt()).subtract(rollbackTotal);
                acrcFormBatchHead.setUsedQt(newUsedQt);
                formBatchHeadService.updateById(acrcFormBatchHead);
            }
        }

        // 删除卖场数据中4个对账金额都为0的行
        List<Long> delMarketIds = new ArrayList<>();
        List<AcrcFormMarketData> delMarketData = marketData.stream()
                .filter(item -> NumberUtil.nullToZero(item.getPriceBefDisc()).signum() == 0
                        && NumberUtil.nullToZero(item.getPriceAftDisc()).signum() == 0
                        && NumberUtil.nullToZero(item.getPriceBefDiscExtax()).signum() == 0
                        && NumberUtil.nullToZero(item.getPriceAftDiscExtax()).signum() == 0).toList();
        if (CollUtil.isNotEmpty(delMarketData)) {
            delMarketIds.addAll(delMarketData.stream().map(AcrcFormMarketData::getId).toList());
        }
        // 待更新的卖场数据
        List<AcrcFormMarketData> updateMarketData = marketData.stream()
                .filter(item -> !delMarketIds.contains(item.getId())).toList();
        // 更新卖场数据
        for (AcrcFormMarketData item : updateMarketData) {
            // 更新分组号， 清空虚拟单号
            item.setGroupNo(maxGroupNo++);
            item.setMtchMode(AcrcConstant.MATCH_TYPE_HAND);
            item.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
            item.setMtchReason(null);
            item.setMtchReasonTxt(null);
            // 取消匹配时，清空虚拟单号
            item.setVirtualNo(null);
            //提单单位对账处理，取消匹配时需要重置对账数量和单位
            if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT.equals(balanceCompareNumberType)) {
                item.setAcctNum(null);
                item.setAcctUnit(null);
                item.setSettlementUnit(null);
            }
//             //卖场差异数量=卖场对账数量，如果对账比较单位=箱，则赋值差异最小单位数量
//            item.setDiffAmt(item.getAmtInbox());
//            if (isBox) {
//                item.setDiffMinAmt(NumberUtil.nullToZero(item.getMinUnitNum()));
//            }
            item.setDiffAmt(item.getAcctNum());
            // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
            item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_NO);
            // 单边数据匹配标记，0-否，1-是
            item.setMatchedSingleSideFlag(AcrcConstant.MATCHED_SINGLE_SIDE_FLAG_NO);
            // #7000 清空数量容差
            item.setQuantityTolerance(null);

        }
        // 更新卖场数据
        try {
            AcrcBatchForm updateData = new AcrcBatchForm();
            updateData.setMktList(updateMarketData);
            updateData.setBatchNo(batchNo);
            // 仅更新卖场数据，不需要处理拆分及对账记录
            updateData.setNoNeedHandle(true);
            acrcBatchFormService.saveOrUpdateBatchForm(updateData);

            // 删除我方对账数据和卖场4个金额为0的卖场数据
            AcrcBatchForm delData = new AcrcBatchForm();
            delData.setSapList(sapData);
            delData.setMktList(delMarketData);
            delData.setBatchNo(batchNo);
            acrcBatchFormService.deleteBatchForm(delData);

            //删除物料映射
            if (CollUtil.isNotEmpty(mrtlList)) {
                List<DiffCfgMrtlMap> checkData = mrtlMapService.list(new LambdaQueryWrapper<DiffCfgMrtlMap>()
                        .eq(DiffCfgMrtlMap::getVkorg, acrcFormBatchHead.getSalesOrg())
                        .eq(DiffCfgMrtlMap::getBu, acrcFormBatchHead.getBu())
                        .eq(DiffCfgMrtlMap::getKunnr, acrcFormBatchHead.getCust())
                        .eq(StringUtils.isNotEmpty(data.getBusinessId()), DiffCfgMrtlMap::getBusinessId, data.getBusinessId())
                        .in(DiffCfgMrtlMap::getMrtl, mrtlList)
                );
                if (CollUtil.isNotEmpty(checkData)) {
                    //标记删除
                    checkData.forEach(item -> item.setStatusFlag(1));
                    mrtlMapService.saveOrUpdateBatch(checkData);
                }
            }

            // 保存日志
            String msg = MessageFormat.format("取消匹配Id清单：{0}", updateMarketData.stream().map(AcrcFormMarketData::getId).toList());
            saveAcctLog(headService.searchHeadByBusinessId(data.getBusinessId()), "处理匹配", AcrcConstant.MSG_TYPE_INFO, msg);
        } catch (Exception e) {
            throw new ServiceException("更新卖场数据失败，取消匹配失败操作");
        }
        return true;
    }

    /**
     * @Description 获取最新分组号
     * @param batchNo 对账批次号
     * @return java.lang.Integer
     * @Author xinpu
     * @Date 2024-09-23 16:18
     */
    private Integer getNewGroupNo(String batchNo) {
        List<AcrcFormMarketData> marketData = marketDataService.list(new LambdaQueryWrapper<AcrcFormMarketData>()
                .select(AcrcFormMarketData::getGroupNo)
                .eq(AcrcFormMarketData::getBatchNo, batchNo)
                .orderByDesc(AcrcFormMarketData::getGroupNo)
                .last("limit 1"));
        List<AcrcFormMarketDataDele> marketDelData = marketDataDeleService.list(new LambdaQueryWrapper<AcrcFormMarketDataDele>()
                .select(AcrcFormMarketDataDele::getGroupNo)
                .eq(AcrcFormMarketDataDele::getBatchNo, batchNo)
                .orderByDesc(AcrcFormMarketDataDele::getGroupNo)
                .last("limit 1"));
        int maxGroupNo = 1;
        if (CollUtil.isNotEmpty(marketData)) {
            maxGroupNo = marketData.getFirst().getGroupNo();
        }
        if (CollUtil.isNotEmpty(marketDelData) && maxGroupNo < marketDelData.getFirst().getGroupNo()) {
            maxGroupNo = marketDelData.getFirst().getGroupNo();
        }
        return maxGroupNo + 1;
    }

    @Override
    public String getBatchNoByBusinessId(String businessId) {
        return Optional.of(diffBatchHeadService.searchBatchHead(businessId))
                .map(DiffFormBatchHead::getBatchNo)
                .orElse(null);
    }

    @Override
    public List<DiffFormMatchDisDto> searchItemData(String batchNo, String balanceCompareNumberType,
                                                    List<String> handleMrtlList,
                                                    Map<String, String> tempMrtlMap,
                                                    String tabType,
                                                    Map<String, MultiVauleFilterVo> filter) {
        boolean isBox = AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(balanceCompareNumberType);
        boolean isFilter = CollUtil.isNotEmpty(filter);
        // 带查询分组号清单
        List<Integer> groupNoList = new ArrayList<>();
        List<AcrcFormMarketData> marketData = null;
        List<AcrcFormSapData> sapData = null;
        // 构建过滤条件
        LambdaQueryWrapper<AcrcFormMarketData> marketQw = MultiVauleFilterUtil.buildFilterConditions(filter, AcrcFormMarketData.class);
        marketQw.eq(AcrcFormMarketData::getBatchNo, batchNo)
                .eq(AcrcFormMarketData::getSlDataType, AcrcConstant.CUST_DATA_TYPE_SETTLEMENT);
        LambdaQueryWrapper<AcrcFormSapData> sapQw = null;
        LambdaQueryWrapper<AcrcFormSapData> sapMatchedQw = null;
        if (isFilter) {
            Map<String, MultiVauleFilterVo> sapDataFilter = new HashMap<>();
            filter.forEach((key, value) -> {
                if (!AcrcConstant.RULE_PO_NO.equals(key)) {
                    sapDataFilter.put(key, value);
                }
            });
            // 如果过滤条件含：poNo-客户采购订单号时，处理新采购订单号
            MultiVauleFilterVo poNoFilterVo = filter.get(AcrcConstant.RULE_PO_NO);
            sapQw = MultiVauleFilterUtil.buildFilterConditions(sapDataFilter, AcrcFormSapData.class);
            sapMatchedQw = MultiVauleFilterUtil.buildFilterConditions(sapDataFilter, AcrcFormSapData.class);
            if (ObjectUtil.isNotNull(poNoFilterVo)) {
                List<Object> poNoFilterValues = poNoFilterVo.getFilterValues();
                if (CollUtil.isNotEmpty(poNoFilterValues)) {
                    List<List<Object>> poNoPartition = ListUtil.partition(poNoFilterValues, 1000);
                    String poNoFilterType = poNoFilterVo.getFilterType();
                    sapQw.and(o -> {
                        if (MultiVauleFilterConstant.FILTER_TYPE_INCLUDE.equals(poNoFilterType)
                                || MultiVauleFilterConstant.FILTER_TYPE_EQUAL.equals(poNoFilterType)) {
                            // 包含
                            poNoPartition.forEach(poNoList -> o.or().in(AcrcFormSapData::getPoNo, poNoList)
                                    .or().in(AcrcFormSapData::getNewPoNo, poNoList));
                        } else if (MultiVauleFilterConstant.FILTER_TYPE_EXCLUDE.equals(poNoFilterType)) {
                            // 排除
                            poNoPartition.forEach(poNoList -> o.notIn(AcrcFormSapData::getPoNo, poNoList)
                                    .notIn(AcrcFormSapData::getNewPoNo, poNoList));
                        }
                    });
                    sapMatchedQw.and(o -> {
                        if (MultiVauleFilterConstant.FILTER_TYPE_INCLUDE.equals(poNoFilterType)
                                || MultiVauleFilterConstant.FILTER_TYPE_EQUAL.equals(poNoFilterType)) {
                            // 包含
                            poNoPartition.forEach(poNoList -> o.or().in(AcrcFormSapData::getPoNo, poNoList)
                                    .or().in(AcrcFormSapData::getNewPoNo, poNoList));
                        } else if (MultiVauleFilterConstant.FILTER_TYPE_EXCLUDE.equals(poNoFilterType)) {
                            // 排除
                            poNoPartition.forEach(poNoList -> o.notIn(AcrcFormSapData::getPoNo, poNoList)
                                    .notIn(AcrcFormSapData::getNewPoNo, poNoList));
                        }
                    });
                }
            }
        } else {
            sapQw = new LambdaQueryWrapper<>();
            sapMatchedQw = new LambdaQueryWrapper<>();
        }
        sapQw.eq(AcrcFormSapData::getBatchNo, batchNo);
        sapMatchedQw.eq(AcrcFormSapData::getBatchNo, batchNo);
        // 查询分组号清单
        switch (tabType) {
            case AcrcConstant.ACCT_DATA_SOURCE_UNMATCH:
                // 双边数据+卖场单边数据，未匹配source_typ=U-未匹配，且diffAmt差异数量<>0
                marketQw.eq(AcrcFormMarketData::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH)
                        .in(AcrcFormMarketData::getMrtl, handleMrtlList);
                List<AcrcFormMarketData> tmpMktList = marketDataService.list(marketQw).stream().filter(
                        item -> shouldIncludeMktItem(item, isBox)).toList();
                groupNoList.addAll(tmpMktList.stream().map(AcrcFormMarketData::getGroupNo).distinct().toList());
                if (isFilter) {
                    sapQw.eq(AcrcFormSapData::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH)
                            .ne(isBox, AcrcFormSapData::getDiffMinAmt, BigDecimal.ZERO)
                            .ne(!isBox, AcrcFormSapData::getDiffAmt, BigDecimal.ZERO);

                    groupNoList.addAll(sapDataService.list(sapQw)
                            .stream()
                            .filter(item -> !tempMrtlMap.containsKey(item.getMrtl()))
                            .map(AcrcFormSapData::getGroupNo)
                            .distinct()
                            .toList());
                }
                if (CollUtil.isNotEmpty(groupNoList)) {
                    List<List<Integer>> partition = ListUtil.partition(groupNoList, 1000);
                    sapQw = new LambdaQueryWrapper<AcrcFormSapData>()
                            .eq(AcrcFormSapData::getBatchNo, batchNo)
                            .and(wrapper -> partition.forEach(list -> wrapper.or().in(AcrcFormSapData::getGroupNo, list)));
                    sapData = sapDataService.list(sapQw);
                    marketQw = new LambdaQueryWrapper<AcrcFormMarketData>()
                            .eq(AcrcFormMarketData::getBatchNo, batchNo)
                            .eq(AcrcFormMarketData::getSlDataType, AcrcConstant.CUST_DATA_TYPE_SETTLEMENT)
                            .and(wrapper -> partition.forEach(list -> wrapper.or().in(AcrcFormMarketData::getGroupNo, list)))
                            .orderByAsc(AcrcFormMarketData::getGroupNo);
                    marketData = marketDataService.list(marketQw);
                }
                break;
            case AcrcConstant.ACCT_DATA_SOURCE_MATCHED:
                // 双边数据，先从我方数据中查询，因为要判断是否理货 .isNotNull(AcrcFormSapData::getSysInvoice)改为java判断
                // 物料不会超过1000个
                sapQw.in(AcrcFormSapData::getMrtl, handleMrtlList)
                        .and(wrapper -> wrapper.eq(AcrcFormSapData::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_MATCHED)
                                .or(o -> o.eq(AcrcFormSapData::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH)
                                        .eq(isBox, AcrcFormSapData::getDiffMinAmt, BigDecimal.ZERO)
                                        .eq(!isBox, AcrcFormSapData::getDiffAmt, BigDecimal.ZERO)));
                sapData = sapDataService.list(sapQw);
                if (CollUtil.isNotEmpty(sapData)) {
                    // 匹配数据时，过滤：系统发票为null的分组号
                    List<Integer> noZdfGroupNo = sapData.stream().filter(item -> StringUtils.isEmpty(item.getSysInvoice()))
                            .map(AcrcFormSapData::getGroupNo).distinct().toList();
                    groupNoList.addAll(sapData.stream()
                            .map(AcrcFormSapData::getGroupNo)
                            .filter(groupNo -> !noZdfGroupNo.contains(groupNo)).distinct().toList());
                    // 根据分组号重新查询我司数据
                    sapData = sapDataService.list(sapMatchedQw.in(AcrcFormSapData::getGroupNo, groupNoList));
                }
                // #7697 查询卖场单边数据
                List<AcrcFormMarketData> marketSingleSideData = marketDataService.list(new LambdaQueryWrapper<AcrcFormMarketData>()
                        .select(AcrcFormMarketData::getGroupNo)
                        .eq(AcrcFormMarketData::getBatchNo, batchNo)
                        .eq(AcrcFormMarketData::getSlDataType, AcrcConstant.CUST_DATA_TYPE_SETTLEMENT)
                        .eq(AcrcFormMarketData::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_MATCHED)
                        .eq(AcrcFormMarketData::getMatchedSingleSideFlag, 1));
                if (CollUtil.isNotEmpty(marketSingleSideData)) {
                    groupNoList.addAll(marketSingleSideData.stream().map(AcrcFormMarketData::getGroupNo).distinct().toList());
                }

                if (CollUtil.isNotEmpty(groupNoList)) {
                    // 已匹配，source_type=M-已匹配，或（U-未匹配，且diffAmt差异数量=0）
                    marketQw = new LambdaQueryWrapper<AcrcFormMarketData>()
                            .eq(AcrcFormMarketData::getBatchNo, batchNo)
                            .eq(AcrcFormMarketData::getSlDataType, AcrcConstant.CUST_DATA_TYPE_SETTLEMENT)
                            .and(wrapper -> ListUtil.partition(groupNoList, 1000)
                                    .forEach(list -> wrapper.or().in(AcrcFormMarketData::getGroupNo, list)))
                            .orderByAsc(AcrcFormMarketData::getGroupNo);
                    marketData = marketDataService.list(marketQw);
                }
                break;
            default:
                // 标签页不合法时，返回空
                return new ArrayList<>();
        }

        if (CollUtil.isEmpty(marketData) && (CollUtil.isEmpty(sapData) || sapData.stream().allMatch(item -> item.getMatchedSingleSideFlag() == 0))) {
            return new ArrayList<>();
        } else {
            // 查询对账批次表头的对账数量类型
            AcrcFormBatchHead acrcFormBatchHead = formBatchHeadService.queryFormBatchHead(batchNo);
            // 查询匹配原因字典码
            Map<String, String> dicMatchReason = DictUtil.getDicData(DictConstant.MATCHING_REASON)
                    .get(StringUtils.toCamelCase(DictConstant.MATCHING_REASON)).stream()
                    .collect(Collectors.toMap(DicDataDto::getValue, DicDataDto::getLabel));
            // 分类汇总查询结果
            return MatchUtil.convertMatchDataToDisplayData(acrcFormBatchHead, marketData, sapData, tempMrtlMap, dicMatchReason);
        }
    }

    /**
     * @MethodName: shouldIncludeItem
     * @Description: 量差待确认数据查询条件
     * @Author: yangmingrui
     * @Date: 2025/6/5 19:40
     * @param: item
     * @param: isBox
     * @return: boolean
     */
    private boolean shouldIncludeMktItem(AcrcFormMarketData item, boolean isBox) {
        BigDecimal diffAmount = isBox ? NumberUtil.nullToZero(item.getDiffMinAmt()) : NumberUtil.nullToZero(item.getDiffAmt());
        BigDecimal amtInbox = NumberUtil.nullToZero(item.getAmtInbox());
        BigDecimal acctNum = NumberUtil.nullToZero(item.getAcctNum());

        return 0 != BigDecimal.ZERO.compareTo(diffAmount)
                || (0 != BigDecimal.ZERO.compareTo(amtInbox) && 0 == BigDecimal.ZERO.compareTo(acctNum));
    }

    /**
     * @MethodName: shouldIncludeSapItem
     * @Description: 量差待确认数据查询条件
     * @Author: yangmingrui
     * @Date: 2025/6/20 17:36
     * @param: item
     * @param: isBox
     * @return: boolean
     */
    private boolean shouldIncludeSapItem(AcrcFormSapData item, boolean isBox) {
        BigDecimal diffAmount = isBox ? NumberUtil.nullToZero(item.getDiffMinAmt()) : NumberUtil.nullToZero(item.getDiffAmt());
        BigDecimal salesAmt = NumberUtil.nullToZero(item.getSalesAmt());
        BigDecimal acctNum = NumberUtil.nullToZero(item.getAcctNum());

        return 0 != BigDecimal.ZERO.compareTo(diffAmount)
                || (0 != BigDecimal.ZERO.compareTo(salesAmt) && 0 == BigDecimal.ZERO.compareTo(acctNum));
    }

    @Override
    public MatchDataResultDto checkExpandMrtlMap(List<DiffFormMatchDisDto> data) {
        MatchDataResultDto output = new MatchDataResultDto();
        // 物料编码清单去重
        List<String> matnrList = data.stream()
                .map(DiffFormMatchDisDto::getMrtl)
                .distinct()
                .toList();
        // 查询物料主数据，校验小小类是否一致
        List<MdmSapMaterialHead> materialData = acrcMdmService.getMdmSapMaterialHeadByList(matnrList);
        if (CollUtil.isEmpty(materialData)) {
            throw new ServiceException(MessageFormat.format("没有查询到物料{0}的主数据信息，不能扩展物料映射！", matnrList));
        }
        // 校验是否都查询到了物料主数据
        List<String> mdmMatnrList = materialData.stream()
                .map(MdmSapMaterialHead::getMatnr)
                .distinct()
                .toList();
        List<String> noXxlei2MrtlList = matnrList.stream()
                .filter(o -> !mdmMatnrList.contains(o))
                .toList();
        if (CollUtil.isNotEmpty(noXxlei2MrtlList)) {
            throw new ServiceException(MessageFormat.format("没有查询到物料{0}的主数据信息，不能扩展物料映射！", noXxlei2MrtlList));
        }

        //校验品牌和中类是否一致 2025-6-24 18:09:22-ymr
        List<MdmSapMaterialHead> matHeadList = BatchFormUtils.getMatHeadList(matnrList);
        if (CollUtil.isNotEmpty(matHeadList)) {
            // 使用并行流处理
            Set<String> combinedSet = matHeadList.parallelStream()  // 关键变化：使用并行流
                    .map(head -> {
                        String xilei = head.getXilei() != null ? head.getXilei() : "";
                        String pinpa = head.getPinpa() != null ? head.getPinpa() : "";
                        return xilei + "|" + pinpa;  // 使用分隔符连接字段
                    })
                    .collect(Collectors.toSet());  // 收集到Set自动去重

            if (combinedSet.size() > 1) {
                // 构建错误信息（这里使用顺序流即可）
                String errorDetails = combinedSet.stream()
                        .map(s -> {
                            String[] parts = s.split("\\|", 2);  // 分割成两部分
                            return "品牌: " + (parts.length > 1 ? parts[1] : "") + ", 中类: " + parts[0];
                        })
                        .collect(Collectors.joining("; "));
                throw new ServiceException(MessageFormat.format(
                        "物料品牌和中类组合不一致！存在{0} 种组合: {1}", combinedSet.size(), errorDetails));
            }
        }

        // 校验每个物料的小小类是否一致
        if (materialData.stream().map(MdmSapMaterialHead::getXxlei2).distinct().toList().size() == 1) {
            // 一致时返回：errorCode=0-成功。
            output.setErrorCode(MatchConstant.MATCH_ERROR_CODE_OK);
        } else {
            // 不一致时返回：errorCode=3-需进一步确认，errorMsg=勾选的物料的小小类不一致：xxxx,xxxxx，是否要扩展物料映射
            output.setErrorCode(MatchConstant.MATCH_ERROR_CODE_CONFIRM);
            output.setErrorMsg(MessageFormat.format("勾选物料的小小类不一致：{0}，是否要继续扩展物料映射？",
                    materialData.stream()
                            .map(o -> String.join(AcrcRuleConstant.SPLIT_DELIMITER, o.getXxlei2(), o.getXxtxt2()))
                            .distinct().toList()));
        }
        return output;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<MatchDataResultDto> handleUnMatchData(String businessId, HandleMatchVo data) {
        MatchDataResultDto outputDto = new MatchDataResultDto();
        // 错误码默认失败
        outputDto.setErrorCode(MatchConstant.MATCH_ERROR_CODE_ERROR);
        // 判断：待处理数据的groupNo清单
        List<Integer> inputGroupNoList = data.getGroupNoList();
        if (CollUtil.isEmpty(inputGroupNoList)) {
            outputDto.setErrorMsg("待处理数据中，没有卖场数据，不能处理匹配");
            return R.ok(outputDto);
        }
        // groupNo清单去除去除null
        List<Integer> groupNoList = inputGroupNoList.stream().filter(Objects::nonNull).toList();
        if (CollUtil.isEmpty(groupNoList)) {
            outputDto.setErrorMsg("待处理数据中，没有卖场数据，不能处理匹配");
            return R.ok(outputDto);
        }

        // 判断：匹配原因清单
        List<String> handleOptions = data.getHandleOptions();
        if (CollUtil.isEmpty(handleOptions)) {
            outputDto.setErrorMsg("匹配原因为空，不能处理数据");
            return R.ok(outputDto);
        }
        // 判断9和10，只能选一个
        if (handleOptions.contains(MatchConstant.MATCHING_REASON_09) && handleOptions.contains(MatchConstant.MATCHING_REASON_10)) {
            outputDto.setErrorMsg("客户数据错误-不改结算单（对方为准）和客户数据错误-不改结算单（我方为准）只能选择一个匹配原因，不能同时选择");
            return R.ok(outputDto);
        }
        // 11-13，仅可单选
        if (handleOptions.size() > 1
                && (handleOptions.contains(MatchConstant.MATCHING_REASON_11)
                || handleOptions.contains(MatchConstant.MATCHING_REASON_12)
                || handleOptions.contains(MatchConstant.MATCHING_REASON_13))) {
            outputDto.setErrorMsg("客户数据错误-删除此行结算明细（本次不结算）,客户数据错误-修改此行结算明细,客户数据错误-重出结算单只能单选，且只能三选一");
            return R.ok(outputDto);
        }

        // 新增校验逻辑：如果handleOptions包含15-客户数据部分结算，除了15以外，handleOptions只能包含MatchConstant.MATCHING_REASON从01~08
        if (handleOptions.contains(MatchConstant.MATCHING_REASON_15)) {
            boolean containsInvalidOption = handleOptions.stream()
                    .anyMatch(option -> !option.equals(MatchConstant.MATCHING_REASON_15) &&
                            !option.equals(MatchConstant.MATCHING_REASON_01) &&
                            !option.equals(MatchConstant.MATCHING_REASON_02) &&
                            !option.equals(MatchConstant.MATCHING_REASON_03) &&
                            !option.equals(MatchConstant.MATCHING_REASON_04) &&
                            !option.equals(MatchConstant.MATCHING_REASON_05) &&
                            !option.equals(MatchConstant.MATCHING_REASON_06) &&
                            !option.equals(MatchConstant.MATCHING_REASON_07) &&
                            !option.equals(MatchConstant.MATCHING_REASON_08) &&
                            !option.equals(MatchConstant.MATCHING_REASON_16));

            if (containsInvalidOption) {
                outputDto.setErrorMsg("选择客户数据部分结算，只能选择串收，字段有误，扩展物料映射等原因；");
                return R.ok(outputDto);
            }
        }

        // 匹配原因编码转名称
        String mtchReason = String.join(AcrcConstant.BALANCE_RULE_DELIMITER, handleOptions);
        // 匹配原因备注
        String handleRemark = data.getRemark();
        // 查询对账批次表头
        DiffFormBatchHead formBatchHead = diffBatchHeadService.searchBatchHead(businessId);
        // 对账批次号
        String batchNo = formBatchHead.getBatchNo();
        // 对账规则
        String acctRule = formBatchHead.getBalanceAccountRule();

        // 查询对账批次表头，获取对账规则和对账数量比较类型
        AcrcFormBatchHead acrcFormBatchHead = formBatchHeadService.queryFormBatchHead(batchNo);

        // 根据分组号查询原始对账数据
        // 卖场对账数据
        List<AcrcFormMarketData> marketDataList = getMarketDataByGroupNo(batchNo, groupNoList);
        if (CollUtil.isEmpty(marketDataList)) {
            outputDto.setErrorMsg("卖场为空，不能处理匹配数据");
            return R.ok(outputDto);
        }
        // 我方对账数据
        List<AcrcFormSapData> sapDataList = getSapDataByGroupNo(batchNo, groupNoList);
        // 过滤我方单边数据：待处理数据中分组号为空的为我司单边数据
        List<DiffFormMatchDisDto> unilateralSapData = data.getSapData().stream()
                .filter(sapData -> sapData.getGroupNo() == null).toList();

        //如果是按提单对账，需要添加以下校验：勾选数据点击差异原因时，校验所选我司数据中是否包含一个以上销售单位，若是则报错：该分组内我司数据存在一个以上销售单位，无法勾选
        String compareNumber = acrcFormBatchHead.getBalanceCompareNumberType();
//        if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT.equals(compareNumber)) {
//            List<String> bolUnitList = sapDataList.stream()
//                    .map(AcrcFormSapData::getSalesUnit)
//                    .filter(StringUtils::isNotEmpty)
//                    .distinct()
//                    .collect(Collectors.toCollection(ArrayList::new));
//
//            if (CollUtil.isNotEmpty(unilateralSapData)) {
//                List<String> singleSapUnitList = unilateralSapData.stream()
//                        .map(sapData -> {
//                            AcrcFormSapData newSapItem = new AcrcFormSapData();
//                            BeanUtils.copyProperties(sapData, newSapItem);
//                            return newSapItem;
//                        })
//                        .map(AcrcFormSapData::getSalesUnit)
//                        .filter(StringUtils::isNotEmpty)
//                        .distinct()
//                        .collect(Collectors.toCollection(ArrayList::new));
//                //报错可能是由于 bolUnitList 是一个不可变的列表（通过 stream().toList() 生成的）
//                CollUtil.addAll(bolUnitList, singleSapUnitList);
//            }
//
//            if (bolUnitList.size() > 1) {
//                outputDto.setErrorMsg("该分组内我司数据存在一个以上销售单位，不能处理匹配数据");
//                return R.ok(outputDto);
//            }
//        }
        //我司数据是否是相同的提单单位
        boolean mtchByOrigin = false;
        if (CollUtil.isNotEmpty(unilateralSapData) && !handleOptions.contains(MatchConstant.MATCHING_REASON_11)
                && !handleOptions.contains(MatchConstant.MATCHING_REASON_12)
                && !handleOptions.contains(MatchConstant.MATCHING_REASON_13)) {
            // DiffFormMatchDisDto类中加入所有sap数据，否则会造成数据丢失
            // 加入我司单边数据
            sapDataList.addAll(unilateralSapData.stream()
                    .map(sapData -> {
                        AcrcFormSapData newSapItem = new AcrcFormSapData();
                        BeanUtils.copyProperties(sapData, newSapItem);
                        newSapItem.setDelvoRemark(sapData.getComments());
                        newSapItem.setShippingAddr(sapData.getShippingAddr());
                        return newSapItem;
                    }).toList());
        }
        // #10073 为了后边对账数量的转换，卖场和我司对账数据先赋值第一个分组号
        Integer firstGroupNo = groupNoList.getFirst();
        if (CollUtil.isNotEmpty(marketDataList)) {
            marketDataList.forEach(item -> item.setGroupNo(firstGroupNo));
        }
        if (CollUtil.isNotEmpty(sapDataList)) {
            sapDataList.forEach(item -> item.setGroupNo(firstGroupNo));
        }
        mtchByOrigin = isSameBolUnit(sapDataList)
                && StringUtils.equals(AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT, compareNumber);
        outputDto.setMtchByOrigin(mtchByOrigin);
        // 循环赋值：匹配原因和备注
        setMtchReasonAndRemark(marketDataList, sapDataList, mtchReason, handleRemark);
        if (handleOptions.contains(MatchConstant.MATCHING_REASON_11)) {
            // 客户数据错误-删除此行结算明细（本次不结算）
            handleMatchReason11(marketDataList, sapDataList, outputDto);
            // 保存日志
            String msg = MessageFormat.format("客户数据错误-删除此行结算明细（本次不结算），卖场id清单：{0}", marketDataList.stream().map(AcrcFormMarketData::getId).toList());
            saveAcctLog(headService.searchHeadByBusinessId(businessId), "处理匹配", AcrcConstant.MSG_TYPE_INFO, msg);
            return R.ok(outputDto, outputDto.getErrorMsg());
        }

        if (handleOptions.contains(MatchConstant.MATCHING_REASON_12)) {
            // 客户数据错误-修改此行结算明细
            handleMatchReason12(marketDataList, sapDataList, outputDto);
            // 保存日志
            String msg = MessageFormat.format("客户数据错误-修改此行结算明细，卖场id清单：{0}", marketDataList.stream().map(AcrcFormMarketData::getId).toList());
            saveAcctLog(headService.searchHeadByBusinessId(businessId), "处理匹配", AcrcConstant.MSG_TYPE_INFO, msg);
            return R.ok(outputDto, outputDto.getErrorMsg());
        }

        if (handleOptions.contains(MatchConstant.MATCHING_REASON_13)) {
            // 客户数据错误-重出结算单，直接删除对账批次
            handleMatchReason13(businessId, batchNo, outputDto);
            // 保存日志
            String msg = MessageFormat.format("客户数据错误-重出结算单，对账批次：{0}", batchNo);
            saveAcctLog(headService.searchHeadByBusinessId(businessId), "处理匹配", AcrcConstant.MSG_TYPE_INFO, msg);
            return R.ok(outputDto, outputDto.getErrorMsg());
        }

        if (handleOptions.contains(MatchConstant.MATCHING_REASON_15)) {
            if (CollUtil.isEmpty(sapDataList) || CollUtil.isEmpty(marketDataList)) {
                outputDto.setErrorMsg("匹配原因：客户数据部分结算，不能处理单边数据");
                return R.ok(outputDto);
            }

            //校验处理数据的理货状态必须都为：已ZDF
            if (CollUtil.isNotEmpty(sapDataList) && !handleMatchReasonCheckTally(sapDataList, outputDto)) {
                // 有我方数据时，实时查询理货状态
                return R.ok(outputDto);
            }

            //校验新的对账规则
            String checkRuleStr = checkNewRuleValid(marketDataList, sapDataList, handleOptions, acrcFormBatchHead);
            if (StringUtils.isNotEmpty(checkRuleStr)) {
                outputDto.setErrorMsg(checkRuleStr);
                return R.ok(outputDto);
            }

            //如果是提单单位对账，先做对账数据处理 2025-6-18 16:18:04-ymr
            if (!mtchByOrigin) {
                batchBizLogicService.handleAcctDataByBolUnit(
                        false, true, acrcFormBatchHead, sapDataList, marketDataList);
                //处理后仍然需要校验，是否有物料没有物料映射逻辑
                String noMappingMrtlStr = MatchUtil.hasNoMrtlMapping(compareNumber, marketDataList);
                if (StringUtils.isNotEmpty(noMappingMrtlStr)) {
                    outputDto.setErrorMsg(MessageFormat.format("物料号{0}没有物料单位转换系数，请补充物料主数据相关信息后刷新匹配", noMappingMrtlStr));
                    return R.ok(outputDto);
                }
            }
            //客户数据部分结算
            outputDto.setBusinessId(businessId);
            handleMatchReason15(marketDataList, sapDataList, outputDto, handleOptions, acrcFormBatchHead);
            // 保存日志
            String msg = MessageFormat.format("客户数据部分结算，对账批次：{0}", batchNo);
            saveAcctLog(headService.searchHeadByBusinessId(businessId), "处理匹配", AcrcConstant.MSG_TYPE_INFO, msg);
            return R.ok(outputDto, outputDto.getErrorMsg());
        }

        // 结算单校验双方数据场景
        boolean beJscw910 = handleOptions.contains(MatchConstant.MATCHING_REASON_09)
                || handleOptions.contains(MatchConstant.MATCHING_REASON_10);
        // 是否新对账规则
        // #7697无法匹配流程数据匹配优化，增加：mr16-验收时间差
        boolean beNewRule = isBeNewRule(handleOptions);
        if (beJscw910 && (CollUtil.isEmpty(sapDataList) || CollUtil.isEmpty(marketDataList))) {
            outputDto.setErrorMsg("匹配原因：客户数据错误-不改结算单，不能处理单边数据");
            return R.ok(outputDto);
        }
        if (beNewRule && (CollUtil.isEmpty(sapDataList) || CollUtil.isEmpty(marketDataList))) {
            outputDto.setErrorMsg("匹配原因会影响对账规则，不能处理单边数据");
            return R.ok(outputDto);
        }

        //是否只包含mr01~mr08 或 mr16，且不含：mr09~mr15
        boolean onlyNewRule = onlyNewRule(handleOptions);

        //1、通用校验：校验处理数据的理货状态必须都为：已ZDF
        if (CollUtil.isNotEmpty(sapDataList) && !handleMatchReasonCheckTally(sapDataList, outputDto)) {
            // 有我方数据时，实时查询理货状态
            return R.ok(outputDto);
        }

        // 2、根据匹配原因清单，校验数据
        // 2.1 按对账规则放开相应字段，生成新匹配key
        if (beNewRule) {
            // 匹配原因清单中，是否含有：扩展物料映射
            boolean beMatchMrtl = handleOptions.contains(MatchConstant.MATCHING_REASON_03);
            if (beMatchMrtl) {
                if (CollUtil.isEmpty(sapDataList)) {
                    outputDto.setErrorMsg("扩展物料映射，但没有我方数据，不能进行匹配");
                    return R.ok(outputDto);
                }
            }

            //校验新的对账规则
            String checkRuleStr = checkNewRuleValid(marketDataList, sapDataList, handleOptions, acrcFormBatchHead);
            if (StringUtils.isNotEmpty(checkRuleStr)) {
                outputDto.setErrorMsg(checkRuleStr);
                return R.ok(outputDto);
            }

            //如果是提单单位对账，先做对账数据处理 2025-6-18 16:18:04-ymr
            if (!mtchByOrigin) {
                batchBizLogicService.handleAcctDataByBolUnit(
                        false, true, acrcFormBatchHead, sapDataList, marketDataList);
                //处理后仍然需要校验，是否有物料没有物料映射逻辑
                String noMappingMrtlStr = MatchUtil.hasNoMrtlMapping(compareNumber, marketDataList);
                if (StringUtils.isNotEmpty(noMappingMrtlStr)) {
                    outputDto.setErrorMsg(MessageFormat.format("物料号{0}没有物料单位转换系数，请补充物料主数据相关信息后刷新匹配", noMappingMrtlStr));
                    return R.ok(outputDto);
                }
            }
            // 处理对账规则排除相关字段情况：匹配编码：mr01到mr08需要一起处理，都是忽略某个对账字段，生成新对账规则进行匹配
            handleMatchReasonNewRule(businessId, handleOptions, acrcFormBatchHead, sapDataList, marketDataList, outputDto);

            //如果差异原因只包含mr01~mr09,并且按原始的为转换的提单数量，结算数量没匹平，则需要转换后再匹一次 2025-12-10 16:03:02-ymr
            if(onlyNewRule && mtchByOrigin && MatchConstant.MATCH_ERROR_CODE_ERROR == outputDto.getErrorCode()){
                outputDto.setMtchByOrigin(false);
                outputDto.setErrorMsg(null);
                batchBizLogicService.handleAcctDataByBolUnit(
                        false, true, acrcFormBatchHead, sapDataList, marketDataList);
                //处理后仍然需要校验，是否有物料没有物料映射逻辑
                String noMappingMrtlStr = MatchUtil.hasNoMrtlMapping(compareNumber, marketDataList);
                if (StringUtils.isNotEmpty(noMappingMrtlStr)) {
                    outputDto.setErrorMsg(MessageFormat.format("物料号{0}没有物料单位转换系数，请补充物料主数据相关信息后刷新匹配", noMappingMrtlStr));
                    return R.ok(outputDto);
                }
                handleMatchReasonNewRule(businessId, handleOptions, acrcFormBatchHead, sapDataList, marketDataList, outputDto);
            }
        } else {
            //校验新的对账规则
            String checkRuleStr = checkNewRuleValid(marketDataList, sapDataList, handleOptions, acrcFormBatchHead);
            if (StringUtils.isNotEmpty(checkRuleStr)) {
                outputDto.setErrorMsg(checkRuleStr);
                return R.ok(outputDto);
            }

            //如果是提单单位对账，先做对账数据处理 2025-6-18 16:18:04-ymr
            if (!mtchByOrigin) {
                batchBizLogicService.handleAcctDataByBolUnit(
                        false, true, acrcFormBatchHead, sapDataList, marketDataList);
                //处理后仍然需要校验，是否有物料没有物料映射逻辑
                String noMappingMrtlStr = MatchUtil.hasNoMrtlMapping(compareNumber, marketDataList);
                if (StringUtils.isNotEmpty(noMappingMrtlStr)) {
                    outputDto.setErrorMsg(MessageFormat.format("物料号{0}没有物料单位转换系数，请补充物料主数据相关信息后刷新匹配", noMappingMrtlStr));
                    return R.ok(outputDto);
                }
            }
            // 其他场景：9和10：不改结算单
            handleMatchReasonNoChangeDoc(businessId, marketDataList, sapDataList, outputDto, acrcFormBatchHead, handleOptions);
        }
        return R.ok(outputDto, outputDto.getErrorMsg());
    }

    /**
     * @Description 处理不改结算单
     * @param businessId 业务单号
     * @param marketData 卖场数据
     * @param sapData 我方数据
     * @param outputDto 输出数据
     * @param acrcFormBatchHead 对账批次表头数据
     * @param handleOptions 匹配原因编码清单
     * @Author xinpu
     * @Date 2024-05-05 2:04
     */
    private void handleMatchReasonNoChangeDoc(String businessId,
                                              List<AcrcFormMarketData> marketData,
                                              List<AcrcFormSapData> sapData,
                                              MatchDataResultDto outputDto,
                                              AcrcFormBatchHead acrcFormBatchHead,
                                              List<String> handleOptions) {
        String batchNo = acrcFormBatchHead.getBatchNo();
//        String balanceRule = acrcFormBatchHead.getBalanceAccountRule();
        String balanceCompareNumberType = acrcFormBatchHead.getBalanceCompareNumberType();
        boolean mtchchByOrigin = outputDto.isMtchByOrigin();
        // 处理客户数据错误
        BigDecimal diffAmt;
        // 合计卖场数量
        BigDecimal sumMarketAmt = mtchchByOrigin ? marketData.stream()
                .map(item -> NumberUtil.nullToZero(item.getAmtInbox()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                : marketData.stream()
                .map(item -> NumberUtil.nullToZero(MatchUtil.getMarketBatchAmt(balanceCompareNumberType, item)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        // 合计我方数量
        if (CollUtil.isNotEmpty(sapData)) {
            BigDecimal sumSapAmt = mtchchByOrigin ? sapData.stream()
                    .map(item -> NumberUtil.nullToZero(item.getSalesAmt()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    : sapData.stream()
                    .map(item -> NumberUtil.nullToZero(MatchUtil.getSapBatchAmt(balanceCompareNumberType, item)))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            // 差异数量=卖场对账数量-我方对账数量。
            diffAmt = sumMarketAmt.subtract(sumSapAmt);
        } else {
            // 我司单边数据时，差异数量=卖场对账数量合计
            diffAmt = sumMarketAmt;
        }

        // 回写返回结果中的：客户结算数量合计和差异数量合计
        outputDto.setSumMarketAmt(sumMarketAmt);
        outputDto.setSumDiffAmt(diffAmt);
        // 已确认，场景9和10是否要做匹配校验
//        // 重新获取物料映射
//        List<DiffCfgMrtlMap> mrtlMap = mrtlMapService.searchMrtlMap(acrcFormBatchHead.getSalesOrg(), acrcFormBatchHead.getBu(), acrcFormBatchHead.getCust());
//        // 如果有我方数据，校验匹配key是否一样
//        // 按新规则生成匹配key
//        Set<String> matchKeySet = MatchUtil.generateSapMatchkey(sapData, balanceRule, mrtlMap);
//        matchKeySet.addAll(MatchUtil.generateMarketMatchkey(marketData, balanceRule, mrtlMap));
//        // 判断key是否只有一个值，多值时匹配不通过
//        if (matchKeySet.size() > 1) {
//            outputDto.setErrorMsg(MessageFormat.format("按{0}的对账规则，匹配不通过", MatchUtil.convertRuleDesc(balanceRule)));
//            return;
//        }
        // 更新数据，含保存我方单边数据
        if (handleOptions.contains(MatchConstant.MATCHING_REASON_09)) {
            // 客户数据错误-不改结算单（对方为准），返回客户结算数量合计和差异数量合计，触发直接盘盈亏或拆分
            outputDto.setErrorCode(MatchConstant.MATCH_ERROR_CODE_OK);
            outputDto.setNewGroupNo(marketData.getFirst().getGroupNo());
            outputDto.setErrorMsg("触发直接盘盈亏或拆分");
        } else {
            AcrcFormMarketData firstMarketData = marketData.getFirst();
            // 更新对账数据：分组号统一为：卖场首行的分组号，可能加入我方单边数据，差异数量后边统一更改
            updateMatchData(mtchchByOrigin, sapData, marketData, null);
            // 客户数据错误-不改结算单（我方为准）
            // 按该差异行的数据，自动生成一条客户数据，客户数量=(-1)*差异数量，对账比较金额=0，其余字段同原勾选行的客户数据
            // 复制卖场首行，新增一行客户数据，删除id
            AcrcFormMarketData newMarketData = copyMarketData(firstMarketData);
            // 分别赋值结算数量和最小包装结算数量
            // 对账比较数量类型为：箱时，按比例换算amtInbox
            BigDecimal sumMarketAmtInbox = marketData.stream()
                    .map(item -> NumberUtil.nullToZero(item.getAmtInbox()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal sumMarketAmtMin = marketData.stream()
                    .map(item -> NumberUtil.nullToZero(item.getMinUnitNum()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal sumMarketAcctAmt = marketData.stream()
                    .map(item -> NumberUtil.nullToZero(item.getAcctNum()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
//            if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(balanceCompareNumberType)
//                    || AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_MIN_UNIT.equals(balanceCompareNumberType)
//                    || AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT.equals(balanceCompareNumberType)
//                    || AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_PACK_UNIT.equals(balanceCompareNumberType)) {
//                newMarketData.setMinUnitNum(diffAmt.negate());
//                // 最小差异数量转差异数量
//                newMarketData.setAmtInbox(diffAmt.negate()
//                        .multiply(sumMarketAmtInbox)
//                        .divide(sumMarketAmtMin, 2, RoundingMode.HALF_UP)
//                        .setScale(2, RoundingMode.HALF_UP));
//                newMarketData.setAcctNum(diffAmt.negate());
//            } else {
//                newMarketData.setAmtInbox(diffAmt.negate());
//                // 差异数量转最小单位
//                newMarketData.setMinUnitNum(diffAmt.negate()
//                        .multiply(sumMarketAmtMin)
//                        .divide(sumMarketAmtInbox, 2, RoundingMode.HALF_UP)
//                        .setScale(2, RoundingMode.HALF_UP));
//                newMarketData.setAcctNum(diffAmt.negate());
//            }

            newMarketData.setAmtInbox(mtchchByOrigin ? diffAmt.negate() : diffAmt.negate()
                    .multiply(sumMarketAmtInbox)
                    .divide(sumMarketAcctAmt, 2, RoundingMode.HALF_UP)
                    .setScale(2, RoundingMode.HALF_UP));
            newMarketData.setAcctNum(diffAmt.negate());

            // 不涉及对账卖场数据唯一值的变化，不需要
            marketDataService.save(newMarketData);
            // 更新差异数量=0
            boolean isBox = AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(balanceCompareNumberType);
            marketDataService.update(new LambdaUpdateWrapper<AcrcFormMarketData>()
                    .set(AcrcFormMarketData::getDiffAmt, BigDecimal.ZERO)
                    .set(AcrcFormMarketData::getDiffAmt, BigDecimal.ZERO)
                    .set(isBox, AcrcFormMarketData::getDiffMinAmt, BigDecimal.ZERO)
                    .set(AcrcFormMarketData::getMtchMode, AcrcConstant.MATCH_TYPE_HAND)
                    .set(AcrcFormMarketData::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH)
                    .eq(AcrcFormMarketData::getBatchNo, batchNo)
                    .eq(AcrcFormMarketData::getGroupNo, firstMarketData.getGroupNo()));
            sapDataService.update(new LambdaUpdateWrapper<AcrcFormSapData>()
                    .set(AcrcFormSapData::getDiffAmt, BigDecimal.ZERO)
                    .set(AcrcFormSapData::getDiffAmt, BigDecimal.ZERO)
                    .set(isBox, AcrcFormSapData::getDiffMinAmt, BigDecimal.ZERO)
                    .set(AcrcFormSapData::getMtchMode, AcrcConstant.MATCH_TYPE_HAND)
                    .set(AcrcFormSapData::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH)
                    .eq(AcrcFormSapData::getBatchNo, batchNo)
                    .eq(AcrcFormSapData::getGroupNo, firstMarketData.getGroupNo()));
            // 返回差异数量为0
            outputDto.setSumDiffAmt(BigDecimal.ZERO);
            outputDto.setNewGroupNo(firstMarketData.getGroupNo());
            outputDto.setErrorCode(MatchConstant.MATCH_ERROR_CODE_OK);
            outputDto.setErrorMsg("匹配通过，处理成功");
            // 保存日志
            String msg = MessageFormat.format("匹配原因：客户数据错误-不改结算单（我方为准），分组号：{0}", firstMarketData.getGroupNo());
            saveAcctLog(headService.searchHeadByBusinessId(businessId), "处理匹配", AcrcConstant.MSG_TYPE_INFO, msg);
        }
    }

    private int handleSubMatchReasonNoChangeDoc(List<AcrcFormMarketData> marketData,
                                                List<AcrcFormSapData> sapData,
                                                AcrcFormBatchHead acrcFormBatchHead) {
        AcrcFormMarketData marketFirstItem = marketData.getFirst();
        String balanceCompareNumberType = acrcFormBatchHead.getBalanceCompareNumberType();
        boolean mtchByOrigin = acrcFormBatchHead.isMtchByOrigin();
        boolean isBox = MatchUtil.isBoxBatch(balanceCompareNumberType);
        // 合计卖场数量
        BigDecimal sumMarketAmt = mtchByOrigin ? marketData.stream()
                .map(item -> NumberUtil.nullToZero(item.getAmtInbox()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                : marketData.stream()
                .map(item -> NumberUtil.nullToZero(MatchUtil.getMarketBatchAmt(balanceCompareNumberType, item)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal sumSapAmt = BigDecimal.ZERO;
        if (CollUtil.isNotEmpty(sapData)) {
            // 对账数量合计
            sumSapAmt = mtchByOrigin ? sapData.stream()
                    .map(item -> NumberUtil.nullToZero(item.getSalesAmt()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    : sapData.stream()
                    .map(item -> NumberUtil.nullToZero(MatchUtil.getSapBatchAmt(balanceCompareNumberType, item)))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        // 计算差异数量：合计卖场数量-合计我方数量
        BigDecimal diffAmt = sumMarketAmt.subtract(sumSapAmt);
        if (isBox) {
            // 赋值差异数量
            sapData.forEach(item -> {
                item.setDiffAmt(diffAmt);
                item.setDiffMinAmt(diffAmt);
                // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
                if (NumberUtil.equals(diffAmt, BigDecimal.ZERO)) {
                    item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
                } else {
                    item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_NO);
                }
            });
            marketData.forEach(item -> {
                item.setDiffAmt(diffAmt);
                item.setDiffMinAmt(diffAmt);
                // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
                if (NumberUtil.equals(diffAmt, BigDecimal.ZERO)) {
                    item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
                } else {
                    item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_NO);
                }
            });
        } else {
            // 正常单位量差
            sapData.forEach(item -> {
                item.setDiffAmt(diffAmt);
                // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
                if (NumberUtil.equals(diffAmt, BigDecimal.ZERO)) {
                    item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
                } else {
                    item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_NO);
                }
            });
            marketData.forEach(item -> {
                item.setDiffAmt(diffAmt);
                // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
                if (NumberUtil.equals(diffAmt, BigDecimal.ZERO)) {
                    item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
                } else {
                    item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_NO);
                }
            });
        }
        // 保存数据
        updateMatchData(mtchByOrigin, sapData, marketData, null);
        return marketFirstItem.getGroupNo();
    }

    /**
     * @Description 处理匹配原因理货状态校验
     * @param sapData 我方数据
     * @return boolean
     * @Author xinpu
     * @Date 2024-05-05 1:25
     */
    private boolean handleMatchReasonCheckTally(List<AcrcFormSapData> sapData, MatchDataResultDto outputDto) {
        if (CollUtil.isNotEmpty(sapData)) {
            // 过滤我司数据理货状态不为已ZDF的数据，即：没有发票号的
            List<String> noTallyBolNoList = sapData.stream().
                    filter(item -> StringUtils.isEmpty(item.getSysInvoice()))
                    .map(AcrcFormSapData::getBolNo).toList();
            if (CollUtil.isNotEmpty(noTallyBolNoList)) {
                outputDto.setErrorMsg(MessageFormat.format("提单：{0}未ZDF，无法匹配，请刷新理货状态为已ZDF后操作", noTallyBolNoList));
                return false;
            }
        }
        return true;
    }

    /**
     * @Description 处理我方数据错误
     * @param businessId 业务单号
     * @param handleOptions 匹配原因清单
     * @param acrcFormBatchHead 对账批次表头
     * @param sapDataList 我司数据
     * @param marketDataList 卖场数据
     * @param outputDto 返回数据
     * @Author xinpu
     * @Date 2024-05-05 0:48
     */
    private void handleMatchReasonNewRule(String businessId, List<String> handleOptions,
                                          AcrcFormBatchHead acrcFormBatchHead,
                                          List<AcrcFormSapData> sapDataList,
                                          List<AcrcFormMarketData> marketDataList,
                                          MatchDataResultDto outputDto) {
        List<String> msgList = new ArrayList<>();
        // 匹配原因清单中，是否含有：扩展物料映射
        boolean beMatchMrtl = handleOptions.contains(MatchConstant.MATCHING_REASON_03);
        boolean mtchByOrigin = outputDto.isMtchByOrigin();
//        if (beMatchMrtl) {
//            if (CollUtil.isEmpty(sapDataList)) {
//                outputDto.setErrorMsg("扩展物料映射，但没有我方数据，不能进行匹配");
//                return;
//            }
//        }
//
        // 匹配原因编码转名称
        String mtchReason = String.join(AcrcConstant.BALANCE_RULE_DELIMITER, handleOptions);
        String batchNo = acrcFormBatchHead.getBatchNo();
        String balanceRule = acrcFormBatchHead.getBalanceAccountRule();
        String balanceCompareNumberType = acrcFormBatchHead.getBalanceCompareNumberType();
        boolean isBox = AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(balanceCompareNumberType);
        // 根据新对账规则生成新匹配key，扩展物料映射时，新规则忽略物料编码字段
        String newRule = handleNewRuleByMatchReason(balanceRule, handleOptions, beMatchMrtl);
//        // 重新获取物料映射
//        List<DiffCfgMrtlMap> mrtlMap = mrtlMapService.searchMrtlMap(acrcFormBatchHead.getSalesOrg(), acrcFormBatchHead.getBu(), acrcFormBatchHead.getCust());
//        // 按新规则生成匹配key
//        Set<String> matchKeySet = MatchUtil.generateSapMatchkey(sapDataList, newRule, mrtlMap);
//        matchKeySet.addAll(MatchUtil.generateMarketMatchkey(marketDataList, newRule, mrtlMap));
//        // 判断key是否只有一个值，多值时匹配不通过
//        if (matchKeySet.size() > 1) {
//            msgList.add(MessageFormat.format("按{0}的对账规则，匹配不通过", MatchUtil.convertRuleDesc(newRule)));
//            outputDto.setErrorMsg(String.join(MessageConstant.MSG_SPLITTER, msgList));
//            return;
//        }

        /*
        校验数量差异逻辑：
            卖场对账数量，按箱对账时取最小包装数量，其他取amt_inbox-数量（计算箱数）；
            我方对账数量：根据对账规则中的对账数量单位取，按箱对账时取最小包装数量
            我方4个对账数量：box_num-箱数；ton_num-吨数；min_unit_num-最小包装单位数量；bol_unit_num-提单单位数量
         */
        // 合计我方数量
        BigDecimal sumSapAmt = mtchByOrigin ? sapDataList.stream()
                .map(item -> NumberUtil.nullToZero(item.getSalesAmt()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                : sapDataList.stream()
                .map(item -> NumberUtil.nullToZero(MatchUtil.getSapBatchAmt(balanceCompareNumberType, item)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        // 合计卖场数量，箱时，取最小对账数量
        BigDecimal sumMarketAmt = mtchByOrigin ? marketDataList.stream()
                .map(item -> NumberUtil.nullToZero(item.getAmtInbox()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                : marketDataList.stream()
                .map(item -> NumberUtil.nullToZero(MatchUtil.getMarketBatchAmt(balanceCompareNumberType, item)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 计算差异数量：合计卖场数量-合计我方数量
        BigDecimal diffAmt = sumMarketAmt.subtract(sumSapAmt);
        // #7000 增加数量容差
        // 容差门控：只有开启了容差（quantityTolerance == 1）且存在差异时才进行容差判断
        boolean toleranceEnabled = acrcFormBatchHead.getQuantityTolerance() == 1 && diffAmt.signum() != 0;
        boolean isWithinTolerance = false;
        // 命中容差时用于更新 usedQt（usedQt += diffAmt）
        BigDecimal nextUsed = NumberUtil.nullToZero(acrcFormBatchHead.getUsedQt());
        if (toleranceEnabled) {
            // 数量容差起    正负都有可能
            BigDecimal quantityToleranceL = NumberUtil.nullToZero(acrcFormBatchHead.getQuantityToleranceL());
            // 数量容差止    正负都有可能
            BigDecimal quantityToleranceH = NumberUtil.nullToZero(acrcFormBatchHead.getQuantityToleranceH());
            // 按分组判断：直接用本次差异数量判断是否在 [L, H] 区间内，不叠加已用容差
            isWithinTolerance = diffAmt.compareTo(quantityToleranceL) >= 0
                    && diffAmt.compareTo(quantityToleranceH) <= 0;
            // 命中容差时记录累计已用容差（usedQt += diffAmt）
            if (isWithinTolerance) {
                nextUsed = nextUsed.add(diffAmt);
            }
        }

        // 回写返回结果中的：客户结算数量合计和差异数量合计
        outputDto.setSumMarketAmt(sumMarketAmt);
        // 命中容差时，差异已被容差吸收，对前端返回0
        outputDto.setSumDiffAmt(isWithinTolerance ? BigDecimal.ZERO : diffAmt);
        // 卖场首行
        AcrcFormMarketData marketFirstItem = marketDataList.getFirst();
        // 差异数量为0，或差异在容差区间内，匹配通过
        if (diffAmt.signum() == 0 || isWithinTolerance) {
            // 命中容差时，更新批次头已用容差
            if (isWithinTolerance) {
                acrcFormBatchHead.setUsedQt(nextUsed);
            }
            final boolean finalIsWithinTolerance = isWithinTolerance;
            // 更新对账数据：可能加入我方单边数据
            if (isBox) {
                sapDataList.forEach(item -> {
                    item.setDiffAmt(BigDecimal.ZERO);
                    item.setDiffMinAmt(BigDecimal.ZERO);
                    // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
                    item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
                    // 命中容差时记录容差值
                    if (finalIsWithinTolerance) {
                        item.setQuantityTolerance(diffAmt);
                    }
                });
                marketDataList.forEach(item -> {
                    item.setDiffAmt(BigDecimal.ZERO);
                    item.setDiffMinAmt(BigDecimal.ZERO);
                    // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
                    item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
                    // 命中容差时记录容差值
                    if (finalIsWithinTolerance) {
                        item.setQuantityTolerance(diffAmt);
                    }
                });
            } else {
                sapDataList.forEach(item -> {
                    if (mtchByOrigin) {
                        item.setAcctNum(item.getSalesAmt());
                    }
                    item.setDiffAmt(BigDecimal.ZERO);
                    // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
                    item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
                    // 命中容差时记录容差值
                    if (finalIsWithinTolerance) {
                        item.setQuantityTolerance(diffAmt);
                    }
                });
                marketDataList.forEach(item -> {
                    if (mtchByOrigin) {
                        item.setAcctNum(item.getAmtInbox());
                    }
                    item.setDiffAmt(BigDecimal.ZERO);
                    // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
                    item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
                    // 命中容差时记录容差值
                    if (finalIsWithinTolerance) {
                        item.setQuantityTolerance(diffAmt);
                    }
                });
            }

            // 匹配通过才保存物料映射，2025-6-22 16:00:55-ymr
            if (beMatchMrtl && !saveMrtlMap(businessId, acrcFormBatchHead, sapDataList, marketDataList, msgList)) {
                // 处理消息清单
                outputDto.setErrorMsg(String.join(MessageConstant.MSG_SPLITTER, msgList));
                return;
            }

            updateMatchData(mtchByOrigin, sapDataList, marketDataList, acrcFormBatchHead);
            outputDto.setErrorCode(MatchConstant.MATCH_ERROR_CODE_OK);
            outputDto.setNewGroupNo(marketFirstItem.getGroupNo());
            msgList.add("匹配通过，处理成功");

            // 保存日志
            String msg = MessageFormat.format("匹配原因：{0}，新分组号：{1}", mtchReason, marketFirstItem.getGroupNo());
            saveAcctLog(headService.searchHeadByBusinessId(businessId), "处理匹配", AcrcConstant.MSG_TYPE_INFO, msg);
        } else {
            // 赋值卖场数据首行：匹配原因，匹配key和匹配模式
            marketFirstItem.setMtchReason(mtchReason);
            marketFirstItem.setMtchMode(AcrcConstant.MATCH_TYPE_HAND);
            if (handleOptions.contains(MatchConstant.MATCHING_REASON_09)) {
                // 出现数量差异时，暂不存，等拆分或盘盈亏时再存
                // 客户数据错误-不改结算单（对方为准），返回客户结算数量合计和差异数量合计，触发直接盘盈亏或拆分
                outputDto.setErrorCode(MatchConstant.MATCH_ERROR_CODE_OK);
                outputDto.setNewGroupNo(marketFirstItem.getGroupNo());
                msgList.add("触发直接盘盈亏或拆分");
                outputDto.setErrorMsg(String.join(MessageConstant.MSG_SPLITTER, msgList));
                return;
            } else if (handleOptions.contains(MatchConstant.MATCHING_REASON_10)) {
                // 匹配通过才保存物料映射，2025-6-22 16:00:55-ymr
                if (beMatchMrtl && !saveMrtlMap(businessId, acrcFormBatchHead, sapDataList, marketDataList, msgList)) {
                    // 处理消息清单
                    outputDto.setErrorMsg(String.join(MessageConstant.MSG_SPLITTER, msgList));
                    return;
                }

                // 更新对账数据：可能加入我方单边数据，后边统一修改2个差异数量
                updateMatchData(mtchByOrigin, sapDataList, marketDataList, null);
                // 客户数据错误-不改结算单（我方为准）
                // 按该差异行的数据，自动生成一条客户数据，客户数量=(-1)*差异数量，对账比较金额=0，其余字段同原勾选行的客户数据
                // 复制卖场首行，新增一行客户数据，删除id
                AcrcFormMarketData newMarketData = copyMarketData(marketDataList.getFirst());
                // 分别赋值结算数量和最小包装结算数量
                // 对账比较数量类型为：箱时，按比例换算amtInbox
                BigDecimal sumMarketAmtInbox = marketDataList.stream()
                        .map(item -> NumberUtil.nullToZero(item.getAmtInbox()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal sumMarketAmtMin = marketDataList.stream()
                        .map(item -> NumberUtil.nullToZero(item.getMinUnitNum()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal sumMarketAcctAmt = marketDataList.stream()
                        .map(item -> NumberUtil.nullToZero(item.getAcctNum()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                newMarketData.setAmtInbox(mtchByOrigin ? diffAmt.negate() : diffAmt.negate()
                        .multiply(sumMarketAmtInbox)
                        .divide(sumMarketAcctAmt, 2, RoundingMode.HALF_UP)
                        .setScale(2, RoundingMode.HALF_UP));
                newMarketData.setAcctNum(diffAmt.negate());
                // 不涉及对账卖场数据唯一值的变化，不需要
                marketDataService.save(newMarketData);
                // 更新差异数量=0
                marketDataService.update(new LambdaUpdateWrapper<AcrcFormMarketData>()
                        .set(!isBox, AcrcFormMarketData::getDiffAmt, BigDecimal.ZERO)
                        .set(isBox, AcrcFormMarketData::getDiffMinAmt, BigDecimal.ZERO)
                        .set(AcrcFormMarketData::getMtchMode, AcrcConstant.MATCH_TYPE_HAND)
                        .set(AcrcFormMarketData::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH)
                        .eq(AcrcFormMarketData::getBatchNo, batchNo)
                        .eq(AcrcFormMarketData::getGroupNo, marketFirstItem.getGroupNo()));
                sapDataService.update(new LambdaUpdateWrapper<AcrcFormSapData>()
                        .set(!isBox, AcrcFormSapData::getDiffAmt, BigDecimal.ZERO)
                        .set(isBox, AcrcFormSapData::getDiffMinAmt, BigDecimal.ZERO)
                        .set(AcrcFormSapData::getMtchMode, AcrcConstant.MATCH_TYPE_HAND)
                        .set(AcrcFormSapData::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH)
                        .eq(AcrcFormSapData::getBatchNo, batchNo)
                        .eq(AcrcFormSapData::getGroupNo, marketFirstItem.getGroupNo()));
                // 返回差异数量为0
                outputDto.setSumDiffAmt(BigDecimal.ZERO);
                outputDto.setNewGroupNo(marketFirstItem.getGroupNo());
                outputDto.setErrorCode(MatchConstant.MATCH_ERROR_CODE_OK);
                msgList.add("匹配通过，处理成功");
                outputDto.setErrorMsg(String.join(MessageConstant.MSG_SPLITTER, msgList));
                // 保存日志
                String msg = MessageFormat.format("匹配原因：客户数据错误-不改结算单（我方为准），分组号：{0}", marketFirstItem.getGroupNo());
                saveAcctLog(headService.searchHeadByBusinessId(businessId), "处理匹配", AcrcConstant.MSG_TYPE_INFO, msg);
                return;
            }
            msgList.add(MessageFormat.format("按新匹配规则：{0}匹配不通过，存在量差{1}", MatchUtil.convertRuleDesc(newRule), diffAmt));
        }
        outputDto.setErrorMsg(String.join(MessageConstant.MSG_SPLITTER, msgList));
    }

    /**
     * @Description 继续匹配的处理新规则
     * @param handleOptions 匹配原因编码清单
     * @param acrcFormBatchHead 对账单表头
     * @param sapDataList 我方数据
     * @param marketDataList 卖场数据
     * @return int 新分组号
     * @Author xinpu
     * @Date 2024-05-05 15:23
     */
    private int handleSubMatchReasonNewRule(List<String> handleOptions,
                                            AcrcFormBatchHead acrcFormBatchHead,
                                            List<AcrcFormSapData> sapDataList,
                                            List<AcrcFormMarketData> marketDataList) {
        // 匹配原因清单中，是否含有：扩展物料映射
        // boolean beMatchMrtl = handleOptions.contains(MatchConstant.MATCHING_REASON_03);
        // String balanceRule = acrcFormBatchHead.getBalanceAccountRule();
        String balanceCompareNumberType = acrcFormBatchHead.getBalanceCompareNumberType();
        boolean mtchByOrigin = acrcFormBatchHead.isMtchByOrigin();
        // 是否按箱对账
        boolean isBox = MatchUtil.isBoxBatch(balanceCompareNumberType);
        // 根据新对账规则生成新匹配key，扩展物料映射时，新规则忽略物料编码字段
        // String newRule = handleNewRuleByMatchReason(balanceRule, handleOptions, beMatchMrtl);
        // 重新获取物料映射
        // List<DiffCfgMrtlMap> mrtlMap = mrtlMapService.searchMrtlMap(acrcFormBatchHead.getSalesOrg(), acrcFormBatchHead.getBu(), acrcFormBatchHead.getCust());
        // 按新规则生成匹配key
        // Set<String> matchKeySet = MatchUtil.generateSapMatchkey(sapDataList, newRule, mrtlMap);
        // matchKeySet.addAll(MatchUtil.generateMarketMatchkey(marketDataList, newRule, mrtlMap));
        // 合计我方数量
        BigDecimal sumSapAmt = mtchByOrigin ? sapDataList.stream()
                .map(item -> NumberUtil.nullToZero(item.getSalesAmt()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                : sapDataList.stream()
                .map(item -> NumberUtil.nullToZero(MatchUtil.getSapBatchAmt(balanceCompareNumberType, item)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        // 合计卖场数量，箱时，取最小对账数量
        BigDecimal sumMarketAmt = mtchByOrigin ? marketDataList.stream()
                .map(item -> NumberUtil.nullToZero(item.getAmtInbox()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                : marketDataList.stream()
                .map(item -> NumberUtil.nullToZero(MatchUtil.getMarketBatchAmt(balanceCompareNumberType, item)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        // 计算差异数量：合计卖场数量-合计我方数量
        BigDecimal diffAmt = sumMarketAmt.subtract(sumSapAmt);
        if (isBox) {
            // 赋值差异数量
            sapDataList.forEach(item -> {
                item.setDiffAmt(diffAmt);
                item.setDiffMinAmt(diffAmt);
                // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
                if (NumberUtil.equals(diffAmt, BigDecimal.ZERO)) {
                    item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
                } else {
                    item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_NO);
                }
            });
            marketDataList.forEach(item -> {
                item.setDiffAmt(diffAmt);
                item.setDiffMinAmt(diffAmt);
                // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
                if (NumberUtil.equals(diffAmt, BigDecimal.ZERO)) {
                    item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
                } else {
                    item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_NO);
                }
            });
        } else {
            // 正常单位量差
            sapDataList.forEach(item -> {
                item.setDiffAmt(diffAmt);
                // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
                if (NumberUtil.equals(diffAmt, BigDecimal.ZERO)) {
                    item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
                } else {
                    item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_NO);
                }
            });
            marketDataList.forEach(item -> {
                item.setDiffAmt(diffAmt);
                // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
                if (NumberUtil.equals(diffAmt, BigDecimal.ZERO)) {
                    item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
                } else {
                    item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_NO);
                }
            });
        }

        // 更新对账数据：可能加入我方单边数据
        updateMatchData(mtchByOrigin, sapDataList, marketDataList, null);
        // 卖场首行的分组号
        return marketDataList.getFirst().getGroupNo();
    }

    private boolean saveMrtlMap(String businessId,
                                AcrcFormBatchHead acrcFormBatchHead,
                                List<AcrcFormSapData> sapDataList,
                                List<AcrcFormMarketData> marketDataList,
                                List<String> msgList) {
        Set<String> mrtlSet = new HashSet<>();
        Map<String, String> mrtlTxtMap = new HashMap<>();
        Map<String, MdmSapMaterialHead> materialMap = new HashMap<>();
        sapDataList.forEach(item -> {
            mrtlSet.add(item.getMrtl());
            mrtlTxtMap.put(item.getMrtl(), item.getMrtlTxt());
        });
        marketDataList.forEach(item -> {
            mrtlSet.add(item.getMrtl());
            mrtlTxtMap.put(item.getMrtl(), item.getMrtlTxt());
        });
        List<String> matnrList = new ArrayList<>(mrtlSet);
//        //判断物料品牌和中类是否都一致
//        List<MdmSapMaterialHead> matHeadList = BatchFormUtils.getMatHeadList(matnrList);
//        if(CollUtil.isNotEmpty(matHeadList)){
//            // 使用并行流处理
//            Set<String> combinedSet = matHeadList.parallelStream()  // 关键变化：使用并行流
//                    .map(head -> {
//                        String xilei = head.getXilei() != null ? head.getXilei() : "";
//                        String pinpa = head.getPinpa() != null ? head.getPinpa() : "";
//                        return xilei + "|" + pinpa;  // 使用分隔符连接字段
//                    })
//                    .collect(Collectors.toSet());  // 收集到Set自动去重
//
//            if (combinedSet.size() > 1) {
//                // 构建错误信息（这里使用顺序流即可）
//                String errorDetails = combinedSet.stream()
//                        .map(s -> {
//                            String[] parts = s.split("\\|", 2);  // 分割成两部分
//                            return "品牌: " + (parts.length > 1 ? parts[1] : "") + ", 中类: " + parts[0];
//                        })
//                        .collect(Collectors.joining("; "));
//
//                msgList.add("物料品牌和中类组合不一致！存在 " + combinedSet.size() +
//                        " 种组合: " + errorDetails);
//                return false;
//            }
//        }

        // 保存物料映射，系数都默认为1
        List<MrtlMapVo> mrtlMapVoData = new ArrayList<>();
        matnrList.forEach(mrtl -> {
            MrtlMapVo mrtlMapSaveVo = new MrtlMapVo();
            mrtlMapSaveVo.setVkorg(acrcFormBatchHead.getSalesOrg());
            mrtlMapSaveVo.setBu(acrcFormBatchHead.getBu());
            mrtlMapSaveVo.setKunnr(acrcFormBatchHead.getCust());
            mrtlMapSaveVo.setMrtl(mrtl);
            mrtlMapSaveVo.setCoefficient(BigDecimal.ONE);
            mrtlMapVoData.add(mrtlMapSaveVo);
        });
        // 转换保存数据
        List<DiffCfgMrtlMap> mrtlMapData = mrtlMapService.handleMrtlMapData(mrtlMapVoData);
        // 查询物料主数据，获取物料小小类
        List<MdmSapMaterialHead> materialData = acrcMdmService.getMdmSapMaterialHeadByList(mrtlMapData.stream().map(DiffCfgMrtlMap::getMrtl).distinct().toList());
        if (CollUtil.isNotEmpty(materialData)) {
            materialData.forEach(item -> materialMap.put(item.getMatnr(), item));
        }
        // 补充：物料描述，物料小小类，物料中类，品牌
        mrtlMapData.forEach(item -> {
            String mrtl = item.getMrtl();
            item.setMrtlTxt(mrtlTxtMap.get(mrtl));
            MdmSapMaterialHead mdmSapMaterialHead = materialMap.get(mrtl);
            if (mdmSapMaterialHead != null) {
                item.setXxlei2(mdmSapMaterialHead.getXxlei2());
                item.setXxtxt2(mdmSapMaterialHead.getXxtxt2());
                item.setBrand(mdmSapMaterialHead.getPinpa());
                item.setMidClss(mdmSapMaterialHead.getXilei());
            }
            //状态标记：0-生效；1-标记删除；
            item.setStatusFlag(0);
            if (null == item.getId()) {
                item.setBusinessId(businessId);
            }
        });
        // 保存物料映射
        if (mrtlMapService.saveOrUpdateBatch(mrtlMapData)) {
            msgList.add("保存物料匹配映射关系成功");
//            msgList.add("若需针对当前批次执行该物料映射的匹配，请点击【刷新匹配】按钮");
            // 记录日志
            String msg = String.format("物料匹配映射：%s", mrtlMapData.stream().map(DiffCfgMrtlMap::getMrtl).collect(Collectors.joining(",")));
            saveAcctLog(headService.searchHeadByBusinessId(businessId), "物料映射", AcrcConstant.MSG_TYPE_INFO, msg);
            return true;
        } else {
            msgList.add("保存物料匹配映射关系失败");
            return false;
        }
    }

    /**
     * @Description 客户数据错误-重出结算单
     * @param batchNo 批次号
     * @param outputDto 返回数据
     * @Author xinpu
     * @Date 2024-05-05 0:21
     */
    private void handleMatchReason13(String businessId, String batchNo, MatchDataResultDto outputDto) {
        /*
        一、业务逻辑变更：USER STORY 139025 TASK 139420 2024-11-11
            1、整单重出结算，整个批次的我司数据从对账批次移除，卖场数据全部：标记删除；
            2、当人工选择：重出结算时，是否整单重出结算更新：1，并推送OA；
         */
        // 整单重出结算，整个批次的我司数据从对账批次移除，卖场数据全部：标记删除
        acrcBatchFormService.resettlementByBatchNo(batchNo);
        // 当人工选择：重出结算时，是否整单重出结算更新：1，并推送OA
        diffBatchHeadService.update(new LambdaUpdateWrapper<DiffFormBatchHead>()
                .set(DiffFormBatchHead::isResettlementFlag, true)
                .eq(DiffFormBatchHead::getBusinessId, businessId));
        // 更新流程公共表头
        processService.updateDraft(headService.searchHeadByBusinessId(businessId), ProcessConstants.Status.IN_PROCESS.getState());
        outputDto.setErrorCode(MatchConstant.MATCH_ERROR_CODE_OK);
        outputDto.setErrorMsg("客户数据错误-重出结算单，处理成功");
    }

    /**
     * @Description 客户数据错误-修改此行结算明细
     * @param marketDataList 卖场数据
     * @param sapDataList 我方数据
     * @param outputDto 返回数据
     * @Author xinpu
     * @Date 2024-05-05 0:20
     */
    private void handleMatchReason12(List<AcrcFormMarketData> marketDataList, List<AcrcFormSapData> sapDataList, MatchDataResultDto outputDto) {
        String batchNo = marketDataList.getFirst().getBatchNo();
        String username = SecurityUtils.getUsername();
        Date nowDate = DateUtils.getNowDate();
        Date pageLoadingTime = MatchUtil.getPageLoadingTime(batchNo);
        if (CollUtil.isNotEmpty(marketDataList)) {
            // 查询当前最大分组号
            Integer maxGroupNo = getNewGroupNo(batchNo);
            // 数据转换，对账状态=C，标记删除标识=0
            List<AcrcFormMarketDataDele> marketDataDeleList = new ArrayList<>();
            for (AcrcFormMarketData item : marketDataList) {
                AcrcFormMarketDataDele tempData = new AcrcFormMarketDataDele();
                BeanUtils.copyProperties(item, tempData);
                // 赋值新分组号
                tempData.setGroupNo(maxGroupNo++);
                tempData.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_CANCEL);
                tempData.setMtchReason(MatchConstant.MATCHING_REASON_12);
                tempData.setMtchReasonTxt(MatchConstant.DESC_MATCHING_REASON_12);
                tempData.setMtchMode(AcrcConstant.MATCH_TYPE_HAND);
                tempData.setIsDelete(0);
                tempData.setUpdateBy(username);
                tempData.setUpdateTime(nowDate);
                tempData.setPageLoadingTime(pageLoadingTime);
                marketDataDeleList.add(tempData);
            }
            // 保存删除数据
            marketDataDeleService.saveBatch(marketDataDeleList, 1000);
            // 删除卖场对账数据，不能使用acrcBatchFormService的封装方法，否则会取消卖场对账主数据的已对账标识
            marketDataService.removeByIds(marketDataList);
        }
        // 若已经匹配到部分数据，则先取消匹配，仅卖场数据进入已取消页签，状态为已取消，
        // 我司数据保留在未匹配页签，待数据被更新后（通过客户数据唯一标识替换），标记删除
        // 仅改状态-已取消，标记删除对账平台收到更新数据后再标记
        if (CollUtil.isNotEmpty(sapDataList)) {
            // 删除我方对账数据
            AcrcBatchForm acrcBatchForm = new AcrcBatchForm();
            acrcBatchForm.setBatchNo(batchNo);
            acrcBatchForm.setSapList(sapDataList);
            try {
                acrcBatchFormService.deleteBatchForm(acrcBatchForm);
            } catch (Exception e) {
                throw new ServiceException("客户数据错误-修改此行结算明细，删除我司匹配数据失败");
            }
        }
        outputDto.setErrorCode(MatchConstant.MATCH_ERROR_CODE_OK);
        outputDto.setErrorMsg("客户数据错误-修改此行结算明细处理成功");
    }

    /**
     * @Description 客户数据错误-删除此行结算明细（本次不结算）
     * @param marketDataList 卖场数据
     * @param sapDataList 我方数据
     * @param outputDto 返回数据
     * @Author xinpu
     * @Date 2024-05-05 0:18
     */
    private void handleMatchReason11(List<AcrcFormMarketData> marketDataList, List<AcrcFormSapData> sapDataList, MatchDataResultDto outputDto) {
        String batchNo = marketDataList.getFirst().getBatchNo();
        String username = SecurityUtils.getUsername();
        Date nowDate = DateUtils.getNowDate();
        if (CollUtil.isNotEmpty(marketDataList)) {
            Date pageLoadingTime = MatchUtil.getPageLoadingTime(batchNo);
            // 数据转换，卖场数据状态改为：D并标记删除
            List<AcrcFormMarketDataDele> marketDataDeleList = new ArrayList<>();
            // 查询当前最大分组号
            Integer maxGroupNo = getNewGroupNo(batchNo);
            for (AcrcFormMarketData item : marketDataList) {
                AcrcFormMarketDataDele tempData = new AcrcFormMarketDataDele();
                BeanUtils.copyProperties(item, tempData);
                // 赋值新分组号
                tempData.setGroupNo(maxGroupNo++);
                tempData.setMtchReason(MatchConstant.MATCHING_REASON_11);
                tempData.setMtchReasonTxt(MatchConstant.DESC_MATCHING_REASON_11);
                tempData.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_DELETED);
                tempData.setMtchMode(AcrcConstant.MATCH_TYPE_HAND);
                tempData.setIsDelete(1);
                tempData.setUpdateBy(username);
                tempData.setUpdateTime(nowDate);
                tempData.setPageLoadingTime(pageLoadingTime);
                marketDataDeleList.add(tempData);
            }
            // 保存删除数据
            marketDataDeleService.saveBatch(marketDataDeleList, 1000);
            // 删除卖场对账数据，不能使用acrcBatchFormService的封装方法，否则会取消卖场对账主数据的已对账标识
            marketDataService.removeByIds(marketDataList);
        }
        // 若已经匹配到部分数据，则先取消匹配，仅卖场数据进入已取消页签，状态为标记删除，我司数据保留在未匹配页签
        if (CollUtil.isNotEmpty(sapDataList)) {
            // 删除我方对账数据
            AcrcBatchForm acrcBatchForm = new AcrcBatchForm();
            acrcBatchForm.setBatchNo(batchNo);
            acrcBatchForm.setSapList(sapDataList);
            try {
                acrcBatchFormService.deleteBatchForm(acrcBatchForm);
            } catch (Exception e) {
                throw new ServiceException("客户数据错误-修改此行结算明细，删除我司匹配数据失败");
            }
        }
        outputDto.setErrorCode(MatchConstant.MATCH_ERROR_CODE_OK);
        outputDto.setErrorMsg("客户数据错误-删除此行结算明细（本次不结算）处理成功");
    }

    /**
     * @MethodName: handleMatchReason15
     * @Description: 客户数据部分结算
     * @Author: yangmingrui
     * @Date: 2025/6/6 16:28
     * @param: marketDataList
     * @param: sapDataList
     * @param: outputDto
     * @param: handleOptions
     */
    private void handleMatchReason15(List<AcrcFormMarketData> marketDataList, List<AcrcFormSapData> sapDataList,
                                     MatchDataResultDto outputDto, List<String> handleOptions,
                                     AcrcFormBatchHead acrcFormBatchHead) {
        /*
         * 5、客户数据部分结算处理逻辑
         * 5.1、择该原因时，按对账规则匹配，先进行校验；
         * 判断勾选的数据规则是否一样；如果勾选了差异原因1~8，则去掉对应的对账规则关键字在比较规则；
         * 5.11、若校验通过，判断“已选择客户结算数量合计>0&差异数量合计<0/已选择客户结算数量合计<0&差异数量合计>0”，
         *       符合 则弹出场景5弹框2；不符合，则报错：不符合客户数据部分结算的场景
         * 5.12、若校验不通过，弹框内显示处理消息：按XXX的对账规则，序号X、X匹配不通过，数据保持勾选（可能需要针对勾选的数据进行检查）
         */
//        String acctRule = acrcFormBatchHead.getBalanceAccountRule();
        // 匹配原因清单中，是否含有：扩展物料映射
        boolean beMatchMrtl = handleOptions.contains(MatchConstant.MATCHING_REASON_03);
//        // 根据新对账规则生成新匹配key，扩展物料映射时，新规则忽略物料编码字段
//        String newRule = handleNewRuleByMatchReason(acctRule, handleOptions, beMatchMrtl);
//        // 重新获取物料映射
//        List<DiffCfgMrtlMap> mrtlMap = mrtlMapService.searchMrtlMap(
//                acrcFormBatchHead.getSalesOrg(), acrcFormBatchHead.getBu(), acrcFormBatchHead.getCust());
//        // 按新规则生成匹配key
//        Set<String> matchKeySet = MatchUtil.generateSapMatchkey(sapDataList, newRule, mrtlMap);
//        matchKeySet.addAll(MatchUtil.generateMarketMatchkey(marketDataList, newRule, mrtlMap));
//        // 判断key是否只有一个值，多值时匹配不通过
//        if (matchKeySet.size() > 1) {
//            String msg = MessageFormat.format("按{0}的对账规则，匹配不通过", MatchUtil.convertRuleDesc(newRule));
//            outputDto.setErrorMsg(msg);
//        }else{
        //判断“已选择客户结算数量合计>0&差异数量合计<0/已选择客户结算数量合计<0&差异数量合计>0”
        String balanceCompareNumberType = acrcFormBatchHead.getBalanceCompareNumberType();
        boolean mtchByOrigin = outputDto.isMtchByOrigin();
        // 合计卖场数量
        BigDecimal sumMarketAmt = mtchByOrigin ? marketDataList.stream()
                .map(item -> NumberUtil.nullToZero(item.getAmtInbox()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                : marketDataList.stream()
                .map(item -> NumberUtil.nullToZero(MatchUtil.getMarketBatchAmt(balanceCompareNumberType, item)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        // 合计我方数量
        BigDecimal diffAmt;
        if (CollUtil.isNotEmpty(sapDataList)) {
            BigDecimal sumSapAmt = mtchByOrigin ? sapDataList.stream()
                    .map(item -> NumberUtil.nullToZero(item.getSalesAmt()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    : sapDataList.stream()
                    .map(item -> NumberUtil.nullToZero(MatchUtil.getSapBatchAmt(balanceCompareNumberType, item)))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            // 差异数量=卖场对账数量-我方对账数量。
            diffAmt = sumMarketAmt.subtract(sumSapAmt);
        } else {
            // 我司单边数据时，差异数量=卖场对账数量合计
            diffAmt = sumMarketAmt;
        }
        // 回写返回结果中的：客户结算数量合计和差异数量合计
        outputDto.setSumMarketAmt(sumMarketAmt);
        // #7000 数量容差判断：只有双边数据才进行容差判断，单边数据不做容差处理
        boolean isBilateral = CollUtil.isNotEmpty(sapDataList);
        boolean toleranceEnabled15 = isBilateral
                && acrcFormBatchHead.getQuantityTolerance() == 1
                && diffAmt.signum() != 0;
        boolean isWithinTolerance15 = false;
        // 命中容差时用于更新 usedQt（usedQt += diffAmt）
        BigDecimal nextUsed15 = NumberUtil.nullToZero(acrcFormBatchHead.getUsedQt());
        if (toleranceEnabled15) {
            BigDecimal quantityToleranceL = NumberUtil.nullToZero(acrcFormBatchHead.getQuantityToleranceL());
            BigDecimal quantityToleranceH = NumberUtil.nullToZero(acrcFormBatchHead.getQuantityToleranceH());
            // 按分组判断：直接用本次差异数量判断是否在 [L, H] 区间内，不叠加已用容差
            isWithinTolerance15 = diffAmt.compareTo(quantityToleranceL) >= 0
                    && diffAmt.compareTo(quantityToleranceH) <= 0;
            // 命中容差时记录累计已用容差（usedQt += diffAmt）
            if (isWithinTolerance15) {
                nextUsed15 = nextUsed15.add(diffAmt);
            }
        }
        // 命中容差时，差异已被容差吸收，对前端返回0
        outputDto.setSumDiffAmt(isWithinTolerance15 ? BigDecimal.ZERO : diffAmt);
        BigDecimal result = NumberUtil.mul(diffAmt, sumMarketAmt);
        if (result.compareTo(BigDecimal.ZERO) < 0) {
            //校验通过
            outputDto.setErrorCode(MatchConstant.MATCH_ERROR_CODE_OK);
            outputDto.setNewGroupNo(marketDataList.getFirst().getGroupNo());
            outputDto.setErrorMsg("触发直接盘盈亏或拆分");
        } else {
            if (0 == BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(diffAmt))) {
                //如果差异数量是0，则直接转到量差的已匹配
                // 匹配通过才保存物料映射，2025-6-22 16:00:55-ymr
                List<String> msgList = new ArrayList<>();
                if (beMatchMrtl && !saveMrtlMap(outputDto.getBusinessId(), acrcFormBatchHead, sapDataList, marketDataList, msgList)) {
                    // 处理消息清单
                    outputDto.setErrorMsg(String.join(MessageConstant.MSG_SPLITTER, msgList));
                } else {
                    changeToQuanMtch(mtchByOrigin, marketDataList, sapDataList);
                    outputDto.setErrorCode(MatchConstant.MATCH_ERROR_CODE_OK);
                    outputDto.setNewGroupNo(marketDataList.getFirst().getGroupNo());
                    outputDto.setErrorMsg("匹配通过，处理成功");
                }
            } else {
                // #7000 差异不为0，判断是否命中容差（必须是双边数据）
                if (isWithinTolerance15) {
                    // 命中容差：更新已用容差，记录容差値，匹配通过
                    acrcFormBatchHead.setUsedQt(nextUsed15);
                    List<String> msgList = new ArrayList<>();
                    if (beMatchMrtl && !saveMrtlMap(outputDto.getBusinessId(), acrcFormBatchHead, sapDataList, marketDataList, msgList)) {
                        outputDto.setErrorMsg(String.join(MessageConstant.MSG_SPLITTER, msgList));
                    } else {
                        final BigDecimal toleranceVal = diffAmt;
                        marketDataList.forEach(item -> item.setQuantityTolerance(toleranceVal));
                        sapDataList.forEach(item -> item.setQuantityTolerance(toleranceVal));
                        changeToQuanMtch(mtchByOrigin, marketDataList, sapDataList, acrcFormBatchHead);
                        outputDto.setErrorCode(MatchConstant.MATCH_ERROR_CODE_OK);
                        outputDto.setNewGroupNo(marketDataList.getFirst().getGroupNo());
                        outputDto.setErrorMsg("匹配通过，处理成功");
                    }
                } else {
                    outputDto.setErrorMsg("不符合客户数据部分结算的场景");
                }
            }
        }
//        }
    }

    /**
     * @MethodName: checkNewRuleValid
     * @Description: 校验新的匹配消息
     * @Author: yangmingrui
     * @Date: 2025/9/9 16:46
     * @param: marketDataList
     * @param: sapDataList
     * @param: outputDto
     * @param: handleOptions
     * @param: acrcFormBatchHead
     * @return: java.lang.String
     */
    private String checkNewRuleValid(List<AcrcFormMarketData> marketDataList, List<AcrcFormSapData> sapDataList,
                                     List<String> handleOptions, AcrcFormBatchHead acrcFormBatchHead) {
        String acctRule = acrcFormBatchHead.getBalanceAccountRule();
        // 匹配原因清单中，是否含有：扩展物料映射
        boolean beMatchMrtl = handleOptions.contains(MatchConstant.MATCHING_REASON_03);
        // 根据新对账规则生成新匹配key，扩展物料映射时，新规则忽略物料编码字段
        String newRule = handleNewRuleByMatchReason(acctRule, handleOptions, beMatchMrtl);
        // #8383 #8570无法匹配流程处理差异时生成新匹配key时，增加#5113 按采购订单号、验收单号、提单号对账逻辑优化功能
        // 对账规则是否含采购订单
        boolean isPo = newRule.contains(AcrcConstant.RULE_PO_NO);
        // 对账规则是否含验收单
        boolean isMr = newRule.contains(AcrcConstant.RULE_MR_NO);
        // 重新获取物料映射
        List<DiffCfgMrtlMap> mrtlMap = mrtlMapService.searchMrtlMap(
                acrcFormBatchHead.getSalesOrg(), acrcFormBatchHead.getBu(), acrcFormBatchHead.getCust());
        // 按新规则生成匹配key
        log.info("checkNewRuleValid,对账批次号{}", acrcFormBatchHead.getBatchNo());
        Set<String> matchKeySet = MatchUtil.generateSapMatchkey(sapDataList, newRule, mrtlMap);
        // 判断key是否只有一个值，多值时匹配不通过
        if (matchKeySet.size() > 1) {
            return MessageFormat.format("按{0}的对账规则，我司数据匹配不通过", MatchUtil.convertRuleDesc(newRule));
        }
        // #8383 #8570无法匹配流程处理差异时生成新匹配key时，增加#5113 按采购订单号、验收单号、提单号对账逻辑优化功能
        // 我方对账数据采购订单号
        String sapPoNo = null;
        // 我方对账数据验收单号
        String sapMrNo = null;
        if (CollUtil.isNotEmpty(sapDataList) && CollUtil.isNotEmpty(marketDataList) && (isPo || isMr)) {
            // 先判断我司数据的采购订单或验收单是否一致，不一致直接报错：按{0}的对账规则，匹配不通过，一致时再判断是否包含卖场数据的采购订单好或验收单号
            // 取第一行的我司数据
            AcrcFormSapData sapFirstItem = sapDataList.getFirst();
            // 我方对账数据采购订单号
            sapPoNo = StringUtils.isEmpty(sapFirstItem.getNewPoNo())?sapFirstItem.getPoNo():sapFirstItem.getNewPoNo();
            // 我方对账数据验收单号
            sapMrNo = sapFirstItem.getMrNo();
            final String checkSapPoNo = sapPoNo;
            final String checkSapMrNo = sapMrNo;
            if (isPo && !marketDataList.stream().allMatch(item -> checkSapPoNo.contains(item.getPoNo()))) {
                return MessageFormat.format("按{0}的对账规则，采购订单号匹配不通过", MatchUtil.convertRuleDesc(newRule));
            }
            if (isMr && !marketDataList.stream().allMatch(item -> checkSapMrNo.contains(item.getMrNo()))) {
                return MessageFormat.format("按{0}的对账规则，验收单号匹配不通过", MatchUtil.convertRuleDesc(newRule));
            }
        }
        matchKeySet.addAll(MatchUtil.generateMarketMatchkey(marketDataList, newRule, mrtlMap, sapPoNo, sapMrNo));
        // 判断key是否只有一个值，多值时匹配不通过
        if (matchKeySet.size() > 1) {
            return MessageFormat.format("按{0}的对账规则，匹配不通过", MatchUtil.convertRuleDesc(newRule));
        }
        return StringUtils.EMPTY;
    }

    /**
     * @MethodName: changeToQuanMtch
     * @Description: 转为量差已匹配数据
     * @Author: yangmingrui
     * @Date: 2025/6/10 13:57
     * @param: marketDataList
     * @param: sapDataList
     * @param: outputDto
     * @param: acrcFormBatchHead
     */
    private void changeToQuanMtch(boolean mtchByOrigin, List<AcrcFormMarketData> marketDataList, List<AcrcFormSapData> sapDataList) {
        marketDataList.forEach(item -> {
            if (mtchByOrigin) {
                item.setAcctNum(item.getAmtInbox());
            }
            item.setDiffMinAmt(BigDecimal.ZERO);
            item.setDiffAmt(BigDecimal.ZERO);
            // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
            item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
        });
        sapDataList.forEach(item -> {
            if (mtchByOrigin) {
                item.setAcctNum(item.getSalesAmt());
            }
            item.setDiffMinAmt(BigDecimal.ZERO);
            item.setDiffAmt(BigDecimal.ZERO);
            // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
            item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
        });
        // 保存数据
        updateMatchData(mtchByOrigin, sapDataList, marketDataList, null);
    }

    /**
     * 转为量差已匹配数据（容差场景，需要持久化 batchHead 已用容差）
     */
    private void changeToQuanMtch(boolean mtchByOrigin, List<AcrcFormMarketData> marketDataList,
                                   List<AcrcFormSapData> sapDataList, AcrcFormBatchHead batchHead) {
        marketDataList.forEach(item -> {
            if (mtchByOrigin) {
                item.setAcctNum(item.getAmtInbox());
            }
            item.setDiffMinAmt(BigDecimal.ZERO);
            item.setDiffAmt(BigDecimal.ZERO);
            item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
        });
        sapDataList.forEach(item -> {
            if (mtchByOrigin) {
                item.setAcctNum(item.getSalesAmt());
            }
            item.setDiffMinAmt(BigDecimal.ZERO);
            item.setDiffAmt(BigDecimal.ZERO);
            item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
        });
        // 保存数据，并持久化 batchHead（含已用容差 usedQt）
        updateMatchData(mtchByOrigin, sapDataList, marketDataList, batchHead);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R subsequentHandle(String businessId, SubsequentHandleVo data) {
        // 判断1：待处理数据的groupNo清单
        List<Integer> inputGroupNoList = data.getGroupNoList();
        List<Integer> groupNoList = null;
        if (CollUtil.isNotEmpty(inputGroupNoList)) {
            // groupNo清单去除null
            groupNoList = inputGroupNoList.stream().filter(Objects::nonNull).toList();
        }
        // 分组号清单为空，报错
        if (CollUtil.isEmpty(groupNoList)) {
            return R.fail("处理未匹配数据时，不能处理我司单边数据");
        }
        // 处理类型
        String handleType = data.getHandleType();
        // 拆分的提单号
        String bolNo = data.getBolNo();
        // 判断2：拆分时必须选择：拆分提单号
        if (StringUtils.equals(MatchConstant.HANDLE_TYPE_SPLIT, handleType) && StringUtils.isEmpty(bolNo)) {
            return R.fail("拆分时，参考提单号不能为空");
        }

        // 查询对账批次表头，获取对账规则和对账数量比较类型
        AcrcFormBatchHead acrcFormBatchHead = searchBatchHead(businessId);
        // 对账批次号
        String batchNo = acrcFormBatchHead.getBatchNo();
        // 根据分组号查询卖场对账数据
        List<AcrcFormMarketData> marketDataList = getMarketDataByGroupNo(batchNo, groupNoList);
        // 根据分组号查询我方对账数据
        List<AcrcFormSapData> sapDataList = getSapDataByGroupNo(batchNo, groupNoList);
        // 过滤我方单边数据：待处理数据中分组号为空的为我司单边数据
        List<DiffFormMatchDisDto> unilateralSapData = data.getSapData().stream()
                .filter(sapData -> sapData.getGroupNo() == null).toList();
        // 加入我司单边数据
        if (CollUtil.isNotEmpty(unilateralSapData)) {
            // DiffFormMatchDisDto类中加入所有sap数据，否则会造成数据丢失
            for (DiffFormMatchDisDto item : unilateralSapData) {
                AcrcFormSapData newSapItem = new AcrcFormSapData();
                BeanUtils.copyProperties(item, newSapItem);
                newSapItem.setDelvoRemark(item.getComments());
                newSapItem.setShippingAddr(item.getShippingAddr());
                sapDataList.add(newSapItem);
            }
        }

        // 判断3：必须有卖场数据和我司数据
        if (CollUtil.isEmpty(sapDataList) || CollUtil.isEmpty(marketDataList)) {
            return R.fail("客户数据错误，我方数据和客户数据都不能为空");
        }
        // #10073 为了后边对账数量的转换，卖场和我司对账数据先赋值第一个分组号
        Integer firstGroupNo = groupNoList.getFirst();
        marketDataList.forEach(item -> item.setGroupNo(firstGroupNo));
        sapDataList.forEach(item -> item.setGroupNo(firstGroupNo));
        
        // 对账比较数量类型
        String balanceCompareNumberType = acrcFormBatchHead.getBalanceCompareNumberType();

        boolean mtchByOrigin = isSameBolUnit(sapDataList)
                && StringUtils.equals(AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT, balanceCompareNumberType);
        acrcFormBatchHead.setMtchByOrigin(mtchByOrigin);
        //如果是提单单位对账，先做对账数据处理 2025-6-18 16:18:04-ymr
        if (!mtchByOrigin) {
            batchBizLogicService.handleAcctDataByBolUnit(
                    false, true, acrcFormBatchHead, sapDataList, marketDataList);
            //处理后仍然需要校验，是否有物料没有物料映射逻辑
            String noMappingMrtlStr = MatchUtil.hasNoMrtlMapping(balanceCompareNumberType, marketDataList);
            if (StringUtils.isNotEmpty(noMappingMrtlStr)) {
                return R.fail(MessageFormat.format("物料号{0}没有物料单位转换系数，请补充物料主数据相关信息后刷新匹配", noMappingMrtlStr));
            }
        }

        // 判断：匹配原因清单
        List<String> handleOptions = data.getHandleOptions();
        // 匹配原因编码转字符串
        String mtchReason = String.join(AcrcConstant.BALANCE_RULE_DELIMITER, handleOptions);
        String handleRemark = data.getRemark();
        // 循环赋值：匹配原因和备注
        setMtchReasonAndRemark(marketDataList, sapDataList, mtchReason, handleRemark);
        // 合计我方数量
        BigDecimal sumSapAmt = mtchByOrigin ? sapDataList.stream()
                .map(item -> NumberUtil.nullToZero(item.getSalesAmt()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                : sapDataList.stream()
                .map(item -> NumberUtil.nullToZero(MatchUtil.getSapBatchAmt(balanceCompareNumberType, item)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        // 合计卖场数量
        BigDecimal sumMarketAmt = mtchByOrigin ? marketDataList.stream()
                .map(item -> NumberUtil.nullToZero(item.getAmtInbox()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                : marketDataList.stream()
                .map(item -> NumberUtil.nullToZero(MatchUtil.getMarketBatchAmt(balanceCompareNumberType, item)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        // 计算差异数量：合计卖场数量-合计我方数量
        BigDecimal diffAmt = sumMarketAmt.subtract(sumSapAmt);

        // 判断4：差异数量不能为0
        if (diffAmt.signum() == 0) {
            return R.fail("差异数量为0，不需要做拆分或盘盈亏");
        }

        // 判断：提单号是否符合拆分条件
        // 拆分提单号排序后的首行数据
        AcrcFormSapData splitSapItem = null;
        if (StringUtils.equals(MatchConstant.HANDLE_TYPE_SPLIT, handleType)) {
            // 判断5：拆分时，是否有勾选的提单号我司数据
            // 过滤提单号的数据清单,排除调整单的
            List<AcrcFormSapData> handleSapBolNoData = new ArrayList<>(sapDataList.stream()
                    .filter(sapData -> StringUtils.equals(sapData.getBolNo(), bolNo)
                            && !StringUtils.equals(AcrcConstant.DATA_TYPE_FLAG_TZ, sapData.getDataTypeFlag())
                            && !StringUtils.equals(AcrcConstant.DATA_TYPE_FLAG_OD, sapData.getDataTypeFlag())).toList());
            if (CollUtil.isEmpty(handleSapBolNoData)) {
                return R.fail(MessageFormat.format("待处理的我司数据中，未找到提单号：{0}", bolNo));
            }
            // 判断6：已勾选的我方对账数量合计的绝对值大于客户对账数量合计的绝对值，则可以选择拆分处理
            if (sumSapAmt.abs().compareTo(sumMarketAmt.abs()) < 1) {
                return R.fail(MessageFormat.format("已勾选的我方对账数量合计的绝对值{0}小于等于客户对账数量合计的绝对值{1}，不允许拆分", sumSapAmt.abs(), sumMarketAmt.abs()));
            }
            // 判断7：非选提单号的我司对账数量合计绝对值，不能大于等于卖场对账数量合计的绝对值
            // 合计非选提单号的我方数量
            BigDecimal sumSapOtherBolNoAmt = mtchByOrigin ? sapDataList.stream()
                    .map(item -> StringUtils.equals(item.getBolNo(), bolNo) ? BigDecimal.ZERO : NumberUtil.nullToZero(item.getSalesAmt()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add).abs()
                    : sapDataList.stream()
                    .map(item -> StringUtils.equals(item.getBolNo(), bolNo) ? BigDecimal.ZERO : NumberUtil.nullToZero(MatchUtil.getSapBatchAmt(balanceCompareNumberType, item)))
                    .reduce(BigDecimal.ZERO, BigDecimal::add).abs();
            if (sumSapOtherBolNoAmt.abs().compareTo(sumMarketAmt.abs()) > 0) {
                return R.fail(MessageFormat.format("不拆分提单的对账数量的绝对值{0}仍大于客户对账数量绝对值{1}，不允许拆分", sumSapOtherBolNoAmt.abs(), sumMarketAmt.abs()));
            }
            // 判断8：判断拆分提单号的行项目数据，按对账数量的绝对值从小到大排序，若最小数量绝对值小于等于差异数量绝对值
            handleSapBolNoData.sort(Comparator.comparing(o -> mtchByOrigin ? NumberUtil.nullToZero(o.getSalesAmt()).abs() : NumberUtil.nullToZero(MatchUtil.getSapBatchAmt(balanceCompareNumberType, o)).abs()));
            // 提单号排序后的首行数据
            splitSapItem = handleSapBolNoData.getFirst();
            // 提单号排序后的首行数据的对账数量
            BigDecimal sapBatchAmt = mtchByOrigin ? NumberUtil.nullToZero(splitSapItem.getSalesAmt())
                    : MatchUtil.getSapBatchAmt(balanceCompareNumberType, splitSapItem);
            if (sapBatchAmt.abs().compareTo(diffAmt.abs()) < 1) {
                return R.fail("待拆分提单存在无需匹配的行项目");
            }
            // 拆出的数量（剩余和用于对账的）必须与我方被拆项正负相同
            // 拆分数量=差异数量合计×（-1）
            BigDecimal splitAmt = diffAmt.negate();
            // 剩余数量
            BigDecimal currAmt = sapBatchAmt.subtract(splitAmt);
            // 判断3个数量的正负数是否一样
            if (currAmt.signum() != sapBatchAmt.signum()
                    || splitAmt.signum() != sapBatchAmt.signum()) {
                return R.fail("拆分时，拆出的数量（剩余和用于对账的）必须与我方被拆项正负相同");
            }
        }

        // 是否新对账规则
        boolean beNewRule = isBeNewRule(handleOptions);
        boolean beMatchMrtl = handleOptions.contains(MatchConstant.MATCHING_REASON_03);
        // 处理并保存数据，返还最终处理的分组编码
        int newGroupNo;
        if (beNewRule) {
            // 处理对账规则排除相关字段情况：匹配编码：mr01到mr08需要一起处理，都是忽略某个对账字段，生成新对账规则进行匹配
            newGroupNo = handleSubMatchReasonNewRule(handleOptions, acrcFormBatchHead, sapDataList, marketDataList);
        } else {
            // 其他场景：9：不改结算单，对方为准
            newGroupNo = handleSubMatchReasonNoChangeDoc(marketDataList, sapDataList, acrcFormBatchHead);
        }
        // #7633 发起盘盈亏报错，原因我司数据的id为空 xinpu20260115
        // 由于保存数据使用的自定义方法，如果我司数据都为我司单边数据，入库成功后id不会自动赋值，所以在此需要重新查询我司数据
        sapDataList = getSapDataByGroupNo(batchNo, groupNoList);
        // 继续盘盈亏和拆分
        if (StringUtils.equals(MatchConstant.HANDLE_TYPE_SPLIT, handleType)) {
            if (splitSapItem == null) {
                return R.fail("待拆分提单数据不存在");
            }
            // 不知道什么原因，生产机不能返回新增数据的id，测试机不会有此情况，处理方案：如果id为空，根据：对账批次号，分组号，系统发票号，发票行项目号查询
            List<AcrcFormSapData> reSearchList = sapDataService.list(new LambdaQueryWrapper<AcrcFormSapData>()
                    .select(AcrcFormSapData::getId)
                    .eq(AcrcFormSapData::getBatchNo, batchNo)
                    .eq(AcrcFormSapData::getGroupNo, newGroupNo)
                    .eq(AcrcFormSapData::getSysInvoice, splitSapItem.getSysInvoice())
                    .eq(AcrcFormSapData::getInvoiceItem, splitSapItem.getInvoiceItem()));
            if (CollUtil.isEmpty(reSearchList)) {
                throw new ServiceException(MessageFormat.format("待拆分数据分组号：{0}，系统发票号：{1}，发票行项目号：{2}在对账批次中我司数据中不存在，请刷新匹配更新匹配状态！",
                        newGroupNo, splitSapItem.getSysInvoice(), splitSapItem.getInvoiceItem()));
            }

            // 匹配通过才保存物料映射，2025-6-22 16:00:55-ymr
            List<String> msgList = new ArrayList<>();
            if (beMatchMrtl && !saveMrtlMap(businessId, acrcFormBatchHead, sapDataList, marketDataList, msgList)) {
                // 处理消息清单
                return R.fail(String.join(MessageConstant.MSG_SPLITTER, msgList));
            }

            // 重新id
            splitSapItem.setId(reSearchList.getFirst().getId());

            // 拆分数量=差异数量合计×（-1）
            BigDecimal splitAmt = diffAmt.negate();
            // 计算拆分数量时，先乘后除，避免不必要的小数运算
            // 提单号排序后的首行数据的对账数量
            BigDecimal sapBatchAmt = mtchByOrigin ? NumberUtil.nullToZero(splitSapItem.getSalesAmt())
                    : MatchUtil.getSapBatchAmt(balanceCompareNumberType, splitSapItem);
            // 本次拆分的5个数量：salesAmt-销售数量，boxNum-箱数，tonNum-吨数，minUnitNum-最小包装单位数量，bolUnitNum提单单位数量
            BigDecimal convertSapSalesAmt = MatchUtil.countSplitNum(splitAmt, sapBatchAmt, splitSapItem.getSalesAmt());
            BigDecimal convertSapBoxNum = MatchUtil.countSplitNum(splitAmt, sapBatchAmt, splitSapItem.getBoxNum());
            BigDecimal convertSapTonNum = MatchUtil.countSplitNum(splitAmt, sapBatchAmt, splitSapItem.getTonNum());
            BigDecimal convertSapMinUnitNum = MatchUtil.countSplitNum(splitAmt, sapBatchAmt, splitSapItem.getMinUnitNum());
            BigDecimal convertSapBolUnitNum = MatchUtil.countSplitNum(splitAmt, sapBatchAmt, splitSapItem.getBolUnitNum());
            BigDecimal convertSapPackUnitNum = MatchUtil.countSplitNum(splitAmt, sapBatchAmt, splitSapItem.getPackUnitNum());
            // 按对账数量比较类型，做减法，其他数量按比例计算
            switch (balanceCompareNumberType) {
                case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX:
                    convertSapMinUnitNum = splitAmt;
                    break;
                case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_TON:
                    convertSapTonNum = splitAmt;
                    break;
                case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_MIN_UNIT:
                    convertSapMinUnitNum = splitAmt;
                    break;
                case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT:
                    convertSapBolUnitNum = splitAmt;
                    break;
                case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_PACK_UNIT:
                    convertSapPackUnitNum = splitAmt;
                    break;
                default:
                    break;
            }
            // 本次拆分的4个金额：折前含税，折后含税，折前未税，折后未税
            BigDecimal convertSapPriceAftDisc = MatchUtil.countSplitAmount(splitAmt, sapBatchAmt, splitSapItem.getPriceAftDisc());
            BigDecimal convertSapPriceBefDisc = MatchUtil.countSplitAmount(splitAmt, sapBatchAmt, splitSapItem.getPriceBefDisc());
            BigDecimal convertSapPriceAftDiscExtax = MatchUtil.countSplitAmount(splitAmt, sapBatchAmt, splitSapItem.getPriceAftDiscExtax());
            BigDecimal convertSapPriceBefDiscExtax = MatchUtil.countSplitAmount(splitAmt, sapBatchAmt, splitSapItem.getPriceBefDiscExtax());
            BigDecimal convertDIscountAmt = MatchUtil.countSplitAmount(splitAmt, sapBatchAmt, splitSapItem.getDiscountAmount());
            //添加对账金额 2024-12-19 16:16:54-ymr
            BigDecimal convertAcctAmt = MatchUtil.countSplitAmount(splitAmt, sapBatchAmt, splitSapItem.getAcctAmt());
            // 计算数量
            BigDecimal useSapSalesAmt = NumberUtil.nullToZero(splitSapItem.getSalesAmt()).subtract(convertSapSalesAmt);
            BigDecimal useSapBoxNum = NumberUtil.nullToZero(splitSapItem.getBoxNum()).subtract(convertSapBoxNum);
            BigDecimal useSapTonNum = NumberUtil.nullToZero(splitSapItem.getTonNum()).subtract(convertSapTonNum);
            BigDecimal useSapMinUnitNum = NumberUtil.nullToZero(splitSapItem.getMinUnitNum()).subtract(convertSapMinUnitNum);
            BigDecimal useSapBolUnitNum = NumberUtil.nullToZero(splitSapItem.getBolUnitNum()).subtract(convertSapBolUnitNum);
            BigDecimal useSapPackUnitNum = NumberUtil.nullToZero(splitSapItem.getPackUnitNum()).subtract(convertSapPackUnitNum);
            // 更新拆分金额
            BigDecimal useSapPriceAftDisc = NumberUtil.nullToZero(splitSapItem.getPriceAftDisc()).subtract(convertSapPriceAftDisc);
            BigDecimal useSapPriceBefDisc = NumberUtil.nullToZero(splitSapItem.getPriceBefDisc()).subtract(convertSapPriceBefDisc);
            BigDecimal useSapPriceAftDiscExtax = NumberUtil.nullToZero(splitSapItem.getPriceAftDiscExtax()).subtract(convertSapPriceAftDiscExtax);
            BigDecimal useSapPriceBefDiscExtax = NumberUtil.nullToZero(splitSapItem.getPriceBefDiscExtax()).subtract(convertSapPriceBefDiscExtax);
            BigDecimal useDiscountAmt = NumberUtil.nullToZero(splitSapItem.getDiscountAmount()).subtract(convertDIscountAmt);
            //添加对账金额 2024-12-19 16:16:54-ymr
            BigDecimal useAcctAmt = NumberUtil.nullToZero(splitSapItem.getAcctAmt()).subtract(convertAcctAmt);
            // 本方法仅处理新增拆分记录和更新拆分记录，参考拆分记录的由acrcBatchFormService.saveOrUpdateBatchForm方法统一处理
            // 根据对账平台的id检查是否在拆分里已存在
            DiffFormSapdataSplit splitSapdata;
            List<DiffFormSapdataSplit> currSplitList = diffSapdataSplitService.list(new LambdaQueryWrapper<DiffFormSapdataSplit>()
                    .eq(DiffFormSapdataSplit::getBatchNo, batchNo)
                    .eq(DiffFormSapdataSplit::getRefId, splitSapItem.getId()));
            if (CollUtil.isNotEmpty(currSplitList)) {
                splitSapdata = currSplitList.getFirst();
                // 更新对账数量和金额
                // 赋值拆分数量和拆分金额
                splitSapdata.setSplitSalesAmt(useSapSalesAmt);
                splitSapdata.setSplitBoxNum(useSapBoxNum);
                splitSapdata.setSplitTonNum(useSapTonNum);
                splitSapdata.setSplitMinUnitNum(useSapMinUnitNum);
                splitSapdata.setSplitBolUnitNum(useSapBolUnitNum);
                splitSapdata.setSplitPackUnitNum(useSapPackUnitNum);
                splitSapdata.setSplitPriceAftDisc(useSapPriceAftDisc);
                splitSapdata.setSplitPriceBefDisc(useSapPriceBefDisc);
                splitSapdata.setSplitPriceAftDiscExtax(useSapPriceAftDiscExtax);
                splitSapdata.setSplitPriceBefDiscExtax(useSapPriceBefDiscExtax);
                splitSapdata.setDiffAmt(splitSapItem.getDiffAmt());
                splitSapdata.setDiffMinAmt(splitSapItem.getDiffMinAmt());
                //添加对账金额 2024-12-19 16:16:54-ymr
                splitSapdata.setAcctAmt(useAcctAmt);
                splitSapdata.setSplitDiscountAmount(useDiscountAmt);
                // 更新拆分数据
                diffSapdataSplitService.updateById(splitSapdata);
            } else {
                // 查询参考拆分数据是否存在
                List<DiffFormSapdataSplit> splitedList = diffSapdataSplitService.searchSplitDataBySysInvoice(splitSapItem.getSysInvoice(), splitSapItem.getInvoiceItem());
                if (CollUtil.isEmpty(splitedList)) {
                    // 不存在时，新增拆分记录
                    splitSapdata = new DiffFormSapdataSplit();
                    BeanUtils.copyProperties(splitSapItem, splitSapdata);
                    // 清空ID
                    splitSapdata.setId(null);
                    // 赋值对账批次拆分数据的id，移除拆分时用
                    splitSapdata.setRefId(splitSapItem.getId());
                    // 赋值拆分数量和拆分金额
                    splitSapdata.setSplitSalesAmt(useSapSalesAmt);
                    splitSapdata.setSplitBoxNum(useSapBoxNum);
                    splitSapdata.setSplitTonNum(useSapTonNum);
                    splitSapdata.setSplitMinUnitNum(useSapMinUnitNum);
                    splitSapdata.setSplitBolUnitNum(useSapBolUnitNum);
                    splitSapdata.setSplitPackUnitNum(useSapPackUnitNum);
                    splitSapdata.setSplitPriceAftDisc(useSapPriceAftDisc);
                    splitSapdata.setSplitPriceBefDisc(useSapPriceBefDisc);
                    splitSapdata.setSplitPriceAftDiscExtax(useSapPriceAftDiscExtax);
                    splitSapdata.setSplitPriceBefDiscExtax(useSapPriceBefDiscExtax);
                    // 清空操作时间，保存时数据库自己处理
                    splitSapdata.setCreateTime(null);
                    splitSapdata.setUpdateTime(null);
                    //添加对账金额 2024-12-19 16:16:54-ymr
                    splitSapdata.setAcctAmt(useAcctAmt);
                    splitSapdata.setSplitDiscountAmount(useDiscountAmt);
                    // 保存拆分数据
                    diffSapdataSplitService.saveOrUpdate(splitSapdata);
                }
            }

            // 更新我方拆分行数据，保存对账我方拆分数据，需要拆分销售数量
            splitSapItem.setSalesAmt(useSapSalesAmt);
            splitSapItem.setBoxNum(useSapBoxNum);
            splitSapItem.setTonNum(useSapTonNum);
            splitSapItem.setMinUnitNum(useSapMinUnitNum);
            splitSapItem.setBolUnitNum(useSapBolUnitNum);
            splitSapItem.setPackUnitNum(useSapPackUnitNum);
            // 更新拆分金额
            splitSapItem.setPriceAftDisc(useSapPriceAftDisc);
            splitSapItem.setPriceBefDisc(useSapPriceBefDisc);
            splitSapItem.setPriceAftDiscExtax(useSapPriceAftDiscExtax);
            splitSapItem.setPriceBefDiscExtax(useSapPriceBefDiscExtax);
            // 拆分标识：是否拆分:1-是;0-否
            splitSapItem.setIsSplit(1);
            // 保存拆分数据并根据分组号更新数量差异=0
            //添加对账金额 2024-12-19 16:16:54-ymr
            splitSapItem.setAcctAmt(useAcctAmt);
            splitSapItem.setDiscountAmount(useDiscountAmt);
            //如果是提单单位对账处理对账数量
            if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT.equals(balanceCompareNumberType)) {
                List<AcrcFormSapData> tmpList = new ArrayList<>();
                tmpList.add(splitSapItem);
                batchBizLogicService.handleSapDataAcctByBolUnit(false, null, tmpList, marketDataList);
            }
            sapDataService.updateById(splitSapItem);

            // 取最新的匹配原因
            String sgbz = marketDataList.getFirst().getSgbz();
            // 对账比较数量类型是否为：箱
            boolean isBox = MatchUtil.isBoxBatch(balanceCompareNumberType);
            LambdaUpdateWrapper<AcrcFormSapData> sapUpdateWrapper = new LambdaUpdateWrapper<AcrcFormSapData>()
                    .set(!isBox, AcrcFormSapData::getDiffAmt, BigDecimal.ZERO)
                    .set(isBox, AcrcFormSapData::getDiffMinAmt, BigDecimal.ZERO)
                    .set(AcrcFormSapData::getMatchedQuantityFlag, 1)
                    .set(AcrcFormSapData::getSgbz, sgbz)
                    .eq(AcrcFormSapData::getBatchNo, batchNo)
                    .eq(AcrcFormSapData::getGroupNo, newGroupNo);
            if (mtchByOrigin) {
                sapUpdateWrapper.setSql(" acct_num = sales_amt ");
            }
            sapDataService.update(sapUpdateWrapper);


            LambdaUpdateWrapper<AcrcFormMarketData> mktUpdateWrapper = new LambdaUpdateWrapper<AcrcFormMarketData>()
                    .set(!isBox, AcrcFormMarketData::getDiffAmt, BigDecimal.ZERO)
                    .set(isBox, AcrcFormMarketData::getDiffMinAmt, BigDecimal.ZERO)
                    .set(AcrcFormMarketData::getMatchedQuantityFlag, 1)
                    .set(AcrcFormMarketData::getSgbz, sgbz)
                    .eq(AcrcFormMarketData::getBatchNo, batchNo)
                    .eq(AcrcFormMarketData::getGroupNo, newGroupNo);

            // 仅在 mtchByOrigin 为 true 时添加 acct_num = amt_inbox
            if (mtchByOrigin) {
                mktUpdateWrapper.setSql(" acct_num = amt_inbox ");
            }

            // 执行更新
            marketDataService.update(mktUpdateWrapper);

            // 保存日志
            String msg = MessageFormat.format("匹配原因：拆分，分组号：{0}", newGroupNo);
            saveAcctLog(headService.searchHeadByBusinessId(businessId), "处理匹配", AcrcConstant.MSG_TYPE_INFO, msg);
            return R.ok(null, "拆分成功");
        } else if (StringUtils.equals(MatchConstant.HANDLE_TYPE_INVENTORY, handleType)) {
            // 更新数据：其他场景：9：不改结算单，对方为准时已更新
            if (CollUtil.isEmpty(sapDataList)) {
                // 没有我方数据时，不允许走：继续盘盈亏，报错
                return R.fail("没有找到我方数据，不能进行盘盈亏");
            }

            // 匹配通过才保存物料映射，2025-6-22 16:00:55-ymr
            List<String> msgList = new ArrayList<>();
            if (beMatchMrtl && !saveMrtlMap(businessId, acrcFormBatchHead, sapDataList, marketDataList, msgList)) {
                // 处理消息清单
                return R.fail(String.join(MessageConstant.MSG_SPLITTER, msgList));
            }

            CommCcpHead head = headService.searchHeadByBusinessId(businessId);
            /*
               TASK 137576 后端：无法匹配流程触发盘盈亏优化
                3.1.1、系统优先使用分组中非参照的系统票，
                3.1.2、若只有参照的，则找到其对应的原单系统发票
                3.1.3、若原单系统发票也没数据，则提示：当前分组中我方数据不允许参照创建盘盈亏，建议使用批量创建盘盈亏功能
             */
            // 选择我方参考盘盈亏数据
            // 1、系统优先使用分组中非参照的系统票
            AcrcFormSapData referData = getInventoryReferSapData(sapDataList);
            // 重新获取差异数量
            diffAmt = MatchUtil.getMarketBatchDiffAmt(balanceCompareNumberType, marketDataList.getFirst());
            // 调整单差异数量
            BigDecimal diffQuan;
            if (referData == null) {
                // 2、若只有参照的，则找到其对应的原单系统发票
                AcrcFormSapData sapFirstItem = sapDataList.getFirst();
                // 取参考的原始对账数据
                List<String> bolList = new ArrayList<>();
                bolList.add(sapFirstItem.getBolNo());
                List<AcrcFormSapData> queryList = sapDataService.querySapBasisDataByDelvoInfo(batchNo, head.getSalesOrg(), head.getCustomer(), head.getBu(), bolList);
                if (CollUtil.isNotEmpty(queryList)) {
                    for (AcrcFormSapData sapData : queryList) {
                        if (sapData.getBolItemNo().equals(sapFirstItem.getBolItemNo())) {
                            referData = sapData;
                            break;
                        }
                    }
                }
                if (referData == null) {
                    // 3、若原单系统发票也没数据，则提示：当前分组中我方数据不允许参照创建盘盈亏，建议使用批量创建盘盈亏功能
                    return R.fail("当前分组中我方数据不允许参照创建盘盈亏，建议使用批量创建盘盈亏功能");
                }
                // 同步：id，分组号，差异数量，销售数量，对账数量，后边盘盈亏行项目数会用到
                referData.setId(sapFirstItem.getId());
                referData.setGroupNo(sapFirstItem.getGroupNo());
                referData.setDiffAmt(sapFirstItem.getDiffAmt());
                referData.setSalesAmt(sapFirstItem.getSalesAmt());
                diffQuan = getInventoryDiffQuan(mtchByOrigin, balanceCompareNumberType, sapFirstItem, diffAmt);
            } else {
                diffQuan = getInventoryDiffQuan(mtchByOrigin, balanceCompareNumberType, referData, diffAmt);
            }
            // 盘盈亏表头数据
            CommCcpHead newHead = new CommCcpHead();
            BeanUtils.copyProperties(head, newHead);
            // 清空业务单号，修改业务类型编码和业务类型描述，赋值父业务单号
            newHead.setId(null);
            newHead.setBusinessId(null);
            newHead.setFlowInstanceId(null);
            newHead.setBusinessType(AcrcConstant.BUSINESS_TYPE_INVENTORY);
            // #5083 #5139 生产和测试环境的formId不一致，改为：根据业务类型动态取formId
            newHead.setProcType(AcrcProcTypeEnum.AR03.getProcType());
            newHead.setFormId(BatchFormUtils.getFormId(AcrcProcTypeEnum.AR03.getProcType(), AcrcConstant.BUSINESS_TYPE_INVENTORY));
            // 新增标识：系统触发还是批量触发，系统触发赋值：sys，批量触发赋值：batch
            newHead.setAttr1(MatchConstant.INVENTORY_TYPE_SYS);
            newHead.setParentBusinessId(head.getBusinessId());
            newHead.setParentProcessId(head.getFlowInstanceId());
            //更新表头的提单人和更新人
            SysUser sysUser = acrcMdmService.queryCurrentUser();
            newHead.setApplicant(sysUser.getUserName());
            newHead.setApplicantTxt(sysUser.getUserFullName());
            newHead.setCreateBy(newHead.getApplicant());
            newHead.setCreateByTxt(newHead.getApplicantTxt());
            //补全开票方式信息
            BatchFormUtils.fillOutInvoiceMethod(newHead);

            // 行项目数据
            DiffFormInventoryItem item = new DiffFormInventoryItem();
            // 采购订单号   场景5：拆分提单号对应的采购订单号；场景6：首行我司数据对应采购订单号
            item.setPoNo(StringUtils.isEmpty(referData.getNewPoNo()) ? referData.getPoNo() : referData.getNewPoNo());
            // 物料号      场景5：拆分提单号对应的物料号；场景6：首行我司数据对应物料号
            item.setMrtl(referData.getMrtl());
            // 物料描述    场景5：拆分提单号对应的物料描述；场景6：首行我司数据对应物料描述
            item.setMrtlTxt(referData.getMrtlTxt());
            // 差异类型    “差异数量合计”为正时，显示盘盈；“差异数量合计”为负时，显示盘亏
            if (diffAmt.signum() > 0) {
                item.setDiffType(InventoryConstant.DIFF_TYPE_PY);
            } else {
                item.setDiffType(InventoryConstant.DIFF_TYPE_PK);
            }
            // 盘盈亏差异数量
            item.setDiffQuan(diffQuan);
            // 销售单位    场景5：拆分提单号对应的销售单位；场景6：首行我司数据对应销售单位
            item.setSalesUnit(referData.getSalesUnit());
            // 主流程行项目id
            item.setParentItemId(referData.getId());
            // 订单原因编码：默认带出905 质量不合格，可编辑
            item.setOcType("905");
            // 系统发票号   场景5：拆分提单号对应的系统发票号；场景6：首行我司数据对应系统发票号
            item.setSysInvoice(referData.getSysInvoice());
            // 发票行项目   拆分提单号对应的发票行项目；场景6：首行我司数据对应发票行项目
            item.setInvoiceItem(referData.getInvoiceItem());
            // 销售订单
            item.setSalesOrder(referData.getSalesOrder());
            // 销售订单行项目
            item.setSalesOrderItem(referData.getSalesOrderItem());
            // 提单
            item.setDelvNo(referData.getBolNo());
            // 提单行项目
            item.setDelvNoItem(referData.getBolItemNo());
            // 虚拟单号
            item.setVirtualNo(referData.getGroupNo() + "");

            // 流程行项目数据
            List<AcrcFormItemProcess> itemProcList = new ArrayList<>();
            AcrcFormItemProcess itemProcess = new AcrcFormItemProcess();
            itemProcess.setBatchNo(referData.getBatchNo());
            itemProcess.setItemId(referData.getId());
            itemProcess.setDataCatg(AcrcConstant.ACCT_DATA_TYPE_SAP);
            itemProcList.add(itemProcess);

            InventoryFormVO formVo = new InventoryFormVO();
            formVo.setHead(newHead);
            formVo.setItems(List.of(item));
            formVo.setItemProcList(itemProcList);

            R<Boolean> form = inventoryService.createForm(formVo);
            if (form.getCode() == Constants.SUCCESS) {
                // 前台返回盘盈亏业务单号
                Map<String, Object> output = new HashMap<>();
                output.put("sjId", newHead.getBusinessId());
                // #5083 #5139 生产和测试环境的formId不一致，改为：根据业务类型动态取formId
                output.put("formId", newHead.getFormId());
                // 保存日志
                String msg = MessageFormat.format("匹配原因：盘盈亏，分组号：{0}，盘盈亏业务单号：{1}", referData.getGroupNo(), newHead.getBusinessId());
                saveAcctLog(headService.searchHeadByBusinessId(businessId), "处理匹配", AcrcConstant.MSG_TYPE_INFO, msg);
                return R.ok(output, MessageFormat.format("盘盈亏创建成功，业务单号：{0}", newHead.getBusinessId()));
            } else {
                return R.fail("发起盘盈亏失败");
            }

        }
        return null;
    }

    private static BigDecimal getInventoryDiffQuan(boolean mtchByOrigin, String balanceCompareNumberType, AcrcFormSapData referData, BigDecimal diffAmt) {
        // 差异数量：勾选数据的”差异数量合计“的绝对值
        // 差异数量增加对账数量转销售单位数量，公式：盘盈亏数量=差异数量绝对值*(销售数量/对账数量)，如果对账数量为0，盘盈亏数量=差异数量绝对值
        // 取对账数量
        BigDecimal tempBatchAmt = mtchByOrigin ? NumberUtil.nullToZero(referData.getSalesAmt())
                : NumberUtil.nullToZero(MatchUtil.getSapBatchAmt(balanceCompareNumberType, referData));
        // 销售数量
        BigDecimal tempSalesAmt = NumberUtil.nullToZero(referData.getSalesAmt());
        if (tempBatchAmt.signum() == 0 || tempSalesAmt.signum() == 0) {
            return diffAmt.abs();
        } else {
            return NumberUtil.div(NumberUtil.mul(diffAmt.abs(), tempSalesAmt), tempBatchAmt, 2, RoundingMode.HALF_UP);
        }
    }

    /**
     * @Description 获取系统盘盈亏的参考我司数据
     * @param sapDataList sap数据
     * @return cn.wilmar.acrc.api.domain.AcrcFormSapData
     * @Author xinpu
     * @Date 2024-10-21 15:36
     */
    private static AcrcFormSapData getInventoryReferSapData(@NotNull List<AcrcFormSapData> sapDataList) {
        for (AcrcFormSapData sapData : sapDataList) {
            // 取第一个：可用于作为参照数据创建盘盈亏的订单类型：**10、**11、**13、**14 USER STORY 138032 TASK 138235 手动盘盈亏逻辑修改
            String orderType = sapData.getOrderType();
            if (isInventoryOrderTypeValid(orderType)) {
                return sapData;
            }
        }
        return null;
    }

    /**
     * @Description 是否参考订单类型
     * @param orderType 订单类型
     * @return boolean
     * @Author xinpu
     * @Date 2024-10-28 10:34
     */
    private static boolean isInventoryOrderTypeValid(String orderType) {
        if (StringUtils.isNotEmpty(orderType) && orderType.length() == 4) {
            // 获取订单类型后2位，可用于作为参照数据创建盘盈亏的订单类型：**10、**11、**13、**14
            return MatchConstant.INVENTORY_VALID_ORDER_TYPE_LIST.contains(orderType.substring(2));
        }
        return false;
    }

    /**
     * @Description 处理方式是否会按新对账规则
     * @param handleOptions 处理方式清单
     * @return boolean
     * @Author xinpu
     * @Date 2024-05-24 10:01
     */
    private static boolean isBeNewRule(List<String> handleOptions) {
        // #7697无法匹配流程数据匹配优化，增加：mr16-验收时间差
        return handleOptions.contains(MatchConstant.MATCHING_REASON_01)
                || handleOptions.contains(MatchConstant.MATCHING_REASON_02)
                || handleOptions.contains(MatchConstant.MATCHING_REASON_03)
                || handleOptions.contains(MatchConstant.MATCHING_REASON_04)
                || handleOptions.contains(MatchConstant.MATCHING_REASON_05)
                || handleOptions.contains(MatchConstant.MATCHING_REASON_06)
                || handleOptions.contains(MatchConstant.MATCHING_REASON_07)
                || handleOptions.contains(MatchConstant.MATCHING_REASON_08)
                || handleOptions.contains(MatchConstant.MATCHING_REASON_16);
    }

    /**
     * @MethodName: onlyNewRule
     * @Description: 是否只包含新对账规则
     * @Author: yangmingrui
     * @Date: 2025/12/10 15:54
     * @param: handleOptions
     * @return: boolean
     */
    private static boolean onlyNewRule(List<String> handleOptions){
        return isBeNewRule(handleOptions)
                && !handleOptions.contains(MatchConstant.MATCHING_REASON_09)
                && !handleOptions.contains(MatchConstant.MATCHING_REASON_10)
                && !handleOptions.contains(MatchConstant.MATCHING_REASON_11)
                && !handleOptions.contains(MatchConstant.MATCHING_REASON_12)
                && !handleOptions.contains(MatchConstant.MATCHING_REASON_13)
                && !handleOptions.contains(MatchConstant.MATCHING_REASON_14)
                && !handleOptions.contains(MatchConstant.MATCHING_REASON_15);
    }

    /**
     * @Description 赋值匹配原因和备注
     * @param marketDataList 卖场数据
     * @param sapDataList 我方数据
     * @param mtchReason 匹配原因
     * @param handleRemark 备注
     * @Author xinpu
     * @Date 2024-05-10 11:48
     */
    private static void setMtchReasonAndRemark(List<AcrcFormMarketData> marketDataList, List<AcrcFormSapData> sapDataList, String mtchReason, String handleRemark) {
        marketDataList.forEach(item -> {
            item.setMtchReason(mtchReason);
            if (StringUtils.isNotEmpty(handleRemark)) {
                MatchUtil.setMarketSgbz(item, handleRemark);
            }
        });
        // 循环赋值：匹配原因和备注
        sapDataList.forEach(item -> {
            item.setMtchReason(mtchReason);
            if (StringUtils.isNotEmpty(handleRemark)) {
                MatchUtil.setSapSgbz(item, handleRemark);
            }
        });
    }

    /**
     * @Description 生成一条虚拟卖场数据
     * @param marketData 卖场数据
     * @return cn.wilmar.acrc.api.domain.AcrcFormMarketData
     * @Author xinpu
     * @Date 2024-04-23 21:27
     */
    private AcrcFormMarketData copyMarketData(AcrcFormMarketData marketData) {
        // 按该差异行的数据，自动生成一条客户数据，客户数量=(-1)*差异数量，对账比较金额=0，其余字段同原勾选行的客户数据
        AcrcFormMarketData newMarketData = new AcrcFormMarketData();
        BeanUtils.copyProperties(marketData, newMarketData);
        newMarketData.setId(null);
        newMarketData.setPriceBefDisc(BigDecimal.ZERO);
        newMarketData.setPriceBefDiscExtax(BigDecimal.ZERO);
        newMarketData.setPriceAftDisc(BigDecimal.ZERO);
        newMarketData.setPriceAftDiscExtax(BigDecimal.ZERO);
        newMarketData.setDiffAmt(BigDecimal.ZERO);
        newMarketData.setDiffMinAmt(BigDecimal.ZERO);
        // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
        newMarketData.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
        return newMarketData;
    }

    /**
     * @Description 更新对账双方数据，差异数量和差异最小单位数量调用前自己赋值
     * @param sapData sap数据
     * @param marketData 卖场数据
     * @Author xinpu
     * @Date 2024-04-23 21:23
     */
    private void updateMatchData(boolean mtchByOrigin, 
                                 List<AcrcFormSapData> sapData, 
                                 List<AcrcFormMarketData> marketData,
                                 AcrcFormBatchHead batchHead) {
        // 更新对账数据，以卖场第一行数据的分组号为新分组号
        // 对账批次号
        AcrcFormMarketData mktFirstItem = marketData.getFirst();
        String batchNo = mktFirstItem.getBatchNo();
        int newGroupNo = mktFirstItem.getGroupNo();
        // 可能有我司单边数据，统一赋值一遍对账批次号等业务数据
        /*
        更新我方数据：
            group_no-分组号
            mtch_mode-匹配方式：1-手工匹配
            source_type-数据来源 M-已匹配；U-未匹配
            virtual_no-虚拟单号
            mtch_key-匹配key
         */
        sapData.forEach(item -> {
            item.setBatchNo(batchNo);
            item.setGroupNo(newGroupNo);
            item.setMtchMode(AcrcConstant.MATCH_TYPE_HAND);
            item.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
            item.setVirtualNo("" + newGroupNo);
            item.setMtchKey(item.getVirtualNo());
            if (mtchByOrigin) {
                item.setAcctNum(item.getSalesAmt());
            }
        });
         /*
        更新卖场数据：
            group_no-分组号
            mtch_reason-匹配原因编码：已字符：逗号合并
            mtch_mode-匹配方式：1-手工匹配
            diff_amt-差异数量：0
            getMinUnitNum-最小差异数量
            virtual_no-虚拟单号
            mtch_key-匹配key
         */
        marketData.forEach(item -> {
            item.setGroupNo(newGroupNo);
            item.setMtchMode(AcrcConstant.MATCH_TYPE_HAND);
            item.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
            item.setVirtualNo("" + newGroupNo);
            item.setMtchKey(item.getVirtualNo());
            if (mtchByOrigin) {
                item.setAcctNum(item.getAmtInbox());
            }
        });

        // 保存和更新
        AcrcBatchForm acrcBatchForm = new AcrcBatchForm();
        acrcBatchForm.setSapList(sapData);
        acrcBatchForm.setMktList(marketData);
        acrcBatchForm.setBatchNo(batchNo);
        // 需要处理拆分和对账记录：注意：false才会处理拆分
        acrcBatchForm.setNoNeedHandle(false);
        try {
            acrcBatchFormService.saveOrUpdateBatchForm(acrcBatchForm);
            if (batchHead != null) {
                formBatchHeadService.updateById(batchHead);
            }
        } catch (Exception e) {
            throw new ServiceException("保存对账数据失败");
        }
    }

    /**
     * @Description 查询对账平台我司数据
     * @param batchNo 对账批次号
     * @param groupNoList 分组号清单
     * @return java.util.List<cn.wilmar.acrc.api.domain.AcrcFormSapData>
     * @Author xinpu
     * @Date 2024-05-10 10:15
     */
    private List<AcrcFormSapData> getSapDataByGroupNo(String batchNo, List<Integer> groupNoList) {
        return sapDataService.list(new LambdaQueryWrapper<AcrcFormSapData>()
                .eq(AcrcFormSapData::getBatchNo, batchNo)
                .and(wrapper -> ListUtil.partition(groupNoList, 1000)
                        .forEach(list -> wrapper.or().in(AcrcFormSapData::getGroupNo, list))));
    }

    /**
     * @Description 查询对账平台卖场数据
     * @param batchNo 对账批次号
     * @param groupNoList 分组号清单
     * @return java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketData>
     * @Author xinpu
     * @Date 2024-05-10 10:16
     */
    private List<AcrcFormMarketData> getMarketDataByGroupNo(String batchNo, List<Integer> groupNoList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        return marketDataService.list(new LambdaQueryWrapper<AcrcFormMarketData>()
                .eq(AcrcFormMarketData::getBatchNo, batchNo)
                .and(wrapper -> ListUtil.partition(groupNoList, 1000)
                        .forEach(list -> wrapper.or().in(AcrcFormMarketData::getGroupNo, list))));
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public MatchDataResultDto recoverMarketData(List<DiffFormMatchDisDto> data) {
        /*
        恢复卖场对账数据待对账状态
            1、仅限人工匹配进入已取消界面的数据，可操作改按钮
            2、点击按钮，所选客户数据进入未匹配页签
            3、删除原有的匹配原因及标记
         */
        MatchDataResultDto outputDto = new MatchDataResultDto();
        // 错误码默认失败
        outputDto.setErrorCode(MatchConstant.MATCH_ERROR_CODE_ERROR);
        // 首行获取对账批次号，controller已校验
        String batchNo = data.getFirst().getBatchNo();
        // 分组号清单
        List<List<Integer>> groupNoList = ListUtil.partition(data.stream()
                .map(DiffFormMatchDisDto::getGroupNo)
                .distinct().toList(), 1000);
        // 根据：对账批次号，分组号清单查询：卖场对账数据-删除表数据
        List<AcrcFormMarketDataDele> handleData = marketDataDeleService.list(new LambdaQueryWrapper<AcrcFormMarketDataDele>()
                .eq(AcrcFormMarketDataDele::getBatchNo, batchNo)
                .eq(AcrcFormMarketDataDele::getSlDataType, AcrcConstant.CUST_DATA_TYPE_SETTLEMENT)
                .and(wrapper -> groupNoList.forEach(arrays -> wrapper.or().in(AcrcFormMarketDataDele::getGroupNo, arrays))));
        // 获取对账批次的最新分组号
        // 查询当前最大分组号
        Integer maxGroupNo = getNewGroupNo(batchNo);
        // 转换卖场数据
        List<AcrcFormMarketData> marketDataList = new ArrayList<>();
        for (AcrcFormMarketDataDele item : handleData) {
            AcrcFormMarketData marketData = new AcrcFormMarketData();
            BeanUtils.copyProperties(item, marketData);
            // 更新卖场数据source_type-数据来源，由C-已取消改为：U-未匹配
            marketData.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_UNMATCH);
            // 赋值最新的groupNo
            marketData.setGroupNo(maxGroupNo++);
            // 清空删除原有的匹配原因及标记
            marketData.setIsDelete(0);
            marketData.setMtchReason(null);
            marketData.setMtchReasonTxt(null);
            marketData.setVirtualNo(null);

            marketDataList.add(marketData);
        }
        // 删除标记删除数据
        marketDataDeleService.removeByIds(handleData.stream().map(AcrcFormMarketDataDele::getId).toList());
        // 保存更新数据
        // 保存和更新
        AcrcBatchForm acrcBatchForm = new AcrcBatchForm();
        acrcBatchForm.setMktList(marketDataList);
        acrcBatchForm.setBatchNo(batchNo);
        // 需要处理拆分和对账记录：注意：false才会处理拆分
        acrcBatchForm.setNoNeedHandle(false);
        try {
            acrcBatchFormService.saveOrUpdateBatchForm(acrcBatchForm);
            //重置重出结算标记2025-2-11 18:02:56-ymr
            String businessId = data.getFirst().getBusinessId();
            DiffFormBatchHead unMtchHead = diffBatchHeadService.searchBatchHead(businessId);
            if (ObjectUtil.isNotNull(unMtchHead) && unMtchHead.isResettlementFlag()) {
                // 是否整单重出结算更新：0，并推送OA
                diffBatchHeadService.update(new LambdaUpdateWrapper<DiffFormBatchHead>()
                        .set(DiffFormBatchHead::isResettlementFlag, false)
                        .eq(DiffFormBatchHead::getBusinessId, businessId));
                // 更新流程公共表头
                processService.updateDraft(headService.searchHeadByBusinessId(businessId), ProcessConstants.Status.IN_PROCESS.getState());
            }
        } catch (Exception e) {
            throw new ServiceException("保存对账数据失败");
        }
        outputDto.setErrorCode(MatchConstant.MATCH_ERROR_CODE_OK);
        outputDto.setErrorMsg("恢复客户数据成功");
        String msg = MessageFormat.format("恢复卖场数据对账状态，对账批次号：{0}", batchNo);
        saveAcctLog(headService.searchHeadByBusinessId(data.getFirst().getBusinessId()), "恢复卖场数据对账状态", AcrcConstant.MSG_TYPE_INFO, msg);
        return outputDto;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean updateCommentsByGroupNo(List<DiffFormMatchDisDto> data) {
        // 根据分组号修改我方数据和卖场数据备注
        if (CollUtil.isNotEmpty(data)) {
            String batchNo = data.getFirst().getBatchNo();
            // 获取分组号，超过1000处理
            List<List<Integer>> partitionList = ListUtil.partition(data.stream()
                    .map(DiffFormMatchDisDto::getGroupNo)
                    .distinct().toList(), 1000);
            // 根据业务单号查询表头的对账批次号
            sapDataService.update(new LambdaUpdateWrapper<AcrcFormSapData>()
                    .set(AcrcFormSapData::getSgbz, data.getFirst().getComments())
                    .eq(AcrcFormSapData::getBatchNo, batchNo)
                    .and(wrapper -> partitionList.forEach(list -> wrapper.or().in(AcrcFormSapData::getGroupNo, list))));
            marketDataService.update(new LambdaUpdateWrapper<AcrcFormMarketData>()
                    .set(AcrcFormMarketData::getSgbz, data.getFirst().getComments())
                    .eq(AcrcFormMarketData::getBatchNo, batchNo)
                    .and(wrapper -> partitionList.forEach(list -> wrapper.or().in(AcrcFormMarketData::getGroupNo, list))));

            //更新结算单位
            List<DiffFormMatchDisDto> mktList = data.stream().filter(
                    item -> AcrcConstant.DATA_CATG_MARKET.equals(item.getDataSource())).toList();
            if (CollUtil.isNotEmpty(mktList)) {
                // 按结算单位分组（相同值批量处理）
                Map<String, List<String>> settlementGroupMap = mktList.stream()
                        .collect(Collectors.groupingBy(
                                dto -> dto.getSettlementUnit() != null ? dto.getSettlementUnit() : "",
                                Collectors.flatMapping(dto ->
                                        Optional.ofNullable(dto.getSlNoList())
                                                .orElse(Collections.emptyList())
                                                .stream(), 
                                        Collectors.toList())
                        ));

                settlementGroupMap.forEach((settlementUnit, slNos) -> {
                    // 分块处理（每1000个SL_NO）
                    List<List<String>> slNoPartitions = ListUtil.partition(slNos, 1000);
                    slNoPartitions.forEach(partition -> {
                        marketDataService.update(new LambdaUpdateWrapper<AcrcFormMarketData>()
                                .set(AcrcFormMarketData::getSettlementUnit, settlementUnit)
                                .eq(AcrcFormMarketData::getBatchNo, batchNo)
                                .in(AcrcFormMarketData::getSlNo, partition));
                    });
                });
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public void mergeSapUnilateralData(AcrcFormBatchHead acrcFormBatchHead,
                                       List<DiffFormMatchDisDto> input,
                                       List<String> handleMrtlList,
                                       Map<String, String> handleMrtlMap,
                                       Map<String, MultiVauleFilterVo> filter) {
        // 先检查下，对账批次是否有未匹配数据，如果没有，不执行查询我司单边
        boolean hasUnmatchData = checkUnmatchData(acrcFormBatchHead.getBatchNo());
        if (!hasUnmatchData) {
            return;
        }
        // 基本过滤条件：物料清单，前端过滤条件：客户采购订单号，物料，物料描述，提单号，验收单号，条码号
        List<String> includePoNoList = new ArrayList<>();
        List<String> excludePoNoList = new ArrayList<>();
        List<String> includeMrtlList = new ArrayList<>();
        List<String> excludeMrtlList = new ArrayList<>();
        List<String> includeMrtLTxtList = new ArrayList<>();
        List<String> excludeMrtLTxtList = new ArrayList<>();
        List<String> includeBolNoList = new ArrayList<>();
        List<String> excludeBolNoList = new ArrayList<>();
        List<String> includeMrNoList = new ArrayList<>();
        List<String> excludeMrNoList = new ArrayList<>();
        List<String> includeBarCodeList = new ArrayList<>();
        List<String> excludeBarCodeList = new ArrayList<>();
        // 使用Java 8 Stream API优化代码可读性和性能
        Map<String, MultiVauleFilterVo> inCloudMap = new HashMap<>();
        Map<String, MultiVauleFilterVo> exCloudMap = new HashMap<>();
        if (CollUtil.isNotEmpty(filter)) {
            filter.entrySet().stream()
                    .filter(entry -> MultiVauleFilterUtil.isFilterValueNotEmpty(entry.getValue(), entry.getValue().getFilterValues()))
                    .forEach(entry -> {
                        String filterType = entry.getValue().getFilterType();
                        String key = entry.getKey();
                        if (MultiVauleFilterConstant.FILTER_TYPE_EXCLUDE.equals(filterType)) {
                            exCloudMap.put(key, entry.getValue());
                        } else {
                            inCloudMap.put(key, entry.getValue());
                        }
                    });

            if (CollUtil.isNotEmpty(inCloudMap)) {
                // 客户采购订单号
                String tempFieldName = FieldUtils.getFieldName(AcrcFormSapData::getPoNo);
                MultiVauleFilterVo tempMultiVauleFilterVo = inCloudMap.get(tempFieldName);
                if (ObjectUtil.isNotNull(tempMultiVauleFilterVo)) {
                    tempMultiVauleFilterVo.getFilterValues().stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> includePoNoList.add(item.toString()));
                }
                // 物料
                tempFieldName = FieldUtils.getFieldName(AcrcFormSapData::getMrtl);
                tempMultiVauleFilterVo = inCloudMap.get(tempFieldName);
                if (ObjectUtil.isNotNull(tempMultiVauleFilterVo)) {
                    tempMultiVauleFilterVo.getFilterValues().stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> includeMrtlList.add(item.toString()));
                }
                // 物料描述
                tempFieldName = FieldUtils.getFieldName(AcrcFormSapData::getMrtlTxt);
                tempMultiVauleFilterVo = inCloudMap.get(tempFieldName);
                if (ObjectUtil.isNotNull(tempMultiVauleFilterVo)) {
                    tempMultiVauleFilterVo.getFilterValues().stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> includeMrtLTxtList.add(item.toString()));
                }
                // 提单号
                tempFieldName = FieldUtils.getFieldName(AcrcFormSapData::getBolNo);
                tempMultiVauleFilterVo = inCloudMap.get(tempFieldName);
                if (ObjectUtil.isNotNull(tempMultiVauleFilterVo)) {
                    tempMultiVauleFilterVo.getFilterValues().stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> includeBolNoList.add(item.toString()));
                }
                // 验收单号
                tempFieldName = FieldUtils.getFieldName(AcrcFormSapData::getMrNo);
                tempMultiVauleFilterVo = inCloudMap.get(tempFieldName);
                if (ObjectUtil.isNotNull(tempMultiVauleFilterVo)) {
                    tempMultiVauleFilterVo.getFilterValues().stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> includeMrNoList.add(item.toString()));
                }
                // 条码号
                tempFieldName = FieldUtils.getFieldName(AcrcFormSapData::getBarCode);
                tempMultiVauleFilterVo = inCloudMap.get(tempFieldName);
                if (ObjectUtil.isNotNull(tempMultiVauleFilterVo)) {
                    tempMultiVauleFilterVo.getFilterValues().stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> includeBarCodeList.add(item.toString()));
                }
            }
            if (CollUtil.isNotEmpty(exCloudMap)) {
                // 客户采购订单号
                String tempFieldName = FieldUtils.getFieldName(AcrcFormSapData::getPoNo);
                MultiVauleFilterVo tempMultiVauleFilterVo = exCloudMap.get(tempFieldName);
                if (ObjectUtil.isNotNull(tempMultiVauleFilterVo)) {
                    tempMultiVauleFilterVo.getFilterValues().stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> excludePoNoList.add(item.toString()));
                }
                // 物料
                tempFieldName = FieldUtils.getFieldName(AcrcFormSapData::getMrtl);
                tempMultiVauleFilterVo = exCloudMap.get(tempFieldName);
                if (ObjectUtil.isNotNull(tempMultiVauleFilterVo)) {
                    tempMultiVauleFilterVo.getFilterValues().stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> excludeMrtlList.add(item.toString()));
                }
                // 物料描述
                tempFieldName = FieldUtils.getFieldName(AcrcFormSapData::getMrtlTxt);
                tempMultiVauleFilterVo = exCloudMap.get(tempFieldName);
                if (ObjectUtil.isNotNull(tempMultiVauleFilterVo)) {
                    tempMultiVauleFilterVo.getFilterValues().stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> excludeMrtLTxtList.add(item.toString()));
                }
                // 提单号
                tempFieldName = FieldUtils.getFieldName(AcrcFormSapData::getBolNo);
                tempMultiVauleFilterVo = exCloudMap.get(tempFieldName);
                if (ObjectUtil.isNotNull(tempMultiVauleFilterVo)) {
                    tempMultiVauleFilterVo.getFilterValues().stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> excludeBolNoList.add(item.toString()));
                }
                // 验收单号
                tempFieldName = FieldUtils.getFieldName(AcrcFormSapData::getMrNo);
                tempMultiVauleFilterVo = exCloudMap.get(tempFieldName);
                if (ObjectUtil.isNotNull(tempMultiVauleFilterVo)) {
                    tempMultiVauleFilterVo.getFilterValues().stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> excludeMrNoList.add(item.toString()));
                }
                // 条码号
                tempFieldName = FieldUtils.getFieldName(AcrcFormSapData::getBarCode);
                tempMultiVauleFilterVo = exCloudMap.get(tempFieldName);
                if (ObjectUtil.isNotNull(tempMultiVauleFilterVo)) {
                    tempMultiVauleFilterVo.getFilterValues().stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> excludeBarCodeList.add(item.toString()));
                }
            }
        }
        // 是否有过滤条件
        boolean hasFilter = CollUtil.isNotEmpty(includePoNoList)
                || CollUtil.isNotEmpty(includeMrtlList)
                || CollUtil.isNotEmpty(includeMrtLTxtList)
                || CollUtil.isNotEmpty(includeBolNoList)
                || CollUtil.isNotEmpty(includeMrNoList)
                || CollUtil.isNotEmpty(includeBarCodeList)
                || CollUtil.isNotEmpty(excludePoNoList)
                || CollUtil.isNotEmpty(excludeMrtlList)
                || CollUtil.isNotEmpty(excludeMrtLTxtList)
                || CollUtil.isNotEmpty(excludeBolNoList)
                || CollUtil.isNotEmpty(excludeMrNoList)
                || CollUtil.isNotEmpty(excludeBarCodeList);
        // 没有物料清单且没有过滤条件时，返回
        if (CollUtil.isEmpty(handleMrtlList) && !hasFilter) {
            return;
        }

        // 对账数量类型
        String balanceCompareNumberType = acrcFormBatchHead.getBalanceCompareNumberType();
        String strYes = MessageUtil.getMessage("yes");
        String strNo = MessageUtil.getMessage("no");
        // 根据对账批次号，销售组织，事业部，客户编码，是否判断PGI日期获取SAP待对账数据
        BaseBatchVO searchfilter = new BaseBatchVO();
        searchfilter.setBatchNo(acrcFormBatchHead.getBatchNo());
        searchfilter.setSalesOrg(acrcFormBatchHead.getSalesOrg());
        searchfilter.setCust(acrcFormBatchHead.getCust());
        searchfilter.setBu(acrcFormBatchHead.getBu());
        searchfilter.setJudgePgiDate(1);
        searchfilter.setBukrs(acrcFormBatchHead.getCpyToSo());
        searchfilter.setExcludeSapZeroAmt(true);
        searchfilter.setIsAllowDirectInvoice(CommonConstants.NO_FLAG);

        try {
            log.info("开始查询我方单边数据：" + LocalDateTime.now());
            List<AcrcFormSapData> handleSapData = new ArrayList<>(sapDataService.querySapBasisData(searchfilter));
            log.info("我方单边数据查询结束：" + LocalDateTime.now() + "查询数量：" + handleSapData.size());
            if (CollUtil.isNotEmpty(handleSapData)) {
                //处理zdf，优先处理zdf数据，zdf相关字段需要显示成和原提单一致，必须在方法前处理，否则数量会有问题
                handleSapData = BatchFormUtils.disposeZdf(acrcFormBatchHead.getCpyToSo(), new ArrayList<>(handleSapData));
                // 定义过滤规则
                // 取消物料模糊查询
                Predicate<AcrcFormSapData> condition = item ->
                        (!hasFilter && (CollUtil.isEmpty(handleMrtlList) || handleMrtlList.contains(item.getMrtl()) || handleMrtlList.contains(handleMrtlMap.get(item.getMrtl()))))
                                || (hasFilter && (CollUtil.isEmpty(includePoNoList) || includePoNoList.contains(item.getPoNo()) || includePoNoList.contains(item.getNewPoNo()))
                                && (CollUtil.isEmpty(includeMrtlList) || includeMrtlList.contains(item.getMrtl()))
                                && (CollUtil.isEmpty(includeMrtLTxtList) || includeMrtLTxtList.contains(item.getMrtlTxt()))
                                && (CollUtil.isEmpty(includeBolNoList) || includeBolNoList.contains(item.getBolNo()))
                                && (CollUtil.isEmpty(includeMrNoList) || includeMrNoList.contains(item.getMrNo()))
                                && (CollUtil.isEmpty(includeBarCodeList) || includeBarCodeList.contains(item.getBarCode()))
                                && (CollUtil.isEmpty(excludePoNoList) || !(excludePoNoList.contains(item.getPoNo()) || excludePoNoList.contains(item.getNewPoNo())))
                                && (CollUtil.isEmpty(excludeMrtlList) || !excludeMrtlList.contains(item.getMrtl()))
                                && (CollUtil.isEmpty(excludeMrtLTxtList) || excludeMrtLTxtList.stream().noneMatch(filterMrtlTxt -> item.getMrtlTxt().contains(filterMrtlTxt)))
                                && (CollUtil.isEmpty(excludeBolNoList) || !excludeBolNoList.contains(item.getBolNo()))
                                && (CollUtil.isEmpty(excludeMrNoList) || !excludeMrNoList.contains(item.getMrNo()))
                                && (CollUtil.isEmpty(excludeBarCodeList) || !excludeBarCodeList.contains(item.getBarCode())));
                List<AcrcFormSapData> sapData = handleSapData.stream()
                        .filter(condition)
                        .toList();
                Set<String> existSapSet = new HashSet<>();
                // 物料映射表中存在的物料，已物料映射表的groupId作为临时物料
                for (AcrcFormSapData item : sapData) {
                    DiffFormMatchDisDto displayData = new DiffFormMatchDisDto();
                    BeanUtils.copyProperties(item, displayData);
                    // 对账批次号
                    displayData.setBatchNo(null);
                    // 分组号
                    displayData.setGroup(null);
                    displayData.setGroupNo(null);
                    displayData.setCustomQuantityId(null);
                    // 加入对账规则时，要赋值手工匹配
                    displayData.setMtchMode(AcrcConstant.MATCH_TYPE_HAND);
                    // 理货状态，更改为数据状态，提单类型为**02的：未ZDF和已ZDF，否则：未开系统票和已开系统票
                    String tallyStatus = StringUtils.isNotEmpty(item.getSysInvoice()) ? TallyConstant.TALLY_STATUS_YES_ZDF : TallyConstant.TALLY_STATUS_NO_ZDF;
                    displayData.setTallyStatus(tallyStatus);
                    displayData.setTallyStatusDesc(MatchUtil.getTallyStatusDesc(item.getLfart(), tallyStatus));
                    // 对账数量
                    displayData.setAcctNum(MatchUtil.getSapBatchAmt(balanceCompareNumberType, item));
                    // 虚拟物料号
                    displayData.setTempMrtl(handleMrtlMap.getOrDefault(displayData.getMrtl(), displayData.getMrtl()));
                    // 赋值唯一值：提单号，提单行项目号，系统发票，系统发票号，拆分标识
                    displayData.setItemId(String.join(AcrcRuleConstant.DELIMITER,
                            item.getBolNo(), item.getBolItemNo(), item.getSysInvoice(), item.getInvoiceItem(), "" + item.getIsSplit()));
                    existSapSet.add(displayData.getItemId());
                    // 我司单边数据，没用物料转换系数的，不允许勾选：1代表没有关系，2-不可选择
                    displayData.setMrtlAvailableTxt(strYes);
                    if (item.getNoTransRelation() != null && item.getNoTransRelation() == 1
                            && !StringUtils.equals(AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT, balanceCompareNumberType)) {
                        displayData.setSelectStatus(2);
                        displayData.setMrtlAvailableTxt(strNo);
                    }
                    // 对账数量
                    displayData.setRecosQty(displayData.getAcctNum());
                    // 数据来源
                    displayData.setDataSource(AcrcConstant.DATA_CATG_SAP);
                    displayData.setDataSourceTxt(MessageUtil.getMessage(MessageConstant.DATA_SOURCE_SAP));
                    displayData.setComments(item.getDelvoRemark());
                    displayData.setShippingAddr(item.getShippingAddr());
                    input.add(displayData);
                }

                if (!hasFilter) {
                    // 没有过滤条件时，查询卖场所有物料清单
                    boolean boxBatch = MatchUtil.isBoxBatch(balanceCompareNumberType);
//                    List<String> marketUnAllMrtlList = new ArrayList<>(marketDataService.list(MultiVauleFilterUtil.buildFilterConditions(filter, AcrcFormMarketData.class)
//                                    .select(AcrcFormMarketData::getMrtl)
//                                    .eq(AcrcFormMarketData::getBatchNo, acrcFormBatchHead.getBatchNo())
//                                    .eq(AcrcFormMarketData::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH)
//                                    .eq(AcrcFormMarketData::getSlDataType, AcrcConstant.CUST_DATA_TYPE_SETTLEMENT)
//                                    .ne(boxBatch, AcrcFormMarketData::getDiffMinAmt, BigDecimal.ZERO)
//                                    .ne(!boxBatch, AcrcFormMarketData::getDiffAmt, BigDecimal.ZERO))
//                            .stream().map(AcrcFormMarketData::getMrtl)
//                            .distinct()
//                            .toList());
                    List<AcrcFormMarketData> tmpMltList = marketDataService.list(MultiVauleFilterUtil.buildFilterConditions(filter, AcrcFormMarketData.class)
                            .eq(AcrcFormMarketData::getBatchNo, acrcFormBatchHead.getBatchNo())
                            .eq(AcrcFormMarketData::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH)
                            .eq(AcrcFormMarketData::getSlDataType, AcrcConstant.CUST_DATA_TYPE_SETTLEMENT));
                    List<String> marketUnAllMrtlList = new ArrayList<>();
                    if (CollUtil.isNotEmpty(tmpMltList)) {
                        marketUnAllMrtlList = tmpMltList.stream().filter(
                                        item -> shouldIncludeMktItem(item, boxBatch)).map(AcrcFormMarketData::getMrtl)
                                .distinct().collect(Collectors.toList());
                    }
                    AcrcFormMarketDataMapper marketDataMapper = (AcrcFormMarketDataMapper) marketDataService.getBaseMapper();
                    // 根据对账比较类型，查询卖场所有物料清单，含物料映射
                    if (boxBatch) {
                        marketUnAllMrtlList.addAll(marketDataMapper.searchUnMarketMrtlAllMapByBox(acrcFormBatchHead));
                    } else {
                        marketUnAllMrtlList.addAll(marketDataMapper.searchUnMarketMrtlAllMapByNotBox(acrcFormBatchHead));
                    }

                    // 物料不在卖场未匹配数据物料清单中的我司单边数据
                    List<String> finalMarketUnAllMrtlList = marketUnAllMrtlList;
                    List<AcrcFormSapData> mrtlUninMarketSapData = handleSapData.stream().filter(item ->
                            !finalMarketUnAllMrtlList.contains(item.getMrtl())
                                    //和sapData去重
                                    && !existSapSet.contains(String.join(AcrcRuleConstant.DELIMITER,
                                    item.getBolNo(), item.getBolItemNo(), item.getSysInvoice(), item.getInvoiceItem(), "" + item.getIsSplit()))
                    ).toList();
                    mrtlUninMarketSapData.forEach(item -> {
                        DiffFormMatchDisDto displayData = new DiffFormMatchDisDto();
                        BeanUtils.copyProperties(item, displayData);
                        // 对账批次号
                        displayData.setBatchNo(null);
                        // 分组号
                        displayData.setGroup(null);
                        displayData.setGroupNo(null);
                        displayData.setCustomQuantityId(null);
                        // 加入对账规则时，要赋值手工匹配
                        displayData.setMtchMode(AcrcConstant.MATCH_TYPE_HAND);
                        // 理货状态，更改为数据状态，提单类型为**02的：未ZDF和已ZDF，否则：未开系统票和已开系统票
                        String tallyStatus = StringUtils.isNotEmpty(item.getSysInvoice()) ? TallyConstant.TALLY_STATUS_YES_ZDF : TallyConstant.TALLY_STATUS_NO_ZDF;
                        displayData.setTallyStatus(tallyStatus);
                        displayData.setTallyStatusDesc(MatchUtil.getTallyStatusDesc(item.getLfart(), tallyStatus));
                        // 对账数量
                        displayData.setAcctNum(MatchUtil.getSapBatchAmt(balanceCompareNumberType, item));
                        // 虚拟物料号
                        displayData.setTempMrtl(handleMrtlMap.getOrDefault(displayData.getMrtl(), displayData.getMrtl()));
                        // 赋值唯一值：提单号，提单行项目号，系统发票，系统发票号，拆分标识
                        displayData.setItemId(String.join(AcrcRuleConstant.DELIMITER,
                                item.getBolNo(), item.getBolItemNo(), item.getSysInvoice(), item.getInvoiceItem(), "" + item.getIsSplit()));
                        // 我司单边数据，没用物料转换系数的，不允许勾选：1代表没有关系，2-不可选择
                        displayData.setMrtlAvailableTxt(strYes);
                        if (item.getNoTransRelation() != null && item.getNoTransRelation() == 1
                                && !StringUtils.equals(AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT, balanceCompareNumberType)) {
                            displayData.setSelectStatus(2);
                            displayData.setMrtlAvailableTxt(strNo);
                        }
                        // 是否卖场物料清单内我司单边， 1代表否
                        displayData.setIsMarketMrtl(1);
                        // 对账数量
                        displayData.setRecosQty(displayData.getAcctNum());
                        // 数据来源
                        displayData.setDataSource(AcrcConstant.DATA_CATG_SAP);
                        displayData.setDataSourceTxt(MessageUtil.getMessage(MessageConstant.DATA_SOURCE_SAP));
                        displayData.setComments(item.getDelvoRemark());
                        displayData.setShippingAddr(item.getShippingAddr());
                        input.add(displayData);
                    });
                }
            }
        } catch (Exception e) {
            log.error("查询我方单边数据失败：{}", e.getMessage());
        }
    }

    @Override
    public List<AcrcFormSapData> searchSapUnilateralDataForExport(AcrcFormBatchHead acrcFormBatchHead) {
        // 根据对账批次号，销售组织，事业部，客户编码，是否判断PGI日期获取SAP待对账数据
        BaseBatchVO searchfilter = new BaseBatchVO();
        searchfilter.setBatchNo(acrcFormBatchHead.getBatchNo());
        searchfilter.setSalesOrg(acrcFormBatchHead.getSalesOrg());
        searchfilter.setCust(acrcFormBatchHead.getCust());
        searchfilter.setBu(acrcFormBatchHead.getBu());
        searchfilter.setJudgePgiDate(1);
        searchfilter.setBukrs(acrcFormBatchHead.getCpyToSo());
        searchfilter.setIsAllowDirectInvoice(CommonConstants.NO_FLAG);
        try {
            log.info("开始查询我方单边数据：" + LocalDateTime.now());
            List<AcrcFormSapData> handleSapData = new ArrayList<>(sapDataService.querySapBasisData(searchfilter));
            log.info("我方单边数据查询结束：" + LocalDateTime.now() + "查询数量：" + handleSapData.size());
            if (CollUtil.isNotEmpty(handleSapData)) {
                //处理zdf，优先处理zdf数据，zdf相关字段需要显示成和原提单一致，必须在方法前处理，否则数量会有问题
                handleSapData = BatchFormUtils.disposeZdf(acrcFormBatchHead.getCpyToSo(), new ArrayList<>(handleSapData));
            }
            return handleSapData;
        } catch (Exception e) {
            log.error("查询我方单边数据失败：{}", e.getMessage());
        }
        return Collections.emptyList();
    }

    @Override
    public void mergeSapUnilateralDataForExport(AcrcFormBatchHead acrcFormBatchHead,
                                                List<AcrcFormSapData> handleSapData,
                                                List<DiffFormMatchDisDto> input,
                                                List<String> handleMrtlList,
                                                Map<String, String> tempMrtlMap,
                                                boolean isSearchPurelySapUnilateral) {
        // 对账数量类型
        String balanceCompareNumberType = acrcFormBatchHead.getBalanceCompareNumberType();
        String strYes = MessageUtil.getMessage("yes");
        String strNo = MessageUtil.getMessage("no");
        if (CollUtil.isNotEmpty(handleSapData)) {
            // 定义过滤规则
            // 取消物料模糊查询
            Predicate<AcrcFormSapData> condition = item -> (handleMrtlList.contains(item.getMrtl()) || handleMrtlList.contains(tempMrtlMap.get(item.getMrtl())));
            List<AcrcFormSapData> sapData = handleSapData.stream()
                    .filter(condition)
                    .toList();
            // 从我司待对账数据中移除物料匹配上的数据
            handleSapData.removeAll(sapData);
            // 物料映射表中存在的物料，已物料映射表的groupId作为临时物料
            for (AcrcFormSapData item : sapData) {
                DiffFormMatchDisDto displayData = new DiffFormMatchDisDto();
                BeanUtils.copyProperties(item, displayData);
                // 对账批次号
                displayData.setBatchNo(null);
                // 分组号
                displayData.setGroup(null);
                displayData.setGroupNo(null);
                displayData.setCustomQuantityId(null);
                // 加入对账规则时，要赋值手工匹配
                displayData.setMtchMode(AcrcConstant.MATCH_TYPE_HAND);
                // 理货状态，更改为数据状态，提单类型为**02的：未ZDF和已ZDF，否则：未开系统票和已开系统票
                String tallyStatus = StringUtils.isNotEmpty(item.getSysInvoice()) ? TallyConstant.TALLY_STATUS_YES_ZDF : TallyConstant.TALLY_STATUS_NO_ZDF;
                displayData.setTallyStatus(tallyStatus);
                displayData.setTallyStatusDesc(MatchUtil.getTallyStatusDesc(item.getLfart(), tallyStatus));
                // 对账数量
                displayData.setAcctNum(MatchUtil.getSapBatchAmt(balanceCompareNumberType, item));
                // 虚拟物料号
                displayData.setTempMrtl(tempMrtlMap.getOrDefault(displayData.getMrtl(), displayData.getMrtl()));
                // 赋值唯一值：提单号，提单行项目号，系统发票，系统发票号，拆分标识
                displayData.setItemId(String.join(AcrcRuleConstant.DELIMITER,
                        item.getBolNo(), item.getBolItemNo(), item.getSysInvoice(), item.getInvoiceItem(), "" + item.getIsSplit()));
                // 我司单边数据，没用物料转换系数的，不允许勾选：1代表没有关系，2-不可选择
                displayData.setMrtlAvailableTxt(strYes);
                if (item.getNoTransRelation() != null && item.getNoTransRelation() == 1
                        && !StringUtils.equals(AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT, balanceCompareNumberType)) {
                    displayData.setSelectStatus(2);
                    displayData.setMrtlAvailableTxt(strNo);
                }
                displayData.setComments(item.getDelvoRemark());
                displayData.setShippingAddr(item.getShippingAddr());
                input.add(displayData);
            }

            if (isSearchPurelySapUnilateral && CollUtil.isNotEmpty(handleSapData)) {
                // 处理物料匹配不上的我司单边数据
                handleSapData.forEach(item -> {
                    DiffFormMatchDisDto displayData = new DiffFormMatchDisDto();
                    BeanUtils.copyProperties(item, displayData);
                    // 对账批次号
                    displayData.setBatchNo(null);
                    // 分组号
                    displayData.setGroup(null);
                    displayData.setGroupNo(null);
                    displayData.setCustomQuantityId(null);
                    // 加入对账规则时，要赋值手工匹配
                    displayData.setMtchMode(AcrcConstant.MATCH_TYPE_HAND);
                    // 理货状态，更改为数据状态，提单类型为**02的：未ZDF和已ZDF，否则：未开系统票和已开系统票
                    String tallyStatus = StringUtils.isNotEmpty(item.getSysInvoice()) ? TallyConstant.TALLY_STATUS_YES_ZDF : TallyConstant.TALLY_STATUS_NO_ZDF;
                    displayData.setTallyStatus(tallyStatus);
                    displayData.setTallyStatusDesc(MatchUtil.getTallyStatusDesc(item.getLfart(), tallyStatus));
                    // 对账数量
                    displayData.setAcctNum(MatchUtil.getSapBatchAmt(balanceCompareNumberType, item));
                    // 虚拟物料号
                    displayData.setTempMrtl(tempMrtlMap.getOrDefault(displayData.getMrtl(), displayData.getMrtl()));
                    // 赋值唯一值：提单号，提单行项目号，系统发票，系统发票号，拆分标识
                    displayData.setItemId(String.join(AcrcRuleConstant.DELIMITER,
                            item.getBolNo(), item.getBolItemNo(), item.getSysInvoice(), item.getInvoiceItem(), "" + item.getIsSplit()));
                    // 我司单边数据，没用物料转换系数的，不允许勾选：1代表没有关系，2-不可选择
                    displayData.setMrtlAvailableTxt(strYes);
                    if (item.getNoTransRelation() != null && item.getNoTransRelation() == 1
                            && !StringUtils.equals(AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT, balanceCompareNumberType)) {
                        displayData.setSelectStatus(2);
                        displayData.setMrtlAvailableTxt(strNo);
                    }
                    // 是否卖场物料清单内我司单边， 1代表否
                    displayData.setIsMarketMrtl(1);
                    displayData.setComments(item.getDelvoRemark());
                    displayData.setShippingAddr(item.getShippingAddr());
                    input.add(displayData);
                });
            }
        }
    }

    /**
     * @Description 根据对账批次号，校验对账批次是否有未匹配数据
     * @param batchNo 对账批次号
     * @return boolean
     * @Author xinpu
     * @Date 2024-08-16 14:30
     */
    private boolean checkUnmatchData(String batchNo) {
        long count = marketDataService.count(new LambdaQueryWrapper<AcrcFormMarketData>()
                .select(AcrcFormMarketData::getBatchNo)
                .eq(AcrcFormMarketData::getBatchNo, batchNo)
                .eq(AcrcFormMarketData::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH)
                .eq(AcrcFormMarketData::getSlDataType, AcrcConstant.CUST_DATA_TYPE_SETTLEMENT));

        return count > 0;
    }

    @Override
    public AcrcFormBatchHead searchBatchHead(String businessId) {
        DiffFormBatchHead diffFormBatchHead = diffBatchHeadService.searchBatchHead(businessId);
        if (ObjectUtil.isNull(diffFormBatchHead)) {
            throw new ServiceException("未找到单据数据");
        }
        return formBatchHeadService.queryFormBatchHead(diffFormBatchHead.getBatchNo());
    }

    @Override
    public List<AcrcFormMarketData> searchMarketAllMrtl(AcrcFormBatchHead batchHead, String balanceCompareNumberType, String tabType, Map<String, MultiVauleFilterVo> filter) {
        if (ObjectUtil.isNotNull(batchHead)) {
            boolean isFilter = CollUtil.isNotEmpty(filter);
            // 对账比较数量类型
            boolean isBox = MatchUtil.isBoxBatch(balanceCompareNumberType);
            // 构建过滤条件
            LambdaQueryWrapper<AcrcFormMarketData> marketQw = MultiVauleFilterUtil.buildFilterConditions(filter, AcrcFormMarketData.class);
            // 按：物料编码排除分页查询，先排序
            marketQw
                    .eq(AcrcFormMarketData::getBatchNo, batchHead.getBatchNo())
                    .eq(AcrcFormMarketData::getSlDataType, AcrcConstant.CUST_DATA_TYPE_SETTLEMENT)
                    .groupBy(AcrcFormMarketData::getMrtl)
                    .orderByAsc(AcrcFormMarketData::getMrtl);
            LambdaQueryWrapper<AcrcFormSapData> sapQw = null;
            if (isFilter) {
                Map<String, MultiVauleFilterVo> sapDataFilter = new HashMap<>();
                filter.forEach((key, value) -> {
                    if (!AcrcConstant.RULE_PO_NO.equals(key)) {
                        sapDataFilter.put(key, value);
                    }
                });
                // 如果过滤条件含：poNo-客户采购订单号时，处理新采购订单号
                MultiVauleFilterVo poNoFilterVo = filter.get(AcrcConstant.RULE_PO_NO);
                sapQw = MultiVauleFilterUtil.buildFilterConditions(sapDataFilter, AcrcFormSapData.class);
                if (ObjectUtil.isNotNull(poNoFilterVo)) {
                    List<Object> poNoFilterValues = poNoFilterVo.getFilterValues();
                    if (CollUtil.isNotEmpty(poNoFilterValues)) {
                        List<List<Object>> poNoPartition = ListUtil.partition(poNoFilterValues, 1000);
                        String poNoFilterType = poNoFilterVo.getFilterType();
                        sapQw.and(o -> {
                            if (MultiVauleFilterConstant.FILTER_TYPE_INCLUDE.equals(poNoFilterType)
                                    || MultiVauleFilterConstant.FILTER_TYPE_EQUAL.equals(poNoFilterType)) {
                                // 包含
                                poNoPartition.forEach(poNoList -> o.or().in(AcrcFormSapData::getPoNo, poNoList)
                                        .or().in(AcrcFormSapData::getNewPoNo, poNoList));
                            } else if (MultiVauleFilterConstant.FILTER_TYPE_EXCLUDE.equals(poNoFilterType)) {
                                // 排除
                                poNoPartition.forEach(poNoList -> o.notIn(AcrcFormSapData::getPoNo, poNoList)
                                        .notIn(AcrcFormSapData::getNewPoNo, poNoList));
                            }
                        });
                    }
                }
                sapQw
                        .eq(AcrcFormSapData::getBatchNo, batchHead.getBatchNo())
                        .groupBy(AcrcFormSapData::getMrtl)
                        .orderByAsc(AcrcFormSapData::getMrtl);
            }
            switch (tabType) {
                case AcrcConstant.ACCT_DATA_SOURCE_UNMATCH:
                    // 未匹配source_typ=U-未匹配，且diffAmt差异数量<>0
                    // 比较数量类型为：箱时，取最小转换单位数量差异
                    // 提取公共部分
                    /*String marketAmountField = "amt_inbox";
                    String sapAmountField = "sales_amt";
                    String boxCondition = "COALESCE(diff_min_amt, 0) != 0 OR (COALESCE(%s, 0) != 0 AND COALESCE(acct_num, 0) = 0)";
                    String normalCondition = "COALESCE(diff_amt, 0) != 0 OR (COALESCE(%s, 0) != 0 AND COALESCE(acct_num, 0) = 0)";*/

                    // marketQw 处理
                    marketQw.eq(AcrcFormMarketData::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH)
                            // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
                            .eq(AcrcFormMarketData::getMatchedQuantityFlag, AcrcConstant.MATCHED_QUANTITY_FLAG_NO);

                    // sapQw 处理
                    if (isFilter) {
                        sapQw.eq(AcrcFormSapData::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH)
                                // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
                                .eq(AcrcFormSapData::getMatchedQuantityFlag, AcrcConstant.MATCHED_QUANTITY_FLAG_NO);
                    }
                    break;
                case AcrcConstant.ACCT_DATA_SOURCE_MATCHED:
                    // 已匹配，source_type=M-已匹配，或（U-未匹配，且diffAmt差异数量=0）
                    marketQw.and(wrapper -> wrapper.eq(AcrcFormMarketData::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_MATCHED)
                            .or(o -> o.eq(AcrcFormMarketData::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH)
                                    // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
                                    .eq(AcrcFormMarketData::getMatchedQuantityFlag, AcrcConstant.MATCHED_QUANTITY_FLAG_YES)
                            ));
                    if (isFilter) {
                        sapQw.and(wrapper -> wrapper.eq(AcrcFormSapData::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_MATCHED)
                                .or(o -> o.eq(AcrcFormSapData::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH)
                                        // #8097 是否有量差改为：matched_quantity_flag-已匹配量差标记，0-未匹配有量差，1-已匹配无量差判断
                                        .eq(AcrcFormSapData::getMatchedQuantityFlag, AcrcConstant.MATCHED_QUANTITY_FLAG_YES)
                                ));
                    }
                    break;
                default:
                    // 标签页不合法时，返回空
                    return new ArrayList<>();
            }
            // 改为可变列表
            List<AcrcFormMarketData> marketData = marketDataService.list(marketQw);
            if (isFilter) {
                List<String> mrtlList = marketData.stream().map(AcrcFormMarketData::getMrtl).toList();
                // 获取SAP数据
                List<AcrcFormSapData> tmpSapList = sapDataService.list(sapQw);
                tmpSapList.stream()
                        .map(AcrcFormSapData::getMrtl)
                        .filter(mrtl -> !mrtlList.contains(mrtl))
                        .distinct()
                        .forEach(mrtl -> {
                            AcrcFormMarketData demoData = new AcrcFormMarketData();
                            demoData.setMrtl(mrtl);
                            marketData.add(demoData);
                        });
            }
            return marketData;
        }
        return new ArrayList<>();
    }

    @Override
    public List<String> searchMarketMrtlByPage(AcrcFormBatchHead batchHead, String tabType) {
        if (ObjectUtil.isNotNull(batchHead)) {
            AcrcFormMarketDataMapper marketDataMapper = (AcrcFormMarketDataMapper) marketDataService.getBaseMapper();

            if (AcrcConstant.ACCT_DATA_SOURCE_UNMATCH.equals(tabType)) {
                // 箱对账，待确认
                return getUnMarketMrtlByPage(marketDataMapper, batchHead);
            }
            if (AcrcConstant.ACCT_DATA_SOURCE_MATCHED.equals(tabType)) {
                // 箱对账，已匹配
                return getMarketedMrtlByPage(marketDataMapper, batchHead);
            }
        }
        return Collections.emptyList();
    }

    /**
     * @Description 查询待确认数据物料清掉
     * @param marketDataMapper 卖场数据mapper
     * @param batchHead 批次表头
     * @return java.util.List<java.lang.String>
     * @Author xinpu
     * @Date 2024-12-16 12:40
     */
    private List<String> getUnMarketMrtlByPage(AcrcFormMarketDataMapper marketDataMapper, AcrcFormBatchHead batchHead) {
        boolean isBox = MatchUtil.isBoxBatch(batchHead.getBalanceCompareNumberType());
        if (isBox) {
            // 箱对账，待确认
            return marketDataMapper.searchUnMarketMrtlByBoxPage(batchHead);
        }
        // 非箱对账，待确认
        return marketDataMapper.searchUnMarketMrtlByNotBoxPage(batchHead);
    }

    /**
     * @Description 查询已匹配数据物料清掉
     * @param marketDataMapper 卖场数据mapper
     * @param batchHead 批次表头
     * @return java.util.List<java.lang.String>
     * @Author xinpu
     * @Date 2024-12-16 12:41
     */
    private List<String> getMarketedMrtlByPage(AcrcFormMarketDataMapper marketDataMapper, AcrcFormBatchHead batchHead) {
        boolean isBox = MatchUtil.isBoxBatch(batchHead.getBalanceCompareNumberType());
        if (isBox) {
            // 箱对账，已匹配
            return marketDataMapper.searchMarketedMrtlByBoxPage(batchHead);
        }
        // 非箱对账，已匹配
        return marketDataMapper.searchMarketedMrtlByNotBoxPage(batchHead);
    }

    @Override
    public boolean matchDataByBatchNo(String businessId, List<String> msgList, List<DiffFormMatchDisDto> sapSingleData, List<DiffFormMatchDisDto> handledData) {
        try {
            if (handledData == null) {
                handledData = new ArrayList<>();
            }
            long begin = System.currentTimeMillis();
            // 保存日志
            String batchNo = getBatchNoByBusinessId(businessId);
            String msg = MessageFormat.format("根据对账批次号刷新匹配，对账批次号：{0}", batchNo);
            saveAcctLog(headService.searchHeadByBusinessId(businessId), "刷新匹配", AcrcConstant.MSG_TYPE_INFO, msg);
            List<AcrcFormSapData> initiateSapList = new ArrayList<>();
            boolean b = batchBizLogicService.handleWriteOff(batchNo, true, true, true, initiateSapList);
            if (CollUtil.isNotEmpty(sapSingleData) && CollUtil.isNotEmpty(initiateSapList)) {
                // 处理刷新匹配后加入对账批次的我司数据，转我司单边数据格式
                // 获取前端手工加入的我司单边数据：提单号-提单行项目号
                List<String> bolList = sapSingleData.stream()
                        .map(sapData -> String.join(AcrcConstant.STR_CONNECTOR, sapData.getBolNo(), sapData.getBolItemNo()))
                        .toList();
                // 物料映射表中存在的物料，已物料映射表的groupId作为临时物料
                final List<DiffFormMatchDisDto> tempList = new ArrayList<>();
                initiateSapList.stream()
                        .filter(item -> bolList.contains(String.join(AcrcConstant.STR_CONNECTOR, item.getBolNo(), item.getBolItemNo())))
                        .forEach(item -> {
                            DiffFormMatchDisDto displayData = new DiffFormMatchDisDto();
                            BeanUtils.copyProperties(item, displayData);
                            // 对账批次号
                            displayData.setBatchNo(null);
                            // 分组号
                            displayData.setGroup(null);
                            displayData.setGroupNo(null);
                            displayData.setCustomQuantityId(null);
                            // 加入对账规则时，要赋值手工匹配
                            displayData.setMtchMode(AcrcConstant.MATCH_TYPE_HAND);
                            // 理货状态：有系统发票说明已ZDF
                            displayData.setTallyStatus(StringUtils.isNotEmpty(item.getSysInvoice()) ? TallyConstant.TALLY_STATUS_YES_ZDF : TallyConstant.TALLY_STATUS_NO_ZDF);
                            displayData.setTallyStatusDesc(StringUtils.isNotEmpty(item.getSysInvoice()) ? TallyConstant.DESC_TALLY_STATUS_YES_ZDF : TallyConstant.DESC_TALLY_STATUS_NO_ZDF);
                            // 赋值唯一值：提单号，提单行项目号，系统发票，系统发票号，拆分标识
                            displayData.setItemId(String.join(AcrcRuleConstant.DELIMITER,
                                    item.getBolNo(), item.getBolItemNo(), item.getSysInvoice(), item.getInvoiceItem(), "" + item.getIsSplit()));
                            tempList.add(displayData);
                        });
                handledData.addAll(tempList);
            }
            log.error("调用对账平台刷新匹配功能-end，单据号：{}，耗时：{}ms", businessId, System.currentTimeMillis() - begin);
            return b;
        } catch (Exception e) {
            log.error("调用对账平台刷新匹配功能失败：", e);
            throw new ServiceException(MessageFormat.format("调用对账平台刷新匹配功能失败：{0}", e.getMessage()));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R handleBatchInventory(String businessId) {
        // 批量盘盈亏，生成一个空行项目的草稿
        InventoryFormVO formVo = new InventoryFormVO();
        CommCcpHead head = headService.searchHeadByBusinessId(businessId);
        // 表头数据
        CommCcpHead newHead = new CommCcpHead();
        BeanUtils.copyProperties(head, newHead);
        // 清空业务单号，修改业务类型编码和业务类型描述，赋值父业务单号
        newHead.setId(null);
        newHead.setBusinessId(null);
        newHead.setFlowInstanceId(null);
        newHead.setBusinessType(AcrcConstant.BUSINESS_TYPE_INVENTORY);
        // 新增标识：系统触发还是批量触发，系统触发赋值：sys，批量触发赋值：batch
        newHead.setAttr1(MatchConstant.INVENTORY_TYPE_BATCH);
        newHead.setParentBusinessId(head.getBusinessId());
        newHead.setParentProcessId(head.getFlowInstanceId());
        SysUser sysUser = acrcMdmService.queryCurrentUser();
        newHead.setApplicant(sysUser.getUserName());
        newHead.setApplicantTxt(sysUser.getUserFullName());
        newHead.setCreateBy(newHead.getApplicant());
        newHead.setCreateByTxt(newHead.getApplicantTxt());
        formVo.setHead(newHead);

        // 根据销售组织对应的公司编码，流程类型编码获取业务单号
        final String newBusinessId = processService.generateBusinessId(head);
        newHead.setBusinessId(newBusinessId);
        newHead.setProcType(AcrcProcTypeEnum.AR03.getProcType());
        newHead.setBusinessType(AcrcConstant.BUSINESS_TYPE_INVENTORY);
        newHead.setFormId(BatchFormUtils.getFormId(AcrcProcTypeEnum.AR03.getProcType(), AcrcConstant.BUSINESS_TYPE_INVENTORY));
        //补全开票方式信息
        BatchFormUtils.fillOutInvoiceMethod(newHead);
        headService.save(newHead);
        //保存公共草稿信息
        //保存草稿、CCP公共表字段
        boolean rs = processService.saveDraft(newHead, ProcessConstants.Status.APPL.getState());
        if (!rs) {
            // 如果发生错误，标记事务为回滚
            throw new ServiceException("调用创建批量盘盈亏草稿接口失败");
        }
        // 前台返回盘盈亏业务单号
        Map<String, Object> output = new HashMap<>();
        output.put("sjId", newHead.getBusinessId());
        // #5083 #5139 生产和测试环境的formId不一致，改为：根据业务类型动态取formId
        output.put("formId", newHead.getFormId());
        return R.ok(output, MessageFormat.format("盘盈亏创建成功，业务单号：{0}", newBusinessId));
    }

    @Override
    public List<AcrcFormSapData> searchNoTallyData(String batchNo, String balanceCompareNumberType, Map<String, MultiVauleFilterVo> filter) {
        // 获取所有系统发票为空的提单号：无系统发票的提单号
        // 构建过滤条件
        LambdaQueryWrapper<AcrcFormSapData> qw = MultiVauleFilterUtil.buildFilterConditions(filter, AcrcFormSapData.class);
        return sapDataService.list(qw.eq(AcrcFormSapData::getBatchNo, batchNo)
                .isNull(AcrcFormSapData::getSysInvoice)
                .orderByAsc(AcrcFormSapData::getGroupNo));
    }

    @Override
    public List<AcrcFormMarketDataDele> searchCancelData(String batchNo, String balanceCompareNumberType, Map<String, MultiVauleFilterVo> filter) {
        // 构建过滤条件
        LambdaQueryWrapper<AcrcFormMarketDataDele> qw = MultiVauleFilterUtil.buildFilterConditions(filter, AcrcFormMarketDataDele.class);
        return marketDataDeleService.list(qw
                .eq(AcrcFormMarketDataDele::getBatchNo, batchNo)
                .eq(AcrcFormMarketDataDele::getSlDataType, AcrcConstant.CUST_DATA_TYPE_SETTLEMENT)
                .orderByAsc(AcrcFormMarketDataDele::getGroupNo));
    }

    /**
     * @Description 处理未理货数据的对账岗
     * @param batchNo 对账批次号
     * @param output
     * @Author xinpu
     * @Date 2024-05-27 15:08
     */
    @Override
    public void handleTallyEmpname(String batchNo, List<DiffFormMatchDisDto> output) {
        if (output.stream().noneMatch(item -> TallyConstant.DESC_TALLY_STATUS_NO_ZDF.equals(item.getTallyStatusDesc()))) {
            // 没有未理货数据时，不需要更新理货岗
            return;
        }
        // 根据对账批次号获取未理货流程实例ID，默认取第一个，对账岗=未理货流程获取审批人
        List<CommCcpHead> tallyHeadList = headService.list(new LambdaQueryWrapper<CommCcpHead>()
                .eq(CommCcpHead::getBatchNo, batchNo)
                .eq(CommCcpHead::getBusinessType, TallyConstant.BUSINESS_TYPE)
                .isNotNull(CommCcpHead::getFlowInstanceId));
        if (CollUtil.isNotEmpty(tallyHeadList)) {
            List<String> approverList = new ArrayList<>();
            tallyHeadList.forEach(item -> {
                String flowInstanceId = item.getFlowInstanceId();
                List<FlowPreviewVo> flowPreviewVoList = processService.previewApprover(flowInstanceId);
                // 取第一个审批节点的作业编码
                if (CollUtil.isNotEmpty(flowPreviewVoList)) {
                    String taskNodeId = flowPreviewVoList.getFirst().getTaskNodeId();
                    approverList.addAll(flowPreviewVoList.stream()
                            .filter(voItem -> taskNodeId.equals(voItem.getTaskNodeId()))
                            .map(FlowPreviewVo::getCompletedByTxt).toList());
                }
            });
            if (CollUtil.isNotEmpty(approverList)) {
                List<String> handleApproverList = approverList.stream().distinct().toList();
                String handleStr = String.join(AcrcConstant.BALANCE_RULE_DELIMITER, handleApproverList);
                // 使用 | 拆分字符串
                String[] parts = handleStr.split("\\|");
                // 使用 LinkedHashSet 来保持插入顺序（如果需要）
                Set<String> uniqueNames = new HashSet<>();
                // 遍历拆分后的部分，并添加到 Set 中以去除重复项
                for (String part : parts) {
                    // 如果每个部分还包含逗号，可以进一步拆分它们
                    // 这里假设每个部分只包含一个名称，所以我们直接添加
                    for (String name : part.split(AcrcConstant.BALANCE_RULE_DELIMITER)) {
                        uniqueNames.add(name.trim()); // 去除可能的空格
                    }
                }
                output.forEach(item -> {
                    if (TallyConstant.DESC_TALLY_STATUS_NO_ZDF.equals(item.getTallyStatusDesc())) {
                        // 仅未ZDF的才赋值理货岗
                        item.setTallyEmpname(String.join(AcrcConstant.BALANCE_RULE_DELIMITER, uniqueNames));
                    }
                });
            }
        }
    }

    @Override
    public Map<String, Integer> getMatchCount(String businessId) {
        Map<String, Integer> output = new HashMap<>();
        // 待确认
        output.put(MatchConstant.TAB_TYPE_UNMATCH, 0);
        // 未开系统票
        output.put(MatchConstant.TAB_TYPE_TALLY, 0);
        // 已取消-待更新
        output.put(AcrcConstant.ACCT_DATA_SOURCE_CANCEL, 0);
        AcrcFormBatchHead batchHead = searchBatchHead(businessId);
        if (ObjectUtil.isNull(batchHead)) {
            return output;
        }
        String batchNo = batchHead.getBatchNo();
        // 对账数量比较类型
        boolean isBox = MatchUtil.isBoxBatch(batchHead.getBalanceCompareNumberType());
        // 1、待确认页签页，状态U的量差不为零的行数
        output.put(MatchConstant.TAB_TYPE_UNMATCH, marketDataService.list(new LambdaQueryWrapper<AcrcFormMarketData>()
                .select(AcrcFormMarketData::getGroupNo)
                .eq(AcrcFormMarketData::getBatchNo, batchNo)
                .eq(AcrcFormMarketData::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH)
                .eq(AcrcFormMarketData::getSlDataType, AcrcConstant.CUST_DATA_TYPE_SETTLEMENT)
                .ne(isBox, AcrcFormMarketData::getDiffMinAmt, BigDecimal.ZERO)
                .ne(!isBox, AcrcFormMarketData::getDiffAmt, BigDecimal.ZERO)
                .groupBy(AcrcFormMarketData::getGroupNo)).size()
        );
        // 2、已取消页签，客户数据已经标记删除：状态C的行数
        output.put(AcrcConstant.ACCT_DATA_SOURCE_CANCEL, marketDataDeleService.list(new LambdaQueryWrapper<AcrcFormMarketDataDele>()
                .select(AcrcFormMarketDataDele::getGroupNo)
                .eq(AcrcFormMarketDataDele::getBatchNo, batchNo)
                .eq(AcrcFormMarketDataDele::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_CANCEL)
                .eq(AcrcFormMarketDataDele::getSlDataType, AcrcConstant.CUST_DATA_TYPE_SETTLEMENT)
                .groupBy(AcrcFormMarketDataDele::getGroupNo)).size()
        );
        // 3、未开系统票页签，获取所有系统发票为空的提单号：无量差，无系统发票的提单号数量
        output.put(MatchConstant.TAB_TYPE_TALLY, sapDataService.list(new LambdaQueryWrapper<AcrcFormSapData>()
                .select(AcrcFormSapData::getBolNo)
                .eq(AcrcFormSapData::getBatchNo, batchNo)
                .isNull(AcrcFormSapData::getSysInvoice)
                .eq(isBox, AcrcFormSapData::getDiffMinAmt, BigDecimal.ZERO)
                .eq(!isBox, AcrcFormSapData::getDiffAmt, BigDecimal.ZERO)
                .groupBy(AcrcFormSapData::getBolNo)).size()
        );

        return output;
    }

    @Override
    public void deleteGroupSapData(String businessId, HandleMatchVo data) {
        // 1. 增强参数校验（明确校验失败的具体原因）
        CommCcpHead commHead = headService.searchHeadByBusinessId(businessId);
        if (commHead == null) {
            throw new ServiceException("单据号对应的公共表头信息不存在！");
        }

        if (data == null || CollUtil.isEmpty(data.getSapData())) {
            throw new ServiceException("待处理的数据不能为空！");
        }

        // 2. 流操作优化：直接收集为Set提升后续查找效率
        Set<Long> sapOriginIds = data.getSapData().stream()
                .filter(item -> null != item.getId() && AcrcConstant.DATA_CATG_SAP.equals(item.getDataSource()))
                .map(DiffFormMatchDisDto::getId)
                .collect(Collectors.toSet());

        if (sapOriginIds.isEmpty()) {
            throw new ServiceException("待处理的SAP数据不能为空(不能选择我司单边数据)！");
        }

        String batchNo = commHead.getBatchNo();
        List<AcrcFormSapData> batchSapList = sapDataService.queryFormSapDataFromMaster(
                batchNo, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH
        );

        if (CollUtil.isEmpty(batchSapList)) {
            log.warn("批次{}无待处理的未匹配SAP数据，跳过删除", batchNo);
            return;
        }

        // 3. 使用Set快速过滤目标数据（时间复杂度O(n)优化为O(1)）
        List<AcrcFormSapData> deleList = batchSapList.stream()
                .filter(sap -> sapOriginIds.contains(sap.getId()))
                .toList();

        if (deleList.isEmpty()) {
            log.warn("批次{}中未找到匹配的待删除SAP数据，IDs: {}", batchNo, sapOriginIds);
            return;
        }

        // 4. 构建删除请求对象
        AcrcBatchForm delData = new AcrcBatchForm();
        delData.setSapList(deleList);
        delData.setBatchNo(batchNo);

        try {
            if (acrcBatchFormService.deleteBatchForm(delData)) {
                // 5. 日志优化：记录关键摘要而非全量ID（防止日志膨胀）
                String msg = String.format("删除待确认页签分组内SAP数据，数量: %d，示例ID: %s",
                        deleList.size(),
                        deleList.stream().limit(5).map(AcrcFormSapData::getId).toList());
                saveAcctLog(commHead, "删除待确认SAP数据", AcrcConstant.MSG_TYPE_INFO, msg);
            }
        } catch (Exception e) {
            // 6. 异常细化：保留原始异常栈
            log.error("批次{}删除SAP数据失败，目标数据量: {}", batchNo, deleList.size(), e);
            throw new ServiceException("删除SAP数据失败!");
        }
    }

    @Override
    public List<DiffFormMatchDisDto> queryCustMergeDetail(String businessId, DiffFormMatchDisDto data) {
        if (ObjectUtil.isEmpty(data)) {
            return null;
        }
        AcrcFormBatchHead acrcFormBatchHead = searchBatchHead(businessId);
        String batchNo = acrcFormBatchHead.getBatchNo();
        String balanceCompareNumberType = acrcFormBatchHead.getBalanceCompareNumberType();
        Integer groupNo = data.getGroupNo();
        List<AcrcFormMarketData> marketDataList = getMarketDataByGroupNo(batchNo, Arrays.asList(groupNo));
        List<AcrcFormSapData> sapDataList = getSapDataByGroupNo(batchNo, Arrays.asList(groupNo));

        if (CollUtil.isEmpty(marketDataList)) {
            return null;
        }

        // 优化后的交集计算逻辑
        Set<BigDecimal> intersection = Collections.emptySet();
        if (CollUtil.isNotEmpty(sapDataList)) {
            // 获取 marketDataList 中所有 amtInbox 的值（去重）
            Set<BigDecimal> marketAmtInboxSet = marketDataList.stream()
                    .map(AcrcFormMarketData::getAmtInbox)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            // 获取 sapDataList 中所有 bolUnitNum 的值（去重）
            Set<BigDecimal> sapBolUnitNumSet = sapDataList.stream()
                    .map(AcrcFormSapData::getBolUnitNum)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            // 计算两个集合的交集
            intersection = marketAmtInboxSet.stream()
                    .filter(sapBolUnitNumSet::contains)
                    .collect(Collectors.toSet());
        }

        String rrDate = convertDate(data.getRrDate());
        List<AcrcFormMarketData> list = marketDataList.stream().filter(
                item -> StringUtils.equals(rrDate, convertDate(item.getRrDate()))).toList();
        if (CollUtil.isEmpty(list)) {
            return null;
        }

        // 查询匹配原因字典码
        Map<String, String> dicMatchReason = DictUtil.getDicData(DictConstant.MATCHING_REASON)
                .get(StringUtils.toCamelCase(DictConstant.MATCHING_REASON)).stream()
                .collect(Collectors.toMap(DicDataDto::getValue, DicDataDto::getLabel));
        List<DiffFormMatchDisDto> output = new ArrayList<>();
        for (AcrcFormMarketData mkt : list) {
            DiffFormMatchDisDto display = convertMarketDataToDisplayData(balanceCompareNumberType, mkt, dicMatchReason);
            if (!intersection.contains(mkt.getAmtInbox())) {
                display.setSumAmtInboxDiffColor(true);
            }

            display.setSumAmtInbox(mkt.getAmtInbox());
            output.add(display);
        }
        // 按照计算数量从大到小排序
        output.sort(Comparator.comparing(DiffFormMatchDisDto::getSumAmtInbox, Comparator.nullsLast(BigDecimal::compareTo)).reversed());
        return output;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public MatchDataResultDto deleteBatchSapData(String businessId, String nodeId, HandleMatchVo data) {
        MatchDataResultDto outputDto = new MatchDataResultDto();
        try {
            // 错误码默认失败
            outputDto.setErrorCode(MatchConstant.MATCH_ERROR_CODE_ERROR);

            // 判断：待处理数据的groupNo清单
            List<Integer> inputGroupNoList = data.getGroupNoList();
            // 一次性完成空值过滤和空检查
            List<Integer> groupNoList = Optional.ofNullable(inputGroupNoList)
                    .orElse(Collections.emptyList())
                    .stream()
                    .filter(Objects::nonNull)
                    .toList();

            if (groupNoList.isEmpty()) {
                outputDto.setErrorMsg("待处理数据中，缺少分组号信息!");
                return outputDto;
            }

            List<DiffFormMatchDisDto> sapData = data.getSapData();
            if (CollUtil.isEmpty(sapData)) {
                outputDto.setErrorMsg("待处理我方数据为空，不能处理！");
                return outputDto;
            }

            // 查询对账批次表头
            DiffFormBatchHead formBatchHead = diffBatchHeadService.searchBatchHead(businessId);
            // 对账批次号
            String batchNo = formBatchHead.getBatchNo();

            // 我方对账数据
            List<AcrcFormSapData> sapDataList = getSapDataByGroupNo(batchNo, groupNoList);

            //转换我司数据
            Set<Long> idSet = sapData.stream().map(DiffFormMatchDisDto::getId).collect(Collectors.toSet());
            List<AcrcFormSapData> deleList = sapDataList.stream().filter(
                    item -> idSet.contains(item.getId())).toList();
            if (CollUtil.isNotEmpty(deleList)) {
                AcrcBatchForm acrcBatchForm = new AcrcBatchForm();
                acrcBatchForm.setSapList(deleList);
                //从批次中删除
                boolean deleRs = acrcBatchFormService.deleteBatchForm(acrcBatchForm);

                //删除的数据需要记录表,自动匹配不能匹上，只能通过前端手动处理
                List<AcrcFormSapDataDele> sapDataDeleList = deleList.stream().map(item -> {
                    AcrcFormSapDataDele sapDataDele = new AcrcFormSapDataDele();
                    BeanUtils.copyProperties(item, sapDataDele);
                    return sapDataDele;
                }).toList();
                boolean saveDeleRs = sapDataDeleService.saveOrUpdateBatch(sapDataDeleList);

                if (deleRs && saveDeleRs) {
                    //对涉及到的分组进行重新匹配
                    List<String> msgList = new ArrayList<>();
                    List<AcrcFormSapData> initiateSapList = new ArrayList<>();
                    batchBizLogicService.matchDataByBatchNo(batchNo, msgList, false, initiateSapList, groupNoList, false);
                } else {
                    // 标记事务为回滚
                    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                    outputDto.setErrorMsg("删除批次中我司数据失败!");
                    return outputDto;
                }
            }
            outputDto.setCurStepFinished(BatchFormUtils.currentStepFinished(businessId, nodeId));
            outputDto.setErrorCode(MatchConstant.MATCH_ERROR_CODE_OK);
        } catch (Exception e) {
            log.error("处理待处理数据失败", e);
            throw new ServiceException("处理待处理数据失败!");
        }
        return outputDto;
    }

    @Override
    public MatchDataResultDto handleSingleSideMatch(String businessId, HandleSingleSideMatchVo data) {
        // #7697 无法匹配流程数据匹配优化
        // 数据准备
        List<AcrcFormMarketData> marketDataList = new ArrayList<>();
        List<AcrcFormSapData> sapDataList = new ArrayList<>();
        List<Integer> groupNoList = data.getGroupNoList();
        List<DiffFormMatchDisDto> sapData = data.getSapData();
        boolean hasMktData = false;
        // 查询对账批次表头，获取对账规则和对账数量比较类型
        AcrcFormBatchHead batchHead = searchBatchHead(businessId);
        if (batchHead == null) {
            throw new ServiceException("未找到对账批次表头!");
        }
        String batchNo = batchHead.getBatchNo();
        // 根据分组号查询卖场和我司数据
        if (CollUtil.isNotEmpty(groupNoList)) {
            marketDataList.addAll(getMarketDataByGroupNo(batchNo, groupNoList));
            hasMktData = CollUtil.isNotEmpty(marketDataList);
            List<AcrcFormSapData> sapDataByGroupNo = getSapDataByGroupNo(batchNo, groupNoList);
            if (CollUtil.isNotEmpty(sapDataByGroupNo)) {
                sapDataList.addAll(sapDataByGroupNo);
            }
        }
        // 过滤我方单边数据（分组号为空的为我司单边数据），转换并加入sapDataList
        if (CollUtil.isNotEmpty(sapData)) {
            sapData.stream()
                    .filter(item -> item != null && item.getGroupNo() == null)
                    .forEach(item -> {
                        AcrcFormSapData newSapItem = new AcrcFormSapData();
                        BeanUtils.copyProperties(item, newSapItem);
                        newSapItem.setBatchNo(batchNo);
                        newSapItem.setDelvoRemark(item.getComments());
                        newSapItem.setShippingAddr(item.getShippingAddr());
                        sapDataList.add(newSapItem);
                    });
        }
        // 校验：仅包含我司数据或者仅包含客户数据，否则报错
        boolean hasSapData = CollUtil.isNotEmpty(sapDataList);
        if (hasMktData && hasSapData) {
            throw new ServiceException("存在双方数据，不可单边数据匹配!");
        }
        if (!hasMktData && !hasSapData) {
            throw new ServiceException("未找到符合条件的待处理数据!");
        }
        MatchDataResultDto outputDto = new MatchDataResultDto();
        String balanceCompareNumberType = batchHead.getBalanceCompareNumberType();
        String balanceCompareAmountType = batchHead.getBalanceCompareAmountType();
        // 如果是提单单位对账，先做对账数据处理 2025-6-18 16:18:04-ymr
        boolean mtchByOrigin = isSameBolUnit(sapDataList)
                && StringUtils.equals(AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT, balanceCompareNumberType);
        if (hasSapData) {
            // 校验我司数据理货状态必须都为已ZDF
            // 过滤我司数据理货状态不为已ZDF的数据，即：没有发票号的
            List<String> noTallyBolNoList = sapDataList.stream().
                    filter(item -> StringUtils.isEmpty(item.getSysInvoice()))
                    .map(AcrcFormSapData::getBolNo).toList();
            if (CollUtil.isNotEmpty(noTallyBolNoList)) {
                throw new ServiceException(MessageFormat.format("提单：{0}未ZDF，无法匹配，请刷新理货状态为已ZDF后操作", noTallyBolNoList));
            }
            // 2.1.2.1、我司数据：先按客户采购订单号+物料号维度分组，校验每组对账数量/金额是否为0
            boolean checkNum = true;
            boolean checkAmount = true;
            Map<String, List<AcrcFormSapData>> sapGroupData = sapDataList.stream()
                    .collect(Collectors.groupingBy(item -> String.join(AcrcConstant.STR_CONNECTOR,
                            StringUtils.isNotEmpty(item.getNewPoNo()) ? item.getNewPoNo() : StringUtils.defaultIfEmpty(item.getPoNo(), ""),
                            StringUtils.defaultIfEmpty(item.getMrtl(), ""))));
            for (List<AcrcFormSapData> groupItems : sapGroupData.values()) {
                List<CompareDataDetailDTO> groupDetail = new ArrayList<>();
                groupItems.forEach(item -> groupDetail.add(
                        BatchFormUtils.assignCompareDetailFromSap(balanceCompareNumberType, item)));
                BigDecimal sumNum = mtchByOrigin
                        ? groupItems.stream().map(item -> NumberUtil.nullToZero(item.getSalesAmt())).reduce(BigDecimal.ZERO, BigDecimal::add)
                        : groupItems.stream().map(item -> NumberUtil.nullToZero(MatchUtil.getSapBatchAmt(balanceCompareNumberType, item))).reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal sumAmount = BatchFormUtils.getSumSapCompareAmt(balanceCompareAmountType, groupDetail);
                if (sumNum.compareTo(BigDecimal.ZERO) != 0) {
                    checkNum = false;
                }
                if (sumAmount.compareTo(BigDecimal.ZERO) != 0) {
                    checkAmount = false;
                }
            }
            if (!checkNum) {
                // 2.1.2.1.2、若存在不为0，校验所有勾选的我司数据的对账数量合计（不看采购单+物料）
                outputDto.setErrorCode(MatchConstant.MATCH_ERROR_CODE_CONFIRM);
                List<CompareDataDetailDTO> allDetail = new ArrayList<>();
                sapDataList.forEach(item -> allDetail.add(
                        BatchFormUtils.assignCompareDetailFromSap(balanceCompareNumberType, item)));
                BigDecimal totalNum = mtchByOrigin
                        ? sapDataList.stream().map(item -> NumberUtil.nullToZero(item.getSalesAmt())).reduce(BigDecimal.ZERO, BigDecimal::add)
                        : sapDataList.stream().map(item -> NumberUtil.nullToZero(MatchUtil.getSapBatchAmt(balanceCompareNumberType, item))).reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal totalAmount = BatchFormUtils.getSumSapCompareAmt(balanceCompareAmountType, allDetail);
                if (totalNum.compareTo(BigDecimal.ZERO) != 0) {
                    throw new ServiceException("我司对账数量合计不为0，不可单边数据匹配!");
                }
                if (totalAmount.compareTo(BigDecimal.ZERO) != 0) {
                    throw new ServiceException("金额合计不为0，不可单边数据匹配!");
                }
                outputDto.setErrorMsg("勾选数据客户采购的滚动号+物料号不完全一致，请确认是否进行单边数据匹配");
                return outputDto;
            }
            if (!checkAmount) {
                throw new ServiceException("按客户采购订单号+物料号维度，金额合计不为0，不可单边数据匹配!");
            }
            // 2.1.2.1.1、全部为0：赋分组号，数据进入已确认页签
            Integer newGroupNo = getNewSingleSideGroupNo(batchNo);
            sapDataList.forEach(item -> {
                item.setDiffAmt(BigDecimal.ZERO);
                item.setDiffMinAmt(BigDecimal.ZERO);
                item.setDiffMoney(BigDecimal.ZERO);
                item.setAcctNum(item.getSalesAmt());
                item.setGroupNo(newGroupNo);
                item.setVirtualNo("" + newGroupNo);
                item.setMtchKey(item.getVirtualNo());
                item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
                item.setMatchedSingleSideFlag(AcrcConstant.MATCHED_SINGLE_SIDE_FLAG_YES);
                item.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_MATCHED);
            });
            AcrcBatchForm acrcBatchForm = new AcrcBatchForm();
            acrcBatchForm.setSapList(sapDataList);
            acrcBatchForm.setBatchNo(batchNo);
            acrcBatchForm.setNoNeedHandle(false);
            try {
                acrcBatchFormService.saveOrUpdateBatchForm(acrcBatchForm);
            } catch (Exception e) {
                throw new ServiceException("保存对账数据失败");
            }
        }
        if (hasMktData) {
            // 2.1.2.2、客户数据：按对账规则字段维度分组，校验每组客户结算数量/金额是否为0
            boolean checkNum = true;
            boolean checkAmount = true;
            Map<String, List<AcrcFormMarketData>> marketGroupData = marketDataList.stream()
                    .collect(Collectors.groupingBy(AcrcFormMarketData::getMtchKey));
            for (List<AcrcFormMarketData> groupItems : marketGroupData.values()) {
                List<CompareDataDetailDTO> groupDetail = new ArrayList<>();
                groupItems.forEach(item -> groupDetail.add(BatchFormUtils.assignCompareDetailFromMkt(item)));
                BigDecimal sumNum = groupItems.stream()
                        .map(item -> NumberUtil.nullToZero(item.getAmtInbox())).reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal sumAmount = BatchFormUtils.getSumMktCompareAmt(balanceCompareAmountType, groupDetail);
                if (sumNum.compareTo(BigDecimal.ZERO) != 0) {
                    checkNum = false;
                }
                if (sumAmount.compareTo(BigDecimal.ZERO) != 0) {
                    checkAmount = false;
                }
            }
            if (!checkNum) {
                // ②若存在不为0的组，按物料维度校验所有勾选的客户数据的客户结算数量
                outputDto.setErrorCode(MatchConstant.MATCH_ERROR_CODE_CONFIRM);
                String balanceAccountRule = batchHead.getBalanceAccountRule();
                boolean checkNum2 = true;
                boolean checkAmount2 = true;
                Map<String, List<AcrcFormMarketData>> marketGroupData2 = marketDataList.stream()
                        .collect(Collectors.groupingBy(item -> switch (balanceAccountRule) {
                            case AcrcConstant.RULE_GOODS -> StringUtils.defaultIfEmpty(item.getGoods(), "");
                            case AcrcConstant.RULE_BAR_CODE -> StringUtils.defaultIfEmpty(item.getBarCode(), "");
                            default -> StringUtils.defaultIfEmpty(item.getMrtl(), "");
                        }));
                for (List<AcrcFormMarketData> groupItems2 : marketGroupData2.values()) {
                    List<CompareDataDetailDTO> groupDetail2 = new ArrayList<>();
                    groupItems2.forEach(item -> groupDetail2.add(BatchFormUtils.assignCompareDetailFromMkt(item)));
                    BigDecimal sumNum2 = groupItems2.stream()
                            .map(item -> NumberUtil.nullToZero(item.getAmtInbox())).reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal sumAmount2 = BatchFormUtils.getSumMktCompareAmt(balanceCompareAmountType, groupDetail2);
                    if (sumNum2.compareTo(BigDecimal.ZERO) != 0) {
                        checkNum2 = false;
                    }
                    if (sumAmount2.compareTo(BigDecimal.ZERO) != 0) {
                        checkAmount2 = false;
                    }
                }
                if (!checkNum2) {
                    throw new ServiceException("按物料维度，客户结算数量合计不为0，不可单边数据匹配!");
                }
                if (!checkAmount2) {
                    throw new ServiceException("按物料维度，存在金额合计不为0的数据，不可单边数据匹配!");
                }
                // ②第二轮校验通过（按物料维度数量/金额均为0），弹框确认后保存数据
                outputDto.setErrorMsg("勾选的客户数据比较的对账规则不一致，请确认是否进行单边数据匹配");
                // 注意：此处仅返回确认提示，实际保存由 confirmSingleSideMatch 接口处理
                return outputDto;
            }
            if (!checkAmount) {
                throw new ServiceException("金额合计不为0，不可单边数据匹配!");
            }
            // ①都为0：数据进入已确认页签
            if (CollUtil.isNotEmpty(marketDataList)) {
                Integer newGroupNo = getNewSingleSideGroupNo(batchNo);
                marketDataList.forEach(item -> {
                    item.setDiffAmt(BigDecimal.ZERO);
                    item.setDiffMinAmt(BigDecimal.ZERO);
                    item.setDiffMoney(BigDecimal.ZERO);
                    item.setAcctNum(item.getAmtInbox());
                    item.setGroupNo(newGroupNo);
                    item.setVirtualNo("" + newGroupNo);
                    item.setMtchKey(item.getVirtualNo());
                    item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
                    item.setMatchedSingleSideFlag(AcrcConstant.MATCHED_SINGLE_SIDE_FLAG_YES);
                    item.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_MATCHED);
                });
                marketDataService.updateBatchById(marketDataList);
            }
        }
        return outputDto;
    }

    @Override
    public void confirmSingleSideMatch(String businessId, HandleSingleSideMatchVo data) {
        boolean hasMktData = false;
        List<AcrcFormMarketData> marketDataList = new ArrayList<>();
        List<AcrcFormSapData> sapDataList = new ArrayList<>();
        // 校验1：仅包含我司数据或者仅包含客户数据，否则报错：存在双方数据，不可单边数据匹配
        List<Integer> groupNoList = data.getGroupNoList();
        List<DiffFormMatchDisDto> sapData = data.getSapData();
        boolean hasGroupNo = CollUtil.isNotEmpty(groupNoList);
        AcrcFormBatchHead batchHead = searchBatchHead(businessId);
        if (batchHead == null) {
            throw new ServiceException("未找到对账批次表头!");
        }
        String batchNo = batchHead.getBatchNo();
        // 根据分组号查询卖场和我司数据
        if (hasGroupNo) {
            // 查询卖场数据
            marketDataList.addAll(getMarketDataByGroupNo(batchNo, groupNoList));
            if (CollUtil.isNotEmpty(marketDataList)) {
                hasMktData = true;
            }
            List<AcrcFormSapData> sapDataByGroupNo = getSapDataByGroupNo(batchNo, groupNoList);
            if (CollUtil.isNotEmpty(sapDataByGroupNo)) {
                sapDataList.addAll(sapDataByGroupNo);
            }
        }
        if (CollUtil.isNotEmpty(sapData)) {
            // 过滤我方单边数据：待处理数据中分组号为空的为我司单边数据
            List<DiffFormMatchDisDto> unilateralSapData = sapData.stream()
                    .filter(item -> item.getGroupNo() == null).toList();
            unilateralSapData.forEach(item -> {
                if (item != null) {
                    // 转换为对账数据
                    AcrcFormSapData newSapItem = new AcrcFormSapData();
                    BeanUtils.copyProperties(item, newSapItem);
                    newSapItem.setBatchNo(batchNo);
                    newSapItem.setDelvoRemark(item.getComments());
                    newSapItem.setShippingAddr(item.getShippingAddr());
                    sapDataList.add(newSapItem);
                }
            });
        }
        boolean hasSapData = CollUtil.isNotEmpty(sapDataList);
        if (hasMktData && hasSapData) {
            throw new ServiceException("存在双方数据，不可单边数据匹配!");
        }
        if (!hasMktData && !hasSapData) {
            throw new ServiceException("未找到符合条件的待处理数据!");
        }

        // 获取当前的最小的分组号，从9999999开始-1
        if (CollUtil.isNotEmpty(sapDataList)) {
            Integer newGroupNo = getNewSingleSideGroupNo(batchNo);
            sapDataList.forEach(item -> {
                item.setDiffAmt(BigDecimal.ZERO);
                item.setDiffMinAmt(BigDecimal.ZERO);
                item.setDiffMoney(BigDecimal.ZERO);
                item.setAcctNum(item.getSalesAmt());
                item.setGroupNo(newGroupNo);
                item.setVirtualNo("" + newGroupNo);
                item.setMtchKey(item.getVirtualNo());
                item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
                item.setMatchedSingleSideFlag(AcrcConstant.MATCHED_SINGLE_SIDE_FLAG_YES);
                item.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_MATCHED);
            });
            // 保存和更新
            AcrcBatchForm acrcBatchForm = new AcrcBatchForm();
            acrcBatchForm.setSapList(sapDataList);
            acrcBatchForm.setBatchNo(batchNo);
            // 需要处理拆分和对账记录：注意：false才会处理
            acrcBatchForm.setNoNeedHandle(false);
            try {
                acrcBatchFormService.saveOrUpdateBatchForm(acrcBatchForm);
            } catch (Exception e) {
                throw new ServiceException("保存对账数据失败");
            }
        }

        if (CollUtil.isNotEmpty(marketDataList)) {
            // 取首行的分组号
            AcrcFormMarketData marketDataListFirst = marketDataList.getFirst();
            if (marketDataListFirst == null) {
                throw new ServiceException("卖场数据首行为空!");
            }
            Integer newGroupNo = getNewSingleSideGroupNo(batchNo);
            marketDataList.forEach(item -> {
                item.setDiffAmt(BigDecimal.ZERO);
                item.setDiffMinAmt(BigDecimal.ZERO);
                item.setDiffMoney(BigDecimal.ZERO);
                item.setAcctNum(item.getAmtInbox());
                item.setGroupNo(newGroupNo);
                item.setVirtualNo("" + newGroupNo);
                item.setMtchKey(item.getVirtualNo());
                item.setMatchedQuantityFlag(AcrcConstant.MATCHED_QUANTITY_FLAG_YES);
                item.setMatchedSingleSideFlag(AcrcConstant.MATCHED_SINGLE_SIDE_FLAG_YES);
                item.setSourceType(AcrcConstant.ACCT_DATA_SOURCE_MATCHED);
            });
            marketDataService.updateBatchById(marketDataList);
        }
    }

    private Integer getNewSingleSideGroupNo(String batchNo) {
        AcrcFormMarketData marketData = marketDataService.getOne(new LambdaQueryWrapper<AcrcFormMarketData>()
                .select(AcrcFormMarketData::getGroupNo)
                .eq(AcrcFormMarketData::getBatchNo, batchNo)
                .eq(AcrcFormMarketData::getMatchedSingleSideFlag, 1)
                .orderByAsc(AcrcFormMarketData::getGroupNo)
                .last("limit 1"));
        AcrcFormSapData sapData = sapDataService.getOne(new LambdaQueryWrapper<AcrcFormSapData>()
                .select(AcrcFormSapData::getGroupNo)
                .eq(AcrcFormSapData::getBatchNo, batchNo)
                .eq(AcrcFormSapData::getMatchedSingleSideFlag, 1)
                .orderByAsc(AcrcFormSapData::getGroupNo)
                .last("limit 1"));
        int minGroupNo = 9999999;
        if (marketData != null) {
            int minMktGroupNo = marketData.getGroupNo();
            minGroupNo = Math.min(minGroupNo, minMktGroupNo);
        }
        if (sapData != null) {
            int minSapGroupNo = sapData.getGroupNo();
            minGroupNo = Math.min(minGroupNo, minSapGroupNo);
        }
        return minGroupNo - 1;
    }

    private String convertDate(Date date) {
        return null != date ? DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD, date) : "";
    }

    @Override
    public List<AcrcFormSapData> getMatchDataForInventory(String batchNo, boolean isBox, List<Integer> inventoryGroupNoList) {
        // 查询已发票盘盈亏的数据
        // 未匹配source_typ=U-未匹配，且diffAmt差异数量<>0
        List<AcrcFormSapData> handleData = sapDataService.list(new LambdaQueryWrapper<AcrcFormSapData>()
                .eq(AcrcFormSapData::getBatchNo, batchNo)
                .eq(AcrcFormSapData::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH)
                .ne(isBox, AcrcFormSapData::getDiffMinAmt, BigDecimal.ZERO)
                .ne(!isBox, AcrcFormSapData::getDiffAmt, BigDecimal.ZERO)
                .orderByAsc(AcrcFormSapData::getId));
        if (CollUtil.isNotEmpty(inventoryGroupNoList)) {
            return handleData.stream().filter(item -> !inventoryGroupNoList.contains(item.getGroupNo())).toList();
        } else {
            return handleData;
        }
    }

    @Override
    public List<DiffFormMatchDisDto> searchSapUnilateralData(SapUnilateralDataVo data) {
        List<DiffFormMatchDisDto> output = new ArrayList<>();
        String businessId = data.getBusinessId();
        if (StringUtils.isEmpty(businessId)) {
            return output;
        }
        // 查询条件判断：
        // 基本过滤条件：物料号，物料描述，采购订单号，提单号
        Map<String, MultiVauleFilterVo> filter = data.getFilter();
        List<String> includeMrtlList = new ArrayList<>();
        List<String> excludeMrtlList = new ArrayList<>();
        List<String> includeMrtLTxtList = new ArrayList<>();
        List<String> excludeMrtLTxtList = new ArrayList<>();
        List<String> includePoNoList = new ArrayList<>();
        List<String> excludePoNoList = new ArrayList<>();
        List<String> includeBolNoList = new ArrayList<>();
        List<String> excludeBolNoList = new ArrayList<>();

        // 使用Java 8 Stream API优化代码可读性和性能
        Map<String, MultiVauleFilterVo> inCloudMap = new HashMap<>();
        Map<String, MultiVauleFilterVo> exCloudMap = new HashMap<>();
        if (CollUtil.isNotEmpty(filter)) {
            filter.entrySet().stream()
                    .filter(entry -> MultiVauleFilterUtil.isFilterValueNotEmpty(entry.getValue(), entry.getValue().getFilterValues()))
                    .forEach(entry -> {
                        String filterType = entry.getValue().getFilterType();
                        String key = entry.getKey();
                        if (MultiVauleFilterConstant.FILTER_TYPE_EXCLUDE.equals(filterType)) {
                            exCloudMap.put(key, entry.getValue());
                        } else {
                            inCloudMap.put(key, entry.getValue());
                        }
                    });

            if (CollUtil.isNotEmpty(inCloudMap)) {
                // 物料
                String tempFieldName = FieldUtils.getFieldName(AcrcFormSapData::getMrtl);
                MultiVauleFilterVo tempMultiVauleFilterVo = inCloudMap.get(tempFieldName);
                if (ObjectUtil.isNotNull(tempMultiVauleFilterVo)) {
                    tempMultiVauleFilterVo.getFilterValues().stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> includeMrtlList.add(item.toString()));
                }
                // 物料描述
                tempFieldName = FieldUtils.getFieldName(AcrcFormSapData::getMrtlTxt);
                tempMultiVauleFilterVo = inCloudMap.get(tempFieldName);
                if (ObjectUtil.isNotNull(tempMultiVauleFilterVo)) {
                    tempMultiVauleFilterVo.getFilterValues().stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> includeMrtLTxtList.add(item.toString()));
                }
                // 客户采购订单号
                tempFieldName = FieldUtils.getFieldName(AcrcFormSapData::getPoNo);
                tempMultiVauleFilterVo = inCloudMap.get(tempFieldName);
                if (ObjectUtil.isNotNull(tempMultiVauleFilterVo)) {
                    tempMultiVauleFilterVo.getFilterValues().stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> includePoNoList.add(item.toString()));
                }
                // 提单号
                tempFieldName = FieldUtils.getFieldName(AcrcFormSapData::getBolNo);
                tempMultiVauleFilterVo = inCloudMap.get(tempFieldName);
                if (ObjectUtil.isNotNull(tempMultiVauleFilterVo)) {
                    tempMultiVauleFilterVo.getFilterValues().stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> includeBolNoList.add(item.toString()));
                }
            }
            if (CollUtil.isNotEmpty(exCloudMap)) {
                // 物料
                String tempFieldName = FieldUtils.getFieldName(AcrcFormSapData::getMrtl);
                MultiVauleFilterVo tempMultiVauleFilterVo = exCloudMap.get(tempFieldName);
                if (ObjectUtil.isNotNull(tempMultiVauleFilterVo)) {
                    tempMultiVauleFilterVo.getFilterValues().stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> excludeMrtlList.add(item.toString()));
                }
                // 物料描述
                tempFieldName = FieldUtils.getFieldName(AcrcFormSapData::getMrtlTxt);
                tempMultiVauleFilterVo = exCloudMap.get(tempFieldName);
                if (ObjectUtil.isNotNull(tempMultiVauleFilterVo)) {
                    tempMultiVauleFilterVo.getFilterValues().stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> excludeMrtLTxtList.add(item.toString()));
                }
                // 客户采购订单号
                tempFieldName = FieldUtils.getFieldName(AcrcFormSapData::getPoNo);
                tempMultiVauleFilterVo = exCloudMap.get(tempFieldName);
                if (ObjectUtil.isNotNull(tempMultiVauleFilterVo)) {
                    tempMultiVauleFilterVo.getFilterValues().stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> excludePoNoList.add(item.toString()));
                }
                // 提单号
                tempFieldName = FieldUtils.getFieldName(AcrcFormSapData::getBolNo);
                tempMultiVauleFilterVo = exCloudMap.get(tempFieldName);
                if (ObjectUtil.isNotNull(tempMultiVauleFilterVo)) {
                    tempMultiVauleFilterVo.getFilterValues().stream()
                            .filter(Objects::nonNull)
                            .forEach(item -> excludeBolNoList.add(item.toString()));
                }
            }
        }

        // 获取排除提单清单
        List<MatchExcludedBolsVo> excludedBols = data.getExcludedBols();
        if (excludedBols == null) {
            excludedBols = new ArrayList<>();
        }
        List<String> excludedBolList = new ArrayList<>(excludedBols.stream()
                .map(item -> String.join(AcrcConstant.BALANCE_RULE_DELIMITER, item.getBolNo(), item.getBolItemNo(), item.getSysInvoice())).toList());
        String strYes = MessageUtil.getMessage("yes");
        String strNo = MessageUtil.getMessage("no");
        // 先查询表头数据和查询物料映射数据，获取：销售组织，事业部，客户编码
        AcrcFormBatchHead batchHead = searchBatchHead(data.getBusinessId());
        // 根据对账批次号，销售组织，事业部，客户编码，是否判断PGI日期获取SAP待对账数据
        BaseBatchVO batchFilter = new BaseBatchVO();
        batchFilter.setBatchNo(batchHead.getBatchNo());
        batchFilter.setSalesOrg(batchHead.getSalesOrg());
        batchFilter.setCust(batchHead.getCust());
        batchFilter.setBu(batchHead.getBu());
        // 是否判断PGI日期，此场景不需要判断PGI日期
        batchFilter.setJudgePgiDate(0);
        batchFilter.setBukrs(batchHead.getCpyToSo());
        batchFilter.setExcludeSapZeroAmt(true);
        batchFilter.setIsAllowDirectInvoice(CommonConstants.NO_FLAG);
        try {
            List<AcrcFormSapData> handleSapData = new ArrayList<>(sapDataService.querySapBasisData(batchFilter));
            //处理zdf，优先处理zdf数据，zdf相关字段需要显示成和原提单一致，必须在方法前处理，否则数量会有问题
            BatchFormUtils.disposeZdf(batchHead.getCpyToSo(), handleSapData);
            if (CollUtil.isNotEmpty(handleSapData)) {
                // 基本过滤条件：物料号，物料描述，采购订单号，提单号
                Predicate<AcrcFormSapData> condition = item ->
                        !excludedBolList.contains(String.join(AcrcConstant.BALANCE_RULE_DELIMITER, item.getBolNo(), item.getBolItemNo(), item.getSysInvoice()))
                                && (CollUtil.isEmpty(includeMrtlList) || includeMrtlList.contains(item.getMrtl()))
                                && (CollUtil.isEmpty(includeMrtLTxtList) || includeMrtLTxtList.stream().anyMatch(filterMrtlTxt -> item.getMrtlTxt().contains(filterMrtlTxt)))
                                && (CollUtil.isEmpty(includePoNoList) || includePoNoList.contains(item.getPoNo()) || includePoNoList.contains(item.getNewPoNo()))
                                && (CollUtil.isEmpty(includeBolNoList) || includeBolNoList.contains(item.getBolNo()))
                                && (CollUtil.isEmpty(excludeMrtlList) || !excludeMrtlList.contains(item.getMrtl()))
                                && (CollUtil.isEmpty(excludeMrtLTxtList) || excludeMrtLTxtList.stream().noneMatch(filterMrtlTxt -> item.getMrtlTxt().contains(filterMrtlTxt)))
                                && (CollUtil.isEmpty(excludePoNoList) || !(excludePoNoList.contains(item.getPoNo()) || excludePoNoList.contains(item.getNewPoNo())))
                                && (CollUtil.isEmpty(excludeBolNoList) || !excludeBolNoList.contains(item.getBolNo()));

                // 过滤
                List<AcrcFormSapData> handleData = handleSapData.stream().filter(condition).toList();
                if (CollUtil.isNotEmpty(handleData)) {
                    // 对账数量比较类型
                    String balanceCompareNumberType = batchHead.getBalanceCompareNumberType();
                    // 取物料映射数据
                    List<DiffCfgMrtlMap> mrtlMapsList = mrtlMapService.searchMrtlMap(batchHead.getSalesOrg(), batchHead.getBu(), batchHead.getCust());
                    Map<String, String> tempMrtlMap = new HashMap<>();
                    // 物料映射表中获取映射物料
                    if (CollUtil.isNotEmpty(mrtlMapsList)) {
                        Map<Integer, List<DiffCfgMrtlMap>> groupIdCfgcollect = mrtlMapsList.stream()
                                .collect(Collectors.groupingBy(DiffCfgMrtlMap::getGroupId));
                        // 按物料映射，赋值临时物料
                        groupIdCfgcollect.forEach((k, v) -> {
                            String tempMrtl = v.getFirst().getMrtl();
                            v.forEach(item -> tempMrtlMap.put(item.getMrtl(), tempMrtl));
                        });
                    }
                    // 物料映射表中存在的物料，已物料映射表的groupId作为临时物料
                    for (AcrcFormSapData item : handleData) {
                        DiffFormMatchDisDto displayData = new DiffFormMatchDisDto();
                        BeanUtils.copyProperties(item, displayData);
                        // 对账批次号
                        displayData.setBatchNo(null);
                        // 分组号
                        displayData.setGroup(null);
                        displayData.setGroupNo(null);
                        displayData.setCustomQuantityId(null);
                        // 加入对账规则时，要赋值手工匹配
                        displayData.setMtchMode(AcrcConstant.MATCH_TYPE_HAND);
                        // 理货状态，更改为数据状态，提单类型为**02的：未ZDF和已ZDF，否则：未开系统票和已开系统票
                        String tallyStatus = StringUtils.isNotEmpty(item.getSysInvoice()) ? TallyConstant.TALLY_STATUS_YES_ZDF : TallyConstant.TALLY_STATUS_NO_ZDF;
                        displayData.setTallyStatus(tallyStatus);
                        displayData.setTallyStatusDesc(MatchUtil.getTallyStatusDesc(item.getLfart(), tallyStatus));
                        // 对账数量
                        displayData.setAcctNum(MatchUtil.getSapBatchAmt(balanceCompareNumberType, item));
                        // 虚拟物料号
                        displayData.setTempMrtl(tempMrtlMap.getOrDefault(displayData.getMrtl(), displayData.getMrtl()));
                        // 赋值唯一值：提单号，提单行项目号，系统发票，系统发票号，拆分标识
                        displayData.setItemId(String.join(AcrcRuleConstant.DELIMITER,
                                item.getBolNo(), item.getBolItemNo(), item.getSysInvoice(), item.getInvoiceItem(), "" + item.getIsSplit()));
                        // 我司单边数据，没用物料转换系数的，不允许勾选：1代表没有关系，2-不可选择
                        displayData.setMrtlAvailableTxt(strYes);
                        if (item.getNoTransRelation() != null && item.getNoTransRelation() == 1
                                && !StringUtils.equals(AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT, balanceCompareNumberType)) {
                            displayData.setSelectStatus(2);
                            displayData.setMrtlAvailableTxt(strNo);
                        }
                        // 分组号+提单+提单行项目+系统发票+系统发票行项目
                        displayData.setUniqueCode(String.join(AcrcConstant.BALANCE_RULE_DELIMITER,
                                displayData.getBolNo(), displayData.getBolItemNo(), displayData.getSysInvoice(), displayData.getInvoiceItem()));
                        output.add(displayData);
                    }
                    // 按虚拟物料，第一合并标识分组号， PIG日期, ZDF日期
                    output.sort(Comparator.comparing(DiffFormMatchDisDto::getTempMrtl, Comparator.nullsLast(String::compareTo))
                            .thenComparing(DiffFormMatchDisDto::getPgiDate, Comparator.nullsLast(Date::compareTo))
                            .thenComparing(DiffFormMatchDisDto::getZdfDate, Comparator.nullsLast(Date::compareTo))
                    );
                }
            }
            return output;
        } catch (Exception e) {
            log.error("查询我方单边数据失败：{}", e.getMessage());
            throw new ServiceException("查询我方单边数据失败");
        }
    }

    @Override
    public List<Integer> searchInventoryGroupNo(String batchNo) {
        List<Integer> output = new ArrayList<>();
        // 先查询发起盘盈亏的业务单号，只需要查询系统发起的，且流程状态非作废的
        List<String> handleBusList = headService.list(new LambdaQueryWrapper<CommCcpHead>()
                        .select(CommCcpHead::getBusinessId)
                        .eq(CommCcpHead::getBatchNo, batchNo)
                        .eq(CommCcpHead::getBusinessType, AcrcConstant.BUSINESS_TYPE_INVENTORY)
                        .eq(CommCcpHead::getAttr1, MatchConstant.INVENTORY_TYPE_SYS))
                .stream()
                .map(CommCcpHead::getBusinessId).toList();
        if (CollUtil.isNotEmpty(handleBusList)) {
            List<String> businessIdList = new ArrayList<>(handleBusList);
            // 查询流程状态
            try {
                List<FlowInstance> flowInstances = acrcMdmService.queryProcStatusMap(businessIdList);
                // 移除作废状态的业务单号
                flowInstances.forEach(item -> {
                    if (ProcessConstants.Status.CANCELED.getState().equals(item.getStatus())) {
                        businessIdList.remove(item.getBusinessId());
                    }
                });
            } catch (Exception e) {
                log.error(e.getMessage());
            }

            if (CollUtil.isNotEmpty(businessIdList)) {
                DiffFormInventoryItemMapper baseMapper = (DiffFormInventoryItemMapper) inventoryItemService.getBaseMapper();
                ListUtil.partition(businessIdList, 1000)
                        .forEach(subList -> {
                            List<Integer> tempList = baseMapper.searchNoWriteBackGroupNo(subList);
                            if (CollUtil.isNotEmpty(tempList)) {
                                output.addAll(tempList);
                            }
                        });
            }
        }
        return output;
    }

    @Override
    public R refreshTallyStatus(String businessId) {
        String batchNo = getBatchNoByBusinessId(businessId);
        String msg = MessageFormat.format("根据对账批次号刷新理货状态，对账批次号：{0}", batchNo);
        saveAcctLog(headService.searchHeadByBusinessId(businessId), "刷新理货状态", AcrcConstant.MSG_TYPE_INFO, msg);
        try {
            batchBizLogicService.refreshInvoiceZdf(batchNo, false);
            return R.ok(null, "刷新理货状态成功");
        } catch (Exception e) {
            return R.fail("刷新理货状态失败");
        }
    }

    @Override
    public R verifyEndProc(String businessId) {
        // 1、未匹配页签客户结算数量列合计为0：状态U的量差都为0
        // 2、已取消页签的客户数据已经标记删除：状态C的都已标记删除
        // 3、未理货页签无数据：我司数据都有系统发票号
        // 查询对账批次号
        AcrcFormBatchHead batchHead = searchBatchHead(businessId);
        if (ObjectUtil.isNull(batchHead)) {
            return R.fail("未查询到对账批次号");
        }
        List<String> errorMsgList = new ArrayList<>();
        String batchNo = batchHead.getBatchNo();
        // 对账数量比较类型
        boolean isBox = MatchUtil.isBoxBatch(batchHead.getBalanceCompareNumberType());

        // 1、未匹配页签客户结算数量列合计为0：状态U的量差都为0
//        List<AcrcFormMarketData> unMatchedData = marketDataService.list(new LambdaQueryWrapper<AcrcFormMarketData>()
//                .select(AcrcFormMarketData::getGroupNo)
//                .eq(AcrcFormMarketData::getBatchNo, batchNo)
//                .eq(AcrcFormMarketData::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH)
//                .eq(AcrcFormMarketData::getSlDataType, AcrcConstant.CUST_DATA_TYPE_SETTLEMENT)
//                .ne(isBox, AcrcFormMarketData::getDiffMinAmt, BigDecimal.ZERO)
//                .ne(!isBox, AcrcFormMarketData::getDiffAmt, BigDecimal.ZERO)
//                .groupBy(AcrcFormMarketData::getGroupNo));
//        if (CollUtil.isNotEmpty(unMatchedData)) {
//            errorMsgList.add("当前批次还存在【待确认】数据，请继续处理完成");
//        }

        List<AcrcFormMarketData> unMatchedData = marketDataService.list(new LambdaQueryWrapper<AcrcFormMarketData>()
                .eq(AcrcFormMarketData::getBatchNo, batchNo)
                .eq(AcrcFormMarketData::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_UNMATCH)
                .eq(AcrcFormMarketData::getSlDataType, AcrcConstant.CUST_DATA_TYPE_SETTLEMENT));
        if (CollUtil.isNotEmpty(unMatchedData) && unMatchedData.stream().anyMatch(
                item -> (isBox && 0 != NumberUtil.nullToZero(item.getDiffMinAmt()).compareTo(BigDecimal.ZERO))
                        || (!isBox && 0 != NumberUtil.nullToZero(item.getDiffAmt()).compareTo(BigDecimal.ZERO))
                        || (0 != NumberUtil.nullToZero(item.getAmtInbox()).compareTo(BigDecimal.ZERO)
                        && 0 == NumberUtil.nullToZero(item.getAcctNum()).compareTo(BigDecimal.ZERO)))) {
            errorMsgList.add("当前批次还存在【待确认】数据，请继续处理完成");
        }

        // 3、未理货页签无数据：获取所有系统发票为空的提单号：无量差，无系统发票的提单号
        List<AcrcFormSapData> checkTallyData = sapDataService.list(new LambdaQueryWrapper<AcrcFormSapData>()
                .select(AcrcFormSapData::getBolNo)
                .eq(AcrcFormSapData::getBatchNo, batchNo)
                .isNull(AcrcFormSapData::getSysInvoice)
                .eq(isBox, AcrcFormSapData::getDiffMinAmt, BigDecimal.ZERO)
                .eq(!isBox, AcrcFormSapData::getDiffAmt, BigDecimal.ZERO)
                .groupBy(AcrcFormSapData::getBolNo));
        if (CollUtil.isNotEmpty(checkTallyData)) {
            errorMsgList.add("当前批次还存在【未开系统票】数据，请继续处理完成");
        }

        if (CollUtil.isNotEmpty(errorMsgList)) {
            return R.fail(errorMsgList.toString());
        }
        // 2、已取消页签的客户数据已经标记删除：状态C的都已标记删除
        List<AcrcFormMarketDataDele> handleCancleData = marketDataDeleService.list(new LambdaQueryWrapper<AcrcFormMarketDataDele>()
                .select(AcrcFormMarketDataDele::getGroupNo, AcrcFormMarketDataDele::getIsDelete)
                .eq(AcrcFormMarketDataDele::getBatchNo, batchNo)
                .eq(AcrcFormMarketDataDele::getSourceType, AcrcConstant.ACCT_DATA_SOURCE_CANCEL)
                .eq(AcrcFormMarketDataDele::getSlDataType, AcrcConstant.CUST_DATA_TYPE_SETTLEMENT)
                .groupBy(AcrcFormMarketDataDele::getGroupNo));

        if (CollUtil.isNotEmpty(handleCancleData)) {
            List<Integer> errorGroupNoCancle = handleCancleData.stream()
                    .map(AcrcFormMarketDataDele::getGroupNo).distinct().toList();
            if (CollUtil.isNotEmpty(errorGroupNoCancle)) {
                return R.ok(false, "已取消页签存在数据状态为待更新的数据，请确认当前批次中是否已包含最新的客户数据");
            }
        }

        return R.ok(true, "无法匹配流程，校验通过");
    }

    /**
     * @Description 保存对账数据操作日志
     * @param commCcpHead 公共表头
     * @param operationType 操作类型
     * @param msgType 消息类型
     * @param msg 消息
     * @Author xinpu
     * @Date 2024-11-01 16:43
     */
    private void saveAcctLog(@NotNull CommCcpHead commCcpHead, String operationType, String msgType, String msg) {
        if (StringUtils.isNotEmpty(msg) && msg.length() > 1500) {
            msg = msg.substring(0, 1500);
        }
        AcrcFormOperationLog opLog = new AcrcFormOperationLog();
        opLog.setBusinessId(commCcpHead.getBusinessId());
        opLog.setBatchNo(commCcpHead.getBatchNo());
        opLog.setProcType(AcrcConstant.PROC_TYPE_MATCH);
        opLog.setProcTypeTxt(AcrcConstant.PROC_TYPE_MATCH_TXT);
        opLog.setOperateType(operationType);
        opLog.setMsgType(msgType);
        opLog.setMessage(msg);
        operationLogService.saveAcctLog(opLog);
    }

    /**
     * @MethodName: isSameBolUnit
     * @Description: 判断我司数据是否是同一提单单位
     * @Author: yangmingrui
     * @Date: 2025/9/23 17:15
     * @param: sapDataList
     * @return: boolean
     */
    private boolean isSameBolUnit(List<AcrcFormSapData> sapDataList) {
        if (CollUtil.isEmpty(sapDataList)) {
            return false;
        }
        String firstUnit = sapDataList.getFirst().getSalesUnit();
        return sapDataList.stream()
                .allMatch(data -> StringUtils.equals(firstUnit, data.getSalesUnit()));
    }

    /**
     * @MethodName: originNumberDiff
     * @Description: 判断原始数量差异
     * @Author: yangmingrui
     * @Date: 2025/9/23 21:03
     * @param: marketDataList
     * @param: sapDataList
     * @return: java.math.BigDecimal
     */
    private BigDecimal originNumberDiff(List<AcrcFormMarketData> marketDataList, List<AcrcFormSapData> sapDataList) {
        BigDecimal diffAmt;
        // 合计卖场数量
        BigDecimal sumMarketAmt = marketDataList.stream()
                .map(item -> NumberUtil.nullToZero(item.getAmtInbox()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        // 合计我方数量

        if (CollUtil.isNotEmpty(sapDataList)) {
            BigDecimal sumSapAmt = sapDataList.stream()
                    .map(item -> NumberUtil.nullToZero(item.getSalesAmt()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            // 差异数量=卖场对账数量-我方对账数量。
            diffAmt = sumMarketAmt.subtract(sumSapAmt);
        } else {
            // 我司单边数据时，差异数量=卖场对账数量合计
            diffAmt = sumMarketAmt;
        }

        return diffAmt;
    }
}
