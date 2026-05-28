package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.*;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.AcrcRptConstant;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.AcrcFormDiscountFee;
import cn.wilmar.acrc.domain.AcrcFormSettlementData;
import cn.wilmar.acrc.domain.dto.AcrcBatchData;
import cn.wilmar.acrc.domain.dto.AcrcBatchMarketData;
import cn.wilmar.acrc.domain.dto.AcrcBatchSapData;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import cn.wilmar.acrc.domain.vo.BaseBatchVO;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.acrc.util.MatchUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.constant.MultiVauleFilterConstant;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.MultiVauleFilterUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 对账报表服务
 * @date 2024/4/25 11:43
 */
@Service
@Slf4j
public class AcrcRptServiceImpl implements IAcrcRptService {
    private final IAcrcFormBatchHeadService acrcFormBatchHeadService;

    private final IAcrcFormSapDataService acrcFormSapDataService;

    private final IAcrcFormMarketDataService acrcFormMarketDataService;

    private final IAcrcMdmService mdmService;

    private final ThreadPoolTaskExecutor acrcTaskExecutor;

    private final IAcrcCustDataService custDataService;

    private final IAcrcFormMarketDataDeleService acrcFormMarketDataDeleService;

    private final IAcrcFormSettlementDataService acrcFormSettlementDataService;

    private final IAcrcFormDiscountFeeService acrcFormDiscountFeeService;

    private final IAcrcBatchBizLogicService batchBizLogicService;

    private final IAcrcFormRuleService acrcFormRuleService;

    @Autowired
    public AcrcRptServiceImpl(IAcrcFormBatchHeadService acrcFormBatchHeadService,
                              IAcrcFormSapDataService acrcFormSapDataService,
                              IAcrcFormMarketDataService acrcFormMarketDataService,
                              IAcrcMdmService mdmService,
                              @Qualifier("acrcTaskExecutor") ThreadPoolTaskExecutor acrcTaskExecutor,
                              IAcrcCustDataService custDataService,
                              IAcrcFormMarketDataDeleService acrcFormMarketDataDeleService,
                              IAcrcFormSettlementDataService acrcFormSettlementDataService,
                              IAcrcFormDiscountFeeService acrcFormDiscountFeeService,
                              IAcrcBatchBizLogicService batchBizLogicService,
                              IAcrcFormRuleService acrcFormRuleService) {
        this.acrcFormBatchHeadService = acrcFormBatchHeadService;
        this.acrcFormSapDataService = acrcFormSapDataService;
        this.acrcFormMarketDataService = acrcFormMarketDataService;
        this.mdmService = mdmService;
        this.acrcTaskExecutor = acrcTaskExecutor;
        this.custDataService = custDataService;
        this.acrcFormMarketDataDeleService = acrcFormMarketDataDeleService;
        this.acrcFormSettlementDataService = acrcFormSettlementDataService;
        this.acrcFormDiscountFeeService = acrcFormDiscountFeeService;
        this.batchBizLogicService = batchBizLogicService;
        this.acrcFormRuleService = acrcFormRuleService;
    }

