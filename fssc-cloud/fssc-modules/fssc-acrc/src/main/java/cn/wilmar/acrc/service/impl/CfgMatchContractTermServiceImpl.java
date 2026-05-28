package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.domain.CfgMatchContractTerm;
import cn.wilmar.acrc.mapper.CfgMatchContractTermMapper;
import cn.wilmar.acrc.service.ICfgMatchContractTermService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
* @author yangmingrui
* @description 针对表【cfg_match_contract_term(匹配合同条款配置表)】的数据库操作Service实现
* @createDate 2025-08-14 14:46:34
*/
@Service
public class CfgMatchContractTermServiceImpl extends ServiceImpl<CfgMatchContractTermMapper, CfgMatchContractTerm>
    implements ICfgMatchContractTermService {

    @Override
    public List<CfgMatchContractTerm> queryMtchContract(CfgMatchContractTerm filter) {
        //根据filter中的vkorg和kdgrp查询数据
        return super.list(new LambdaQueryWrapper<CfgMatchContractTerm>()
                .eq(StringUtils.isNotEmpty(filter.getVkorg()), CfgMatchContractTerm::getVkorg, filter.getVkorg())
                .eq(StringUtils.isNotEmpty(filter.getKdgrp()), CfgMatchContractTerm::getKdgrp, filter.getKdgrp()));
    }

    @Override
    public String checkData(List<CfgMatchContractTerm> list) {
        /*
         * 校验逻辑：
         * 系统，销售组织，扣款方式，账单扣费名称必填
         * 合同条款内容和费用投入小类二者不能同时为空
         */
        StringBuilder sbd = new StringBuilder();
        for (CfgMatchContractTerm item : list) {
            if (StringUtils.isEmpty(item.getKdgrp()) || StringUtils.isEmpty(item.getVkorg()) || StringUtils.isEmpty(item.getMatchDimension())) {
                return "系统，销售组织，匹配维度必填";
            }
        }

        //校验list中的数据是否重复
        Map<String, List<CfgMatchContractTerm>> groupedByFields = list.stream()
                .collect(Collectors.groupingBy(obj -> String.join("-", obj.getVkorg(),obj.getKdgrp())));
        if(groupedByFields.values().stream()
                .anyMatch(group -> group.size() > 1)){
            sbd.append("要新增或修改的数据重复，请检查！");
        }

        //校验和数据中数据是否重复
        List<CfgMatchContractTerm> dbList = super.list();
        //新增数据
        List<CfgMatchContractTerm> insertList = list.stream().filter(obj -> ObjectUtil.isNull(obj.getId())).toList();
        if(CollUtil.isNotEmpty(dbList) && CollUtil.isNotEmpty(insertList)){
            Map<String, Long> dbMap = new HashMap<>();
            dbMap = dbList.stream().collect(
                    Collectors.toMap(obj -> String.join("-", obj.getVkorg(),obj.getKdgrp()),
                            CfgMatchContractTerm::getId,
                            (oldValue, newValue) -> oldValue));
            for(CfgMatchContractTerm insertItem : insertList){
                String keyStr = String.join("-", insertItem.getVkorg(),insertItem.getKdgrp());
                if(dbMap.containsKey(keyStr)){
                    sbd.append(MessageFormat.format("销售组织：{0}，系统：{1}已经存在，不能新增",
                            insertItem.getVkorg(), insertItem.getKdgrp()));
                }
            }
        }
        return sbd.toString();
    }
}




