package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.DiffFormBatchHead;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.DiscountConstant;
import cn.wilmar.acrc.domain.AcrcFormContractDeductDetail;
import cn.wilmar.acrc.domain.AcrcRptContractDeductionRecord;
import cn.wilmar.acrc.domain.DiffFormBillItem;
import cn.wilmar.acrc.domain.dto.ContractDeductionDto;
import cn.wilmar.acrc.domain.dto.ContractTermDetailDTO;
import cn.wilmar.acrc.domain.dto.ContractTermItemDTO;
import cn.wilmar.acrc.domain.dto.RebateAchievementDataDTO;
import cn.wilmar.acrc.domain.vo.ContractDeductionFilterVO;
import cn.wilmar.acrc.domain.vo.ContractTermFilterVO;
import cn.wilmar.acrc.service.*;
import cn.wilmar.acrc.util.TicketDiscountUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service.impl
 * @ClassName: ContractRptServiceImpl
 * @Description: 合同报表服务实现类
 * @Author: yangmingrui
 * @CreateAt: 2025-08-23 10:53
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-08-23 10:53
 * @Comments: 合同报表服务实现类
 * @version: V1.0
 */
@Service
@Slf4j
public class ContractRptServiceImpl implements IContractRptService {

    private final IAcrcRptContractDeductionRecordService contractDeductionRecordService;
    private final IDiffFormBatchHeadService diffFormBatchHeadService;
    private final IFssc2Service fssc2Service;
    private final IDiffFormBillItemService diffFormBillItemService;
    private final IHandleBillItemService handleBillItemService;
    private final IAcrcFormContractDeductDetailService deductDetailService;
    private final IAcrcMdmService mdmService;
    private final IAcrcFormRuleService acrcFormRuleService;

    @Autowired
    public ContractRptServiceImpl(IAcrcRptContractDeductionRecordService contractDeductionRecordService,
                                  IDiffFormBatchHeadService diffFormBatchHeadService,
                                  IFssc2Service fssc2Service,
                                  IDiffFormBillItemService diffFormBillItemService,
                                  IHandleBillItemService handleBillItemService,
                                  IAcrcFormContractDeductDetailService deductDetailService,
                                  IAcrcMdmService mdmService,
                                  IAcrcFormRuleService acrcFormRuleService) {
        this.contractDeductionRecordService = contractDeductionRecordService;
        this.diffFormBatchHeadService = diffFormBatchHeadService;
        this.fssc2Service = fssc2Service;
        this.diffFormBillItemService = diffFormBillItemService;
        this.handleBillItemService = handleBillItemService;
        this.deductDetailService = deductDetailService;
        this.mdmService = mdmService;
        this.acrcFormRuleService = acrcFormRuleService;
    }