    @Slave
    @Override
    public AcrcBatchData listAcrcBatchData(Map<String, MultiVauleFilterVo> filter) {
        AcrcBatchData acrcBatchData = new AcrcBatchData();
        String acctStatus = getAcctStatusFilter(filter);
        Map<String, MultiVauleFilterVo> baseFilter = dealFilter(new HashMap<>(filter));
        LambdaQueryWrapper<AcrcFormBatchHead> formBatchHeadLqw = MultiVauleFilterUtil.buildFilterConditions(baseFilter, AcrcFormBatchHead.class);
        List<AcrcFormBatchHead> batchHeadList = acrcFormBatchHeadService.list(formBatchHeadLqw);

        if (CollUtil.isNotEmpty(batchHeadList)) {
            List<String> batchNoList = batchHeadList.stream().map(AcrcFormBatchHead::getBatchNo).toList();
            List<AcrcBatchSapData> sapDataList = new ArrayList<>();
            List<AcrcBatchMarketData> marketDataList = new ArrayList<>();
            Map<String, String> acctDataSource = mdmService.loadDictDataMap(DictConstant.ACCT_DATA_SOURCE);

            // 声明任务变量
            CompletableFuture<Void> batchDataTask = null;
            CompletableFuture<Void> marketDataTask = null;
            CompletableFuture<List<AcrcFormMarketDataDele>> unAcctMktTask = null;

            // 根据acctStatus决定执行哪些任务0-对账中；1-对账完成；3-未对账；4-标记删除；
            boolean shouldRunSapMarket = acctStatus == null
                    || AcrcRptConstant.ACRC_RPT_ACCT_STATUS_ACCTING.equals(acctStatus)
                    || AcrcRptConstant.ACRC_RPT_ACCT_STATUS_COMPLETE.equals(acctStatus);
            boolean shouldRunUnacct = acctStatus == null
                    || AcrcRptConstant.ACRC_RPT_ACCT_STATUS_UNACCT.equals(acctStatus)
                    || AcrcRptConstant.ACRC_RPT_ACCT_STATUS_DELETE.equals(acctStatus);

            if (shouldRunSapMarket) {
                // 执行SAP数据任务
                LambdaQueryWrapper<AcrcFormSapData> formSapLqw = MultiVauleFilterUtil.buildFilterConditions(baseFilter, AcrcFormSapData.class);
                batchDataTask = CompletableFuture
                        .supplyAsync(() -> acrcFormSapDataService.list(formSapLqw.in(CollUtil.isNotEmpty(batchNoList), AcrcFormSapData::getBatchNo, batchNoList)), acrcTaskExecutor)
                        .thenAccept(result -> result.forEach(sapData -> {
                            AcrcBatchSapData acrcBatchSapData = new AcrcBatchSapData();
                            sapData.setSourceTypeTxt(acctDataSource.get(sapData.getSourceType()));
                            sapData.setGroup(MatchUtil.generateGroupId(sapData.getGroupNo()));
                            sapData.setDiscountAmount(NumberUtil.nullToZero(sapData.getDiscountAmount()));
                            acrcBatchSapData.setSapData(sapData);
                            batchHeadList.stream()
                                    .filter(f -> ObjectUtil.equals(f.getBatchNo(), sapData.getBatchNo()))
                                    .findFirst()
                                    .ifPresent(head -> {
                                        acrcBatchSapData.setHead(head);
                                        sapData.setAcctNum(MatchUtil.getSapBatchAmt(head.getBalanceCompareNumberType(), sapData));
                                    });
                            sapDataList.add(acrcBatchSapData);
                        }));

                // 执行市场数据任务
                LambdaQueryWrapper<AcrcFormMarketData> formMarketLqw = MultiVauleFilterUtil.buildFilterConditions(baseFilter, AcrcFormMarketData.class);
                marketDataTask = CompletableFuture
                        .supplyAsync(() -> acrcFormMarketDataService.list(formMarketLqw.in(CollUtil.isNotEmpty(batchNoList), AcrcFormMarketData::getBatchNo, batchNoList)), acrcTaskExecutor)
                        .thenAccept(result -> result.forEach(marketData -> {
                            AcrcBatchMarketData acrcBatchMarketData = new AcrcBatchMarketData();
                            marketData.setSourceTypeTxt(acctDataSource.get(marketData.getSourceType()));
                            marketData.setGroup(MatchUtil.generateGroupId(marketData.getGroupNo()));
                            BatchFormUtils.handleVoucherTypeTxt(marketData);
                            acrcBatchMarketData.setMarketData(marketData);
                            batchHeadList.stream()
                                    .filter(f -> ObjectUtil.equals(f.getBatchNo(), marketData.getBatchNo()))
                                    .findFirst()
                                    .ifPresent(acrcBatchMarketData::setHead);
                            marketDataList.add(acrcBatchMarketData);
                        }));
            }

            if (shouldRunUnacct) {
                // 执行未匹配市场数据任务
                unAcctMktTask = CompletableFuture.supplyAsync(() -> custDataService.getUnAcctMarketData(filter), acrcTaskExecutor);
            }

            // 组合需要执行的任务
            List<CompletableFuture<?>> tasks = new ArrayList<>();
            if (batchDataTask != null) {
                tasks.add(batchDataTask);
            }
            if (marketDataTask != null) {
                tasks.add(marketDataTask);
            }
            if (unAcctMktTask != null) {
                tasks.add(unAcctMktTask);
            }

            if (!tasks.isEmpty()) {
                CompletableFuture<Void> allTask = CompletableFuture.allOf(tasks.toArray(new CompletableFuture[0]));
                try {
                    allTask.get(); // 等待所有任务完成

                    // 根据acctStatus设置返回数据
                    if (acctStatus == null) {
                        acrcBatchData.setSapDataList(sapDataList);
                        acrcBatchData.setMarketDataList(marketDataList);
                        acrcBatchData.setUnAcctMktList(unAcctMktTask != null ? unAcctMktTask.get() : null);
                    } else if (AcrcRptConstant.ACRC_RPT_ACCT_STATUS_ACCTING.equals(acctStatus)
                            || AcrcRptConstant.ACRC_RPT_ACCT_STATUS_COMPLETE.equals(acctStatus)) {
                        acrcBatchData.setSapDataList(sapDataList);
                        acrcBatchData.setMarketDataList(marketDataList);
                        acrcBatchData.setUnAcctMktList(null);
                    } else if (AcrcRptConstant.ACRC_RPT_ACCT_STATUS_UNACCT.equals(acctStatus)
                            || AcrcRptConstant.ACRC_RPT_ACCT_STATUS_DELETE.equals(acctStatus)) {
                        acrcBatchData.setSapDataList(null);
                        acrcBatchData.setMarketDataList(null);
                        acrcBatchData.setUnAcctMktList(unAcctMktTask != null ? unAcctMktTask.get() : null);
                    }
                } catch (Exception e) {
                    log.error("对账报表查询异步任务处理异常", e);
                }
            }
            return acrcBatchData;
        } else {
            // batchHeadList为空时的处理
            if (acctStatus == null || AcrcRptConstant.ACRC_RPT_ACCT_STATUS_UNACCT.equals(acctStatus)
                    || AcrcRptConstant.ACRC_RPT_ACCT_STATUS_DELETE.equals(acctStatus)) {
                List<AcrcFormMarketDataDele> unAcctMktList = custDataService.getUnAcctMarketData(filter);
                acrcBatchData.setUnAcctMktList(unAcctMktList);
            } else {
                acrcBatchData.setUnAcctMktList(null);
            }
            return acrcBatchData;
        }
    }

