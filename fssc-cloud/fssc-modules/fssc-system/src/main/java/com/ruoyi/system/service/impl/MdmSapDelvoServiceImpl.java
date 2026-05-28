package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.api.RemoteAcrcFormRuleService;
import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.api.domain.MdmSapDelvoHead;
import com.ruoyi.system.api.domain.MdmSapDelvoHeadTxt;
import com.ruoyi.system.api.domain.MdmSapDelvoHeadTxtDetail;
import com.ruoyi.system.api.domain.MdmSapDelvoItem;
import com.ruoyi.system.api.domain.MdmSapDelvoItemTxt;
import com.ruoyi.system.api.domain.MdmSapDelvoPart;
import com.ruoyi.system.domain.vo.mdm.SapDelvoIdoc;
import com.ruoyi.system.service.IMdmSapDelvoHeadService;
import com.ruoyi.system.service.IMdmSapDelvoHeadTxtDetailService;
import com.ruoyi.system.service.IMdmSapDelvoHeadTxtService;
import com.ruoyi.system.service.IMdmSapDelvoItemService;
import com.ruoyi.system.service.IMdmSapDelvoItemTxtService;
import com.ruoyi.system.service.IMdmSapDelvoPartService;
import com.ruoyi.system.service.IMdmSapDelvoService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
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
 * @ClassName: MdmSapDelvoServiceImpl
 * @Description: SAP提单服务具体实现类
 * @Author: yangmingrui
 * @CreateAt: 2024-02-04 17:52
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-04 17:52
 * @Comments: SAP提单服务具体实现类
 * @version: V1.0
 */
@Service
@Slf4j
public class MdmSapDelvoServiceImpl implements IMdmSapDelvoService {

    @Autowired
    IMdmSapDelvoHeadService mdmSapDelvoHeadService;

    @Autowired
    IMdmSapDelvoHeadTxtService mdmSapDelvoHeadTxtService;

    @Autowired
    IMdmSapDelvoHeadTxtDetailService mdmSapDelvoHeadTxtDetailService;

    @Autowired
    IMdmSapDelvoItemService mdmSapDelvoItemService;

    @Autowired
    IMdmSapDelvoItemTxtService mdmSapDelvoItemTxtService;

    @Autowired
    IMdmSapDelvoPartService mdmSapDelvoPartService;

    @Autowired(required = false)
    RemoteAcrcFormRuleService remoteAcrcFormRuleService;