    @Override
    public List<AcrcRptContractDeductionRecord> getContractDeductionRecordList(ContractDeductionFilterVO filter) {
        String contractTermsId = filter.getContractTermsId();
        // String contractTermsSubId = filter.getContractTermsSubId();
        String orderId = filter.getOrderId();
        List<String> dateList = filter.getDateList();
        Date fromDate = null;
        Date endDate = null;
        if (CollUtil.isNotEmpty(dateList)) {
            fromDate = DateUtil.parseDate(dateList.getFirst());
            if (dateList.size() > 1) {
                // 解析后加1天（23:59:59时刻）
                endDate = DateUtil.offsetDay(DateUtil.parseDate(dateList.getLast()), 1);
            }
        }
        return contractDeductionRecordService.list(new LambdaQueryWrapper<AcrcRptContractDeductionRecord>()
                .like(StringUtils.isNotEmpty(orderId), AcrcRptContractDeductionRecord::getOrderId, orderId)
                .like(StringUtils.isNotEmpty(contractTermsId), AcrcRptContractDeductionRecord::getContractTermsId, contractTermsId)
                // .like(StringUtils.isNotEmpty(contractTermsSubId), AcrcRptContractDeductionRecord::getContractTermsSubId, contractTermsSubId)
                .gt(null != fromDate, AcrcRptContractDeductionRecord::getStartDate, fromDate)
                .lt(null != endDate, AcrcRptContractDeductionRecord::getEndDate, endDate)
        );
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public List<RebateAchievementDataDTO> getRebateRate(String businessId, String type, DiffFormBillItem data) {
        if (StringUtils.isEmpty(businessId) || StringUtils.isEmpty(type) || ObjectUtil.isEmpty(data)) {
            return CollUtil.toList();
        }

        DiffFormBatchHead head = diffFormBatchHeadService.searchBatchHead(businessId);
        if (ObjectUtil.isEmpty(head)) {
            return CollUtil.toList();
        }

        List<RebateAchievementDataDTO> list = new ArrayList<>();
        if (StringUtils.equals(DiscountConstant.REBATE_RATE_TYPE_MANUAL, type)) {
            String vkorg = head.getSalesOrg();
            String sys = head.getSys();

            ContractTermFilterVO filter = new ContractTermFilterVO();
            filter.setVkorg(vkorg);
            filter.setSys(sys);
            filter.setDateList(CollUtil.toList(DateUtil.format(data.getContractStartDate(), "yyyy-MM-dd"),
                    DateUtil.format(data.getContractEndDate(), "yyyy-MM-dd")));
            List<ContractTermDetailDTO> contractList = fssc2Service.queryContractTermDetail(filter);
            if (CollUtil.isNotEmpty(contractList)) {
                //合同条款编号+合同条款附加编号+内部审批单号确定唯一值
                String contractTermsId = data.getContractTermsId();
                String contractTermsSubId = data.getContractTermsSubId();
                String orderId = data.getOrderId();
                ContractTermDetailDTO contractInfo = contractList.stream().filter(item -> StringUtils.equals(item.getContractTermsId(), contractTermsId)
                        && StringUtils.equals(item.getContractTermsSubId(), contractTermsSubId)
                        && StringUtils.equals(item.getOrderid(), orderId)).findFirst().orElse(null);
                if (ObjectUtil.isNotEmpty(contractInfo)) {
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
        } else if (StringUtils.equals(DiscountConstant.REBATE_RATE_TYPE_AUTO, type)) {
            String vkorg = head.getSalesOrg();
            String cust = head.getCust();
            //先删除当前行扣费记录，避免重复计算
            deductDetailService.remove(new LambdaQueryWrapper<AcrcFormContractDeductDetail>()
                    .eq(AcrcFormContractDeductDetail::getBusinessId, businessId)
                    .eq(AcrcFormContractDeductDetail::getItemId, data.getId()));
            //合同条款计提信息
            List<ContractTermItemDTO> accrueList = fssc2Service.queryContractAccrueInfo(vkorg, cust, null);
            Map<String, List<ContractTermItemDTO>> accrueMap = new HashMap<>();
            if (ObjectUtil.isNotEmpty(accrueList)) {
                accrueMap = accrueList.stream().collect(
                        Collectors.groupingBy(obj -> String.join(AcrcConstant.STR_CONNECTOR,
                                obj.getContractTermsId(),
                                obj.getContractTermsSubId(),
                                obj.getOrderid())));
                Map<String, BigDecimal> deductMap = TicketDiscountUtils.getDeductionRecords(head);
                ContractTermDetailDTO contractTerm = handleBillItemService.showContractTermDetail(data);
                TicketDiscountUtils.setRebateInfo(data, contractTerm, accrueMap, deductMap);
                RebateAchievementDataDTO dto1 = new RebateAchievementDataDTO();
                dto1.setRebateTier(data.getRebateTier());
                dto1.setRebateTierTxt(null);
                dto1.setRebateRate(data.getRebateRate());
                dto1.setContractDeductibleAmount(data.getContractDeductibleAmount());
                list.add(dto1);
                diffFormBillItemService.saveOrUpdate(data);
                handleBillItemService.handleDeductRecords(businessId);
            }
        }
        return list;

    }

    @Override
    public void syncCcp2ContractReport(String vkorg, List<String> sysList) {
        List<AcrcRptContractDeductionRecord> data = fssc2Service.getCcp2ContractReport(vkorg, sysList);
        if (CollUtil.isNotEmpty(data)) {
            // 系统自动计算算本期达成比例：COST_TYPE-扣费方式，只有01 有条件返利且达成条件需人工确认 = 02 否(非01)
            for (AcrcRptContractDeductionRecord item : data) {
                if (StringUtils.equals("01", item.getCostType())
                        && !StringUtils.equals("01", item.getRebateNeedConfirm())
                        && item.getAmountUnits() != null) {
                    // 系统自动计算本期达成比例
                    this.countAchievementRate(item);
                }
            }
            contractDeductionRecordService.syncCcp2Data(data);
        }
    }

    @Override
    @Slave
    public List<ContractDeductionDto> searchContractDeductionRecordPage(ContractDeductionFilterVO filter) {
        if (filter == null) {
            return new ArrayList<>();
        }
        // 处理查询条件
        Date fromDate = null;
        Date endDate = null;
        List<String> dateList = filter.getDateList();
        if (CollUtil.isNotEmpty(dateList)) {
            fromDate = DateUtil.parseDate(dateList.getFirst());
            if (dateList.size() > 1) {
                // 解析后加1天（23:59:59时刻）
                endDate = DateUtil.offsetDay(DateUtil.parseDate(dateList.getLast()), 1);
            }
        }
        filter.setStartDate(fromDate);
        filter.setEndDate(endDate);
        List<ContractDeductionDto> output = contractDeductionRecordService.searchContractDeductionRecordPage(filter);
        if (CollUtil.isNotEmpty(output)) {
            // 处理：销售组织
            Map<String, String> vkorgMap = mdmService.queryVkorgMap();
            if (vkorgMap == null) {
                vkorgMap = new HashMap<>();
            }
            // 再查询CCP3的占用
            List<ContractDeductionDto> ccp3Data = deductDetailService.getContractDeductionRecordList(output);
            Map<String, ContractDeductionDto> ccp3Map = ccp3Data.stream()
                    .collect(Collectors.toMap(
                            dto -> String.join("#",
                                    dto.getContractTermsId(),
                                    dto.getContractTermsSubId(),
                                    dto.getOrderId()
                            ),
                            Function.identity(),
                            (v1, v2) -> v1
                    ));
            for (ContractDeductionDto item : output) {
                String tempKey = String.join("#",
                        item.getContractTermsId(),
                        item.getContractTermsSubId(),
                        item.getOrderId());
                ContractDeductionDto ccp3Item = ccp3Map.get(tempKey);
                // 销售组织名称
                item.setSalesOrg(String.join("-", item.getSalesOrg(), vkorgMap.get(item.getSalesOrg())));
                // 处理ccp3的占用
                if (ccp3Item != null) {
                    // 占用金额加上CCP3占用金额
                    item.setDeductionAmount(NumberUtil.add(
                            NumberUtil.nullToZero(item.getDeductionAmount()),
                            NumberUtil.nullToZero(ccp3Item.getDeductionAmount())));
                    // 剩余可扣金额：减去CCP3占用金额
                    item.setRemainingDeductionAmount(NumberUtil.sub(
                            NumberUtil.nullToZero(item.getRemainingDeductionAmount()),
                            NumberUtil.nullToZero(ccp3Item.getDeductionAmount())));
                }
                // 金额都改为2位小数，四舍五入
                item.setAccruedAmount(NumberUtil.round(item.getAccruedAmount(), 2));
                item.setDeductionAmount(NumberUtil.round(item.getDeductionAmount(), 2));
                item.setRemainingDeductionAmount(NumberUtil.round(item.getRemainingDeductionAmount(), 2));
                // 达成条件是否需人工确认：01 是
                if (StringUtils.equals("01", item.getRebateNeedConfirm())) {
                    item.setRebateNeedConfirm("是");
                    // cost_type	扣费方式：01 有条件返利时，取CCP3的相关字段
                    if (StringUtils.equals("01", item.getContractCostType()) && ccp3Item != null) {
                        item.setAchievementRate(ccp3Item.getAchievementRate());
                    }
                } else {
                    item.setRebateNeedConfirm("否");
                }
            }
        }
        return output;
    }

    @Override
    public void syncCcp2ContractReportDate(ContractDeductionFilterVO filter) {
        // 从对账规则中获取所有销售组织清单
        Map<String, List<String>> saleOrgSysMap = acrcFormRuleService.getSaleOrgSysMap();
        if (CollUtil.isEmpty(saleOrgSysMap)) {
            throw new ServiceException("未找到销售组织对应的系统清单");
        }
        List<String> salesOrgList = filter.getSalesOrgList();
        if (CollUtil.isNotEmpty(salesOrgList)) {
            // 销售组织有值时，按销售组织清单同步
            // List<String> errorSalesOrgList = new ArrayList<>();
            List<String> handleSalesOrgList = new ArrayList<>();
            salesOrgList.forEach(salesOrg -> {
                if (saleOrgSysMap.containsKey(salesOrg)) {
                    handleSalesOrgList.add(salesOrg);
                }
            });
            if (CollUtil.isNotEmpty(handleSalesOrgList)) {
                handleSalesOrgList.stream().distinct().forEach(saleOrg -> {
                    List<String> sysList = saleOrgSysMap.get(saleOrg);
                    log.info("同步CCP2合同报表数据任务参数：销售组织[{}]，系统[{}]", saleOrg, sysList);
                    syncCcp2ContractReport(saleOrg, sysList);
                });
            }
        } else {
            // 销售组织无值时，按销售组织系统清单同步
            saleOrgSysMap.forEach((saleOrg, sysList) -> {
                log.info("同步CCP2合同报表数据任务参数：销售组织[{}]，系统[{}]", saleOrg, sysList);
                syncCcp2ContractReport(saleOrg, sysList);
            });
        }
    }

    /**
     * 计算本期达成比例
     *
     * @param item  数据
     */
    private void countAchievementRate(AcrcRptContractDeductionRecord item) {
        /*
         * 1. 计提基数=计提金额/计提比例
         * 2、计提基数与达成坎级（1，2，3，4，5）比，看在哪个范围内，公式：达成比例 = 对应达成坎级的达成比例
         */
        // 计提比例不能为空
        BigDecimal amountUnits = item.getAmountUnits();
        // 计提总金额
        BigDecimal accruedAmount = item.getAccruedAmount();
        // 第1个坎级都为空时，不计算
        BigDecimal rebateTier1 = item.getRebateTier1();
        if (amountUnits == null || amountUnits.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }
        if (rebateTier1 == null || accruedAmount == null) {
            return;
        }
        // 计提基数=计提金额/计提比例
        BigDecimal baseAmount = accruedAmount.divide(amountUnits, 3, RoundingMode.HALF_UP);
        // 收集坎级-比例数据
        List<LevelRate> validLevels = new ArrayList<>();
        addIfValid(validLevels, rebateTier1, item.getRebateRate1());
        addIfValid(validLevels, item.getRebateTier2(), item.getRebateRate2());
        addIfValid(validLevels, item.getRebateTier3(), item.getRebateRate3());
        addIfValid(validLevels, item.getRebateTier4(), item.getRebateRate4());
        addIfValid(validLevels, item.getRebateTier5(), item.getRebateRate5());
        // 按 level 升序排序（确保顺序正确，即使字段值乱序） 注意：是 level()，不是 getLevel()
        validLevels.sort(Comparator.comparing(LevelRate::level));
        // 找 <= base 的最大 level
        LevelRate matched = null;
        for (LevelRate lr : validLevels) {
            if (baseAmount.compareTo(lr.level()) >= 0) {
                // 继续往后找更大的，所以直接覆盖
                matched = lr;
            } else {
                break; // 因为已排序，后面更大，无需再看
            }
        }
        if (matched != null) {
            // 找到对应的等级，设置达成比例
            item.setAchievementRate(matched.rate());
        }
    }

    private void addIfValid(List<LevelRate> list, BigDecimal level, BigDecimal rate) {
        if (level != null && rate != null) {
            list.add(new LevelRate(level, rate));
        }
    }

    // 坎级-比例记录类
    private record LevelRate(BigDecimal level, BigDecimal rate) {
    }
}