    private Map<String, MultiVauleFilterVo> dealFilter(Map<String, MultiVauleFilterVo> filter) {
        // 创建新Map副本而不是直接引用原始参数
        Map<String, MultiVauleFilterVo> newFilter = new HashMap<>(filter);
        String searchType = StringUtils.EMPTY;

        if (filter.containsKey("isSubmit")) {
            MultiVauleFilterVo valueFilter = filter.get("isSubmit");
            if (ObjectUtil.isNotEmpty(valueFilter)) {
                String filterType = valueFilter.getFilterType();
                if (MultiVauleFilterConstant.FILTER_TYPE_EQUAL.equals(filterType)) {
                    searchType = valueFilter.getFilterValues().getFirst().toString();
                }
            }
        }

        if ("3".equals(searchType) || "4".equals(searchType)) {
            newFilter.remove("isSubmit");
        }

        return newFilter;
    }

    /**
     * @MethodName: getAcctStatusFilter
     * @Description: 获取对账状态
     * @Author: yangmingrui
     * @Date: 2025/6/25 10:48
     * @param: filter
     * @return: java.lang.String
     */
    private String getAcctStatusFilter(Map<String, MultiVauleFilterVo> filter) {
        if (filter.containsKey("isSubmit")) {
            MultiVauleFilterVo valueFilter = filter.get("isSubmit");
            if (ObjectUtil.isNotEmpty(valueFilter)) {
                String filterType = valueFilter.getFilterType();
                if (MultiVauleFilterConstant.FILTER_TYPE_EQUAL.equals(filterType)) {
                    return valueFilter.getFilterValues().getFirst().toString();
                }
            }
        }
        return null;
    }