    @Autowired
    RedisService redisService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean receiveSapDelvoData(List<SapDelvoIdoc> list) throws Exception {
        //接收数据
        boolean rs = true;
        try {
            if (CollUtil.isNotEmpty(list)) {
                //获取对账规则，进行过滤
                Map<String, List<AcrcFormRuleBasis>> ruleMap = new HashMap<>();
                List<String> salesOrgList = list.stream()
                        .flatMap(input -> {
                            List<MdmSapDelvoHead> idocList = input.getDelvoHead();
                            return (CollUtil.isNotEmpty(idocList)) ?
                                    idocList.stream().map(MdmSapDelvoHead::getVkorg) :
                                    Stream.empty();
                        }).distinct().toList();
                if (CollUtil.isNotEmpty(salesOrgList)) {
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
                //删除的，只会传抬头信息deleflag=1,不会传客户信息，无法根据过滤规则过滤(不会出现在HeadList中)，需要单独处理
                List<MdmSapDelvoHead> markDeleList = new ArrayList<>();
                List<MdmSapDelvoHead> headList = new ArrayList<>();
                List<MdmSapDelvoHeadTxt> headTextList = new ArrayList<>();
                List<MdmSapDelvoHeadTxtDetail> headTxtDtlist = new ArrayList<>();
                List<MdmSapDelvoPart> partList = new ArrayList<>();
                List<MdmSapDelvoItem> itemList = new ArrayList<>();
                List<MdmSapDelvoItemTxt> itemTextList = new ArrayList<>();
                // 获取redis缓存数据：对账提单类型清单
                String redisKey = String.join("::", CacheConstants.ACCOUNT_BASIC_CFG_ACCOUNT_BILL_TYPE, "list");
                List<String> accountBillTypeList = redisService.getCacheObject(redisKey);
                if (accountBillTypeList == null) {
                    accountBillTypeList = new ArrayList<>();
                }
                for (SapDelvoIdoc input : list) {
                    List<MdmSapDelvoHead> idocHeadList = input.getDelvoHead();
                    if (CollUtil.isNotEmpty(idocHeadList)) {
                        //数据过滤
                        for (int i = idocHeadList.size() - 1; i >= 0; i--) {
                            MdmSapDelvoHead idocHeadBean = idocHeadList.get(i);
                            String vbeln = idocHeadBean.getVbeln();
                            String vkorg = idocHeadBean.getVkorg();
                            String lfart = idocHeadBean.getLfart();

                            //标记删除处理
                            int delFlag = idocHeadBean.getDelflg();
                            if (1 == delFlag) {
                                markDeleList.add(idocHeadBean);
                            }

                            List<MdmSapDelvoPart> judgePartList = CollUtil.emptyIfNull(idocHeadBean.getDelvoPartLst());
                            judgePartList = judgePartList.stream().filter(o -> StringUtils.equals("AG", o.getParvw())).toList();
                            String parid = "";
                            if (CollUtil.isNotEmpty(judgePartList)) {
                                parid = judgePartList.getFirst().getParid();
                            }
                            String key = vkorg + "&" + parid;
                            if (!ruleMap.containsKey(key)) {
                                idocHeadList.remove(idocHeadBean);
                                continue;
                            }
                            // 增加需要对账标记，判断逻辑：字段：LFART后2位等于01,02,04,07,09,30,32,33时，标记为1
                            if (StringUtils.isNotEmpty(lfart)
                                    && lfart.length() > 2
                                    && accountBillTypeList.contains(lfart.substring(lfart.length() - 2))) {
                                idocHeadBean.setAccountFlag(1);
                            }
                            headList.add(idocHeadBean);
                            //获取提单抬头文本
                            List<MdmSapDelvoHeadTxt> idocHeadTxtList = idocHeadBean.getDelvoHeadTextLst();
                            if (CollUtil.isNotEmpty(idocHeadTxtList)) {
                                idocHeadTxtList.forEach(idocHeadTxtBean -> {
                                    idocHeadTxtBean.setVbeln(vbeln);
                                    headTextList.add(idocHeadTxtBean);
                                    //获取提单抬头文本明细
                                    List<MdmSapDelvoHeadTxtDetail> idocHeadTxtDetailList = idocHeadTxtBean.getDelvoHeadTextDetailLst();
                                    String tdid = idocHeadTxtBean.getTdid();
                                    String tdspras = idocHeadTxtBean.getTdspras();
                                    if (CollUtil.isNotEmpty(idocHeadTxtDetailList)) {
                                        idocHeadTxtDetailList.forEach(idocHeadTxtDetailBean -> {
                                            idocHeadTxtDetailBean.setVbeln(vbeln);
                                            idocHeadTxtDetailBean.setTdid(tdid);
                                            idocHeadTxtDetailBean.setTdspras(tdspras);
                                            headTxtDtlist.add(idocHeadTxtDetailBean);
                                        });
                                    }
                                });
                            }
                            //获取提单行项目
                            List<MdmSapDelvoItem> idocItemList = idocHeadBean.getDelvoItemLst();
                            if (CollUtil.isNotEmpty(idocItemList)) {
                                idocItemList.forEach(idocItemBean -> {
                                    idocItemBean.setVbeln(vbeln);
                                    idocItemBean.setLfart(lfart);
                                    itemList.add(idocItemBean);
                                    //获取提单行项目文本
                                    List<MdmSapDelvoItemTxt> idocItemTxtList = idocItemBean.getDelvoItemTextLst();
                                    String posnr = idocItemBean.getPosnr();
                                    if (CollUtil.isNotEmpty(idocItemTxtList)) {
                                        idocItemTxtList.forEach(idocItemTxtBean -> {
                                            idocItemTxtBean.setVbeln(vbeln);
                                            idocItemTxtBean.setPosnr(posnr);
                                            itemTextList.add(idocItemTxtBean);
                                        });
                                    }
                                });
                            }
                            //获取提单合作伙伴信息
                            List<MdmSapDelvoPart> idocPartList = idocHeadBean.getDelvoPartLst();
                            if (CollUtil.isNotEmpty(idocPartList)) {
                                idocPartList.forEach(idocPartBean -> {
                                    idocPartBean.setVbeln(vbeln);
                                    partList.add(idocPartBean);
                                });
                            }
                        }
                    }
                    //过滤后的值放入input
                    input.setDelvoHead(idocHeadList);
                }

                //处理标记删除数据
                if (CollUtil.isNotEmpty(markDeleList)) {
                    //更新删除标记
                    updateDelFlag(markDeleList);
                }

                //先删除数据
                if (CollUtil.isNotEmpty(headList) || CollUtil.isNotEmpty(headTextList) || CollUtil.isNotEmpty(headTxtDtlist)
                        || CollUtil.isNotEmpty(itemList) || CollUtil.isNotEmpty(itemTextList) || CollUtil.isNotEmpty(partList)) {
                    deleteSapDelvoData(list);
                }
                //保存数据
                if (CollUtil.isNotEmpty(headList)) {
                    mdmSapDelvoHeadService.saveOrUpdate(headList);
                }
                if (CollUtil.isNotEmpty(headTextList)) {
                    mdmSapDelvoHeadTxtService.saveOrUpdate(headTextList);
                }
                if (CollUtil.isNotEmpty(headTxtDtlist)) {
                    mdmSapDelvoHeadTxtDetailService.saveOrUpdate(headTxtDtlist);
                }
                if (CollUtil.isNotEmpty(itemList)) {
                    mdmSapDelvoItemService.saveOrUpdate(itemList);
                }
                if (CollUtil.isNotEmpty(itemTextList)) {
                    mdmSapDelvoItemTxtService.saveOrUpdate(itemTextList);
                }
                if (CollUtil.isNotEmpty(partList)) {
                    mdmSapDelvoPartService.saveOrUpdate(partList);
                }
            }
        } catch (Exception e) {
            log.error("接收SAP提单数据异常:", e);
            throw e;
        }
        return rs;
    }

    @Override
    public boolean deleteSapDelvoData(List<SapDelvoIdoc> list) throws Exception {
        boolean rs = true;
        if (CollUtil.isNotEmpty(list)) {
            List<String> vbelnList = list.stream()
                    .flatMap(input -> {
                        List<MdmSapDelvoHead> idocList = input.getDelvoHead();
                        return (CollUtil.isNotEmpty(idocList)) ?
                                idocList.stream().map(MdmSapDelvoHead::getVbeln) :
                                Stream.empty();
                    }).distinct().toList();

            //删除数据
            if (CollUtil.isNotEmpty(vbelnList)) {
                mdmSapDelvoHeadService.delete(vbelnList);
                mdmSapDelvoHeadTxtService.delete(vbelnList);
                mdmSapDelvoHeadTxtDetailService.delete(vbelnList);
                mdmSapDelvoItemService.delete(vbelnList);
                mdmSapDelvoItemTxtService.delete(vbelnList);
                mdmSapDelvoPartService.delete(vbelnList);
            }

        }
        return rs;
    }

    private void updateDelFlag(List<MdmSapDelvoHead> list) {
        mdmSapDelvoHeadService.updateDelFlag(1, list);
        mdmSapDelvoHeadTxtService.updateDelFlag(1, list);
        mdmSapDelvoHeadTxtDetailService.updateDelFlag(1, list);
        mdmSapDelvoItemService.updateDelFlag(1, list);
        mdmSapDelvoItemTxtService.updateDelFlag(1, list);
        mdmSapDelvoPartService.updateDelFlag(1, list);
    }
}
