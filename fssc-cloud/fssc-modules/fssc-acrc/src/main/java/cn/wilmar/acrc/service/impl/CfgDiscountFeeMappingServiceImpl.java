package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.domain.CfgDiscountFeeMapping;
import cn.wilmar.acrc.mapper.CfgDiscountFeeMappingMapper;
import cn.wilmar.acrc.service.ICfgDiscountFeeMappingService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
* @author yangmingrui
* @description 针对表【cfg_discount_fee_mapping(费用映射表)】的数据库操作Service实现
* @createDate 2025-08-14 14:46:08
*/
@Service
public class CfgDiscountFeeMappingServiceImpl extends ServiceImpl<CfgDiscountFeeMappingMapper, CfgDiscountFeeMapping>
    implements ICfgDiscountFeeMappingService {

    private final CfgDiscountFeeMappingMapper cfgDiscountFeeMappingMapper;

    @Autowired
    public CfgDiscountFeeMappingServiceImpl(CfgDiscountFeeMappingMapper cfgDiscountFeeMappingMapper) {
        this.cfgDiscountFeeMappingMapper = cfgDiscountFeeMappingMapper;
    }

    @Slave
    @Override
    public List<CfgDiscountFeeMapping> queryFeeMapping(CfgDiscountFeeMapping filter) {
        //根据filter中的vkorg和kdgrp查询数据
        return super.list(new LambdaQueryWrapper<CfgDiscountFeeMapping>()
                .eq(StringUtils.isNotEmpty(filter.getVkorg()), CfgDiscountFeeMapping::getVkorg, filter.getVkorg())
                .eq(StringUtils.isNotEmpty(filter.getKdgrp()), CfgDiscountFeeMapping::getKdgrp, filter.getKdgrp())
                .eq(StringUtils.isNotEmpty(filter.getDeductionMethod()), CfgDiscountFeeMapping::getDeductionMethod, filter.getDeductionMethod()));
    }

    @Override
    public String checkData(List<CfgDiscountFeeMapping> list) {
        /*
         * 校验逻辑：
         * 系统，扣款方式，账单扣费名称必填
         * 合同条款内容和费用投入小类二者不能同时为空
         */
        StringBuilder sbd = new StringBuilder();
        for (CfgDiscountFeeMapping item : list) {
            if (StringUtils.isEmpty(item.getKdgrp()) || StringUtils.isEmpty(item.getDeductionMethod()) || StringUtils.isEmpty(item.getExpenseName())) {
                return "系统，扣款方式，账单扣费名称必填";
            }
            if (StringUtils.isEmpty(item.getContractTermsType()) && StringUtils.isEmpty(item.getInvestSubCategory())) {
                return "合同条款内容和费用投入小类至少必填其一；";
            }
        }

        //校验list中的数据是否重复
        Map<String, List<CfgDiscountFeeMapping>> groupedByFields = list.stream()
                .collect(Collectors.groupingBy(CfgDiscountFeeMapping::toKeyString));
        if(groupedByFields.values().stream()
                .anyMatch(group -> group.size() > 1)){
            sbd.append("要新增或修改的数据重复，请检查！");
        }

        //校验和数据中数据是否重复
        List<CfgDiscountFeeMapping> dbList = super.list();
        //新增数据
        List<CfgDiscountFeeMapping> insertList = list.stream().filter(obj -> ObjectUtil.isNull(obj.getId())).toList();
        if(CollUtil.isNotEmpty(dbList) && CollUtil.isNotEmpty(insertList)){
            Map<String, Long> dbMap = new HashMap<>();
            dbMap = dbList.stream().collect(
                    Collectors.toMap(CfgDiscountFeeMapping::toKeyString,
                            CfgDiscountFeeMapping::getId,
                            (oldValue, newValue) -> oldValue));
            for(CfgDiscountFeeMapping insertItem : insertList){
                String keyStr = insertItem.toKeyString();
                if(dbMap.containsKey(keyStr)){
                    sbd.append(MessageFormat.format("销售组织：{0}，系统：{1}，扣款方式：{2}，厂编：{3}，账单扣费名称：{4}，" +
                                    "合同条款内容：{5}， 费用投入小类：{6}，已经存在，不能新增",
                            insertItem.getVkorg(), insertItem.getKdgrp(), insertItem.getDeductionMethod(),
                            insertItem.getCscode(), insertItem.getExpenseName(), insertItem.getContractTermsType(),
                            insertItem.getInvestSubCategory()));
                }
            }
        }
        return sbd.toString();
    }

    @Slave
    @Override
    public List<CfgDiscountFeeMapping> queryBillFeeMapping(CfgDiscountFeeMapping filter) {
        //根据filter中的vkorg和kdgrp查询数据
        List<CfgDiscountFeeMapping> list = super.list(new LambdaQueryWrapper<CfgDiscountFeeMapping>()
                .eq(StringUtils.isNotEmpty(filter.getKdgrp()), CfgDiscountFeeMapping::getKdgrp, filter.getKdgrp())
                .eq(StringUtils.isNotEmpty(filter.getDeductionMethod()), CfgDiscountFeeMapping::getDeductionMethod,
                        filter.getDeductionMethod()));
        if(CollUtil.isEmpty(list)){
            return Collections.emptyList();
        }
        if(StringUtils.isEmpty(filter.getVkorg())){
            return list;
        }else{
            //返回list中销售组织为空的，或者销售组织为filter.getVkorg()的
            return list.stream().filter(item -> StringUtils.isEmpty(item.getVkorg())
                    || StringUtils.equals(item.getVkorg(), filter.getVkorg())).toList();
        }
    }
}




