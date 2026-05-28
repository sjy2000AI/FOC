package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.api.RemoteAcrcFormRuleService;
import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.MdmSapSoHead;
import com.ruoyi.system.api.domain.MdmSapSoItem;
import com.ruoyi.system.api.domain.MdmSapSoItemCond;
import com.ruoyi.system.domain.vo.mdm.SapSoIdoc;
import com.ruoyi.system.service.IMdmSapSoHeadService;
import com.ruoyi.system.service.IMdmSapSoItemCondService;
import com.ruoyi.system.service.IMdmSapSoItemService;
import com.ruoyi.system.service.IMdmSapSoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.service.impl
 * @ClassName: MdmSapSoServiceImpl
 * @Description: SAP销售订单服务实现类
 * @Author: yangmingrui
 * @CreateAt: 2024-02-02 14:45
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-02 14:45
 * @Comments: SAP销售订单服务实现类
 * @version: V1.0
 */
@Service
@Slf4j
public class MdmSapSoServiceImpl implements IMdmSapSoService {

    @Autowired
    IMdmSapSoHeadService mdmSapSoHeadService;

    @Autowired
    IMdmSapSoItemService mdmSapSoItemService;

    @Autowired
    IMdmSapSoItemCondService mdmSapSoItemCondService;

    @Autowired
    RemoteAcrcFormRuleService remoteAcrcFormRuleService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean receiveSapSoData(List<SapSoIdoc> list) throws Exception {
        boolean rs = true;
        try {
            if(CollUtil.isNotEmpty(list)){
                //获取对账规则，进行过滤
                Map<String, List<AcrcFormRuleBasis>> ruleMap = new HashMap<>();
                List<String> salesOrgList = list.stream()
                        .flatMap(input -> {
                            List<MdmSapSoHead> idocList = input.getSoHead();
                            return (CollUtil.isNotEmpty(idocList)) ?
                                    idocList.stream().map(MdmSapSoHead::getVkorg) :
                                    Stream.empty();
                        }).distinct().toList();
                if(CollUtil.isNotEmpty(salesOrgList)){
                    R<List<AcrcFormRuleBasis>> result = remoteAcrcFormRuleService.queryRuleBasis(salesOrgList, SecurityConstants.INNER);
                    if(HttpStatus.SUCCESS == result.getCode()){
                        List<AcrcFormRuleBasis> ruleList = result.getData();
                        if (CollUtil.isNotEmpty(ruleList)) {
                            ruleMap = ruleList.stream().collect(
                                    Collectors.groupingBy(x -> x.getSalesOrg() + "&" + x.getCustomer()));
                        }else{
                            return true;
                        }
                    }else{
                        // 调用远程服务失败，需要返回fasle，重试或者进入死信队列
                        return false;
                    }
                }

                List<MdmSapSoHead> headList = new ArrayList<>();
                List<MdmSapSoItem> itemList = new ArrayList<>();
                List<MdmSapSoItemCond> itemCondList = new ArrayList<>();

                for(SapSoIdoc input : list){
                    List<MdmSapSoHead> idocHeadList = input.getSoHead();
                    if (CollUtil.isNotEmpty(idocHeadList)) {
                        //过滤后重新赋值
                        Map<String, List<AcrcFormRuleBasis>> finalRuleMap = ruleMap;
                        idocHeadList = idocHeadList.stream().filter(
                                head -> finalRuleMap.containsKey(head.getVkorg() + "&" + head.getKunnr())).toList();
                        input.setSoHead(idocHeadList);

                        if(CollUtil.isNotEmpty(idocHeadList)){
                            idocHeadList.forEach(idocHeadBean -> {
                                String vbeln = idocHeadBean.getVbeln();
                                headList.add(idocHeadBean);
                                //获取行项目信息
                                List<MdmSapSoItem> idocItemList = idocHeadBean.getSoItemLst();
                                if (CollUtil.isNotEmpty(idocItemList)) {
                                    idocItemList.forEach(idocItemBean -> {
                                        idocItemBean.setVbeln(vbeln);
                                        itemList.add(idocItemBean);
                                        //获取行项目定价信息
                                        List<MdmSapSoItemCond> idocItemCondList = idocItemBean.getSoItemConditionLst();
                                        if (CollUtil.isNotEmpty(idocItemCondList)) {
                                            idocItemCondList.forEach(idocItemCondBean -> {
                                                //行项目凭证号字段赋值
                                                idocItemCondBean.setVbeln(vbeln);
                                                itemCondList.add(idocItemCondBean);
                                            });
                                        }
                                    });
                                }
                            });
                        }
                    }
                }

                //先删除数据
                if(CollUtil.isNotEmpty(headList) || CollUtil.isNotEmpty(itemList) || CollUtil.isNotEmpty(itemCondList)){
                    deleteSapSoData(list);
                }

                //保存数据
                if(CollUtil.isNotEmpty(headList)){
                    mdmSapSoHeadService.saveOrUpdate(headList);
                }
                if(CollUtil.isNotEmpty(itemList)){
                    mdmSapSoItemService.saveOrUpdate(itemList);
                }
                if(CollUtil.isNotEmpty(itemCondList)){
                    mdmSapSoItemCondService.saveOrUpdate(itemCondList);
                }
            }
        } catch (Exception e) {
            throw e;
        }
        return rs;
    }

    @Override
    public boolean deleteSapSoData(List<SapSoIdoc> list) throws Exception {
        boolean rs = true;
        try {
            if(CollUtil.isNotEmpty(list)){
                List<String> vbelnList = list.stream()
                        .flatMap(input -> {
                            List<MdmSapSoHead> idocList = input.getSoHead();
                            return (CollUtil.isNotEmpty(idocList)) ?
                                    idocList.stream().map(MdmSapSoHead::getVbeln) :
                                    Stream.empty();
                        }).distinct().toList();

                //删除数据
                if (CollUtil.isNotEmpty(vbelnList)) {
                    mdmSapSoHeadService.delete(vbelnList);
                    mdmSapSoItemService.delete(vbelnList);
                    mdmSapSoItemCondService.delete(vbelnList);
                }
            }
        } catch (Exception e) {
            throw e;
        }
        return rs;
    }
}
