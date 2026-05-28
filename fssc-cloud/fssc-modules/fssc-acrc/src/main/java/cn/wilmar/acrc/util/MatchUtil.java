package cn.wilmar.acrc.util;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.*;
import cn.wilmar.acrc.constant.*;
import cn.wilmar.acrc.domain.DiffCfgMrtlMap;
import cn.wilmar.acrc.domain.dto.DiffFormMatchDisDto;
import cn.wilmar.acrc.domain.dto.UnmatchTabFlagDTO;
import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.service.*;
import cn.wilmar.flowable.api.domain.FlowInstance;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.Constants;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.DictUtils;
import com.ruoyi.system.api.domain.MdmSapInvoiceHead;
import com.ruoyi.system.api.domain.MdmSapMaterialUnit;
import com.ruoyi.system.api.domain.SysDictData;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @Description: 无法匹配流程匹配数据类
 * @Author: xinpu
 * @Date: 2024-01-15 17:30
 * @Version: v1.0
 **/
@Slf4j
public class MatchUtil {
    private MatchUtil() {

    }

    /**
     * @param acrcFormBatchHead 对账批次表头
     * @param marketData        卖场数据
     * @param sapData           sap数据
     * @param dicMatchReason    对账原因字典
     * @return java.util.List<cn.wilmar.acrc.domain.dto.DiffFormMatchDisDto>
     * @Description 对账平台数据转换前台数据
     * @Author xinpu
     * @Date 2024-04-22 21:27
     */
    public static List<DiffFormMatchDisDto> convertMatchDataToDisplayData(AcrcFormBatchHead acrcFormBatchHead,
                                                                          List<AcrcFormMarketData> marketData,
                                                                          List<AcrcFormSapData> sapData,
                                                                          Map<String, String> tempMrtlMap,
                                                                          Map<String, String> dicMatchReason) {
        List<DiffFormMatchDisDto> output = new ArrayList<>();
        String saleOrg = acrcFormBatchHead.getSalesOrg();
        String cust = acrcFormBatchHead.getCust();
        String bu = acrcFormBatchHead.getBu();
        String acctRule = acrcFormBatchHead.getBalanceAccountRule();
        Map<String, Integer> mrtlMap = BatchFormUtils.getMrtlMap(saleOrg, cust, bu);
        // 对账数量比较
        String balanceCompareNumberType = acrcFormBatchHead.getBalanceCompareNumberType();
        // 卖场key：采购订单号，物料号
        marketData.forEach(item -> item.setTempMtckKey(
                genMtchKey(acctRule, item, AcrcConstant.ACCT_DATA_TYPE_MARKET, mrtlMap))
        );
        // 我司key：采购订单号，物料号
        sapData.forEach(item -> item.setTempMtckKey(
                genMtchKey(acctRule, item, AcrcConstant.ACCT_DATA_TYPE_SAP, mrtlMap))
        );
        // 卖场数据分组
        Map<Integer, Map<String, List<AcrcFormMarketData>>> mktMap = marketData.stream()
                .collect(Collectors.groupingBy(AcrcFormMarketData::getGroupNo,
                        Collectors.groupingBy(AcrcFormMarketData::getTempMtckKey)));
        // sap数据分组
        Map<Integer, Map<String, List<AcrcFormSapData>>> sapMap = sapData.stream()
                .collect(Collectors.groupingBy(AcrcFormSapData::getGroupNo,
                        Collectors.groupingBy(AcrcFormSapData::getTempMtckKey)));

        Map<String, Set<BigDecimal>> groupAmtInboxMap = new HashMap<>();
        // 合并数据
        mktMap.forEach((groupNo, marketArrays) -> {
            String groupId = generateGroupId(groupNo);
            // 合并卖场备注信息
            Set<String> sgbzSet = new HashSet<>();
            marketArrays.forEach((key, marketArray) -> sgbzSet.addAll(marketArray.stream().map(AcrcFormMarketData::getSgbz).filter(StringUtils::isNotEmpty).distinct().toList()));
            String sgbzTxt = String.join(AcrcConstant.BALANCE_RULE_DELIMITER, sgbzSet);
            // 取分组号的一个物料为排序物料
            String mrtl = marketArrays.values().stream().toList().getFirst().getFirst().getMrtl();
            String tempMrtl = tempMrtlMap.getOrDefault(mrtl, mrtl);
            if (sapMap.containsKey(groupNo)) {
                Map<String, List<AcrcFormSapData>> groupSapMap = sapMap.get(groupNo);
                // 交集：采购订单和物料号完全匹配上的集合
                Set<String> keyAll = new HashSet<>(marketArrays.keySet());
                keyAll.retainAll(groupSapMap.keySet());
                // 仅卖场数据
                Set<String> keyMarket = new HashSet<>(marketArrays.keySet());
                keyMarket.removeAll(groupSapMap.keySet());
                // 仅我方数据
                Set<String> keySap = new HashSet<>(groupSapMap.keySet());
                keySap.removeAll(keyAll);

                // 先处理卖场单边数据
                if (CollUtil.isNotEmpty(keyMarket)) {
                    keyMarket.forEach(tempKey -> {
                        // 待处理卖场数据清单
                        List<AcrcFormMarketData> handleMktList = marketArrays.get(tempKey);
                        // 再按收退货日期分组
                        Map<String, List<AcrcFormMarketData>> rrDateMap = handleMktList.stream().collect(Collectors.groupingBy(item -> {
                                    Date rrDate = item.getRrDate();
                                    return null == rrDate ? "**" : DateUtil.format(rrDate, DatePattern.NORM_DATE_PATTERN);
                                }
                        ));
                        rrDateMap.forEach((rrDate, rrDateList) -> {
                            // 转换卖场数据为无法匹配流程显示数据
                            DiffFormMatchDisDto displayData = convertMarketDataToDisplayData(balanceCompareNumberType, rrDateList.getFirst(), dicMatchReason);
                            // #7363 客户数据按照对账规则合并时，若存在多个单价，界面上客户单价清空不显示
                            if (rrDateList.size() > 1 
                                    && rrDateList.stream().map(AcrcFormMarketData::getPrice).distinct().toList().size() > 1) {
                                displayData.setCustomerPrice(null);
                            }
                            //设置差异原因
                            if (!AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT.equals(balanceCompareNumberType)) {
                                setDiffDescByMarketData(balanceCompareNumberType, rrDateList, displayData);
                            }
                            // 赋值备注
                            displayData.setComments(sgbzTxt);
                            // 赋值合计结算数量
                            displayData.setDocAmt(BatchFormUtils.convertZeroToNull(sumMarketDocAmt(balanceCompareNumberType, rrDateList)));
                            displayData.setSumAmtInbox(sumMarketAmtInbox(rrDateList));
                            displayData.setGroup(groupId);
                            displayData.setTempMrtl(tempMrtl);
                            // 对账数量
                            displayData.setRecosQty(BatchFormUtils.convertZeroToNull(displayData.getDocAmt()));
                            //合并标记
                            displayData.setMergeFlag(rrDateList.size() > 1 ? CommonConstants.YES_FLAG : CommonConstants.NO_FLAG);
                            // 在循环内部使用
                            if(displayData.getMergeFlag().equals(CommonConstants.YES_FLAG)){
                                Set<BigDecimal> amtInboxByGroup = rrDateList.stream()
                                        .map(AcrcFormMarketData::getAmtInbox)
                                        .collect(Collectors.toSet());
                                groupAmtInboxMap.put(groupId, amtInboxByGroup);
                            }
                            // 卖场slNo清单：更新卖场客户结算单位用-xinpu20251225
                            displayData.setSlNoList(rrDateList.stream().map(AcrcFormMarketData::getSlNo).toList());
                            output.add(displayData);
                        });
                    });
                }

                // 处理交集
                if (CollUtil.isNotEmpty(keyAll)) {
                    keyAll.forEach(tempKey -> {
                        List<AcrcFormMarketData> handleMktList = marketArrays.get(tempKey);
                        // 再按收退货日期分组
                        Map<String, List<AcrcFormMarketData>> rrDateMap = handleMktList.stream().collect(Collectors.groupingBy(item -> {
                                    Date rrDate = item.getRrDate();
                                    return null == rrDate ? "**" : DateUtil.format(rrDate, DatePattern.NORM_DATE_PATTERN);
                                }
                        ));
                        AtomicInteger loop = new AtomicInteger();
                        rrDateMap.forEach((rrDate, rrDateList) -> {
                            // 转换卖场数据为无法匹配流程显示数据
                            DiffFormMatchDisDto displayData = convertMarketDataToDisplayData(balanceCompareNumberType, rrDateList.getFirst(), dicMatchReason);
                            // #7363 客户数据按照对账规则合并时，若存在多个单价，界面上客户单价清空不显示
                            if (rrDateList.size() > 1
                                    && rrDateList.stream().map(AcrcFormMarketData::getPrice).distinct().toList().size() > 1) {
                                displayData.setCustomerPrice(null);
                            }
                            //设置差异原因
                            setDiffDescByMarketData(balanceCompareNumberType, rrDateList, displayData);
                            // 赋值备注
                            displayData.setComments(sgbzTxt);
                            // 赋值合计结算数量
                            displayData.setDocAmt(BatchFormUtils.convertZeroToNull(sumMarketDocAmt(balanceCompareNumberType, rrDateList)));
                            displayData.setSumAmtInbox(sumMarketAmtInbox(rrDateList));
                            displayData.setGroup(groupId);
                            displayData.setTempMrtl(tempMrtl);
                            // 对账数量
                            displayData.setRecosQty(BatchFormUtils.convertZeroToNull(displayData.getDocAmt()));

                            //合并标记
                            displayData.setMergeFlag(rrDateList.size() > 1 ? CommonConstants.YES_FLAG : CommonConstants.NO_FLAG);
                            // 在循环内部使用
                            if(displayData.getMergeFlag().equals(CommonConstants.YES_FLAG)){
                                Set<BigDecimal> amtInboxByGroup = rrDateList.stream()
                                        .map(AcrcFormMarketData::getAmtInbox)
                                        .collect(Collectors.toSet());
                                groupAmtInboxMap.put(groupId, amtInboxByGroup);
                            }
                            // 卖场slNo清单：更新卖场客户结算单位用-xinpu20251225
                            displayData.setSlNoList(rrDateList.stream().map(AcrcFormMarketData::getSlNo).toList());
                            output.add(displayData);
                            // 处理SAP数据：按销售订单，提单分组合并一行数据
                            Map<String, List<AcrcFormSapData>> handleSapMap = groupSapMap.get(tempKey).stream()
                                    .collect(Collectors.groupingBy(item -> String.join(AcrcConstant.BALANCE_RULE_DELIMITER,
                                            item.getSalesOrder(), item.getBolNo())));
                            if (0 == loop.get()) {
                                //避免数据重复
                                handleSapMap.forEach((key, sapList) -> {
                                    // 根据我司数据设置差异描述
                                    setDiffDescBySapData(balanceCompareNumberType, sapList, displayData);
                                    // 逐条设置我司数据
                                    sapList.forEach(item -> {
                                        item.setSalesAmt(NumberUtil.nullToZero(item.getSalesAmt()));
                                        item.setTonNum(NumberUtil.nullToZero(item.getTonNum()));
                                        item.setBoxNum(NumberUtil.nullToZero(item.getBoxNum()));
                                        item.setMinUnitNum(NumberUtil.nullToZero(item.getMinUnitNum()));
                                        item.setBolUnitNum(NumberUtil.nullToZero(item.getBolUnitNum()));
                                        // 设置返回信息
                                        DiffFormMatchDisDto tempDto = new DiffFormMatchDisDto();
                                        BeanUtil.copyProperties(item, tempDto);
                                        mergeSapItemToDisplayData(balanceCompareNumberType, tempDto, item, dicMatchReason);
                                        // 赋值备注
                                        displayData.setComments(sgbzTxt);
                                        tempDto.setCustomQuantityId(tempKey);
                                        tempDto.setGroup(groupId);
                                        tempDto.setTempMrtl(tempMrtl);
                                        // 对账数量
                                        tempDto.setRecosQty(BatchFormUtils.convertZeroToNull(tempDto.getAcctNum()));
                                        // 设置差异描述
                                        tempDto.setDiffCode(displayData.getDiffCode());
                                        tempDto.setDiffTxt(displayData.getDiffTxt());
                                        tempDto.setFixedQuanPack(displayData.getFixedQuanPack());
                                        tempDto.setId(item.getId());
                                        tempDto.setComments(item.getDelvoRemark());
                                        tempDto.setShippingAddr(item.getShippingAddr());
                                        output.add(tempDto);
                                    });
                                });
                            }
                            loop.getAndIncrement();
                        });
                        

                    });
                }

                // 处理我方数据
                if (CollUtil.isNotEmpty(keySap)) {
                    keySap.forEach(tempKey -> {
                        // 处理SAP数据：按销售订单，提单分组合并一行数据
                        Map<String, List<AcrcFormSapData>> handleSapMap = groupSapMap.get(tempKey).stream()
                                .collect(Collectors.groupingBy(item -> String.join(AcrcConstant.BALANCE_RULE_DELIMITER, item.getSalesOrder(), item.getBolNo())));
                        handleSapMap.forEach((key, sapList) -> {
                            // 根据我司数据设置差异描述
                            DiffFormMatchDisDto displayMarketData = new DiffFormMatchDisDto();
                            setDiffDescBySapData(balanceCompareNumberType, sapList, displayMarketData);
                            // 逐条设置我司数据
                            sapList.forEach(item -> {
                                item.setSalesAmt(NumberUtil.nullToZero(item.getSalesAmt()));
                                item.setTonNum(NumberUtil.nullToZero(item.getTonNum()));
                                item.setBoxNum(NumberUtil.nullToZero(item.getBoxNum()));
                                item.setMinUnitNum(NumberUtil.nullToZero(item.getMinUnitNum()));
                                item.setBolUnitNum(NumberUtil.nullToZero(item.getBolUnitNum()));
                                // 设置返回信息
                                DiffFormMatchDisDto tempDto = convertBatchSapItemToDisplayData(balanceCompareNumberType, item, dicMatchReason);
                                tempDto.setGroup(groupId);
                                // 赋值备注
                                tempDto.setComments(sgbzTxt);
                                tempDto.setCustomQuantityId(tempKey);
                                tempDto.setTempMrtl(tempMrtl);
                                // 对账数量
                                tempDto.setRecosQty(BatchFormUtils.convertZeroToNull(getSapBatchAmt(balanceCompareNumberType, item)));
                                // 设置差异描述
                                tempDto.setDiffCode(displayMarketData.getDiffCode());
                                tempDto.setDiffTxt(displayMarketData.getDiffTxt());
                                tempDto.setFixedQuanPack(displayMarketData.getFixedQuanPack());
                                tempDto.setId(item.getId());
                                tempDto.setComments(item.getDelvoRemark());
                                tempDto.setShippingAddr(item.getShippingAddr());
                                tempDto.setBolUnitPrice(item.getBolUnitPrice());
                                output.add(tempDto);
                            });
                        });
                    });
                }
            } else {
                // 卖场单边数据
                marketArrays.forEach((key, marketArray) -> {
                    // 再按收退货日期分组
                    Map<String, List<AcrcFormMarketData>> rrDateMap = marketArray.stream().collect(Collectors.groupingBy(item -> {
                                Date rrDate = item.getRrDate();
                                return null == rrDate ? "**" : DateUtil.format(rrDate, DatePattern.NORM_DATE_PATTERN);
                            }
                    ));
                    rrDateMap.forEach((key1, rrDateList) -> {
                        // 转换卖场数据为无法匹配流程显示数据
                        DiffFormMatchDisDto displayData = convertMarketDataToDisplayData(balanceCompareNumberType, rrDateList.getFirst(), dicMatchReason);
                        //设置差异原因
                        if (!AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT.equals(balanceCompareNumberType)) {
                            setDiffDescByMarketData(balanceCompareNumberType, rrDateList, displayData);
                        }
                        // 赋值备注
                        displayData.setComments(sgbzTxt);
                        // 赋值合计结算数量
                        displayData.setDocAmt(BatchFormUtils.convertZeroToNull(sumMarketDocAmt(balanceCompareNumberType, rrDateList)));
                        displayData.setSumAmtInbox(sumMarketAmtInbox(rrDateList));
                        displayData.setGroup(groupId);
                        displayData.setTempMrtl(tempMrtl);
                        // 对账数量
                        displayData.setRecosQty(BatchFormUtils.convertZeroToNull(displayData.getDocAmt()));
                        //合并标记
                        displayData.setMergeFlag(rrDateList.size() > 1 ? CommonConstants.YES_FLAG : CommonConstants.NO_FLAG);
                        // 卖场slNo清单：更新卖场客户结算单位用-xinpu20251225
                        displayData.setSlNoList(rrDateList.stream().map(AcrcFormMarketData::getSlNo).toList());
                        output.add(displayData);
                    });
                });
            }
             // 相同分组号对账数量不在交集范围标记颜色
            markColorForDiff(output, groupId, groupAmtInboxMap.get(groupId));
        });
        // 我司单边数据
        Map<Integer, Map<String, List<AcrcFormSapData>>> sapSingleMap = sapData.stream()
                .filter(o -> o.getMatchedSingleSideFlag() == 1)
                .collect(Collectors.groupingBy(AcrcFormSapData::getGroupNo,
                        Collectors.groupingBy(AcrcFormSapData::getTempMtckKey)));
        if (CollUtil.isNotEmpty(sapSingleMap)) {
            sapSingleMap.forEach((groupNo, sapSingleMap1) -> {
                String groupId = generateGroupId(groupNo);
                sapSingleMap1.forEach((key, sapList) -> {
                    // 根据我司数据设置差异描述
                    DiffFormMatchDisDto displayMarketData = new DiffFormMatchDisDto();
                    setDiffDescBySapData(balanceCompareNumberType, sapList, displayMarketData);
                    // 逐条设置我司数据
                    sapList.forEach(item -> {
                        item.setSalesAmt(NumberUtil.nullToZero(item.getSalesAmt()));
                        item.setTonNum(NumberUtil.nullToZero(item.getTonNum()));
                        item.setBoxNum(NumberUtil.nullToZero(item.getBoxNum()));
                        item.setMinUnitNum(NumberUtil.nullToZero(item.getMinUnitNum()));
                        item.setBolUnitNum(NumberUtil.nullToZero(item.getBolUnitNum()));
                        // 设置返回信息
                        DiffFormMatchDisDto tempDto = convertBatchSapItemToDisplayData(balanceCompareNumberType, item, dicMatchReason);
                        tempDto.setGroup(groupId);
                        // 赋值备注
                        tempDto.setComments("");
                        tempDto.setCustomQuantityId(key);
                        tempDto.setTempMrtl(item.getMrtl());
                        // 对账数量
                        tempDto.setRecosQty(BatchFormUtils.convertZeroToNull(getSapBatchAmt(balanceCompareNumberType, item)));
                        // 设置差异描述
                        tempDto.setDiffCode(displayMarketData.getDiffCode());
                        tempDto.setDiffTxt(displayMarketData.getDiffTxt());
                        tempDto.setFixedQuanPack(displayMarketData.getFixedQuanPack());
                        tempDto.setId(item.getId());
                        tempDto.setComments(item.getDelvoRemark());
                        tempDto.setShippingAddr(item.getShippingAddr());
                        tempDto.setBolUnitPrice(item.getBolUnitPrice());
                        output.add(tempDto);
                    });
                });
            });
        }

        // 循环再处理itemId
        for (int i = 0; i < output.size(); i++) {
            DiffFormMatchDisDto item = output.get(i);
            item.setItemId(String.join(AcrcConstant.BALANCE_RULE_DELIMITER, String.valueOf(i), item.getGroup(), item.getCustomQuantityId()));
        }
        //处理差异原因
        if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT.equals(balanceCompareNumberType)) {
            setDiffDescByBolUnit(output);
        }
        return output;
    }

    /**
     * 针对交集范围差异数量数据标记颜色
     *
     * @param output 输出列表
     * @param groupId 分组号
     */
    private static void markColorForDiff(List<DiffFormMatchDisDto> output, String groupId, Set<BigDecimal> amtInboxByGroup) {
        if(CollUtil.isEmpty(output)){
            return;
        }

        List<DiffFormMatchDisDto> marketDisplayList = output.stream()
                .filter(dto -> dto.getGroup().equals(groupId)
                        && AcrcConstant.DATA_CATG_MARKET.equals(dto.getDataSource()))
                .toList();

        List<DiffFormMatchDisDto> sapDisplayList = output.stream()
                .filter(dto -> dto.getGroup().equals(groupId)
                        && AcrcConstant.DATA_CATG_SAP.equals(dto.getDataSource()))
                .toList();

        if(CollUtil.isEmpty(marketDisplayList) || CollUtil.isEmpty(sapDisplayList)){
            return;
        }

        // 这里需要考虑相同分组号卖场数据是否合并的情况
        boolean isSingleMergedRecord = marketDisplayList.size() == 1 && CommonConstants.YES_FLAG.equals(marketDisplayList.get(0).getMergeFlag());

                // 获取 marketDataList 中所有 amtInbox 的值（去重）
        Set<BigDecimal> marketAmtInboxSet = marketDisplayList.stream()
                .map(DiffFormMatchDisDto::getSumAmtInbox)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 获取 sapDataList 中所有 bolUnitNum 的值（去重）
        Set<BigDecimal> sapBolUnitNumSet = sapDisplayList.stream()
                .map(DiffFormMatchDisDto::getBolUnitNum)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 计算两个集合的交集
        Set<BigDecimal> intersectionForBolUnitNum = marketAmtInboxSet.stream()
                .filter(sapBolUnitNumSet::contains)
                .collect(Collectors.toSet());

        // 构建客户数据数量集合（用于交集计算）
        Set<BigDecimal> marketQtySet = marketDisplayList.stream()
                .map(dto -> NumberUtil.nullToZero(dto.getDocAmt()))
                .collect(Collectors.toSet());

        // 构建我司数据数量集合（用于交集计算）
        Set<BigDecimal> sapQtySet = sapDisplayList.stream()
                .map(dto -> NumberUtil.nullToZero(dto.getAcctNum()))
                .collect(Collectors.toSet());

        // 计算交集数量
        Set<BigDecimal> intersectionForDocAmt = marketQtySet.stream()
                .filter(sapQtySet::contains)
                .collect(Collectors.toSet());

        // 标记颜色
        marketDisplayList.forEach(dto -> {
            BigDecimal qty = NumberUtil.nullToZero(dto.getDocAmt());
            BigDecimal smi = NumberUtil.nullToZero(dto.getSumAmtInbox());

            // 结算数量标记颜色
            if(isSingleMergedRecord){
                dto.setSumAmtInboxDiffColor(false);
            }else {
                if (!intersectionForBolUnitNum.contains(smi)) {
                    dto.setSumAmtInboxDiffColor(true);
                }
            }

            // 对账数量标记颜色
            if (!intersectionForDocAmt.contains(qty)) {
                dto.setQuantityDiffColor(true);
            }
        });

        // 循环我司数据标记颜色
        sapDisplayList.forEach(dto -> {
            BigDecimal qty = NumberUtil.nullToZero(dto.getAcctNum());
            BigDecimal bolUnitNum = NumberUtil.nullToZero(dto.getBolUnitNum());

            if (!intersectionForDocAmt.contains(qty)) {
                dto.setQuantityDiffColor(true);
            }

            if(isSingleMergedRecord){
                if (!amtInboxByGroup.contains(bolUnitNum)) {
                    dto.setSumAmtInboxDiffColor(true);
                }
            }else {
                if (!intersectionForBolUnitNum.contains(bolUnitNum)) {
                    dto.setSumAmtInboxDiffColor(true);
                }
            }

        });
    }

    /**
     * @param sapList
     * @param displayMarketData
     * @Description 根据我司数据设置差异描述
     */
    public static void setDiffDescBySapData(String balanceCompareNumberType, List<AcrcFormSapData> sapList, DiffFormMatchDisDto displayMarketData) {
        String bolNo30 = "";
        String bolNo02 = "";
        String bolNo01 = "";

        //没有物料映射表关系的物料清单
        List<String> noMrtlMappingList = new ArrayList<>();
        for (AcrcFormSapData element : sapList) {
            String sysInvoice = element.getSysInvoice();
            String lfart = element.getLfart();
            String bolNo = element.getBolNo();
            if (StringUtils.isEmpty(sysInvoice) && StringUtils.isNotEmpty(lfart)) {
                if (lfart.endsWith("30")) {
                    bolNo30 = linkStr(AcrcRuleConstant.DELIMITER, bolNo30, bolNo);
                }
                if (lfart.endsWith("02")) {
                    bolNo02 = linkStr(AcrcRuleConstant.DELIMITER, bolNo02, bolNo);
                }
                if (lfart.endsWith("01")) {
                    bolNo01 = linkStr(AcrcRuleConstant.DELIMITER, bolNo01, bolNo);
                }
            }
            String mrtl = element.getMrtl();
            BigDecimal salesAmt = NumberUtil.nullToZero(element.getSalesAmt());
            BigDecimal acctNum = MatchUtil.getSapBatchAmt(balanceCompareNumberType, element);
            //判断是否没有物料映射关系
            if (0 != BigDecimal.ZERO.compareTo(salesAmt) && 0 == BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(acctNum))) {
                noMrtlMappingList.add(mrtl);
            }

        }
        /*
          D01无系统发票号，且提单类型**30：退货提单XXX、XXX(具体提单号，有多个时用“、”隔开)未开系统票
          D02无系统发票号，且提单类型**02：销售提单XXX、XXX(具体提单号，有多个时用“、”隔开)未ZDF
          D03无系统发票号，且提单类型**01：标准销售提单XXX、XXX(具体提单号，有多个时用“、”隔开)未开系统票
         */
        String diffCode = "";
        String diffTxt = "";
        if (StringUtils.isNotEmpty(bolNo30)) {
            diffCode = linkStr(AcrcRuleConstant.SEMICOLON, diffCode, AcrcConstant.DIFF_CODE_D01);
            diffTxt = linkStr(AcrcRuleConstant.SEMICOLON, diffTxt, MessageUtil.getMessageParam(MessageConstant.DIFF_DES_D01, bolNo30));
        }
        if (StringUtils.isNotEmpty(bolNo02)) {
            diffCode = linkStr(AcrcRuleConstant.SEMICOLON, diffCode, AcrcConstant.DIFF_CODE_D02);
            diffTxt = linkStr(AcrcRuleConstant.SEMICOLON, diffTxt, MessageUtil.getMessageParam(MessageConstant.DIFF_DES_D02, bolNo02));
        }
        if (StringUtils.isNotEmpty(bolNo01)) {
            diffCode = linkStr(AcrcRuleConstant.SEMICOLON, diffCode, AcrcConstant.DIFF_CODE_D03);
            diffTxt = linkStr(AcrcRuleConstant.SEMICOLON, diffTxt, MessageUtil.getMessageParam(MessageConstant.DIFF_DES_D03, bolNo01));
        }
        /*
          D04分组号内存在我司数据，差异数量>0目已选择客户对账数量合计>0:销售数据部分匹配-我司数量比客户数量少X
          D05分组号内存在我司数据，差异数量<0且已选择客户对账数量合计>0:销售数据部分匹配-我司数量比客户数量多X
          D06分组号内存在我司数据，差异数量>0且已选择客户对账数量合计<0:退货数据部分匹配-我司数量比客户数量多X
          D07分组号内存在我司数据，差异数量<0且已选择客户对账数量合计<0:退货数据部分匹配-我司数量比客户数量少X
         */
        // 客户对账数量
        BigDecimal docAmt = displayMarketData.getDocAmt();
        // 差异金额
        BigDecimal diffAmt = displayMarketData.getDiffAmt();

        // 差异数量大于0
        if (diffAmt != null && diffAmt.compareTo(BigDecimal.ZERO) > 0) {
            // 对账数量大于0
            if (docAmt != null && docAmt.compareTo(BigDecimal.ZERO) > 0) {
                diffCode = linkStr(AcrcRuleConstant.SEMICOLON, diffCode, AcrcConstant.DIFF_CODE_D04);
                diffTxt = linkStr(AcrcRuleConstant.SEMICOLON, diffTxt, MessageUtil.getMessageParam(MessageConstant.DIFF_DES_D04, diffAmt.abs().setScale(3, RoundingMode.HALF_UP).toString()));
            }
            // 对账数量小于0
            if (docAmt != null && docAmt.compareTo(BigDecimal.ZERO) < 0) {
                diffCode = linkStr(AcrcRuleConstant.SEMICOLON, diffCode, AcrcConstant.DIFF_CODE_D06);
                diffTxt = linkStr(AcrcRuleConstant.SEMICOLON, diffTxt, MessageUtil.getMessageParam(MessageConstant.DIFF_DES_D06, diffAmt.abs().setScale(3, RoundingMode.HALF_UP).toString()));
            }
        }
        // 差异数量小于0
        if (diffAmt != null && diffAmt.compareTo(BigDecimal.ZERO) < 0) {
            // 对账数量大于0
            if (docAmt != null && docAmt.compareTo(BigDecimal.ZERO) > 0) {
                diffCode = linkStr(AcrcRuleConstant.SEMICOLON, diffCode, AcrcConstant.DIFF_CODE_D05);
                diffTxt = linkStr(AcrcRuleConstant.SEMICOLON, diffTxt, MessageUtil.getMessageParam(MessageConstant.DIFF_DES_D05, diffAmt.abs().setScale(3, RoundingMode.HALF_UP).toString()));
            }
            // 对账数量小于0
            if (docAmt != null && docAmt.compareTo(BigDecimal.ZERO) < 0) {
                diffCode = linkStr(AcrcRuleConstant.SEMICOLON, diffCode, AcrcConstant.DIFF_CODE_D07);
                diffTxt = linkStr(AcrcRuleConstant.SEMICOLON, diffTxt, MessageUtil.getMessageParam(MessageConstant.DIFF_DES_D07, diffAmt.abs().setScale(3, RoundingMode.HALF_UP).toString()));
            }
        }

        //没有物料映射
        if (CollUtil.isNotEmpty(noMrtlMappingList)) {
            diffCode = linkStr(AcrcRuleConstant.SEMICOLON, diffCode, AcrcConstant.DIFF_CODE_D10);
            diffTxt = linkStr(AcrcRuleConstant.SEMICOLON, diffTxt,
                    MessageUtil.getMessageParam(MessageConstant.DIFF_DES_D10,
                            String.join(AcrcRuleConstant.DELIMITER, noMrtlMappingList)));
        }
        // 设置差异描述
        displayMarketData.setDiffCode(diffCode);
        displayMarketData.setDiffTxt(diffTxt);
    }

    /**
     * @MethodName: setDiffDescByMarketData
     * @Description: 客户数据赋值差异原因
     * @Author: yangmingrui
     * @Date: 2025/6/18 17:38
     * @param: balanceCompareNumberType
     * @param: mktList
     * @param: displayMarketData
     */
    public static void setDiffDescByMarketData(String balanceCompareNumberType, List<AcrcFormMarketData> mktList, DiffFormMatchDisDto displayMarketData) {
        //没有物料映射表关系的物料清单
        String diffCode = "";
        String diffTxt = "";
        List<String> noMrtlMappingList = new ArrayList<>();
        for (AcrcFormMarketData element : mktList) {
            String mrtl = element.getMrtl();
            BigDecimal amtInBox = NumberUtil.nullToZero(element.getAmtInbox());
            BigDecimal acctNum = MatchUtil.getMarketBatchAmt(balanceCompareNumberType, element);
            //判断是否没有物料映射关系
            if (0 != BigDecimal.ZERO.compareTo(amtInBox) && 0 == BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(acctNum))) {
                noMrtlMappingList.add(mrtl);
            }
        }

        //没有物料映射
        if (CollUtil.isNotEmpty(noMrtlMappingList)) {
            diffCode = linkStr(AcrcRuleConstant.SEMICOLON, diffCode, AcrcConstant.DIFF_CODE_D10);
            diffTxt = linkStr(AcrcRuleConstant.SEMICOLON, diffTxt,
                    MessageUtil.getMessageParam(MessageConstant.DIFF_DES_D10,
                            String.join(AcrcRuleConstant.DELIMITER, noMrtlMappingList)));
        }

        // 设置差异描述
        displayMarketData.setDiffCode(diffCode);
        displayMarketData.setDiffTxt(diffTxt);
    }

    /**
     * @MethodName: setDiffDescByBolUnit
     * @Description:
     * @Author: yangmingrui
     * @Date: 2025/6/18 18:00
     * @param: output
     */
    public static void setDiffDescByBolUnit(List<DiffFormMatchDisDto> list) {
        //新增状态11： 若为提单单位对账，且一个分组内我司数据存在多个销售单位：未选择客户结算单位；
        // 1. 按groupNo分组
        Map<Integer, List<DiffFormMatchDisDto>> groupMap = list.stream()
                .collect(Collectors.groupingBy(DiffFormMatchDisDto::getGroupNo));

        // 2. 处理每个分组
        for (List<DiffFormMatchDisDto> group : groupMap.values()) {
            // 2.1 检查分组是否同时包含两种数据源
            boolean hasSap = group.stream().anyMatch(dto -> AcrcConstant.DATA_CATG_SAP.equals(dto.getDataSource()));
            boolean hasMarket = group.stream().anyMatch(dto -> AcrcConstant.DATA_CATG_MARKET.equals(dto.getDataSource()));

            if (!(hasSap && hasMarket)) {
                continue;
            }

            // 2.2 获取我司数据的所有销售单位（去重）
            List<String> sapSalesUnits = group.stream()
                    .filter(dto -> AcrcConstant.DATA_CATG_SAP.equals(dto.getDataSource()))
                    .map(DiffFormMatchDisDto::getSalesUnit)
                    .distinct()
                    .toList();

            // 2.3 检查我司数据是否有多个不同销售单位
            if (sapSalesUnits.size() > 1) {
                // 2.4 遍历分组中的客户数据
                group.stream()
                        .filter(dto -> AcrcConstant.DATA_CATG_MARKET.equals(dto.getDataSource()))
                        .filter(dto -> StringUtils.isEmpty(dto.getSettlementUnit()))
                        .forEach(dto -> {
                            // 设置差异代码和描述
                            dto.setDiffCode(MessageConstant.DIFF_DES_D11);
                            dto.setDiffTxt("未选择客户结算单位");
                        });
            }
        }
    }

    /**
     * @param delimiter
     * @param preStr
     * @param sufStr
     * @return
     * @Description 链接字符串
     */
    public static String linkStr(String delimiter, String preStr, String sufStr) {
        if (StringUtils.isEmpty(preStr)) {
            return sufStr;
        }
        return preStr + delimiter + sufStr;
    }

    /**
     * @param balanceCompareNumberType 对比类型
     * @param displayData              显示数据
     * @param item                     sap数据
     * @return cn.wilmar.acrc.domain.dto.DiffFormMatchDisDto
     * @Description 合并SAP数据到无法匹配流程显示数据
     * @Author xinpu
     * @Date 2024-04-22 22:27
     */
    public static void mergeSapItemToDisplayData(String balanceCompareNumberType,
                                                 DiffFormMatchDisDto displayData,
                                                 AcrcFormSapData item,
                                                 Map<String, String> dicMatchReason) {
        // 合并标识：销售订单，提单
        displayData.setCustomQuantityId(String.join(AcrcRuleConstant.DELIMITER,
                item.getSalesOrder(), item.getBolNo()));
        // 对账数量
        displayData.setAcctNum(BatchFormUtils.convertZeroToNull(getSapBatchAmt(balanceCompareNumberType, item)));
        // 差异数量
        displayData.setDiffAmt(getSapBatchDiffAmt(balanceCompareNumberType, item));
        // 我司数量
        displayData.setSalesAmt(item.getSalesAmt());
        // 吨数
        displayData.setTonAmt(item.getTonAmt());
        // 采购订单号-取卖场采购订单号
        // 新采购订单号
        displayData.setNewPoNo(item.getNewPoNo());
        // 物料号
        displayData.setMrtl(item.getMrtl());
        // 物料描述
        displayData.setMrtlTxt(item.getMrtlTxt());
        // 销售单位
        displayData.setSalesUnit(item.getSalesUnit());
        // 提单号
        displayData.setBolNo(item.getBolNo());
        // 理货状态，更改为数据状态，提单类型为**02的：未ZDF和已ZDF，否则：未开系统票和已开系统票
        String tallyStatus = StringUtils.isNotEmpty(item.getSysInvoice()) ? TallyConstant.TALLY_STATUS_YES_ZDF : TallyConstant.TALLY_STATUS_NO_ZDF;
        displayData.setTallyStatus(tallyStatus);
        displayData.setTallyStatusDesc(getTallyStatusDesc(item.getLfart(), tallyStatus));
        displayData.setTallyStatusDesc(StringUtils.isNotEmpty(item.getSysInvoice()) ? TallyConstant.DESC_TALLY_STATUS_YES_ZDF : TallyConstant.DESC_TALLY_STATUS_NO_ZDF);
        // 备注=手工备注
        displayData.setComments(item.getSgbz());
        // 匹配原因
        displayData.setMtchReason(item.getMtchReason());
        // 匹配原因描述
        displayData.setMtchReasonTxt(getMatchReasonTxt(item.getMtchReason(), dicMatchReason));
        // pgi日期
        displayData.setPgiDate(item.getPgiDate());
        // 装运点
        displayData.setShippingPoint(item.getShippingPoint());
        // 装运点名称
        displayData.setShippingPointTxt(item.getShippingPointTxt());
        // 理货工厂
        displayData.setTallyPlant(item.getTallyPlant());
        // 理货工厂描述
        displayData.setTallyPlantTxt(item.getTallyPlantTxt());
        // zdf日期
        displayData.setZdfDate(item.getZdfDate());
        // 系统发票
        displayData.setSysInvoice(item.getSysInvoice());
        // 规格
        displayData.setSpec(item.getSpec());
        // 重量单位
        displayData.setUnit(item.getUnit());
        // 开票日期
        displayData.setInvoiceDate(item.getInvoiceDate());
        // 厂商编码
        displayData.setCscode(item.getCscode());
        // 厂商编码描述
        displayData.setCstext(item.getCstext());
        // 客户验收单号
        displayData.setMrNo(item.getMrNo());
        // 销售订单
        displayData.setSalesOrder(item.getSalesOrder());
        // 送达方
        displayData.setSendTo(item.getSendTo());
        // 送达方名称
        displayData.setSendToTxt(item.getSendToTxt());
        // 条码号
        displayData.setBarCode(item.getBarCode());
        // 商品编码
        displayData.setGoods(item.getGoods());
        // 对账单位
        displayData.setAcctUnit(item.getAcctUnit());
        // 数据来源
        displayData.setDataSource(AcrcConstant.DATA_CATG_SAP);
        displayData.setDataSourceTxt(MessageUtil.getMessage(MessageConstant.DATA_SOURCE_SAP));
        displayData.setBolUnitPrice(item.getBolUnitPrice());
    }

    /**
     * @param lfart       提单类型
     * @param tallyStatus 理货状态
     * @return java.lang.String
     * @Description 获取数据状态描述
     * @Author xinpu
     * @Date 2024-09-11 13:25
     */
    public static String getTallyStatusDesc(String lfart, String tallyStatus) {
        boolean isZdfType = StringUtils.isNotEmpty(lfart) && lfart.length() > 2 && AcrcConstant.UNTALLY_DELVO_SUFFIX.equals(lfart.substring(2));
        if (TallyConstant.TALLY_STATUS_NO_ZDF.equals(tallyStatus)) {
            return isZdfType ? TallyConstant.DESC_TALLY_STATUS_NO_ZDF : TallyConstant.DESC_TALLY_STATUS_NO_SYSINVOICE;
        } else {
            return isZdfType ? TallyConstant.DESC_TALLY_STATUS_YES_ZDF : TallyConstant.DESC_TALLY_STATUS_YES_SYSINVOICE;
        }
    }

    /**
     * @param balanceCompareNumberType 数量比较类型
     * @param item                     sap数据
     * @param itemIndex                行项目序号
     * @return cn.wilmar.acrc.domain.dto.DiffFormMatchDisDto
     * @Description 转换SAP未理货数据为无法匹配流程显示数据
     * @Author xinpu
     * @Date 2024-04-22 22:27
     */
    public static DiffFormMatchDisDto convertSapItemToNoTallyDisplayData(String balanceCompareNumberType, AcrcFormSapData item, String itemIndex) {
        DiffFormMatchDisDto displayData = new DiffFormMatchDisDto();
        BeanUtil.copyProperties(item, displayData);
        String lfart = item.getLfart();
        // 分组号
        displayData.setGroup(generateGroupId(item.getGroupNo()));
        // 合并标识，提单号，提单行项目号
        displayData.setCustomQuantityId(String.join(AcrcConstant.BALANCE_RULE_DELIMITER, item.getBolNo(), item.getBolItemNo()));
        // 对账数量
        displayData.setAcctNum(getSapBatchAmt(balanceCompareNumberType, item));
        // 理货状态，更改为数据状态，提单类型为**02的：未ZDF和已ZDF，否则：未开系统票和已开系统票
        displayData.setTallyStatus(TallyConstant.TALLY_STATUS_NO_ZDF);
        if (StringUtils.isNotEmpty(lfart) && lfart.length() > 2 && AcrcConstant.UNTALLY_DELVO_SUFFIX.equals(lfart.substring(2))) {
            displayData.setTallyStatusDesc(TallyConstant.DESC_TALLY_STATUS_NO_ZDF);
        } else {
            displayData.setTallyStatusDesc(TallyConstant.DESC_TALLY_STATUS_NO_SYSINVOICE);
        }
        // 备注=手工备注
        displayData.setComments(item.getSgbz());
        displayData.setItemId(String.join(AcrcConstant.BALANCE_RULE_DELIMITER, String.valueOf(itemIndex), displayData.getGroupNo().toString(), displayData.getCustomQuantityId()));
        // 序号-导出数据用
        displayData.setItemNumIndex(itemIndex);
        // 对账数量
        displayData.setRecosQty(displayData.getAcctNum());
        // 数据来源
        displayData.setDataSource(AcrcConstant.DATA_CATG_SAP);
        displayData.setDataSourceTxt(MessageUtil.getMessage(MessageConstant.DATA_SOURCE_SAP));
        return displayData;
    }

    /**
     * @param item 卖场数据行
     * @return cn.wilmar.acrc.domain.dto.DiffFormMatchDisDto
     * @Description 转换卖场数据为无法匹配流程显示数据
     * @Author xinpu
     * @Date 2024-04-22 22:27
     */
    public static DiffFormMatchDisDto convertMarketDataToDisplayData(String balanceCompareNumberType,
                                                                     AcrcFormMarketData item, Map<String, String> dicMatchReason) {
        DiffFormMatchDisDto displayData = new DiffFormMatchDisDto();
        // 对账批次号
        displayData.setBatchNo(item.getBatchNo());
        // 分组号
        displayData.setGroupNo(item.getGroupNo());
        // 结算单号
        displayData.setDocNo(item.getDocNo());
        // 合并标识，卖场取商联流水号
        displayData.setCustomQuantityId(item.getSlNo());
        // 采购订单号
        displayData.setPoNo(item.getPoNo());
        // 物料号
        displayData.setMrtl(item.getMrtl());
        // 物料描述
        displayData.setMrtlTxt(item.getMrtlTxt());
        // 销售单位
        // 客户结算数量=相同分组号汇总的结算单数量
        // 客户对账数量=相同分组号汇总的对账数量
        // 差异数量：如果是按箱对账，取最小单位差异数量，其他取差异数量
        displayData.setDiffAmt(BatchFormUtils.convertZeroToNull(getMarketBatchDiffAmt(balanceCompareNumberType, item)));
        // pgi日期
        displayData.setPgiDate(null);
        // 提单号
        displayData.setBolNo(item.getBolNo());
        // 验收单号
        displayData.setMrNo(item.getMrNo());
        // 销售订单
        displayData.setSalesOrder(item.getSalesOrder());
        // 送达方代码
        displayData.setSendTo(item.getSendTo());
        // 送达方名称
        displayData.setSendToTxt(item.getSendToTxt());
        // 条码号
        displayData.setBarCode(item.getBarCode());
        // 商品编码
        displayData.setGoods(item.getGoods());
        displayData.setGoodsTxt(item.getGoodsTxt());
        // 收退货日期
        displayData.setRrDate(item.getRrDate());
        // 备注=手工备注
        displayData.setComments(item.getSgbz());
        // 匹配方式，0-自动匹配（系统匹配）1-手工匹配
        displayData.setMtchMode(item.getMtchMode());
        // 数据来源 M-已匹配；U-未匹配；C-已取消
        displayData.setSourceType(item.getSourceType());
        // 匹配原因
        displayData.setMtchReason(item.getMtchReason());
        // 匹配原因描述
        displayData.setMtchReasonTxt(getMatchReasonTxt(item.getMtchReason(), dicMatchReason));
        // 我司数量：若未匹配到我司数据，显示0
        displayData.setSalesAmt(BigDecimal.ZERO);
        displayData.setAcctNum(BigDecimal.ZERO);
        // 对账单位
        displayData.setAcctUnit(getMatchAcctUnit(balanceCompareNumberType, item));
        // 删除标识-已取消标签页需要用到
        displayData.setIsDelete(item.getIsDelete());
        // 已取消界面新增字段：数据状态，已删除和待更新
        if (AcrcConstant.ACCT_DATA_SOURCE_CANCEL.equals(item.getSourceType())) {
            displayData.setDataStatusTxt("待更新");
            if (ObjectUtil.isNotNull(item.getIsDelete()) && item.getIsDelete() == 1) {
                displayData.setDataStatusTxt("已删除");
            }
        }
        if (AcrcConstant.ACCT_DATA_SOURCE_DELETED.equals(item.getSourceType())) {
            displayData.setDataStatusTxt("已删除");
        }
        // 数据来源
        displayData.setDataSource(AcrcConstant.DATA_CATG_MARKET);
        displayData.setDataSourceTxt(MessageUtil.getMessage(MessageConstant.DATA_SOURCE_MKT));
        displayData.setSlNo(item.getSlNo());
        displayData.setSettlementUnit(item.getSettlementUnit());
        displayData.setPriceAftDisc(item.getPriceAftDisc());
        displayData.setPriceBefDisc(item.getPriceBefDisc());
        displayData.setPriceAftDiscExtax(item.getPriceAftDiscExtax());
        displayData.setPriceBefDiscExtax(item.getPriceBefDiscExtax());
        // 客户单价
        displayData.setCustomerPrice(item.getPrice());
        return displayData;
    }

    /**
     * @param item 我方数据行
     * @return cn.wilmar.acrc.domain.dto.DiffFormMatchDisDto
     * @Description 转换我方单边数据为无法匹配流程显示数据
     * @Author xinpu
     * @Date 2024-04-22 22:27
     */
    public static DiffFormMatchDisDto convertBatchSapItemToDisplayData(String balanceCompareNumberType, AcrcFormSapData item, Map<String, String> dicMatchReason) {
        DiffFormMatchDisDto displayData = new DiffFormMatchDisDto();
        BeanUtil.copyProperties(item, displayData);
        // 合并标识，根据对账规则动态生成，例如对账规则采购订单号+物料时：分组号#采购订单号#物料号
        displayData.setCustomQuantityId(String.join(AcrcConstant.BALANCE_RULE_DELIMITER, item.getBolNo(), item.getBolItemNo()));
        // 理货状态，更改为数据状态，提单类型为**02的：未ZDF和已ZDF，否则：未开系统票和已开系统票
        String tallyStatus = StringUtils.isNotEmpty(item.getSysInvoice()) ? TallyConstant.TALLY_STATUS_YES_ZDF : TallyConstant.TALLY_STATUS_NO_ZDF;
        displayData.setTallyStatus(tallyStatus);
        displayData.setTallyStatusDesc(getTallyStatusDesc(item.getLfart(), tallyStatus));
        // 备注=手工备注
        displayData.setComments(item.getSgbz());
        // 匹配原因描述
        displayData.setMtchReasonTxt(getMatchReasonTxt(item.getMtchReason(), dicMatchReason));
        // 匹配原因描述
        displayData.setMtchReasonTxt(getMatchReasonTxt(item.getMtchReason(), dicMatchReason));
        // 卖场对账数据数量
        displayData.setDocAmt(BigDecimal.ZERO);
        // 卖场结算数量
        displayData.setSumAmtInbox(BigDecimal.ZERO);
        // 对账数量
        displayData.setAcctNum(getSapBatchAmt(balanceCompareNumberType, item));
        // 差异数量
        displayData.setDiffAmt(BatchFormUtils.convertZeroToNull(getSapBatchDiffAmt(balanceCompareNumberType, item)));
        // 数据来源
        displayData.setDataSource(AcrcConstant.DATA_CATG_SAP);
        displayData.setDataSourceTxt(MessageUtil.getMessage(MessageConstant.DATA_SOURCE_SAP));
        return displayData;
    }

    /**
     * @param matchReason    匹配原因编码字符串，以,分割
     * @param dicMatchReason 匹配原因字典码
     * @return java.lang.String
     * @Description 匹配原因编码转匹配原因描述
     * @Author xinpu
     * @Date 2024-05-04 23:11
     */
    public static String getMatchReasonTxt(String matchReason, Map<String, String> dicMatchReason) {
        if (StringUtils.isEmpty(matchReason)) {
            return null;
        }
        String[] split = matchReason.split(AcrcConstant.BALANCE_RULE_DELIMITER);
        List<String> matchReasonTxtList = new ArrayList<>();
        for (String key : split) {
            matchReasonTxtList.add(dicMatchReason.get(key));
        }
        return String.join(AcrcConstant.BALANCE_RULE_DELIMITER, matchReasonTxtList);
    }

    /***
     * @description 根据对账规则获取匹配KEY
     * @param items 匹配数据
     * @param balanceRule 对账规则
     * @param mrtlMap 物料映射关系
     * @return java.util.Set<java.lang.String> 匹配key清单
     * @author xinpu
     * @date 2024/1/15 18:45
     */
    public static Set<String> generateSapMatchkey(List<AcrcFormSapData> items, String balanceRule, List<DiffCfgMrtlMap> mrtlMap) {
        Set<String> output = new HashSet<>();
        List<String> keyList = new ArrayList<>();
        Map<String, List<DiffCfgMrtlMap>> mrtlGroupMap = new HashMap<>();
        if (CollUtil.isNotEmpty(mrtlMap)) {
            mrtlGroupMap = mrtlMap.stream()
                    .collect(Collectors.groupingBy(DiffCfgMrtlMap::getMrtl));
        }
        // 对账规则转字段清单
        List<String> ruleList = new ArrayList<>(Arrays.stream(balanceRule.split(AcrcConstant.BALANCE_RULE_DELIMITER)).toList());
        List<String> checkRuleList = new ArrayList<>(ruleList);
        checkRuleList.remove(AcrcConstant.RULE_PO_NO);
        boolean beMrtl = ruleList.contains(AcrcConstant.RULE_MRTL);
        // TODO 物料映射暂只处理了物料编码场景
        if (beMrtl) {
            // 对账规则包含物料时，添加临时匹配key
            checkRuleList.remove(AcrcConstant.RULE_MRTL);
            checkRuleList.add("tempMtckKey");
        }

        for (AcrcFormSapData item : items) {
            if (beMrtl && mrtlGroupMap.containsKey(item.getMrtl())) {
                item.setTempMtckKey(mrtlGroupMap.get(item.getMrtl()).getFirst().getGroupId().toString());
            } else {
                item.setTempMtckKey(item.getMrtl());
            }
            keyList.clear();
            // 对账规则对账字段常量：送达方， 客户采购订单号，客户验收单号，我司销售订单号，我司提单号，条码号，商品编码，物料号
            checkRuleList.forEach(ruleField -> keyList.add(BeanUtil.getProperty(item, ruleField)));
            if (ruleList.contains(AcrcConstant.RULE_PO_NO)) {
                if (StringUtils.isNotEmpty(item.getNewPoNo())) {
                    keyList.add(item.getNewPoNo());
                } else {
                    keyList.add(item.getPoNo());
                }
            }
            output.add(String.join(AcrcConstant.BALANCE_RULE_DELIMITER, keyList));
            log.info("generateSapMatchkey匹配key：{}", String.join(AcrcConstant.BALANCE_RULE_DELIMITER, keyList));
        }
        return output;
    }

    public static Set<String> generateMarketMatchkey(List<AcrcFormMarketData> items, String balanceRule, List<DiffCfgMrtlMap> mrtlMap, String sapPoNo, String sapMrNo) {
        Set<String> output = new HashSet<>();
        List<String> keyList = new ArrayList<>();
        Map<String, List<DiffCfgMrtlMap>> mrtlGroupMap = new HashMap<>();
        if (CollUtil.isNotEmpty(mrtlMap)) {
            mrtlGroupMap = mrtlMap.stream()
                    .collect(Collectors.groupingBy(DiffCfgMrtlMap::getMrtl));
        }
        // 对账规则转字段清单
        List<String> ruleList = new ArrayList<>(Arrays.stream(balanceRule.split(AcrcConstant.BALANCE_RULE_DELIMITER)).toList());
        List<String> checkRuleList = new ArrayList<>(ruleList);
        checkRuleList.remove(AcrcConstant.RULE_PO_NO);
        boolean beMrtl = ruleList.contains(AcrcConstant.RULE_MRTL);
        // TODO 物料映射暂只处理了物料编码场景
        if (beMrtl) {
            // 对账规则包含物料时，添加临时匹配key
            checkRuleList.remove(AcrcConstant.RULE_MRTL);
            checkRuleList.add("tempMtckKey");
        }

        if (ruleList.contains(AcrcConstant.RULE_PO_NO)) {
            checkRuleList.add(AcrcConstant.RULE_PO_NO);
        }

        updateCheckRuleList(checkRuleList);

        for (AcrcFormMarketData item : items) {
            if (beMrtl && mrtlGroupMap.containsKey(item.getMrtl())) {
                item.setTempMtckKey(mrtlGroupMap.get(item.getMrtl()).getFirst().getGroupId().toString());
            } else {
                item.setTempMtckKey(item.getMrtl());
            }
            keyList.clear();
            // 对账规则对账字段常量：送达方， 客户采购订单号，客户验收单号，我司销售订单号，我司提单号，条码号，商品编码，物料号
            checkRuleList.forEach(ruleField -> {
                // #8383 #8570无法匹配流程处理差异时生成新匹配key时，增加#5113 按采购订单号、验收单号、提单号对账逻辑优化功能
                if (StringUtils.equals(AcrcConstant.RULE_PO_NO, ruleField) && StringUtils.isNotEmpty(sapPoNo)) {
                    keyList.add(sapPoNo);
                } else if (StringUtils.equals(AcrcConstant.RULE_MR_NO, ruleField) && StringUtils.isNotEmpty(sapMrNo)) {
                    keyList.add(sapMrNo);
                } else {
                    keyList.add(BeanUtil.getProperty(item, ruleField));
                }
            });
            output.add(String.join(AcrcConstant.BALANCE_RULE_DELIMITER, keyList));
            log.info("generateMarketMatchkey匹配key：{}", String.join(AcrcConstant.BALANCE_RULE_DELIMITER, keyList));
        }
        return output;
    }

    public static void updateCheckRuleList(List<String> checkRuleList) {
        // 遍历列表，找到并替换目标元素
        for (int i = 0; i < checkRuleList.size(); i++) {
            if (AcrcConstant.RECIPIENT_PO.equals(checkRuleList.get(i))) {
                checkRuleList.set(i, AcrcConstant.RULE_PO_NO);
            }
        }
    }

    /***
     * @description 根据匹配原因处理新对账规则
     * @param balanceRule 原对账规则
     * @param handleOptions 匹配原因
     * @param beIgnoreMrtl 是否忽略物料编码
     * @return java.lang.String
     * @author xinpu
     * @date 2024/1/15 9:58
     */
    public static String handleNewRuleByMatchReason(String balanceRule, List<String> handleOptions, boolean beIgnoreMrtl) {
        // 根据英文逗号分割对账规则，转换list
        List<String> ruleList = new ArrayList<>(Arrays.asList(balanceRule.split(AcrcConstant.BALANCE_RULE_DELIMITER)));
        if (beIgnoreMrtl) {
            // 忽略物料编码时，从对账规则中移除物料
            ruleList.remove(AcrcConstant.RULE_MRTL);
        }
        // 匹配原因转换字段
        List<String> optionToRuleList = optionToRuleList(handleOptions);
        // 使用Stream API过滤并移除指定的元素
        return ruleList.stream().filter(rule -> !optionToRuleList.contains(rule))
                .collect(Collectors.joining(AcrcConstant.BALANCE_RULE_DELIMITER));
    }

    /**
     * @param balanceAccountRule 对账规则
     * @return java.lang.String
     * @Description 转换对账规则名称
     * @Author xinpu
     * @Date 2024-04-26 4:12
     */
    public static String convertRuleDesc(String balanceAccountRule) {
        if (StringUtils.isEmpty(balanceAccountRule)) {
            return "";
        }
        // 对账规则对账字段常量：送达方， 客户采购订单号，客户验收单号，我司销售订单号，我司提单号，条码号，商品编码，物料号
        List<String> ruleCodeList = new ArrayList<>();
        Collections.addAll(ruleCodeList, balanceAccountRule.split(AcrcConstant.BALANCE_RULE_DELIMITER));
        List<String> output = ruleCodeList.stream().map(BatchConstant.BALANCE_RULE_TYPE_MAP::get).toList();
        return String.join("+", output);
    }

    /**
     * @param balanceAmountType 对账规则
     * @return java.lang.String
     * @Description 转换对账金额类型名称
     * @Author xinpu
     * @Date 2024-04-26 4:12
     */
    public static String convertBalanceAmountDesc(String balanceAmountType) {
        if (StringUtils.isEmpty(balanceAmountType)) {
            return "";
        }
        // 从对账规则字典码中获取描述
        // 获取字典码：ar_ar01_balance_compare_amount_type
        List<SysDictData> dictData = DictUtils.getDictCache(DictConstant.BALANCE_COMPARE_AMOUNT_TYPE);
        if (ObjectUtil.isNotNull(dictData)) {
            Map<String, List<SysDictData>> handleMap = dictData.stream().collect(Collectors.groupingBy(SysDictData::getDictValue));
            return handleMap.get(balanceAmountType).getFirst().getDictLabel();
        }
        return "";
    }

    /**
     * @param groupNum 根据分组号生成分组编码
     * @return java.lang.String
     * @description 根据分组编码生成分组号
     * @author xinpu
     * @date 2024/1/18 19:09
     */
    public static String generateGroupId(int groupNum) {
        return String.format(AcrcConstant.REGEX_GROUP_ID, groupNum);
    }

    /**
     * @param balanceCompareNumberType 对账比较数量类型
     * @param marketData               卖场数据清单
     * @return java.math.BigDecimal
     * @Description 合计卖场的对账数量
     * @Author xinpu
     * @Date 2024-05-14 21:24
     */
    private static BigDecimal sumMarketDocAmt(String balanceCompareNumberType, List<AcrcFormMarketData> marketData) {
        return marketData.stream().map(item -> NumberUtil.nullToZero(getMarketBatchAmt(balanceCompareNumberType, item))).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * @param marketData 卖场数据清单
     * @return java.math.BigDecimal
     * @Description 合计卖场的结算数量
     * @Author xinpu
     * @Date 2024-05-14 21:24
     */
    private static BigDecimal sumMarketAmtInbox(List<AcrcFormMarketData> marketData) {
        return marketData.stream().map(item -> NumberUtil.nullToZero(item.getAmtInbox())).reduce(BigDecimal.ZERO, BigDecimal::add);
    }


    /**
     * @param invoiceStatusData 根据提单号清单查询到的发票抬头数据
     * @return java.util.List<java.lang.String>
     * @Description 解析有合法系统发票的提单号
     * @Author xinpu
     * @Date 2024-04-11 9:17
     */
    public static List<String> getInvoiceBolNoList(List<MdmSapInvoiceHead> invoiceStatusData) {
        if (CollUtil.isEmpty(invoiceStatusData)) {
            return new ArrayList<>();
        }
        return invoiceStatusData.stream().map(MdmSapInvoiceHead::getZuonr).toList();
    }

    /**
     * @param item SAP对账数据
     * @return java.math.BigDecimal
     * @Description 获取SAP对账数量
     * @Author xinpu
     * @Date 2024-04-23 16:59
     */
    public static BigDecimal getSapBatchAmt(String balanceNumType, AcrcFormSapData item) {
        // 根据对账单位获取对账数量，对账单位为箱时，取最小包装单位数量
//        return switch (balanceNumType) {
//            case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX -> NumberUtil.nullToZero(item.getMinUnitNum());
//            case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_TON -> NumberUtil.nullToZero(item.getTonNum());
//            case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_MIN_UNIT -> NumberUtil.nullToZero(item.getMinUnitNum());
//            case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT -> NumberUtil.nullToZero(item.getBolUnitNum());
//            case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_PACK_UNIT -> NumberUtil.nullToZero(item.getPackUnitNum());
//            default -> BigDecimal.ZERO;
//        };
        //对账数量
        BigDecimal acctNum = item.getMinUnitNum();
        if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_TON.equals(balanceNumType)) {
            acctNum = item.getTonNum();
        } else if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT.equals(balanceNumType)) {
//            acctNum = item.getSalesAmt();
            acctNum = item.getAcctNum();
        }
        return acctNum;
    }

    /**
     * @param balanceNumType 对账单位
     * @param item           卖场数据
     * @return java.math.BigDecimal
     * @Description 获取卖场对账数量
     * @Author xinpu
     * @Date 2024-05-05 10:16
     */
    public static BigDecimal getMarketBatchAmt(String balanceNumType, AcrcFormMarketData item) {
//        // 根据对账单位获取对账数量，对账单位为箱时，取最小包装单位数量，其他都取对账数量
//        if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(balanceNumType)) {
//            return NumberUtil.nullToZero(item.getMinUnitNum());
//        } else {
//            return NumberUtil.nullToZero(item.getAmtInbox());
//        }
        return NumberUtil.nullToZero(item.getAcctNum());
    }

    /**
     * @param balanceNumType 对账单位
     * @param item           卖场数量
     * @return java.math.BigDecimal
     * @Description 获取卖场数量差异
     * @Author xinpu
     * @Date 2024-05-05 10:17
     */
    public static BigDecimal getSapBatchDiffAmt(String balanceNumType, AcrcFormSapData item) {
        // 根据对账单位获取对账数量，对账单位为箱时，取最小包装单位差异数量，其他取正常差异数量
        if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(balanceNumType)) {
            return NumberUtil.nullToZero(item.getDiffMinAmt());
        } else {
            return NumberUtil.nullToZero(item.getDiffAmt());
        }
    }

    /**
     * @param balanceNumType 对账单位
     * @param item           卖场数量
     * @return java.math.BigDecimal
     * @Description 获取卖场数量差异
     * @Author xinpu
     * @Date 2024-05-05 10:17
     */
    public static BigDecimal getMarketBatchDiffAmt(String balanceNumType, AcrcFormMarketData item) {
        // 根据对账单位获取对账数量，对账单位为箱时，取最小包装单位差异数量，其他取正常差异数量
        if (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(balanceNumType)) {
            return NumberUtil.nullToZero(item.getDiffMinAmt());
        } else {
            return NumberUtil.nullToZero(item.getDiffAmt());
        }
    }

    public static String getMatchAcctUnit(String balanceNumType, AcrcFormMarketData item) {
//        return switch (balanceNumType) {
//            case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX -> item.getMinUnit();
//            case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_TON -> "MT";
//            case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_MIN_UNIT -> item.getMinUnit();
//            case AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT -> "提单单位";
//            default -> "未知";
//        };
        return item.getAcctUnit();
    }

    /**
     * @param handleOptions 匹配原因清单
     * @return java.util.List<java.lang.String>
     * @description 匹配原因转对账规则字段
     * @author xinpu
     * @date 2024/1/15 10:39
     */
    private static List<String> optionToRuleList(List<String> handleOptions) {
        // 串收原因(提单号，销售订单号，采购订单号，验收单号)，商品编码有误，条码有误和送达方有误
        List<String> optionToRuleList = new ArrayList<>();
        if (handleOptions.contains(MatchConstant.MATCHING_REASON_01)) {
            // 串收（采购订单号不一致）:含采购订单号和送达方采购订单号
            optionToRuleList.add(AcrcConstant.RULE_PO_NO);
            optionToRuleList.add(AcrcConstant.RECIPIENT_PO);
        }
        if (handleOptions.contains(MatchConstant.MATCHING_REASON_02)) {
            // 串收（提单号不一致）
            optionToRuleList.add(AcrcConstant.RULE_BOL_NO);
        }
        if (handleOptions.contains(MatchConstant.MATCHING_REASON_04)) {
            // 串收（验收单号不一致）
            optionToRuleList.add(AcrcConstant.RULE_MR_NO);
        }
        if (handleOptions.contains(MatchConstant.MATCHING_REASON_05)) {
            //串收（销售订单号不一致）
            optionToRuleList.add(AcrcConstant.RULE_SALES_ORDER);
        }
        if (handleOptions.contains(MatchConstant.MATCHING_REASON_06)) {
            // 商品编码有误
            optionToRuleList.add(AcrcConstant.RULE_GOODS);
        }
        if (handleOptions.contains(MatchConstant.MATCHING_REASON_07)) {
            // 条码有误
            optionToRuleList.add(AcrcConstant.RULE_BAR_CODE);
        }
        if (handleOptions.contains(MatchConstant.MATCHING_REASON_08)) {
            // 送达方有误
            optionToRuleList.add(AcrcConstant.RULE_SEND_TO);
        }
        return optionToRuleList;
    }

    /**
     * @param balanceCompareNumberType 对账比较数量类型
     * @return boolean
     * @Description 是否按箱对账
     * @Author xinpu
     * @Date 2024-05-10 10:09
     */
    public static boolean isBoxBatch(String balanceCompareNumberType) {
        return AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(balanceCompareNumberType);
    }

    /**
     * @param item   行项目数据
     * @param remark 备注
     * @Description 赋值卖场数据手工备注
     * @Author xinpu
     * @Date 2024-05-10 11:40
     */
    public static void setMarketSgbz(AcrcFormMarketData item, String remark) {
        String sgbz = item.getSgbz();
        if (StringUtils.isNotEmpty(sgbz)) {
            item.setSgbz(String.join(AcrcConstant.BALANCE_RULE_DELIMITER, sgbz, remark));
        } else {
            item.setSgbz(remark);
        }
    }

    /**
     * @param item   行项目数据
     * @param remark 备注
     * @Description 赋值我方数据手工备注
     * @Author xinpu
     * @Date 2024-05-10 11:40
     */
    public static void setSapSgbz(AcrcFormSapData item, String remark) {
        String sgbz = item.getSgbz();
        if (StringUtils.isNotEmpty(sgbz)) {
            item.setSgbz(String.join(AcrcConstant.BALANCE_RULE_DELIMITER, sgbz, remark));
        } else {
            item.setSgbz(remark);
        }
    }

    /**
     * @param splitAmt     拆分数量
     * @param sapBatchAmt  对账数量
     * @param handleNumber 待计算数量
     * @return java.math.BigDecimal
     * @Description 处理拆分数据，保留3位小数
     * @Author xinpu
     * @Date 2024-05-27 14:50
     */
    public static BigDecimal countSplitNum(BigDecimal splitAmt, BigDecimal sapBatchAmt, BigDecimal handleNumber) {
        if (NumberUtil.nullToZero(sapBatchAmt).compareTo(BigDecimal.ZERO) == 0) {
            sapBatchAmt = BigDecimal.ONE;
        }
        return NumberUtil.nullToZero(handleNumber).multiply(NumberUtil.nullToZero(splitAmt)).divide(sapBatchAmt, 3, RoundingMode.HALF_UP);
    }

    /**
     * @param splitAmt     拆分数量
     * @param sapBatchAmt  对账数量
     * @param handleAmount 待计算金额
     * @return java.math.BigDecimal
     * @Description 处理拆分金额，保留2位小数
     * @Author xinpu
     * @Date 2024-05-27 14:50
     */
    public static BigDecimal countSplitAmount(BigDecimal splitAmt, BigDecimal sapBatchAmt, BigDecimal handleAmount) {
        if (NumberUtil.nullToZero(sapBatchAmt).compareTo(BigDecimal.ZERO) == 0) {
            sapBatchAmt = BigDecimal.ONE;
        }
        return NumberUtil.nullToZero(handleAmount).multiply(NumberUtil.nullToZero(splitAmt)).divide(sapBatchAmt, 2, RoundingMode.HALF_UP);
    }

    /**
     * @param batchNo 对账批次号
     * @return java.util.Date
     * @Description 从缓存中获取当前对账批次号的锁定时间
     * @Author xinpu
     * @Date 2024-10-18 14:25
     */
    public static Date getPageLoadingTime(String batchNo) {
        String redisKey = getBatchLockDateKey(batchNo);
        RedisService redisService = SpringUtils.getBean(RedisService.class);
        return Optional.ofNullable(redisService.getCacheObject(redisKey))
                .map(DateUtils::parseDate)
                .orElse(null);
    }

    /**
     * @param batchNo 批次号
     * @return java.lang.String
     * @Description 获取对账批次锁的key
     * @Author xinpu
     * @Date 2024-10-29 14:40
     */
    public static String getBatchLockKey(String batchNo) {
        return String.join(":", CacheConstants.LOCK_SCENARIO_BATCH_HANDLE, batchNo);
    }

    /**
     * @param batchNo 批次号
     * @return java.lang.String
     * @Description 获取对账批次锁枷锁日期的key
     * @Author xinpu
     * @Date 2024-10-29 14:40
     */
    public static String getBatchLockDateKey(String batchNo) {
        return String.join(":", CacheConstants.LOCK_SCENARIO_BATCH_HANDLE, String.join("_", batchNo, "date"));
    }

    /**
     * @param currentPageNumStr 当前页码
     * @param index             流水号
     * @return java.lang.String
     * @Description 获取行项目序号
     * @Author xinpu
     * @Date 2024-12-26 13:12
     */
    @org.jetbrains.annotations.NotNull
    public static String getItemNumIndex(String currentPageNumStr, AtomicInteger index) {
        return String.join(AcrcRuleConstant.SPLIT_DELIMITER, currentPageNumStr, String.valueOf(index.getAndIncrement()));
    }

    /**
     * @MethodName: getUnMatchFormFlag
     * @Description: 获取无法匹配数据跟进流程表单标记
     * @Author: yangmingrui
     * @Date: 2025/3/16 21:15
     * @param: batchNo 对账批次号
     * @return: cn.wilmar.acrc.domain.dto.UnmatchTabFlagDTO
     */
    public static UnmatchTabFlagDTO getUnMatchFormFlag(String batchNo) {
        UnmatchTabFlagDTO tabFlag = new UnmatchTabFlagDTO();
        if (StringUtils.isNotEmpty(batchNo)) {
            IAcrcFormBatchHeadService batchHeadService = SpringUtils.getBean(IAcrcFormBatchHeadService.class);
            AcrcFormBatchHead batchHead = batchHeadService.queryFormBatchHeadFromMaster(batchNo);
            if (ObjectUtil.isNotNull(batchHead)) {
                String compareNumberType = batchHead.getBalanceCompareNumberType();
                IAcrcFormMarketDataService marketDataService = SpringUtils.getBean(IAcrcFormMarketDataService.class);
                List<AcrcFormMarketData> mktList = marketDataService.queryFormMarketDataFromMaster(batchNo, null);
                IAcrcFormSapDataService sapDataService = SpringUtils.getBean(IAcrcFormSapDataService.class);
                List<AcrcFormSapData> sapList = sapDataService.queryFormSapDataFromMaster(batchNo, null);
                IAcrcFormMarketDataDeleService mktDataDeleService = SpringUtils.getBean(IAcrcFormMarketDataDeleService.class);
                List<AcrcFormMarketDataDele> deleMktList = mktDataDeleService.queryDataFromMaster(batchNo, null);
                //是否存在待确认
                boolean existUnconfirmed = BatchFormUtils.hasQuanDiff(compareNumberType, sapList, mktList);
                //是否存在未开票
                boolean existUninvoiced = BatchFormUtils.hasUntallyData(sapList);
                //是否存在已取消
                boolean existCanceled = CollUtil.isNotEmpty(deleMktList);
                //是否存在已匹配(量差中的已匹配指数量差异为0)
                boolean mktExistMatched =
                        CollUtil.isNotEmpty(mktList) && mktList.stream().anyMatch(
                                mkt -> (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(compareNumberType)
                                        && 0 != BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(mkt.getDiffMinAmt())))
                                        || (!AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(compareNumberType)
                                        && 0 != BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(mkt.getDiffAmt()))));

                boolean sapExistMatched =
                        CollUtil.isNotEmpty(sapList) && sapList.stream().anyMatch(
                                sap -> (AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(compareNumberType)
                                        && 0 != BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(sap.getDiffMinAmt())))
                                        || (!AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOX.equals(compareNumberType)
                                        && 0 != BigDecimal.ZERO.compareTo(NumberUtil.nullToZero(sap.getDiffAmt()))));

                tabFlag.setExistUnconfirmed(existUnconfirmed);
                tabFlag.setExistUninvoiced(existUninvoiced);
                tabFlag.setExistCanceled(existCanceled);
                tabFlag.setExistMatched(mktExistMatched || sapExistMatched);
            }
        }
        return tabFlag;
    }

    /**
     * @MethodName: validMergeAcct
     * @Description: 判断是否可以合并对账
     * @Author: yangmingrui
     * @Date: 2025/5/14 21:58
     * @param: batchNo
     * @return: String
     */
    public static String validMergeAcct(String batchNo) {
        if (StringUtils.isEmpty(batchNo)) {
            return StringUtils.EMPTY;
        }

        ICommCcpHeadService commCcpHeadService = SpringUtils.getBean(ICommCcpHeadService.class);
        Set<String> targetProcTypes = Set.of(
                AcrcProcTypeEnum.AR04.getProcType(),
                AcrcProcTypeEnum.AR05.getProcType(),
                AcrcProcTypeEnum.AR06.getProcType());

        Set<String> targetBusTypes = Set.of(
                AcrcConstant.BUSINESS_TYPE_INVENTORY);

        List<CommCcpHead> commHeadList = commCcpHeadService.list(new LambdaQueryWrapper<CommCcpHead>()
                .eq(CommCcpHead::getBatchNo, batchNo)
                .and(wrapper -> wrapper.in(CommCcpHead::getProcType, targetProcTypes)
                        .or()
                        .in(CommCcpHead::getBusinessType, targetBusTypes)));

        if (CollUtil.isEmpty(commHeadList)) {
            return StringUtils.EMPTY;
        }

        List<String> busidList = commHeadList.stream()
                .map(CommCcpHead::getBusinessId)
                .distinct()
                .toList();

        StringBuilder sbd = new StringBuilder();
        if (CollUtil.isNotEmpty(busidList)) {
            IAcrcMdmService acrcMdmService = SpringUtils.getBean(IAcrcMdmService.class);
            List<FlowInstance> procList = acrcMdmService.queryProcStatusMap(busidList);

            Map<String, String> procMap = CollUtil.isNotEmpty(procList) ?
                    procList.stream()
                            .collect(Collectors.toMap(
                                    FlowInstance::getBusinessId,
                                    FlowInstance::getStatus,
                                    (oldValue, newValue) -> newValue))
                    : Collections.emptyMap();

            for (CommCcpHead head : commHeadList) {
                String procType = head.getProcType();
                String status = procMap.get(head.getBusinessId());
                if (!ProcessConstants.Status.CANCELED.getState().equals(status)) {
                    if (!StringUtils.equals(AcrcProcTypeEnum.AR03.getProcType(), procType)) {
                        sbd.append(AcrcProcTypeEnum.getProcTypeDescByProcType(procType)).append(AcrcConstant.BALANCE_RULE_DELIMITER);
                    }else{
                        //量差流程一定是盘盈亏，合并对账只会校验量差的盘盈亏流程
                        sbd.append("盘盈亏流程").append(AcrcConstant.BALANCE_RULE_DELIMITER);
                    }
                }
            }
        } else {
            // busidList 为空的情况
            for (CommCcpHead head : commHeadList) {
                sbd.append(AcrcProcTypeEnum.getProcTypeDescByProcType(head.getProcType())).append(AcrcConstant.BALANCE_RULE_DELIMITER);
            }
        }

        if (!sbd.isEmpty()) {
            // 删除最后一个逗号
            sbd.deleteCharAt(sbd.length() - 1);
        }

        return sbd.toString();
    }

    /**
     * @MethodName: mergeZdfReturn
     * @Description: 合并调整单和参照退货数据
     * @Author: yangmingrui
     * @Date: 2025/6/11 8:03
     * @param: list
     */
    public static void mergeZdfReturn(List<DiffFormMatchDisDto> list) {
        if (CollUtil.isNotEmpty(list) && list.stream().anyMatch(
                item -> null != item.getGroupNo() && (AcrcConstant.DATA_TYPE_FLAG_TZ.equals(item.getDataTypeFlag())
                        || AcrcConstant.DATA_TYPE_FLAG_TH.equals(item.getDataTypeFlag())
                        || AcrcConstant.DATA_TYPE_FLAG_OD.equals(item.getDataTypeFlag())))) {
            //获取批次内的调整单及参照退货数据，包括对应的原数据
            List<DiffFormMatchDisDto> zdfReturnList = getZdfReturnData(list);
            if (CollUtil.isNotEmpty(zdfReturnList)) {
                //获取除调整单和参照退货以外的数据
                List<DiffFormMatchDisDto> remList = MatchUtil.filterListSimple(list, zdfReturnList);
                //合并处理
                List<DiffFormMatchDisDto> mergedList = mergeZdfList(zdfReturnList);

                List<DiffFormMatchDisDto> resultList = new ArrayList<>();
                if (CollUtil.isNotEmpty(remList)) {
                    resultList.addAll(remList);
                }
                if (CollUtil.isNotEmpty(mergedList)) {
                    resultList.addAll(mergedList);
                }
                // 清空原集合并添加合并后的数据
                list.clear();
                list.addAll(resultList);
            }
        }
    }

    /**
     * @MethodName: getZdfReturnData
     * @Description: 获取量差数据中的退货和调整单数据
     * @Author: yangmingrui
     * @Date: 2025/6/11 1:48
     * @param: list
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.DiffFormMatchDisDto>
     */
    public static List<DiffFormMatchDisDto> getZdfReturnData(List<DiffFormMatchDisDto> list) {
        // 获取第一类数据（dataTypeFlag为TZ或TH），必须是批次内的,分组号不为空
        List<DiffFormMatchDisDto> typeFilterData = list.stream()
                .filter(data -> null != data.getGroupNo() && (AcrcConstant.DATA_TYPE_FLAG_TZ.equals(data.getDataTypeFlag())
                        || AcrcConstant.DATA_TYPE_FLAG_TH.equals(data.getDataTypeFlag())
                        || AcrcConstant.DATA_TYPE_FLAG_OD.equals(data.getDataTypeFlag())))
                .collect(Collectors.toCollection(ArrayList::new));

        // 提取第一类数据中的(BolNo, BolItemNo)组合
        Set<Map.Entry<String, String>> bolKeySet = typeFilterData.stream()
                .map(data -> new AbstractMap.SimpleEntry<>(
                        data.getBolNo(),
                        data.getBolItemNo()))
                .collect(Collectors.toSet());

        // 获取第二类数据（匹配bolNo和bolItemNo），必须是批次内的,分组号不为空
        return list.stream()
                .filter(data -> null != data.getGroupNo() && bolKeySet.contains(
                        new AbstractMap.SimpleEntry<>(data.getBolNo(), data.getBolItemNo())))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * @MethodName: filterListSimple
     * @Description: 获取调整单和参照退货以外的数据
     * @Author: yangmingrui
     * @Date: 2025/6/11 8:25
     * @param: list
     * @param: zdfReturnList
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.DiffFormMatchDisDto>
     */
    public static List<DiffFormMatchDisDto> filterListSimple(List<DiffFormMatchDisDto> list, List<DiffFormMatchDisDto> zdfReturnList) {
        Set<String> existingKeys = zdfReturnList.stream()
                .map(dto -> dto.getBolNo() + "|" + dto.getBolItemNo())
                .collect(Collectors.toSet());

        return list.stream()
                .filter(dto -> !existingKeys.contains(dto.getBolNo() + "|" + dto.getBolItemNo()))
                .collect(Collectors.toList());
    }

    /**
     * @MethodName: mergeZdfList
     * @Description: 合并数据
     * @Author: yangmingrui
     * @Date: 2025/6/11 10:57
     * @param: zdfReturnList
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.DiffFormMatchDisDto>
     */
    public static List<DiffFormMatchDisDto> mergeZdfList(List<DiffFormMatchDisDto> zdfReturnList) {
        // 分组依据：groupNo + bolNo + bolItemNo 的组合
        Map<String, List<DiffFormMatchDisDto>> groupMap = zdfReturnList.stream()
                .collect(Collectors.groupingBy(dto ->
                        dto.getGroupNo() + "|" + dto.getBolNo() + "|" + dto.getBolItemNo()
                ));

        List<DiffFormMatchDisDto> resultList = new ArrayList<>();

        for (List<DiffFormMatchDisDto> group : groupMap.values()) {
            if (group.size() == 1) {
                // 单条数据直接加入结果
                resultList.add(group.getFirst());
            } else {
                // 取第一条作为基准
                DiffFormMatchDisDto baseDto = group.getFirst();
                // 创建合并后的新对象（避免修改原始对象）
                DiffFormMatchDisDto mergedDto = new DiffFormMatchDisDto();
                // 复制基准对象的所有字段（此处需根据实际类实现，以下为示意）
                BeanUtil.copyProperties(baseDto, mergedDto, true);

                // 初始化求和字段（处理null）
                BigDecimal sumPriceAftDisc = BigDecimal.ZERO;
                BigDecimal sumPriceAftDiscExtax = BigDecimal.ZERO;
                BigDecimal sumPriceBefDisc = BigDecimal.ZERO;
                BigDecimal sumPriceBefDiscExtax = BigDecimal.ZERO;
                BigDecimal sumDocAmt = BigDecimal.ZERO;
                BigDecimal sumAcctNum = BigDecimal.ZERO;
                BigDecimal sumAmtInbox = BigDecimal.ZERO;
                BigDecimal sumSalesAmt = BigDecimal.ZERO;
                BigDecimal sumDiscountAmount = BigDecimal.ZERO;
                BigDecimal sumzdfPrice = BigDecimal.ZERO;
                BigDecimal sumzdfNum = BigDecimal.ZERO;
                BigDecimal sumboxNum = BigDecimal.ZERO;
                BigDecimal sumtonNum = BigDecimal.ZERO;
                BigDecimal summinUnitNum = BigDecimal.ZERO;
                BigDecimal sumbolUnitNum = BigDecimal.ZERO;
                BigDecimal suminvoicedNum = BigDecimal.ZERO;
                BigDecimal sumkbetr = BigDecimal.ZERO;
                BigDecimal sumTonAmt = BigDecimal.ZERO;
                BigDecimal sumrecosQty = BigDecimal.ZERO;

                // 遍历组内所有对象求和
                for (DiffFormMatchDisDto dto : group) {
                    sumPriceAftDisc = MatchUtil.safeAdd(sumPriceAftDisc, dto.getPriceAftDisc());
                    sumPriceAftDiscExtax = MatchUtil.safeAdd(sumPriceAftDiscExtax, dto.getPriceAftDiscExtax());
                    sumPriceBefDisc = MatchUtil.safeAdd(sumPriceBefDisc, dto.getPriceBefDisc());
                    sumPriceBefDiscExtax = MatchUtil.safeAdd(sumPriceBefDiscExtax, dto.getPriceBefDiscExtax());
                    sumDocAmt = MatchUtil.safeAdd(sumDocAmt, dto.getDocAmt());
                    sumAcctNum = MatchUtil.safeAdd(sumAcctNum, dto.getAcctNum());
                    sumAmtInbox = MatchUtil.safeAdd(sumAmtInbox, dto.getSumAmtInbox());
                    sumSalesAmt = MatchUtil.safeAdd(sumSalesAmt, dto.getSalesAmt());
                    sumDiscountAmount = MatchUtil.safeAdd(sumDiscountAmount, dto.getDiscountAmount());
                    sumzdfPrice = MatchUtil.safeAdd(sumzdfPrice, dto.getZdfPrice());
                    sumzdfNum = MatchUtil.safeAdd(sumzdfNum, dto.getZdfNum());
                    sumboxNum = MatchUtil.safeAdd(sumboxNum, dto.getBoxNum());
                    sumtonNum = MatchUtil.safeAdd(sumtonNum, dto.getTonNum());
                    summinUnitNum = MatchUtil.safeAdd(summinUnitNum, dto.getMinUnitNum());
                    sumbolUnitNum = MatchUtil.safeAdd(sumbolUnitNum, dto.getBolUnitNum());
                    suminvoicedNum = MatchUtil.safeAdd(suminvoicedNum, dto.getInvoicedNum());
                    sumkbetr = MatchUtil.safeAdd(sumkbetr, dto.getKbetr());
                    sumTonAmt = MatchUtil.safeAdd(sumTonAmt, dto.getTonAmt());
                    sumrecosQty = MatchUtil.safeAdd(sumrecosQty, dto.getRecosQty());
                }

                // 设置求和后的值
                mergedDto.setPriceAftDisc(sumPriceAftDisc);
                mergedDto.setPriceAftDiscExtax(sumPriceAftDiscExtax);
                mergedDto.setPriceBefDisc(sumPriceBefDisc);
                mergedDto.setPriceBefDiscExtax(sumPriceBefDiscExtax);
                mergedDto.setDocAmt(sumDocAmt);
                mergedDto.setAcctNum(sumAcctNum);
                mergedDto.setSumAmtInbox(sumAmtInbox);
                mergedDto.setSalesAmt(sumSalesAmt);
                mergedDto.setDiscountAmount(sumDiscountAmount);
                mergedDto.setZdfPrice(sumzdfPrice);
                mergedDto.setZdfNum(sumzdfNum);
                mergedDto.setBoxNum(sumboxNum);
                mergedDto.setTonNum(sumtonNum);
                mergedDto.setMinUnitNum(summinUnitNum);
                mergedDto.setBolUnitNum(sumbolUnitNum);
                mergedDto.setInvoicedNum(suminvoicedNum);
                mergedDto.setKbetr(sumkbetr);
                mergedDto.setTonAmt(sumTonAmt);
                mergedDto.setRecosQty(sumrecosQty);

                resultList.add(mergedDto);
            }
        }
        return resultList;
    }

    // 安全相加（处理null值）
    public static BigDecimal safeAdd(BigDecimal sum, BigDecimal value) {
        if (value == null) {
            return sum;
        }
        return sum.add(value);
    }

    public static void processDiffForms(List<DiffFormMatchDisDto> rows) {
        // 1. 过滤并分组（仅处理 groupNo 非空的数据）
        Map<Integer, List<DiffFormMatchDisDto>> grouped = rows.stream()
                .filter(dto -> dto.getGroupNo() != null)
                .collect(Collectors.groupingBy(DiffFormMatchDisDto::getGroupNo));

        // 2. 并行处理每个分组（提升性能）
        grouped.values().parallelStream().forEach(group -> {
            // 拼接所有非空 DiffTxt（按原始顺序，过滤空值）
            String diffTxtConcat = group.stream()
                    .map(DiffFormMatchDisDto::getDiffTxt)
                    .filter(txt -> txt != null && !txt.trim().isEmpty())
                    .distinct()
                    .collect(Collectors.joining(","));

            // 拼接所有非空 diffCode（按原始顺序，过滤空值）
            String diffCodeConcat = group.stream()
                    .map(DiffFormMatchDisDto::getDiffCode)
                    .filter(code -> code != null && !code.trim().isEmpty())
                    .distinct()
                    .collect(Collectors.joining(","));

            // 3. 统一赋值给组内所有元素
            group.forEach(dto -> {
                dto.setDiffTxt(diffTxtConcat);
                dto.setDiffCode(diffCodeConcat);
            });
        });
    }

    /**
     * @MethodName: hasNoMrtlMapping
     * @Description: 判断是否存在没有 MRTL 映射的数据项
     * @Author: yangmingrui
     * @Date: 2025/6/24 16:11
     * @param: balanceCompareNumberType
     * @param: marketDataList
     * @return: boolean
     */
    public static String hasNoMrtlMapping(String balanceCompareNumberType, List<AcrcFormMarketData> marketDataList) {
        if (!AcrcRuleConstant.BALANCE_COMPARE_NUMBER_TYPE_BOL_UNIT.equals(balanceCompareNumberType)
                || CollUtil.isEmpty(marketDataList)) {
            return StringUtils.EMPTY;
        }

        List<String> mrtlList = marketDataList.stream()
                .map(AcrcFormMarketData::getMrtl)
                .filter(StringUtils::isNotEmpty)
                .distinct()
                .collect(Collectors.toList());

        Map<String, List<MdmSapMaterialUnit>> matUnitMap = BatchFormUtils.getMatUnitMap(mrtlList);

        return marketDataList.stream()
                .filter(item -> {
                    BigDecimal amtInbox = NumberUtil.nullToZero(item.getAmtInbox());
                    BigDecimal acctNum = item.getAcctNum();
                    return amtInbox.compareTo(BigDecimal.ZERO) != 0
                            && null == acctNum;
                })
                .map(AcrcFormMarketData::getMrtl)
                .filter(StringUtils::isNotEmpty)
                .distinct()
                .collect(Collectors.joining(","));
    }

    /**
     * @MethodName: judgeMrtlNoMapping
     * @Description: 判断是否存在物料映射关系
     * @Author: yangmingrui
     * @Date: 2025/12/10 15:05
     * @param: mrtl
     * @param: sourceUnit
     * @param: targetUnit
     * @param: matUnitMap
     * @return: boolean
     */
    public static boolean judgeMrtlNoMapping(String mrtl, String sourceUnit, String targetUnit, Map<String, List<MdmSapMaterialUnit>> matUnitMap){
        if(StringUtils.isEmpty(sourceUnit) ||  StringUtils.isEmpty(targetUnit)
                || ObjectUtil.isEmpty(matUnitMap) || !matUnitMap.containsKey(mrtl)){
            //没有物料映射
            return true;
        }
        List<MdmSapMaterialUnit> mrtlUnitList = matUnitMap.get(mrtl);
        if(CollUtil.isEmpty(mrtlUnitList)){
            //没有物料映射
            return true;
        }

        //如果转换关系存在，则说明有物料映射关系
        if(mrtlUnitList.stream().anyMatch(obj -> StringUtils.equalsIgnoreCase(obj.getMeinh(), sourceUnit))
                && mrtlUnitList.stream().anyMatch(obj -> StringUtils.equalsIgnoreCase(obj.getMeinh(), sourceUnit))){
            return false;
        }
        return true;
    }

    /**
     * @MethodName: genMtchKey
     * @Description: 完全根据对账规则生成匹配关键字
     * @Author: yangmingrui
     * @Date: 2025/7/25 13:56
     * @param: acctRule
     * @param: obj
     * @param: dataType
     * @param: mrtlMap
     * @return: java.lang.String
     */
    public static String genMtchKey(String acctRule, Object obj, String dataType, Map<String, Integer> mrtlMap) {
        String compareKey = AcrcConstant.EMPTY_STRING;
        try {
            AcrcFormMarketData mktData;
            AcrcFormSapData sapData;
            if (AcrcConstant.ACCT_DATA_TYPE_MARKET.equals(dataType)) {
                mktData = (AcrcFormMarketData) obj;
                compareKey = concatCustMtchKey(acctRule, mktData, mrtlMap);
            } else if (AcrcConstant.ACCT_DATA_TYPE_SAP.equals(dataType)) {
                sapData = (AcrcFormSapData) obj;
                compareKey = concatSapMtchKey(acctRule, sapData, mrtlMap);
            }
        } catch (Exception e) {
            log.error("生成对账批次对比关键字异常：{}", e.getMessage());
        }
        return compareKey;
    }

    /**
     * @MethodName: concatSapMtchKey
     * @Description: 拼接我司数据对账批次对比关键字
     * @Author: yangmingrui
     * @Date: 2025/7/25 14:04
     * @param: acctRule
     * @param: sapData
     * @param: mrtlMap
     * @return: java.lang.String
     */
    public static String concatSapMtchKey(String acctRule, AcrcFormSapData sapData, Map<String, Integer> mrtlMap) throws Exception {
        String compareKey = AcrcConstant.EMPTY_STRING;
        try {
            StringBuilder sbd = new StringBuilder();
            Arrays.asList(acctRule.split(",")).forEach(attrName -> {
                String tmpStr = AcrcConstant.EMPTY_STRING;
                /*
                 * 空字段不能匹配上所以需要转换M+ID值
                 * 如果字段有多个的，需要逐个取值，如采购订单号、新采购订单号
                 */
                if ("poNo".equals(attrName)) {
                    String newPoNo = BeanUtil.getProperty(sapData, "newPoNo");
                    String poNo = BeanUtil.getProperty(sapData, attrName);
                    tmpStr = StringUtils.isNotEmpty(newPoNo) ? newPoNo : StringUtils.isNotEmpty(poNo) ? poNo : AcrcConstant.ACCT_DATA_TYPE_SAP + sapData.getId();
                } else if ("mrtl".equals(attrName)) {
                    //如果对账规则包含物料，则需要按物料取物料映射表groupID匹配
                    String mrtl = BeanUtil.getProperty(sapData, attrName);
                    Integer grpID = mrtlMap.get(mrtl);
                    mrtl = ObjectUtil.isNotEmpty(grpID) ? grpID.toString() : mrtl;
                    tmpStr = StringUtils.isNotEmpty(mrtl) ? mrtl : AcrcConstant.ACCT_DATA_TYPE_SAP + sapData.getId();
                } else {
                    tmpStr = BeanUtil.getProperty(sapData, attrName);
                    tmpStr = StringUtils.isNotEmpty(tmpStr) ? tmpStr.trim() : AcrcConstant.ACCT_DATA_TYPE_SAP + sapData.getId();
                }
                sbd.append(AcrcConstant.STR_CONNECTOR).append(StringUtils.trim(tmpStr));
            });
            compareKey = sbd.toString();
        } catch (Exception e) {
            log.error("拼接我司数据对账关键字异常：{}", e.getMessage());
            throw e;
        }
        return compareKey;
    }

    /**
     * @MethodName: concatCustMtchKey
     * @Description: 拼接外部数据对账批次对比关键字
     * @Author: yangmingrui
     * @Date: 2025/7/25 14:05
     * @param: acctRule
     * @param: mktData
     * @param: mrtlMap
     * @return: java.lang.String
     */
    public static String concatCustMtchKey(String acctRule, AcrcFormMarketData mktData, Map<String, Integer> mrtlMap) throws Exception {
        String compareKey = AcrcConstant.EMPTY_STRING;
        try {
            //
            StringBuilder sbd = new StringBuilder();
            Arrays.asList(acctRule.split(",")).forEach(attrName -> {
                String tmpStr = AcrcConstant.EMPTY_STRING;
                //空字段不能匹配上所以需要转换M+ID值
                // #8867正式环境：量差流程，客户数据未按照合并规则合并，要求：不再按物料映射合并
                /*if ("mrtl".equals(attrName)) {
                    //如果对账规则包含物料，则需要按物re料取物料映射表groupID匹配
                    String mrtl = BeanUtil.getProperty(mktData, attrName);
                    Integer grpID = mrtlMap.get(mrtl);
                    mrtl = ObjectUtil.isNotEmpty(grpID) ? grpID.toString() : mrtl;
                    tmpStr = StringUtils.isNotEmpty(mrtl) ? mrtl : AcrcConstant.ACCT_DATA_TYPE_MARKET + mktData.getId();
                } else {*/
                    tmpStr = BeanUtil.getProperty(mktData, attrName);
                    tmpStr = ObjectUtil.isNotEmpty(tmpStr) ? tmpStr.trim() : AcrcConstant.ACCT_DATA_TYPE_MARKET + mktData.getId();
                /*}*/

                sbd.append(AcrcConstant.STR_CONNECTOR).append(StringUtils.trim(tmpStr));
            });
            compareKey = sbd.toString();
        } catch (Exception e) {
            log.error("拼接卖场数据对账关键字异常：{}", e.getMessage());
            throw e;
        }
        return compareKey;
    }

    /**
     * @MethodName: setUnMtchDiffTxt
     * @Description: 设置未匹配差异原因
     * @Author: yangmingrui
     * @Date: 2025/7/28 16:34
     * @param: output
     */
    public static void setUnMtchDiffTxt(TableDataInfo<DiffFormMatchDisDto> output) {
        if (ObjectUtil.isNotEmpty(output)) {
            // 设置差异原因
            List<DiffFormMatchDisDto> rows = output.getRows();
            if (CollUtil.isNotEmpty(rows)) {
                List<String> sapGroupList = rows.stream()
                        .filter(item -> StringUtils.isNotEmpty(item.getGroup()))
                        .collect(Collectors.groupingBy(DiffFormMatchDisDto::getGroup))
                        .entrySet().stream().filter(entry -> entry.getValue().stream()
                                .anyMatch(item -> AcrcConstant.DATA_CATG_SAP.equals(item.getDataSource())))
                        .map(Map.Entry::getKey).toList();
                rows.stream().filter(item -> StringUtils.isNotEmpty(item.getGroup()) && !sapGroupList.contains(item.getGroup())
                                && AcrcConstant.DATA_CATG_MARKET.equals(item.getDataSource()))
                        .forEach(item -> {
                            item.setDiffCode(MatchUtil.linkStr(AcrcRuleConstant.SEMICOLON,
                                    item.getDiffCode(), AcrcConstant.DIFF_CODE_D08));
                            item.setDiffTxt(MatchUtil.linkStr(AcrcRuleConstant.SEMICOLON,
                                    item.getDiffTxt(), MessageUtil.getMessage(MessageConstant.DIFF_DES_D08)));
                        });

                rows.stream()
                        .filter(item -> StringUtils.isEmpty(item.getGroup()))
                        .forEach(item -> {
                            BigDecimal salesAmt = NumberUtil.nullToZero(item.getSalesAmt());
                            BigDecimal acctNum = item.getAcctNum();
                            // 判断是否没有物料映射关系
                            item.setMrtlAvailableTxt(MessageUtil.getMessage("yes"));
                            if (0 != BigDecimal.ZERO.compareTo(salesAmt) && null == acctNum) {
                                item.setDiffCode(AcrcConstant.DIFF_CODE_D10);
                                item.setDiffTxt(MessageUtil.getMessageParam(MessageConstant.DIFF_DES_D10, item.getMrtl()));
                                item.setMrtlAvailableTxt(MessageUtil.getMessage("no"));
                            }
                            // 提单类型判断
                            String lfart = item.getLfart();
                            if (StringUtils.isEmpty(item.getSysInvoice()) && StringUtils.isNotEmpty(lfart)) {
                                if (lfart.endsWith("30")) {
                                    item.setDiffCode(AcrcConstant.DIFF_CODE_D01);
                                    item.setDiffTxt(MessageUtil.getMessageParam(MessageConstant.DIFF_DES_D01, item.getBolNo()));
                                }
                                if (lfart.endsWith("02")) {
                                    item.setDiffCode(AcrcConstant.DIFF_CODE_D02);
                                    item.setDiffTxt(MessageUtil.getMessageParam(MessageConstant.DIFF_DES_D02, item.getBolNo()));
                                }
                                if (lfart.endsWith("01")) {
                                    item.setDiffCode(AcrcConstant.DIFF_CODE_D03);
                                    item.setDiffTxt(MessageUtil.getMessageParam(MessageConstant.DIFF_DES_D03, item.getBolNo()));
                                }
                            }
                        });
                MatchUtil.processDiffForms(rows);
                output.setRows(rows);
            }
        }
    }

    /**
     * @MethodName: isJobLocked
     * @Description: 是否存在job锁
     * @Author: yangmingrui
     * @Date: 2025/10/9 17:44
     * @param: batchNo
     * @return: boolean
     */
    public static boolean isJobLocked(String batchNo) {
        IAcrcWebLockService webLockService = SpringUtils.getBean(IAcrcWebLockService.class);
        Map<String, String> batchWebLock = webLockService.getBatchWebLock(batchNo);
        if (CollUtil.isNotEmpty(batchWebLock)) {
            String lockUserName = batchWebLock.get(AcrcWebLockConstant.WEB_LOCK_MAP_KEY_USERNAME);
            // 判断是否job锁
            String userId = BatchFormUtils.getBackendAccount().getValue();
            return StringUtils.equals(lockUserName, userId);
        }
        return false;
    }


}
