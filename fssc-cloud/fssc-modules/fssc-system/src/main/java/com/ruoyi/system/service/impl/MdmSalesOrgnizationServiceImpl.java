package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSalesOrgnization;
import com.ruoyi.system.api.domain.MdmSapVkorg;
import com.ruoyi.system.api.domain.MdmSapVkorgBukrs;
import com.ruoyi.system.service.IMdmSalesOrgnizationService;
import com.ruoyi.system.service.IMdmSapVkorgBukrsService;
import com.ruoyi.system.service.IMdmSapVkorgService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
* @author guofeng5
* @description 针对表【mdm_sales_orgnization(SAP销售组织主数据)】的数据库操作Service实现
* @createDate 2024-01-15 11:14:42
*/
@Service
public class MdmSalesOrgnizationServiceImpl implements IMdmSalesOrgnizationService {

    @Autowired
    IMdmSapVkorgService vkorgService;

    @Autowired
    IMdmSapVkorgBukrsService vkorgBukrsService;

    @Override
    @Slave
    public List<MdmSalesOrgnization> listAll() {
        List<MdmSapVkorg> vkorgList = vkorgService.listAll();
        List<MdmSapVkorgBukrs> mdmSapVkorgBukrs = vkorgBukrsService.listAll();
        if(CollUtil.isEmpty(vkorgList)){
            return Collections.emptyList();
        }
        Map<String, String> tempMap = new HashMap<>();
        //销售组织与公司代码映射关系数据不为空时，将销售组织与公司代码主数据转换成Map
        if(CollUtil.isNotEmpty(mdmSapVkorgBukrs)){
            tempMap = mdmSapVkorgBukrs.stream()
                    .collect(
                            Collectors.toMap(
                                    MdmSapVkorgBukrs::getVkorg,
                                    MdmSapVkorgBukrs::getBukrs,
                                    (key1, key2)-> key1));
        }
        Map<String, String> vkorgMap = tempMap;
        List<MdmSalesOrgnization> list = new ArrayList<>();
        vkorgList.forEach(item->{
            MdmSalesOrgnization bean = new MdmSalesOrgnization();
            String vkorg = item.getVkorg();
            bean.setVkorg(vkorg);
            bean.setVtext(item.getVtext());
            if(vkorgMap.containsKey(vkorg)){
                bean.setBukrs(vkorgMap.get(vkorg));
            }
            list.add(bean);
        });
        return list;
    }

    @Override
    public List<MdmSalesOrgnization> listByBukrs(String bukrs) {
        //获取公司代码与销售组织的映射关系
        List<MdmSapVkorgBukrs> allBukrsList = vkorgBukrsService.listAll();
        if(CollUtil.isEmpty(allBukrsList)){
            return Collections.emptyList();
        }
        //按公司代码过滤符合条件的数据
        List<MdmSapVkorgBukrs> bukrsList = allBukrsList.stream().filter(item -> bukrs.equals(item.getBukrs())).toList();
        if(CollUtil.isEmpty(bukrsList)){
            return Collections.emptyList();
        }
        //从缓存获取销售组织基础数据
        List<MdmSapVkorg> vkorgList = vkorgService.listAll();
        Map<String, String> vkorgMap = vkorgList.stream()
                .collect(
                        Collectors.toMap(
                                MdmSapVkorg::getVkorg,
                                MdmSapVkorg::getVtext,
                                (key1, key2) -> key1));
        List<MdmSalesOrgnization> list = new ArrayList<>();
        bukrsList.forEach(item->{
            MdmSalesOrgnization bean = new MdmSalesOrgnization();
            String vkorg = item.getVkorg();
            bean.setVkorg(vkorg);
            bean.setBukrs(item.getBukrs());
            if(vkorgMap.containsKey(vkorg)){
                bean.setVtext(vkorgMap.get(vkorg));
            }
            list.add(bean);
        });
        return list;
    }
}




