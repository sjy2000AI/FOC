package com.ruoyi.system.factory.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.wilmar.common.rabbitmq.config.RabbitmqAcrcRuleCaConfig;
import cn.wilmar.common.rabbitmq.domain.RabbitmqMessageEntity;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.domain.AcrcCustomerAvCreditDto;
import com.ruoyi.system.api.domain.MdmCustomerAvCredit;
import com.ruoyi.system.api.domain.MdmSapSalesLine;
import com.ruoyi.system.api.domain.MdmSapVkorgBukrs;
import com.ruoyi.system.domain.vo.mdm.EvaRelations;
import com.ruoyi.system.domain.vo.mdm.KeyPair;
import com.ruoyi.system.factory.BasicAndRelationOperator;
import com.ruoyi.system.rabbitmq.AcrcRuleCaProducer;
import com.ruoyi.system.service.IMdmCustomerAvCreditService;
import com.ruoyi.system.service.IMdmSapSalesLineService;
import com.ruoyi.system.service.IMdmSapVkorgBukrsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Optional;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.factory.impl
 * @className: MdmCustomerAvCreditHandler
 * @description: 客户信贷范围账期控制类型关系表
 * @author: guofeng5
 * @createAt: 2024-03-11 9:48
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-11 9:48
 * @comments: 接收客户信贷范围账期控制类型关系数据
 * @version: V1.0
 */
@Slf4j
public class MdmCustomerAvCreditHandler implements BasicAndRelationOperator {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveData(List<EvaRelations> list) {
        IMdmCustomerAvCreditService avCreditService = SpringUtils.getBean(IMdmCustomerAvCreditService.class);
        boolean rs = true;

