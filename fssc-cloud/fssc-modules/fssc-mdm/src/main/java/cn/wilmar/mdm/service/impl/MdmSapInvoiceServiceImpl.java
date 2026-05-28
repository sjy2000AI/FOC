package cn.wilmar.mdm.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.api.RemoteAcrcFormRuleService;
import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.mdm.domain.SapInvoiceIdoc;
import cn.wilmar.mdm.service.IMdmSapInvoiceCondService;
import cn.wilmar.mdm.service.IMdmSapInvoiceHeadService;
import cn.wilmar.mdm.service.IMdmSapInvoiceItemService;
import cn.wilmar.mdm.service.IMdmSapInvoiceService;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.MdmSapInvoiceCond;
import com.ruoyi.system.api.domain.MdmSapInvoiceHead;
import com.ruoyi.system.api.domain.MdmSapInvoiceItem;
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
 * @ClassName: MdmSapInvoiceServiceImpl
 * @Description: SAP系统发票服务实现类
 * @Author: yangmingrui
 * @CreateAt: 2024-02-02 10:14
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-02 10:14
 * @Comments: SAP系统发票服务具体实现类
 * @version: V1.0
 */
@Service
@Slf4j
public class MdmSapInvoiceServiceImpl implements IMdmSapInvoiceService {

    @Autowired
    IMdmSapInvoiceHeadService sapInvoiceHeadService;

    @Autowired
    IMdmSapInvoiceItemService sapInvoiceItemService;

    @Autowired
    RemoteAcrcFormRuleService remoteAcrcFormRuleService;
    
    @Autowired
    IMdmSapInvoiceCondService sapInvoiceCondService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean receiveSapInvoiceData(List<SapInvoiceIdoc> list) throws Exception {
        boolean rs = true;
        try {
            if (CollUtil.isNotEmpty(list)) {
                //获取对账规则，进行过滤
                Map<String, List<AcrcFormRuleBasis>> ruleMap = new HashMap<>();
                List<String> salesOrgList = list.stream()
                        .flatMap(input -> {
                            List<MdmSapInvoiceHead> idocList = input.getIdocItems();
                            return (CollUtil.isNotEmpty(idocList)) ?
                                    idocList.stream().map(MdmSapInvoiceHead::getVkorg) :
                                    Stream.empty();
                        }).distinct().toList();
                if (CollUtil.isNotEmpty(salesOrgList)) {
                    R<List<AcrcFormRuleBasis>> result = remoteAcrcFormRuleService.queryRuleBasis(salesOrgList, SecurityConstants.INNER);
                    if (HttpStatus.SUCCESS == result.getCode()) {
                        List<AcrcFormRuleBasis> ruleList = result.getData();
                        if (CollUtil.isNotEmpty(ruleList)) {
                            ruleMap = ruleList.stream().collect(
                                    Collectors.groupingBy(x -> x.getSalesOrg() + "&" + x.getCustomer()));
                        } else {
                            return true;
                        }
                    } else {
                        // 调用远程服务失败，需要返回fasle，重试或者进入死信队列
                        return false;
                    }
                }
                //获取数据
                List<MdmSapInvoiceHead> headList = new ArrayList<>();
                List<MdmSapInvoiceItem> itemList = new ArrayList<>();
                // #4968 增加系统发票数据
                List<MdmSapInvoiceCond> condList = new ArrayList<>();
                for (SapInvoiceIdoc input : list) {
                    List<MdmSapInvoiceHead> idocList = input.getIdocItems();
                    if (CollUtil.isNotEmpty(idocList)) {
                        //过滤后重新赋值
                        Map<String, List<AcrcFormRuleBasis>> finalRuleMap = ruleMap;
                        idocList = idocList.stream().filter(
                                head -> finalRuleMap.containsKey(head.getVkorg() + "&" + head.getKunag())).toList();
                        input.setIdocItems(idocList);

                        if (CollUtil.isNotEmpty(idocList)) {
                            idocList.forEach(bean -> {
                                String invoice = bean.getVbeln();
                                headList.add(bean);
                                List<MdmSapInvoiceItem> idocItemList = bean.getInvoiceItems();
                                if (CollUtil.isNotEmpty(idocItemList)) {
                                    idocItemList.forEach(item -> {
                                        item.setInvoice(invoice);
                                        itemList.add(item);
                                        // #4968 增加系统发票数据
                                        convertCondData(item, invoice, condList);
                                    });
                                }
                            });
                        }
                    }
                }
                //删除信息
                if (CollUtil.isNotEmpty(headList) || CollUtil.isNotEmpty(itemList) || CollUtil.isNotEmpty(condList)) {
                    deleteSapInvoiceData(list);
                }

                //保存表头信息
                if (CollUtil.isNotEmpty(headList)) {
                    sapInvoiceHeadService.saveOrUpdate(headList);
                }
                //保存行项目信息
                if (CollUtil.isNotEmpty(itemList)) {
                    sapInvoiceItemService.saveOrUpdate(itemList);
                }
                //保存定价条件信息
                if (CollUtil.isNotEmpty(condList)) {
                    sapInvoiceCondService.saveOrUpdate(condList);
                }
            }
        } catch (Exception e) {
            log.error("接收SAP系统发票数据失败", e);
            throw e;
        }
        return rs;
    }

    /**
     * @Description 转换系统发票条件数据
     * @param item 行项目
     * @param invoice 发票号
     * @param condList  条件数据
     * @Author xinpu
     * @Date 2025-09-23 9:12
     */
    private static void convertCondData(MdmSapInvoiceItem item, String invoice, List<MdmSapInvoiceCond> condList) {
        List<MdmSapInvoiceCond> invoiceConditions = item.getInvoiceConditions();
        if (CollUtil.isNotEmpty(invoiceConditions)) {
            invoiceConditions.forEach(cond -> {
                cond.setVbeln(invoice);
                condList.add(cond);
            });
        }
    }

    @Override
    public boolean deleteSapInvoiceData(List<SapInvoiceIdoc> list) throws Exception {
        boolean rs = true;
        try {
            if (CollUtil.isNotEmpty(list)) {
                List<String> vbelnList = list.stream()
                        .flatMap(input -> {
                            List<MdmSapInvoiceHead> idocList = input.getIdocItems();
                            return (CollUtil.isNotEmpty(idocList)) ?
                                    idocList.stream().map(MdmSapInvoiceHead::getVbeln) :
                                    Stream.empty();
                        }).distinct().toList();

                // 如果vbelnList不为空，则删除数据
                if (CollUtil.isNotEmpty(vbelnList)) {
                    sapInvoiceHeadService.delete(vbelnList);
                    sapInvoiceItemService.delete(vbelnList);
                    sapInvoiceCondService.delete(vbelnList);
                }
            }
        } catch (Exception e) {
            log.error("删除SAP系统发票数据失败", e);
            throw e;
        }
        return rs;
    }
}
