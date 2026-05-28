package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.acrc.api.domain.AcrcFormRuleCa;
import cn.wilmar.acrc.api.domain.AcrcFormRuleContacts;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.AcrcRuleConstant;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.StacFormPayDetail;
import cn.wilmar.acrc.domain.StacFormProc;
import cn.wilmar.acrc.domain.StacFormRvDetail;
import cn.wilmar.acrc.domain.dto.AcrcStacForm;
import cn.wilmar.acrc.domain.dto.StacRvMergeFilter;
import cn.wilmar.acrc.domain.rfc.StacItemForceEnd;
import cn.wilmar.acrc.domain.rfc.StacItemOperateC;
import cn.wilmar.acrc.domain.rfc.StacItemOperateP;
import cn.wilmar.acrc.domain.rfc.StacReceiveRv;
import cn.wilmar.acrc.domain.vo.RvUsedDetailVO;
import cn.wilmar.acrc.mapper.StacFormRvDetailMapper;
import cn.wilmar.acrc.service.IAcrcFormRuleBasisService;
import cn.wilmar.acrc.service.IAcrcFormRuleCaService;
import cn.wilmar.acrc.service.IAcrcFormRuleContactsService;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.acrc.service.IStacFormPayDetailService;
import cn.wilmar.acrc.service.IStacFormProcService;
import cn.wilmar.acrc.service.IStacFormReceiveRvService;
import cn.wilmar.acrc.service.IStacFormRvDetailService;
import cn.wilmar.acrc.service.IStacFormRvKunnrNoDetailService;
import cn.wilmar.acrc.util.AcrcRuleUtil;
import cn.wilmar.acrc.util.BatchFormUtils;
import cn.wilmar.flowable.api.domain.FlowInstance;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.MessageUtil;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.SysUser;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author guofeng5
 * @description 针对表【stac_form_rv_detail(单据中rv单信息)】的数据库操作Service实现
 * @createDate 2024-02-02 11:13:55
 */