    @Override
    public String checkMarkDeleteData(AcrcBatchData data) {
        StringBuilder sbd = new StringBuilder();
        if (ObjectUtil.isEmpty(data) || CollUtil.isEmpty(data.getUnAcctMktList())) {
            return "删除数据不能为空！";
        }

        //标记删除原因
        String markDeleteReason = data.getMarkDeleteReason();
        if (StringUtils.isEmpty(markDeleteReason)) {
            sbd.append("删除原因不能为空！");
        }

        List<AcrcFormMarketDataDele> list = data.getUnAcctMktList();
        //校验需要标记删除的数据,已经标记删除的数据不能再标记删除
        if (list.stream().anyMatch(item -> item.getFromDele() == 1)) {
            sbd.append("已标记删除的数据不能再标记删除！");
        }

        return sbd.toString();
    }

    @Override
    public String checkRecoverData(AcrcBatchData data) {
        StringBuilder sbd = new StringBuilder();
        if (data.isValidateConfirmMsg()) {
            //先判断弹窗信息
            if (ObjectUtil.isNotEmpty(data) && CollUtil.isNotEmpty(data.getUnAcctMktList())
                    && (AcrcConstant.RPT_RECOVER_TYPE_01.equals(data.getRecoverType())
                    || AcrcConstant.RPT_RECOVER_TYPE_02.equals(data.getRecoverType()))) {
                if (!checkAllDocNoSame(data.getUnAcctMktList())) {
                    return "所选数据为不同结算单，请确认是否要生成/加入同一批次！";
                }
            }
            return StringUtils.EMPTY;
        } else {
            if (ObjectUtil.isEmpty(data) || CollUtil.isEmpty(data.getUnAcctMktList())) {
                return "待恢复数据不能为空！";
            }

            //恢复类型
            String recoverType = data.getRecoverType();
            if (StringUtils.isEmpty(recoverType)) {
                sbd.append("恢复类型不能为空！");
            }

            String batchNo = data.getRecoverBatchNo();
            if (StringUtils.isNotEmpty(recoverType) && AcrcConstant.RPT_RECOVER_TYPE_02.equals(recoverType)
                    && StringUtils.isEmpty(batchNo)) {
                sbd.append("选择加入指定批次时，要加入的对账批次号不能为空！");
            }

            //选择加入指定批次控制填写的对账批次号必须为对账中状态，否则报错：该批次已对账完成，无法加入/该批次已删除，无法加入/找不到该批次
            if (StringUtils.isNotEmpty(recoverType) && AcrcConstant.RPT_RECOVER_TYPE_02.equals(recoverType)
                    && StringUtils.isNotEmpty(batchNo)) {
                AcrcFormBatchHead batchHead = acrcFormBatchHeadService.queryFormBatchHead(data.getRecoverBatchNo());
                if (ObjectUtil.isEmpty(batchHead)) {
                    sbd.append("找不到该批次!");
                } else if (1 == batchHead.getIsSubmit()) {
                    sbd.append("该批次已对账完成，无法加入该批次!");
                }
            }

            if (AcrcConstant.RPT_RECOVER_TYPE_01.equals(recoverType)
                    || AcrcConstant.RPT_RECOVER_TYPE_02.equals(recoverType)) {
                if (!checkSalesOrgAndCustConsistent(data.getUnAcctMktList())) {
                    sbd.append("所选数据必须为同一销售组织/客户/事业部！");
                }
            }

            List<AcrcFormMarketDataDele> list = data.getUnAcctMktList();
            //校验需要标记删除的数据,已经标记删除的数据不能再标记删除
            if (list.stream().anyMatch(item -> item.getFromDele() == 0)) {
                sbd.append("未标记删除的数据不需要恢复！");
            }
        }

        return sbd.toString();
    }