        try {
            List<MdmCustomerAvCredit> avCreditList = new ArrayList<>();
//            Map<String, MdmCustomerAvCredit> maxMfyMap = new HashMap<>();
            for(EvaRelations evaRelations : list){
                List<KeyPair> keyPairList = evaRelations.getRelationships();
                if (CollUtil.isNotEmpty(keyPairList)) {
                    MdmCustomerAvCredit avCredit = new MdmCustomerAvCredit();
                    keyPairList.forEach(keyPair -> {
                        String key1 = StringUtils.isNotEmpty(keyPair.getKey1()) ? keyPair.getKey1().toLowerCase() : "";

                        String value1 = keyPair.getValue1();
                        //大小写需要保持一致
                        BeanUtil.setProperty(avCredit, key1, value1);
                    });
//                    String avCreditKey = avCreditService.genCustomerAvCreditKey(avCredit);
//                    if (maxMfyMap.containsKey(avCreditKey)) {
//                        MdmCustomerAvCredit temp = maxMfyMap.get(avCreditKey);
//                        if (temp.getMddat().before(avCredit.getMddat())) {
//                            avCreditList.add(avCredit);
//                            maxMfyMap.put(avCreditKey, avCredit);
//                        }
//                    } else {
//                        avCreditList.add(avCredit);
//                        maxMfyMap.put(avCreditKey, avCredit);
//                    }
                    avCreditList.add(avCredit);
                }
            }
            if (CollUtil.isNotEmpty(avCreditList)) {
                log.info("avCreditService 原始数据量{} ", avCreditList.size());
                avCreditList = sortByMddat(avCreditList);
                //历史数据
                Map<String, MdmCustomerAvCredit> historyMap = avCreditService.queryHistoryData(avCreditList);
                avCreditList.forEach(item -> {
                    String avCreditKey = avCreditService.genCustomerAvCreditKey(item);
                    if (historyMap.containsKey(avCreditKey)) {
                        MdmCustomerAvCredit historyItem = historyMap.get(avCreditKey);
                        //默认以新推送数据为准
                        int compare = DateUtil.compare(historyItem.getMddat(), item.getMddat(), DateUtils.YYYY_MM_DD);
                        if (1 == compare) {
                            //当历史数据最后修改日期大于当前推送数据的修改日期时，以历史数据为准
                            item.setZqctrl(historyItem.getZqctrl());
                            item.setMddat(historyItem.getMddat());
                        }
                    }
                });
                // 执行入库
                log.info("avCreditService 保存数据量{} ", avCreditList.size());
                avCreditService.saveOrUpdateBatch(avCreditList);
                
                //只取币种是CNY的
                List<MdmCustomerAvCredit> effectList = avCreditList.stream().filter(item -> "CNY".equals(item.getDbwae())).toList();

                if (CollUtil.isNotEmpty(effectList)) {
                    // 发起mq到ACRC，处理：对账规则客户信贷范围账期控制类型变更
                    IMdmSapVkorgBukrsService mdmSapVkorgBukrsService = SpringUtils.getBean(IMdmSapVkorgBukrsService.class);
                    IMdmSapSalesLineService mdmSapSalesLineService = SpringUtils.getBean(IMdmSapSalesLineService.class);
                    // 按：公司编码查询：销售组织
                    List<MdmSapVkorgBukrs> vkorgBukrsList = mdmSapVkorgBukrsService.list(new LambdaQueryWrapper<MdmSapVkorgBukrs>()
                            .in(MdmSapVkorgBukrs::getBukrs, effectList.stream().map(MdmCustomerAvCredit::getBukrs).distinct().toList()));
                    // 按信贷范围反查yline-业务线编码，记得去重
                    List<MdmSapSalesLine> sapSalesLineList = mdmSapSalesLineService.list(new LambdaQueryWrapper<MdmSapSalesLine>()
                            .in(MdmSapSalesLine::getKkber, effectList.stream().map(MdmCustomerAvCredit::getKkber).distinct().toList()));

                    if (CollUtil.isNotEmpty(vkorgBukrsList) && CollUtil.isNotEmpty(sapSalesLineList)) {
                        Map<String, List<MdmSapVkorgBukrs>> bukrsMap = vkorgBukrsList.stream()
                                .collect(Collectors.groupingBy(MdmSapVkorgBukrs::getBukrs));

                        Map<String, String> kkberMap = sapSalesLineList.stream()
                                .collect(Collectors.toMap(MdmSapSalesLine::getKkber, MdmSapSalesLine::getYline, (k1, k2) -> k1));

                        // 然后进行数据转换
                        List<AcrcCustomerAvCreditDto> handleData = new ArrayList<>();
                        effectList.forEach(item -> {
                            String bukrs = item.getBukrs();
                            List<MdmSapVkorgBukrs> mdmSapVkorgBukrs = bukrsMap.get(bukrs);
                            if (CollUtil.isNotEmpty(mdmSapVkorgBukrs)) {
                                mdmSapVkorgBukrs.forEach(vkorgBukrs -> {
                                    AcrcCustomerAvCreditDto newEntry = new AcrcCustomerAvCreditDto();
                                    newEntry.setBukrs(item.getBukrs());
                                    newEntry.setVkorg(vkorgBukrs.getVkorg());
                                    newEntry.setKunnr(item.getKunnr());
                                    newEntry.setKkber(item.getKkber());
                                    newEntry.setVkorg(vkorgBukrs.getVkorg());
                                    newEntry.setYline(kkberMap.get(item.getKkber()));
                                    newEntry.setZqctrl(item.getZqctrl());

                                    handleData.add(newEntry);
                                });
                            }
                        });
                        if (CollUtil.isNotEmpty(handleData)) {
                            AcrcRuleCaProducer acrcRuleCaProducer = SpringUtils.getBean(AcrcRuleCaProducer.class);
                            // 按：发起开票对账规则的维度：销售组织+事业部+客户编码来进行分组
                            Map<String, List<AcrcCustomerAvCreditDto>> mqDataMap = handleData.stream()
                                    .collect(Collectors.groupingBy(o -> String.join(",", o.getVkorg(), o.getYline(), o.getKunnr())));
                            mqDataMap.forEach((k, v) -> {
                                RabbitmqMessageEntity<List<AcrcCustomerAvCreditDto>> messageEntity = new RabbitmqMessageEntity<>();
                                messageEntity.setMessageId(IdUtil.fastUUID());
                                messageEntity.setTimestamp(DateUtil.now());
                                messageEntity.setServiceName("客户信贷范围账期控制类型关系");
                                messageEntity.setServiceDescription("MULE广播的关联关系数据");
                                messageEntity.setServiceUri("/system/mdm/relationData");
                                messageEntity.setSource("SAP");
                                messageEntity.setRoutingKey(RabbitmqAcrcRuleCaConfig.ROUTING_KEY);
                                messageEntity.setData(v);
                                // 推送mq
                                acrcRuleCaProducer.sendAcrcRuleCaData(messageEntity);
                            });
                        }
                    }
                }
            }
        } catch (BeansException e) {
            rs = false;
        }
        return rs;
    }

    /**
     * @MethodName: sortByMddat
     * @Description: 按key值分组排序后，取修改时间最大的，时间为空的任务是最小
     * @Author: yangmingrui
     * @Date: 2025/3/19 22:31
     * @param: list
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmCustomerAvCredit>
     */
    private List<MdmCustomerAvCredit> sortByMddat(List<MdmCustomerAvCredit> list) {
        IMdmCustomerAvCreditService avCreditService = SpringUtils.getBean(IMdmCustomerAvCreditService.class);
        return list.stream()
                .collect(Collectors.groupingBy(
                        avCreditService::genCustomerAvCreditKey,
                        Collectors.maxBy(
                                Comparator.comparing(
                                        MdmCustomerAvCredit::getMddat,
                                        Comparator.nullsFirst(Comparator.naturalOrder())
                                )
                        )
                ))
                .values().stream()
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
    }
}