@Service
public class StacFormRvDetailServiceImpl extends ServiceImpl<StacFormRvDetailMapper, StacFormRvDetail>
        implements IStacFormRvDetailService {
    private final StacFormRvDetailMapper rvMapper;
    private final IAcrcFormRuleBasisService ruleBasisService;
    private final IAcrcFormRuleCaService ruleCaService;
    private final IAcrcFormRuleContactsService ruleContactsService;
    private final IAcrcMdmService acrcMdmService;
    private final IStacFormProcService procService;
    private final ICommCcpHeadService ccpHeadService;
    private final IStacFormReceiveRvService receiveRvService;
    private final IStacFormRvKunnrNoDetailService noDetailService;
    @Autowired
    public StacFormRvDetailServiceImpl(StacFormRvDetailMapper rvMapper,
                                       IAcrcFormRuleBasisService ruleBasisService,
                                       IAcrcFormRuleCaService ruleCaService,
                                       IAcrcFormRuleContactsService ruleContactsService,
                                       IAcrcMdmService acrcMdmService,
                                       IStacFormProcService procService,
                                       ICommCcpHeadService ccpHeadService,
                                       IStacFormReceiveRvService receiveRvService,
                                       IStacFormRvKunnrNoDetailService noDetailService){
        this.rvMapper = rvMapper;
        this.ruleBasisService = ruleBasisService;
        this.ruleCaService = ruleCaService;
        this.ruleContactsService = ruleContactsService;
        this.acrcMdmService = acrcMdmService;
        this.procService = procService;
        this.ccpHeadService = ccpHeadService;
        this.receiveRvService = receiveRvService;
        this.noDetailService = noDetailService;
    }
    @Override
    public List<StacFormRvDetail> queryStacRvDataById(String businessId) {
        List<StacFormRvDetail> list = rvMapper.selectList(new LambdaQueryWrapper<StacFormRvDetail>().eq(StacFormRvDetail::getBusinessId, businessId));
        if(CollUtil.isEmpty(list)){
            list = new ArrayList<>();
        }
        //获取回款明细信息来源字典码配置
        Map<String, String> inforSourceMap = acrcMdmService.loadDictDataMap(DictConstant.INFOR_SOURCES);
        //获取CAM字典码配置
        Map<String, String> camMap = acrcMdmService.loadDictDataMap(DictConstant.CAM);
        Map<String, String> autoCamMap = acrcMdmService.loadDictDataMap(DictConstant.AUTO_CAM);
        //加载清账状态字典码配置
        Map<String, String> stacStatusMap = acrcMdmService.loadDictDataMap(DictConstant.STAC_STATUS);

        list.forEach(item->{
            String desc = StringUtils.trimToEmpty(inforSourceMap.get(item.getInforSources()))+"&"+camMap.get(item.getCam());
            item.setBusChack(StacConstant.ENABLE);
            item.setFsscChack(StacConstant.ENABLE);
            item.setInforSourcesTxt(desc);
            item.setRvItemKey(queryRvItemKey(item.getBukrs(), item.getBelnr(), item.getJzdatYear()));
            //已做过记账、清账操作，或自动清账的行项目，不可勾选
            if(StringUtils.isNotEmpty(item.getSubProcBusid()) || autoCamMap.containsKey(item.getCam())){
                item.setBusChack(StacConstant.DISABLED);
                item.setFsscChack(StacConstant.DISABLED);
//                if(autoCamMap.containsKey(item.getCam())){
//                    item.setStacStatus(StacConstant.STAC_UN_NEED);
//                }
            }
            if(StacConstant.STAC_FAIL.equals(item.getStacStatus())){
                //清账失败的行项目，可以勾选
                item.setBusChack(StacConstant.ENABLE);
                item.setFsscChack(StacConstant.ENABLE);
            }

            String stacStatus = item.getStacStatus();
            if(StringUtils.isNotEmpty(item.getSubProcBusid()) && !StringUtils.equalsAny(stacStatus,
                    StacConstant.STAC_UN_NEED, StacConstant.STAC_FAIL, StacConstant.STAC_DONE,
                    StacConstant.STAC_DOING)){
                item.setStacStatus(StacConstant.STAC_MATCHED);
            }
            item.setStacStatusTxt(stacStatusMap.get(item.getStacStatus()));
        });
        return list;
    }

    @Slave
    @Override
    public int queryRvDetailMaxRvId(String businessId) {
        QueryWrapper<StacFormRvDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("max(rv_id)")
                .eq("business_id", businessId);
        Integer maxRvId = (Integer) rvMapper.selectObjs(queryWrapper).stream().findFirst().orElse(0);
        return maxRvId != null ? maxRvId : 0;
    }



    @Slave
    @Override
    public Map<String, AcrcFormRuleBasis> queryRuleBusId(List<StacFormRvDetail> rvDetailList) {
        //通过销售组织，客户，事业部，查询客户的清账信息

        List<AcrcFormRuleBasis> searchCondition = rvDetailList.stream().map(item -> {
            AcrcFormRuleBasis ruleBasis = new AcrcFormRuleBasis();
            ruleBasis.setSalesOrg(item.getVkorg());
            ruleBasis.setBu(item.getBu());
            ruleBasis.setCustomer(item.getKunnr());
            return ruleBasis;
        }).toList();
        List<AcrcFormRuleBasis> ruleBasisList = ruleBasisService.queryRuleKey(searchCondition);
        if(CollUtil.isEmpty(ruleBasisList)){
            return Collections.emptyMap();
        }
        return ruleBasisList.stream().collect(Collectors.toMap(AcrcFormRuleBasis::getBusinessId, obj -> obj, (key1, key2) -> key1));
    }
    @Override
    public BigDecimal getRvTotalAmount(List<StacFormRvDetail> list) {
        return list.stream().map(item -> NumberUtil.nullToZero(item.getWrbtrrv())).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public void setToEccInfo(List<StacFormRvDetail> list, String stacBusinessId){
        int rvIndex = 1;
        for(StacFormRvDetail item: list){
            item.setSubProcBusid(stacBusinessId);
            item.setToeccLinenum("RV"+(rvIndex));
            item.setPartStac(StacConstant.COMM_RESULT_N);
            rvIndex++;
        }
    }
    @Override
    public List<StacFormRvDetail> queryRvDetailByStacBusinessId(String stacBusinessId) {
        //在SAP回传清账凭证时，回写清账凭证状态后，实时查询，不能从Slave查询，而是从主库查询
        List<StacFormRvDetail> rvDetailList = new ArrayList<>();
        if(StringUtils.isEmpty(stacBusinessId)){
            return rvDetailList;
        }
        QueryWrapper<StacFormRvDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("distinct business_id")
                .lambda().eq(StacFormRvDetail::getSubProcBusid, stacBusinessId);
        List<StacFormRvDetail> list = super.list(queryWrapper);
        if(CollUtil.isNotEmpty(list) && ObjectUtil.isNotEmpty(list.getFirst())){
            rvDetailList = rvMapper.selectList(new LambdaQueryWrapper<StacFormRvDetail>()
                    .eq(StacFormRvDetail::getBusinessId, list.getFirst().getBusinessId()));
        }
        return rvDetailList;
    }

    @Slave
    @Override
    public List<String> queryMergeBankrefid(StacRvMergeFilter filter) {
        List<StacFormRvDetail> rvDetailList = super.list(new LambdaQueryWrapper<StacFormRvDetail>()
                .eq(StacFormRvDetail::getVkorg, filter.getVkorg())
                .eq(StacFormRvDetail::getKunnr, filter.getKunnr())
                .ne(StacFormRvDetail::getBankrefid, filter.getBankrefid())
                .select(StacFormRvDetail::getBankrefid));
        if(CollUtil.isEmpty(rvDetailList)){
            //如果查询结果为空，则返回一个空集合
            rvDetailList = new ArrayList<>();
        }
        //按银行流水号分组，统计每个银行流水号出现的次数
        Map<String, Long> countsMap = rvDetailList.stream()
                .collect(Collectors.groupingBy(StacFormRvDetail::getBankrefid, Collectors.counting()));
        List<String> bankrefidList = new ArrayList<>();
        //获取只出现1次的银行流水号
        countsMap.forEach((k,v)->{
            if(v == 1){
                bankrefidList.add(k);
            }
        });
        return bankrefidList;
    }

    @Slave
    @Override
    public List<StacFormRvDetail> queryRvMergeData(StacRvMergeFilter filter, List<String> bankrefid) {
        //查询审批中且未做过记得，清账的RV单数据信息，只查询银行流水只有一个RV单行项目。
        List<StacFormRvDetail> detailList = new ArrayList<>();
        //检查输入的银行参考ID列表是否为空
        if(CollUtil.isEmpty(bankrefid)){
            return detailList;
        }
        //如果过滤后的列表为空，则直接返回空的详情列表
        List<String> list = bankrefid.stream().filter(StringUtil::isNotBlank).toList();
        if(CollUtil.isEmpty(list)){
            return detailList;
        }
        List<StacFormRvDetail> rvDetailList = new ArrayList<>();
        //查询在途单据
        List<StacFormRvDetail> temp1 = rvMapper.selectList(new LambdaQueryWrapper<StacFormRvDetail>()
                .eq(StacFormRvDetail::getVkorg, filter.getVkorg())
                .eq(StacFormRvDetail::getKunnr, filter.getKunnr())
                .eq(StacFormRvDetail::getKkber, filter.getKkber())
                .eq(StringUtils.isNotEmpty(filter.getInforSources()), StacFormRvDetail::getInforSources, filter.getInforSources())
                .eq(StacFormRvDetail::getStacStatus, StacConstant.STAC_UN_DONE)
                .in(StacFormRvDetail::getBankrefid, list));
        if(CollUtil.isNotEmpty(temp1)){
            rvDetailList.addAll(temp1);
        }
        //查询接收到的客户无明细数据，（30天内）
        List<StacFormRvDetail> temp2 = noDetailService.queryNoDetailData(filter, temp1);
        if (CollUtil.isNotEmpty(temp2)){
            rvDetailList.addAll(temp2);
        }
        if(CollUtil.isEmpty(rvDetailList)){
            return rvDetailList;
        }
        List<StacFormRvDetail> list1 = rvDetailList.stream()
                .sorted(Comparator.comparing(
                        StacFormRvDetail::getBankrefid,
                        Comparator.nullsFirst(Comparator.naturalOrder()) // 空值排在最前面
                )).toList();
        //加载清账状态字典码配置
        Map<String, String> stacStatusMap = acrcMdmService.loadDictDataMap(DictConstant.STAC_STATUS);
        //获取回款明细信息来源字典码配置
        Map<String, String> inforSourceMap = acrcMdmService.loadDictDataMap(DictConstant.INFOR_SOURCES);
        //获取CAM字典码配置
        Map<String, String> camMap = acrcMdmService.loadDictDataMap(DictConstant.CAM);
        //按公司代码获取信贷范围主数据信息
        Map<String, String> kkberMap = acrcMdmService.queryControlAreas(list1.getFirst().getBukrs());

        list1.forEach(item->{
            item.setInforSourcesTxt(StringUtils.trimToEmpty(inforSourceMap.get(item.getInforSources()))+"&"+camMap.get(item.getCam()));
            item.setRvItemKey(queryRvItemKey(item.getBukrs(), item.getBelnr(), item.getJzdatYear()));
            item.setBusChack(StacConstant.ENABLE);
            item.setFsscChack(StacConstant.ENABLE);
            item.setKkberTxt(kkberMap.get(item.getKkber()));
            item.setStacStatusTxt(stacStatusMap.get(item.getStacStatus()));
        });
        return list1;
    }

    @Slave
    @Override
    public List<StacFormRvDetail> setInProcInfo(String businessId, List<StacFormRvDetail> rvDetails, boolean excludeInProc) {
        //判断是否存在事业部不为空行项目
        boolean hasBuFlag = rvDetails.stream().anyMatch(item -> StringUtils.isNotEmpty(item.getBu()));
        //所有行项目都未获取到事业部，说明信贷范围未维护清账方式，所有行项目不可编辑
        if(!hasBuFlag){
            rvDetails.forEach(item->{
                item.setFsscChack(StacConstant.DISABLED);
                item.setBusChack(StacConstant.DISABLED);
            });
            return rvDetails;
        }
        SysUser sysUser = acrcMdmService.queryCurrentUser();
        boolean fsscFlag = false;
        String userId = "";
        if(ObjectUtil.isNotEmpty(sysUser)){
            userId = sysUser.getUserHrId();
            fsscFlag = AcrcRuleConstant.FSSC_BUKRS.equals(sysUser.getBukrs());
        }
        //获取事业部不为空的rv单信息，重复获取销售组织，事业部，客户
        List<StacFormRvDetail> list = rvDetails.stream()
                .filter(item -> StringUtils.isNotEmpty(item.getBu()))
                .map(item-> {
                    StacFormRvDetail detail = new StacFormRvDetail();
                    detail.setVkorg(item.getVkorg());
                    detail.setBu(item.getBu());
                    detail.setKunnr(item.getKunnr());
                    return detail;
                }).distinct().toList();
        Map<String, AcrcFormRuleBasis> ruleBasisMap = queryRuleBusId(list);
        //权限key,销售组织-客户-信贷范围
        String authKey = "%s-%s-%s";
        //业务员权限下的销售组织，事业部，客户权限
        List<String> salesManAuthList = new ArrayList<>();
        //维护过智能对账系统配置的客户，共享操作配置为可编辑
        List<String> fsscAuthList = new ArrayList<>();
        //按销售组织，客户，信贷范围，保存客户的清账方式，回款明细信息来源信息
        Map<String, AcrcFormRuleCa> ruleCaMap = new HashMap<>();
        //按销售组织，事业部，客户，查询RV单信息
        if(CollUtil.isNotEmpty(ruleBasisMap)){
            List<AcrcFormRuleCa> ruleCaList = ruleCaService.list(new LambdaQueryWrapper<AcrcFormRuleCa>()
                    .in(AcrcFormRuleCa::getBusinessId, ruleBasisMap.keySet())
                    .select(AcrcFormRuleCa::getBusinessId, AcrcFormRuleCa::getKkber,
                            AcrcFormRuleCa::getInforSources, AcrcFormRuleCa::getCam));

            Map<String, List<AcrcFormRuleCa>> kkberMap = new HashMap<>();
            if(CollUtil.isNotEmpty(ruleCaList)){
                ruleCaList.forEach(item->{
                    List<AcrcFormRuleCa> kkberList = new ArrayList<>();
                    if(kkberMap.containsKey(item.getBusinessId())){
                        kkberList = kkberMap.get(item.getBusinessId());
                    }
                    kkberList.add(item);
                    kkberMap.put(item.getBusinessId(), kkberList);
                });
            }

            //按销售组织，客户，信贷范围，生成rv单的key
            ruleBasisMap.forEach((key, item)->{
                if(kkberMap.containsKey(key)){
                    List<AcrcFormRuleCa> kkberList = kkberMap.get(key);
                    kkberList.forEach(ruleCa->{
                        String ruleCaKey = String.format(authKey, item.getSalesOrg(), item.getCustomer(), ruleCa.getKkber());
                        fsscAuthList.add(ruleCaKey);
                        ruleCaMap.put(ruleCaKey, ruleCa);
                    });
                }
            });
            //当前操作人不是无锡公司，且有员工号的情况下
            if(!fsscFlag && StringUtils.isNotEmpty(userId)){
                //按销售组织，事业部，信贷范围，员工号，查询已维护过的智能对账系统配置中的销售组织，事业部，客户
                Set<String> busIdSet = ruleBasisMap.keySet();
                //按智能对账系统配置的业务单号及当前业务员，获取当前业务员权限下的通知对账系统配置业务单号
                List<AcrcFormRuleContacts> ruleContactsList = ruleContactsService.list(new LambdaQueryWrapper<AcrcFormRuleContacts>()
                        .in(AcrcFormRuleContacts::getBusinessId, busIdSet)
                        .eq(AcrcFormRuleContacts::getContactsType, AcrcRuleConstant.RULE_CONTACTS_TYPE_SALESMAN)
                        .eq(AcrcFormRuleContacts::getContactsEmpId, userId)
                        .select(AcrcFormRuleContacts::getBusinessId));
                if(CollUtil.isNotEmpty(ruleContactsList)){
                    List<String> ruleContactsBusIdList = ruleContactsList.stream().map(AcrcFormRuleContacts::getBusinessId).distinct().toList();
                    //当前用户有维护过智能对账系统配置业务员时，获取业务员权限下的销售组织，事业部，客户
                    ruleBasisMap.forEach((key, item)->{
                        //维护过业务员且获取到信贷范围
                        if(ruleContactsBusIdList.contains(key) && kkberMap.containsKey(key)){
                            List<AcrcFormRuleCa> kkberList = kkberMap.get(key);
                            kkberList.forEach(ruleCa->
                                    //按销售组织，客户，信贷范围，生成key
                                    salesManAuthList.add(String.format(authKey, item.getSalesOrg(), item.getCustomer(), ruleCa.getKkber()))
                            );
                        }
                    });
                }
            }
        }

        //查询在途应收明细数据,需要排除当前单据
        Map<String, String> inProcRvMap = new HashMap<>();
        List<StacFormRvDetail> inProcRvList = new ArrayList<>();
        if(excludeInProc){
            inProcRvList = queryInProcInfo(businessId, rvDetails);
        }
        if(CollUtil.isNotEmpty(inProcRvList)){
            Map<String, String> tempMap = inProcRvList.stream().collect(
                    Collectors.toMap(item -> queryRvItemKey(item.getBukrs(), item.getBelnr(), item.getJzdatYear()), StacFormRvDetail::getBusinessId, (key1, key2) -> key1));
            if(CollUtil.isNotEmpty(tempMap)){
                inProcRvMap.putAll(tempMap);
            }
        }
        Map<String, String> inforSourceMap = acrcMdmService.loadDictDataMap(DictConstant.INFOR_SOURCES);
        Map<String, String> camMap = acrcMdmService.loadDictDataMap(DictConstant.CAM);
        //按凭证号，凭证行项目号，排除在途单据
        boolean fsscAuth = fsscFlag;
        Map<String, String> stacStatusMap = acrcMdmService.loadDictDataMap(DictConstant.STAC_STATUS);
        //排除在途单据
        List<StacFormRvDetail> rvDetails1 = rvDetails.stream().filter(item -> !inProcRvMap.containsKey(queryRvItemKey(item.getBukrs(), item.getBelnr(), item.getJzdatYear()))).toList();
        if(CollUtil.isNotEmpty(rvDetails1)){
            Map<String, String> autoCamMap = ruleCaService.queryAutoCamMap();
            rvDetails1.forEach(item->{
                //rv单通过销售组织，客户，信贷范围，生成key，
                String ruleBasisKey = String.format(authKey, item.getVkorg(), item.getKunnr(), item.getKkber());
                //设置回款明细信息来源，设置清账方式
                if(ruleCaMap.containsKey(ruleBasisKey)){
                    AcrcFormRuleCa ruleCa = ruleCaMap.get(ruleBasisKey);
                    item.setInforSources(ruleCa.getInforSources());
                    item.setCam(ruleCa.getCam());
                    String desc = StringUtils.trimToEmpty(inforSourceMap.get(item.getInforSources()))+"&"+camMap.get(item.getCam());
                    item.setInforSourcesTxt(desc);
                }
                if(autoCamMap.containsKey(item.getCam())){
                    //自动清账，设置状态无需处理
//                    item.setStacStatus(StacConstant.STAC_UN_NEED);
                } else {
                    //当前RV单的清账方式非自动清账时，可勾选，自动清账的RV单不可勾选
                    //共享中心操作，只能维护过智能对账系统配置的行项目，才可以逻辑
                    if(fsscAuth && fsscAuthList.contains(ruleBasisKey)){
                        item.setFsscChack(StacConstant.ENABLE);
                    } else {
                        //企业操作，只有在智能对账系统配置中维护过当前业务员的销售组织，事业部，客户，才可以操作
                        if(salesManAuthList.contains(ruleBasisKey)){
                            item.setBusChack(StacConstant.ENABLE);
                        }
                    }
                    item.setStacStatus(StacConstant.STAC_UN_DONE);
                }
                item.setStacStatusTxt(stacStatusMap.get(item.getStacStatus()));
            });
        }
        return rvDetails1;
    }

    @Slave
    @Override
    public List<StacFormRvDetail> queryInProcInfo(String businessId, List<StacFormRvDetail> rvDetails) {
        List<StacFormRvDetail> temp = rvMapper.selectList(new LambdaQueryWrapper<StacFormRvDetail>()
                .and(o->{
                    for (StacFormRvDetail rvItem : rvDetails) {
                        o.or().eq(StacFormRvDetail::getVkorg, rvItem.getVkorg())
                                .eq(StacFormRvDetail::getBelnr, rvItem.getBelnr())
                                .eq(StacFormRvDetail::getJzdatYear, rvItem.getJzdatYear())
                                .ne(StringUtils.isNotEmpty(businessId), StacFormRvDetail::getBusinessId, businessId);
                    }})
                .select(StacFormRvDetail::getBusinessId, StacFormRvDetail::getBukrs, StacFormRvDetail::getBelnr,
                        StacFormRvDetail::getJzdatYear));
        List<StacFormRvDetail> inTransitList = new ArrayList<>();
        List<String> handleList = new ArrayList<>();
        if(CollUtil.isNotEmpty(temp)){
            //排除主流程单号
            List<String> list = temp.stream().map(StacFormRvDetail::getBusinessId).toList();
            List<StacFormProc> subBusProcList = procService.list(new LambdaQueryWrapper<StacFormProc>()
                    .in(StacFormProc::getBusinessId, list)
                    .eq(StacFormProc::getIsSubProc, StacConstant.IS_SUB_PROC_TRUE)
                    .select(StacFormProc::getBusinessId));
            if(CollUtil.isEmpty(subBusProcList)){
                //如果未查询到子流程，则直接返回空
                return inTransitList;
            }
            List<FlowInstance> flowInstances = acrcMdmService.queryProcStatusMap(subBusProcList.stream().map(StacFormProc::getBusinessId).toList());
            if(CollUtil.isNotEmpty(flowInstances)){
                handleList.addAll(flowInstances.stream().filter(item-> AcrcRuleUtil.isHandle(item.getStatus())).map(FlowInstance::getBusinessId).toList());
            }
            inTransitList = temp.stream().filter(item->handleList.contains(item.getBusinessId())).toList();
        }
        return inTransitList;
    }

    @Override
    public void updateRvRriginalId(List<StacFormRvDetail> rvDetailList) {
        rvMapper.updateRvRriginalId(rvDetailList);
    }
    @Override
    public void updateSubProcBusid(List<StacFormRvDetail> rvDetailList){
        rvMapper.updateSubProcBusid(rvDetailList);
    }

    @Override
    public int updateRvDetailRemarks(List<StacFormRvDetail> rvDetailList) {
        return rvMapper.updateRvDetailRemarks(rvDetailList);
    }

    @Override
    public boolean checkTriggerProc(String bankrefid, StacReceiveRv receiveRv, String lastBusId) {
        //按银行流水号汇总未发起单据的RV单金额
        BigDecimal totalAmount = receiveRvService.getTotalAmount(bankrefid);
//        if(StringUtils.isNotEmpty(lastBusId)){
//            List<StacFormRvDetail> hisList = super.list(new LambdaQueryWrapper<StacFormRvDetail>()
//                    .eq(StacFormRvDetail::getBusinessId, lastBusId)
//                    .select(StacFormRvDetail::getWrbtrrv, StacFormRvDetail::getRemarks));
//            //已发起流程中，关闭RV单汇总金额
//            BigDecimal hisAmount = hisList.stream().filter(item -> StringUtils.isNotEmpty(item.getRemarks()))
//                    .map(item -> NumberUtil.nullToZero(item.getWrbtrrv())).reduce(BigDecimal.ZERO, BigDecimal::add);
//            //通过银行流水号查询未发起流程的RV单金额与已发起流程关闭的RV金额相比较，相等，则发起流程
//            return totalAmount.compareTo(NumberUtil.nullToZero(hisAmount))==0;
//        }
        //通过银行流水号查询未发起流程的RV单金额与银行流水号的总金额相比较，相等，则发起流程
        return totalAmount.compareTo(NumberUtil.nullToZero(receiveRv.getAmount()))==0;
    }

    @Slave
    @Override
    public String queryLastBusId(String bankrefid) {
        String lastBusId = "";
        List<StacFormRvDetail> hisList = super.list(new LambdaQueryWrapper<StacFormRvDetail>()
                .eq(StacFormRvDetail::getBankrefid, bankrefid));
        //包含历史单据,获取最新业务单号
        if(CollUtil.isNotEmpty(hisList)){
            List<String> busIdList = hisList.stream().map(StacFormRvDetail::getBusinessId).distinct().toList();
            List<CommCcpHead> list = ccpHeadService.list(new LambdaQueryWrapper<CommCcpHead>().in(CommCcpHead::getBusinessId, busIdList).orderByDesc(CommCcpHead::getFlowInstanceId));
            if(CollUtil.isNotEmpty(list)){
                lastBusId = list.getFirst().getBusinessId();
            }
        }
        return lastBusId;
    }

    /**
     * 按凭证号+记账日期的年份生成行项目的key
     * @param: bukrs
     * @param: belnr
     * @param: jzdatYear
     * @return:
     */
    @Override
    public String queryRvItemKey(String bukrs, String belnr, String jzdatYear){
        String rvDetailKey = "%s_%s_%s";
        return String.format(rvDetailKey,
                StringUtils.trimToEmpty(bukrs),
                StringUtils.trimToEmpty(belnr),
                StringUtils.trimToEmpty(jzdatYear));
    }

    @Override
    public List<StacItemOperateP> convertRvItemDataP(String processId, Date budat, List<StacFormRvDetail> rvDetails) {
        List<StacItemOperateP> list = new ArrayList<>();
        if(CollUtil.isEmpty(rvDetails)){
            return list;
        }
        String datum = DateUtils.dateTime();
        rvDetails.forEach(item->{
            StacItemOperateP bean = new StacItemOperateP();
            bean.setZtype(StacConstant.RV_ZTYPE);//RV单默认为0
            bean.setZttxt(StacConstant.RV_ZTYPE_TXT);//"RV单"
            bean.setVkorg(item.getVkorg());
            bean.setBukrs(item.getBukrs());
            bean.setNum(processId);
            bean.setSid(item.getToeccLinenum());
            bean.setDatum(datum);
            bean.setBudat(budat);//记账日期
            bean.setKunnr(item.getKunnr());
            bean.setKkber(item.getKkber());
            bean.setRvcod(item.getXblnr());
            bean.setWrbtrRv(item.getWrbtrrv());
            if(StringUtils.isNotEmpty(item.getWaers())){
                bean.setWaers(item.getWaers());
            }
            list.add(bean);
        });
        return list;
    }

    @Override
    public List<StacItemOperateC> convertRvItemDataC(String processId, Date budat, List<StacFormRvDetail> rvDetails) {
        List<StacItemOperateC> list = new ArrayList<>();
        if(CollUtil.isEmpty(rvDetails)){
            return list;
        }
        rvDetails.forEach(item->{
            StacItemOperateC bean = new StacItemOperateC();
            bean.setZtype(StacConstant.RV_ZTYPE);//RV单默认为0
            bean.setZttxt(StacConstant.RV_ZTYPE_TXT);//"RV单"
            bean.setVkorg(item.getVkorg());
            bean.setBukrs(item.getBukrs());
            bean.setNum(processId);
            bean.setSid(item.getToeccLinenum());
            bean.setBudat(budat);
            bean.setKunnr(item.getKunnr());
            bean.setRvcod(item.getXblnr());
            bean.setWrbtrRv(item.getWrbtrrv());
            bean.setGjahr(item.getGjahr());
            bean.setBelnr(item.getBelnr());
            bean.setBuzei(item.getBuzei());
            bean.setUmskz(item.getUmskz());
            list.add(bean);
        });
        return list;
    }

    @Override
    public List<StacItemForceEnd> convertRvItemDataForceEnd(String processId, List<StacFormRvDetail> rvDetails) {
        //暂时不涉及预提
        return Collections.emptyList();
    }

    @Override
    public void batchUpdateBelnr(List<StacFormRvDetail> list) {
        if(CollUtil.isNotEmpty(list)){
            rvMapper.batchUpdateBelnr(list);
        }
    }

    @Override
    public List<String> checkRvDetail(List<StacFormRvDetail> list) {
        List<String> checkList = new ArrayList<>();
        StacFormRvDetail first = list.getFirst();
        String kunnr = first.getKunnr();
        String kkber = first.getKkber();
        String vkorg = first.getVkorg();
        //验证是否包含必填项
        list.forEach(item -> {
            //"记账，清账操作时，RV单信息中，销售组织，客户，信贷范围，需要相同
            if (!kunnr.equals(item.getKunnr()) ||
                    !kkber.equals(item.getKkber()) ||
                    !vkorg.equals(item.getVkorg())) {
                checkList.add(MessageUtil.getMessage(StacConstant.NEED_SAME_SALES_ORG_KUNNR_KKBER));
            }
            //RV单信息中，银行流水号，会计凭证编号，会计凭证中的行项目号，RV单记账日期不能为空
            boolean requiredField = Stream.of(
//                    item.getBankrefid(),
                    item.getBelnr(),
                    item.getKunnr(),
                    item.getKkber(), item.getVkorg()).anyMatch(StringUtils::isEmpty);

            if (requiredField || ObjectUtil.isEmpty(item.getBudat())) {
                checkList.add(MessageUtil.getMessage(StacConstant.DELIMITER, StacConstant.RV_INFO_REQUIRED, AcrcRuleConstant.CAN_NOT_EMPTY));
            }
        });
        //验证是否包含在途单据
        List<StacFormRvDetail> handleRvDetailList = queryInProcInfo(first.getBusinessId(), list);
        if(CollUtil.isNotEmpty(handleRvDetailList)){
            Map<String, String> rvItemMap = handleRvDetailList.stream().collect(
                    Collectors.toMap(item ->
                                    queryRvItemKey(item.getBukrs(), item.getBelnr(), item.getJzdatYear()),
                            StacFormRvDetail::getBusinessId, (key1, key2)->key1));
            list.forEach(item->{
                String rvItemKey = queryRvItemKey(item.getBukrs(), item.getBelnr(), item.getJzdatYear());
                if(rvItemMap.containsKey(rvItemKey)){
                    String busId = rvItemMap.get(rvItemKey);
                    checkList.add(MessageUtil.getMessageParam(StacConstant.STAC_HANDLE_RV, item.getBelnr(), busId));
                }
            });
        }
        return checkList;
    }

    @Slave
    @Override
    public List<String> queryStacRefId(List<String> busIdList) {
        // 检查输入列表是否为空或为null
        if (CollUtil.isEmpty(busIdList)) {
            return Collections.emptyList();
        }
        try {
            List<StacFormRvDetail> list = list(new LambdaQueryWrapper<StacFormRvDetail>()
                    .select(StacFormRvDetail::getSubProcBusid)
                    .in(StacFormRvDetail::getBusinessId, busIdList));
            return list.stream().filter(item ->  null != item).map(StacFormRvDetail::getSubProcBusid).filter(StringUtils::isNotEmpty).distinct().toList();
        } catch (Exception e) {
            log.error("queryStacRefId:查询子流程业务ID失败: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public void setRvDetailBuzei(AcrcStacForm stacForm) {
        List<StacFormRvDetail> detailList = stacForm.getRvDetailList();
        if(CollUtil.isEmpty(detailList)){
            return;
        }
        Map<String, String> buzeiMap = new HashMap<>();
        if(detailList.stream().anyMatch(item->StringUtils.isEmpty(item.getBuzei()))){
            //从后台查询凭证行项目号，补充RV单信息的凭证行项目号

            List<StacFormRvDetail> rvDetailList = queryStacRvDataById(detailList.getFirst().getBusinessId());
            if(CollUtil.isNotEmpty(rvDetailList)){
                buzeiMap.putAll(rvDetailList.stream().collect(Collectors.toMap(StacFormRvDetail::getXblnr,
                        StacFormRvDetail::getBuzei, (key1, key2) -> key1)));
            }
        }
        detailList.forEach(item->{
            //补充凭证行项目号
            if(StringUtils.isEmpty(item.getBuzei()) && buzeiMap.containsKey(item.getXblnr())){
                item.setBuzei(buzeiMap.get(item.getXblnr()));
            }
        });
    }

    @Override
    public List<StacFormRvDetail> queryRvDetailFromMaster(String businessId) {
        return rvMapper.selectList(new LambdaQueryWrapper<StacFormRvDetail>().eq(StacFormRvDetail::getBusinessId, businessId));
    }

    @Override
    public List<StacFormRvDetail> queryUnMtchRvList(List<StacFormRvDetail> rvList) {
        // 获取未匹配未清明细的RV单信息
        List<StacFormRvDetail> rvDetails = new ArrayList<>();
        if(CollUtil.isEmpty(rvList)){
            return Collections.emptyList();
        }

        //传入的list也要判断是否是未关联未清明细的
        rvDetails = rvList.stream().filter(item -> StringUtils.isEmpty(item.getSubProcBusid())).toList();

        if (rvDetails.isEmpty()) {
            return Collections.emptyList();
        }

        List<String> businessIds = rvDetails.stream()
                .map(StacFormRvDetail::getBusinessId)
                .toList();

        List<FlowInstance> flowInstances;
        try {
            flowInstances = acrcMdmService.queryProcStatusMap(businessIds);
        } catch (Exception e) {
            // 记录日志并返回空列表
            log.error("查询流程状态失败", e);
            return Collections.emptyList();
        }

        if (CollUtil.isEmpty(flowInstances)) {
            return Collections.emptyList();
        }

        Set<String> handlingBusinessIds = flowInstances.stream()
                .filter(instance -> AcrcRuleUtil.isHandle(instance.getStatus()))
                .map(FlowInstance::getBusinessId)
                .collect(Collectors.toSet());

        if (handlingBusinessIds.isEmpty()) {
            return Collections.emptyList();
        }

        return rvDetails.stream()
                .filter(detail -> handlingBusinessIds.contains(detail.getBusinessId()))
                .toList();
    }

    @Slave
    @Override
    public Map<String, RvUsedDetailVO> queryRvUsedDetail(List<String> xblnrList) {
        // 1. 批量查询RV明细
        List<StacFormRvDetail> rvList = list(new LambdaQueryWrapper<StacFormRvDetail>()
                .and(wrapper -> ListUtil.partition(xblnrList, 1000)
                        .forEach(sublist -> wrapper.or().in(StacFormRvDetail::getXblnr, sublist))));

        if (CollUtil.isEmpty(rvList)) {
            return Collections.emptyMap();
        }

        // 2. 预加载所有子业务ID -> 付款金额的映射
        Map<String, BigDecimal> subIdToAmtMap = preloadPaymentDetails(rvList);

        // 3. 按原始凭证号(xblnr)分组RV明细
        Map<String, List<StacFormRvDetail>> rvMap = rvList.stream()
                .collect(Collectors.groupingBy(StacFormRvDetail::getXblnr));

        // 4. 构建结果
        Map<String, RvUsedDetailVO> resultMap = new HashMap<>();
        for (Map.Entry<String, List<StacFormRvDetail>> entry : rvMap.entrySet()) {
            String xblnr = entry.getKey();
            List<StacFormRvDetail> details = entry.getValue();

            RvUsedDetailVO vo = new RvUsedDetailVO();

            // 4.1 设置业务ID列表
            List<String> bizIdList = details.stream()
                    .map(StacFormRvDetail::getBusinessId)
                    .filter(StringUtils::isNotEmpty)
                    .distinct()
                    .toList();
            vo.setBizIdList(bizIdList);
            vo.setProcStatusList(getProcStatusList(bizIdList));

            // 4.2 计算当前xblnr的已清账金额
            BigDecimal usedAmt = details.stream()
                    .map(StacFormRvDetail::getSubProcBusid)
                    .filter(StringUtils::isNotEmpty)
                    .distinct()
                    .map(subId -> subIdToAmtMap.getOrDefault(subId, BigDecimal.ZERO))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            vo.setUsedAmt(usedAmt);

            resultMap.put(xblnr, vo);
        }
        return resultMap;
    }

    /**
     * @MethodName: preloadPaymentDetails
     * @Description: 获取rv单对应的SubProcBusid的已使用金额合计
     * @Author: yangmingrui
     * @Date: 2025/8/9 12:24
     * @param: rvList
     * @return: java.util.Map<java.lang.String, java.math.BigDecimal>
     *
     */
    private Map<String, BigDecimal> preloadPaymentDetails(List<StacFormRvDetail> rvList) {
        // 提取所有非空子业务ID
        List<String> allSubIds = rvList.stream()
                .map(StacFormRvDetail::getSubProcBusid)
                .filter(StringUtils::isNotEmpty)
                .distinct()
                .toList();

        if (CollUtil.isEmpty(allSubIds)) {
            return Collections.emptyMap();
        }

        // 批量查询付款明细
        IStacFormPayDetailService payDetailService = SpringUtil.getBean(IStacFormPayDetailService.class);
        List<StacFormPayDetail> payDetails = payDetailService.list(
                new LambdaQueryWrapper<StacFormPayDetail>()
                        .and(wrapper -> ListUtil.partition(allSubIds, 1000)
                                .forEach(sublist -> wrapper.or().in(StacFormPayDetail::getBusinessId, sublist)))
        );

        // 构建子业务ID -> 金额总和的映射,查询清账凭证为空的，如果不为空，已经清账的，查询未清rv接口，已经减去了清账金额
        return payDetails.stream().filter(item -> StringUtils.isEmpty(item.getBelnrQz()))
                .collect(Collectors.groupingBy(
                        StacFormPayDetail::getBusinessId,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                StacFormPayDetail::getWrbtrVat,
                                BigDecimal::add
                        )
                ));
    }

    private List<String> getProcStatusList(List<String> bizIdList){
        Map<String, String> procStatusMap = BatchFormUtils.getProcStatus(bizIdList);
        return new ArrayList<>(procStatusMap.values());
    }

}