    /**
     * @MethodName: checkAllDocNoSame
     * @Description: 校验结算单号是否一致
     * @Author: yangmingrui
     * @Date: 2025/5/18 21:37
     * @param: tmpList
     * @return: boolean
     */
    private boolean checkAllDocNoSame(List<AcrcFormMarketDataDele> tmpList) {
        if (tmpList == null || tmpList.size() <= 1) {
            return true;
        }

        return tmpList.stream().map(
                AcrcFormMarketDataDele::getDocNo).distinct().limit(2).count() == 1;
    }

    /**
     * @MethodName: checkSalesOrgAndCustConsistent
     * @Description: 校验销售组织+客户是否一致
     * @Author: yangmingrui
     * @Date: 2025/5/18 21:37
     * @param: list
     * @return: boolean
     */
    public boolean checkSalesOrgAndCustConsistent(List<AcrcFormMarketDataDele> list) {
        if (list == null || list.size() <= 1) {
            return true;
        }

        // 提取第一个元素的字段组合键
        AbstractMap.SimpleEntry<String, String> firstKey = new AbstractMap.SimpleEntry<>(
                list.getFirst().getSalesOrg(),
                list.getFirst().getSapCust()
        );

        // 将每个元素转换为键并比较
        return list.stream()
                .map(item -> new AbstractMap.SimpleEntry<>(item.getSalesOrg(), item.getSapCust()))
                .allMatch(key -> Objects.equals(firstKey, key));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean recoverData(AcrcBatchData data) throws Exception {
        boolean rs = true;
        String recoverType = data.getRecoverType();
        String recoverBatchNo = data.getRecoverBatchNo();
        List<AcrcFormMarketDataDele> list = data.getUnAcctMktList();

        if (CollUtil.isNotEmpty(list)) {
            switch (recoverType) {
                case AcrcConstant.RPT_RECOVER_TYPE_01 -> {
                    rs = genNewBatch(list);
                    if (!rs) {
                        throw new ServiceException("生成新的对账批次失败！");
                    }
                }
                case AcrcConstant.RPT_RECOVER_TYPE_02 -> {
                    rs = joinSpecBatch(recoverBatchNo, list);
                    if (!rs) {
                        throw new ServiceException("加入指定对账批次失败！");
                    }
                }
                case AcrcConstant.RPT_RECOVER_TYPE_03 -> {
                    rs = recoverToUnAcctData(list);
                    if (!rs) {
                        throw new ServiceException("恢复到待对账数据失败！");
                    }
                }
                default -> throw new IllegalArgumentException("未知的恢复类型: " + recoverType);
            }

            if (rs) {
                acrcFormMarketDataDeleService.removeBatchByIds(list);
            }
        }
        return rs;
    }

    /**
     * @MethodName: genNewBatch
     * @Description: 生成新的对账批次
     * @Author: yangmingrui
     * @Date: 2025/5/6 15:08
     * @param: list
     * @return: boolean
     */
    private boolean genNewBatch(List<AcrcFormMarketDataDele> list) throws Exception {
        //收退货数据处理
        List<AcrcFormSettlementData> stList = new ArrayList<>();
        List<String> stUuidLst = list.stream().filter(
                        item -> AcrcConstant.CUST_DATA_TYPE_SETTLEMENT.equals(item.getSlDataType()))
                .map(AcrcFormMarketDataDele::getSlNo).toList();
        if (CollUtil.isNotEmpty(stUuidLst)) {
            stList = acrcFormSettlementDataService.getListByUuid(stUuidLst);
        }

        //折让费用数据处理
        List<AcrcFormDiscountFee> zrList = new ArrayList<>();
        List<String> zrUuidLst = list.stream().filter(
                        item -> AcrcConstant.CUST_DATA_TYPE_DISCOUNT.equals(item.getSlDataType()))
                .map(AcrcFormMarketDataDele::getSlNo).toList();
        if (CollUtil.isNotEmpty(zrUuidLst)) {
            zrList = acrcFormDiscountFeeService.getListByUuid(zrUuidLst);
        }

        List<AcrcFormMarketData> mktList = new ArrayList<>();
        CollUtil.addAll(mktList, BatchFormUtils.changeSettleToMktData(stList));
        CollUtil.addAll(mktList, BatchFormUtils.changeDisctFeeToMktData(zrList));
        AcrcRuleForm acrcRuleForm = getRuleForm(list);
        ReturnMsg rs = batchBizLogicService.genBatchBySpecifiedData(acrcRuleForm, mktList);
        log.info("生成新的对账批次结果：{},具体消息{}", rs.getEmType(), rs.getEmMessage());
        return StacConstant.COMM_RESULT_S.equals(rs.getEmType());
    }

    /**
     * @MethodName: joinSpecBatch
     * @Description: 加入指定批次
     * @Author: yangmingrui
     * @Date: 2025/5/6 15:08
     * @param: batchNo
     * @param: list
     * @return: boolean
     */
    private boolean joinSpecBatch(String batchNo, List<AcrcFormMarketDataDele> list) throws Exception {
        //收退货数据处理
        List<AcrcFormSettlementData> stList = new ArrayList<>();
        List<String> stUuidLst = list.stream().filter(
                        item -> AcrcConstant.CUST_DATA_TYPE_SETTLEMENT.equals(item.getSlDataType()))
                .map(AcrcFormMarketDataDele::getSlNo).toList();
        if (CollUtil.isNotEmpty(stUuidLst)) {
            stList = acrcFormSettlementDataService.getListByUuid(stUuidLst);
            if (CollUtil.isNotEmpty(stList)) {
                stList.forEach(item -> item.setBatchNo(batchNo));
            }
        }

        //折让费用数据处理
        List<AcrcFormDiscountFee> zrList = new ArrayList<>();
        List<String> zrUuidLst = list.stream().filter(
                        item -> AcrcConstant.CUST_DATA_TYPE_DISCOUNT.equals(item.getSlDataType()))
                .map(AcrcFormMarketDataDele::getSlNo).toList();
        if (CollUtil.isNotEmpty(zrUuidLst)) {
            zrList = acrcFormDiscountFeeService.getListByUuid(zrUuidLst);
            if (CollUtil.isNotEmpty(zrList)) {
                zrList.forEach(item -> item.setBatchNo(batchNo));
            }
        }
        AcrcRuleForm acrcRuleForm = getRuleForm(list);
        BaseBatchVO filter = new BaseBatchVO();
        if (null != acrcRuleForm) {
            filter.setSalesOrg(acrcRuleForm.getSalesOrg());
            filter.setCust(acrcRuleForm.getCustomer());
            filter.setBu(acrcRuleForm.getBu());
            filter.setBatchNo(batchNo);
        }
        ReturnMsg rs = batchBizLogicService.joinSpecifiedBatch(acrcRuleForm, filter, stList, zrList, null);
        log.info("加入指定对账批次结果：{},具体消息{}", rs.getEmType(), rs.getEmMessage());
        return StacConstant.COMM_RESULT_S.equals(rs.getEmType());
    }

    private AcrcRuleForm getRuleForm(List<AcrcFormMarketDataDele> list) {
        //取第一条的销售组织+客户查询对账规则
        String salesOrg = list.getFirst().getSalesOrg();
        String cust = list.getFirst().getSapCust();
        return acrcFormRuleService.queryRuleFormByBusKey(salesOrg, null, cust);
    }

    /**
     * @MethodName: recoverToUnAcctData
     * @Description: 恢复到待对账数据
     * @Author: yangmingrui
     * @Date: 2025/5/6 15:08
     * @param: list
     * @return: boolean
     */
    private boolean recoverToUnAcctData(List<AcrcFormMarketDataDele> list) throws Exception {
        //更新对账标记
        custDataService.updateCustDataAcctFlag(true, BatchFormUtils.changeToMarketData(list));
        return true;
    }
}
