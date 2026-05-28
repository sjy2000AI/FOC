package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.DictConstant;
import cn.wilmar.acrc.constant.StacConstant;
import cn.wilmar.acrc.domain.dto.CustomerKkberDTO;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.domain.dto.MasterNumData;
import cn.wilmar.acrc.domain.dto.VkorgDTO;
import cn.wilmar.acrc.service.IAcrcMdmService;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import cn.wilmar.flowable.api.RemoteFlowInstanceService;
import cn.wilmar.flowable.api.domain.FlowInstance;
import cn.wilmar.mdm.api.RemoteMdmService;
import cn.wilmar.mdm.api.domain.MdmSapCostCenter;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.DictUtils;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.*;
import com.ruoyi.system.api.domain.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service.impl
 * @ClassName: AcrcMdmServiceImpl
 * @Description: 用于处理主数据相关的工具类
 * @Author: guofeng5
 * @CreateAt: 2024-01-04 13:30
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2024-01-04 13:30
 * @Comments: 用于处理主数据相关的工具类
 * @version: V1.0
 */
@Service
@Slf4j
public class AcrcMdmServiceImpl implements IAcrcMdmService {

    //Redis服务
    private final RedisService redisService;
    private final RemoteUserService userService;
    //客户主数据服务
    private final RemoteMdmCustomerService custBasicService;
    //主数据服务
    private final RemoteMdmDataService mdmDataService;
    //系统公共方法服务
    private final RemoteSysCommonService sysCommonService;
    private final RemoteFlowInstanceService flowInstanceService;
    private final ICommCcpHeadService ccpHeadService;

    private final RemoteMdmSapBukrsService remoteMdmBukrsService;

    private final RemoteMdmService remoteMdmService;

    @Autowired
    public AcrcMdmServiceImpl(RedisService redisService,
                              RemoteUserService userService,
                              RemoteMdmCustomerService custBasicService,
                              RemoteMdmDataService mdmDataService,
                              RemoteSysCommonService sysCommonService,
                              RemoteFlowInstanceService flowInstanceService,
                              ICommCcpHeadService ccpHeadService,
                              RemoteMdmSapBukrsService remoteMdmBukrsService,
                              RemoteMdmService remoteMdmService) {
        this.redisService = redisService;

        this.userService = userService;
        this.custBasicService = custBasicService;
        this.mdmDataService = mdmDataService;
        this.sysCommonService = sysCommonService;
        this.flowInstanceService = flowInstanceService;
        this.ccpHeadService = ccpHeadService;
        this.remoteMdmBukrsService = remoteMdmBukrsService;
        this.remoteMdmService = remoteMdmService;
    }

    @Override
    @Slave
    public List<MasterData> queryAllBu() {
        List<MasterData> list = new ArrayList<>();
        List<MdmSapSalesLine> buList = mdmDataService.allYline().getData();
        if (CollUtil.isEmpty(buList)) {
            return list;
        }
        buList.forEach(item ->
                list.add(new MasterData(item.getYline(), item.getYtext()))
        );
        return list;
    }

    @Override
    public String queryBuTxt(String bu) {
        if (StringUtils.isEmpty(bu)) {
            // 对空输入进行记录，便于排查问题
            return StacConstant.EMPTY_STR;
        }
        try {
            List<MasterData> list = queryAllBu();
            if (CollUtil.isNotEmpty(list)) {
                // 使用findFirst简化代码，并处理Optional空值情况
                Optional<String> optionalLabel = list.stream()
                        .filter(item -> bu.equals(item.getValue()))
                        .findFirst()
                        .map(MasterData::getLabel);
                if (optionalLabel.isPresent()) {
                    return optionalLabel.get();
                }
            }
        } catch (Exception e) { // 增加异常处理
            // 记录异常，避免异常信息直接暴露给上层调用者
            log.error("An error occurred during the query: " + e.getMessage());
        }
        // 对于查询不到的情况进行记录，便于问题排查
        log.error("No label found for the provided business unit: " + bu);
        return StacConstant.EMPTY_STR;
    }

    @Override
    public List<MdmSapYwx> queryAllywx() {
        return mdmDataService.ywxList().getData();
    }

    @Override
    public List<MasterData> queryVkorg() {
        List<MasterData> list = new ArrayList<>();
        List<MdmSalesOrgnization> vkorgList = mdmDataService.vkorgAll().getData();
        if (CollUtil.isEmpty(vkorgList)) {
            return list;
        }
        vkorgList.forEach(item ->
                list.add(new MasterData(item.getVkorg(), item.getVtext()))
        );
        return list;
    }

    @Slave
    @Override
    public Map<String, String> queryVkorgMap() {
        Map<String, String> map = new HashMap<>();
        List<MasterData> list = queryVkorg();
        if (CollUtil.isEmpty(list)) {
            return map;
        }
        map = list.stream().collect(Collectors.toMap(MasterData::getValue, MasterData::getLabel));
        return map;
    }

    @Override
    public String queryVkorgTxt(String vkorg) {
        if (StringUtils.isNotEmpty(vkorg)) {
            List<MdmSalesOrgnization> vkorgList = mdmDataService.vkorgAll().getData();
            if (CollUtil.isEmpty(vkorgList)) {
                return null;
            }
            List<MdmSalesOrgnization> list = vkorgList.stream().filter(item -> item.getVkorg().equals(vkorg)).toList();
            if (CollUtil.isNotEmpty(list) && ObjectUtil.isNotEmpty(list.getFirst())) {
                return list.getFirst().getVtext();
            }
        }
        return null;
    }

    @Override
    public String queryBukrsTxt(String bukrs) {
        String bukrsTxt = null;
        R<MdmSapBukrs> byBukrs = mdmDataService.getByBukrs(bukrs);
        if (HttpStatus.SUCCESS == byBukrs.getCode() && ObjectUtil.isNotEmpty(byBukrs.getData())) {
            bukrsTxt = byBukrs.getData().getName1();
        }
        return bukrsTxt;
    }


    @Override
    @Slave
    public Map<String, String> queryBuMap() {
        Map<String, String> buMap = new HashMap<>();
        List<MasterData> list = queryAllBu();
        if (CollUtil.isEmpty(list)) {
            return buMap;
        }
        buMap = list.stream().collect(Collectors.toMap(MasterData::getValue, MasterData::getLabel));
        return buMap;
    }

    /**
     * @MethodName: loadDicDate
     * @Description: 按字典码分类加载字典码
     * @Author: guofeng5
     * @Date: 2023/12/28 13:37
     * @param: dictKey
     * @return: java.util.List<cn.wilmar.acrc.api.domain.MasterData>
     * 只查询状态为正常的字典码数据
     */
    @Override
    public List<MasterData> loadDictData(String dictKey) {
        List<MasterData> dictList = new ArrayList<>();
        // 边界条件检查
        if (StringUtils.isEmpty(dictKey)) {
            return dictList;
        }
        List<SysDictData> tempList = redisService.getCacheObject(DictUtils.getCacheKey(dictKey));
        if (CollUtil.isNotEmpty(tempList) &&
                tempList.stream().anyMatch(item -> DictConstant.NORMAL.equals(item.getStatus()))) {
            tempList.forEach(item ->
                    dictList.add(new MasterData(item.getDictValue(), item.getDictLabel()))
            );
        }
        return dictList;
    }

    /**
     * @MethodName: loadDicDate
     * @Description: 按字典码分类加载字典码
     * @Author: guofeng5
     * @Date: 2023/12/28 13:37
     * @param: dictKey
     * @return: java.util.List<cn.wilmar.acrc.api.domain.MasterData>
     * 只查询状态为正常的字典码数据
     */
    @Override
    public List<MasterNumData> loadDictNumData(String dictKey) {
        List<MasterNumData> dictList = new ArrayList<>();
        // 边界条件检查
        if (StringUtils.isEmpty(dictKey)) {
            return dictList;
        }
        List<SysDictData> tempList = redisService.getCacheObject(DictUtils.getCacheKey(dictKey));
        if (CollUtil.isNotEmpty(tempList) &&
                tempList.stream().anyMatch(item -> DictConstant.NORMAL.equals(item.getStatus()))) {
            List<SysDictData> list = tempList.stream().filter(item -> DictConstant.NORMAL.equals(item.getStatus())).toList();
            list.forEach(item -> {
                if (StringUtils.isNumeric(item.getDictValue())) {
                    dictList.add(new MasterNumData(Integer.parseInt(item.getDictValue()), item.getDictLabel()));
                }
            });
        }
        return dictList;
    }

    /**
     * @MethodName: loadDicDate
     * @Description: 按字典码分类加载字典码，返回Map
     * @Author: guofeng5
     * @Date: 2023/12/28 13:37
     * @param: dictKey
     * @return: java.util.List<cn.wilmar.acrc.api.domain.MasterData>
     */
    @Override
    public Map<String, String> loadDictDataMap(String dictKey) {
        Map<String, String> dictMap = new HashMap<>();
        // 边界条件检查
        if (StringUtils.isEmpty(dictKey)) {
            return dictMap;
        }
        List<SysDictData> tempList = redisService.getCacheObject(DictUtils.getCacheKey(dictKey));
        if (CollUtil.isNotEmpty(tempList)) {
            tempList.forEach(item ->
                    dictMap.put(item.getDictValue(), item.getDictLabel())
            );
        }
        return dictMap;
    }

    @Override
    public String getEsbAddress(String cfgKey) {
        return redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + cfgKey);
    }

    @Override
    public String getSystemParam(String cfgKey) {
        return redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + cfgKey);
    }

    @Override
    @Slave
    public MasterData queryBuByKkberSpart(String kkber, String spart) {
        MasterData buBean = new MasterData();
        MdmSapSalesLine filter = new MdmSapSalesLine();
        filter.setKkber(kkber);
        filter.setSpart(spart);
        List<com.ruoyi.system.api.domain.MdmSapSalesLine> list = mdmDataService.salesLineList(filter).getData();
        if (CollUtil.isNotEmpty(list)) {
            MdmSapSalesLine bean = list.getFirst();
            if (ObjectUtil.isNotEmpty(bean)) {
                buBean.setValue(bean.getYline());
                buBean.setLabel(bean.getYtext());
            }
        }
        return buBean;
    }

    @Override
    @Slave
    public List<String> querySpart(String kkber) {
        MdmSapSalesLine filter = new MdmSapSalesLine();
        filter.setKkber(kkber);
        List<MdmSapSalesLine> list = mdmDataService.salesLineList(filter).getData();
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyList();
        }
        return list.stream().map(MdmSapSalesLine::getSpart).distinct().toList();
    }

    @Override
    @Slave
    public Map<String, MasterData> queryYlineByKkber(String kkber) {
        Map<String, MasterData> ylineMap = new HashMap<>();
        MdmSapSalesLine filter = new MdmSapSalesLine();
        filter.setKkber(kkber);
        List<MdmSapSalesLine> list = mdmDataService.salesLineList(filter).getData();
        if (CollUtil.isNotEmpty(list)) {
            list.forEach(item -> {
                MasterData ylineBean = new MasterData();
                ylineBean.setValue(item.getYline());
                ylineBean.setLabel(item.getYtext());
                ylineMap.put(kkber, ylineBean);
            });
        }
        return ylineMap;
    }

    @Override
    @Slave
    public Map<String, List<MdmSapSalesLine>> queryYlineByKkber(List<String> kkbers) {
        R<Map<String, List<MdmSapSalesLine>>> result = mdmDataService.ylineByKkber(kkbers);
        if (HttpStatus.SUCCESS == result.getCode()) {
            return CollUtil.isNotEmpty(result.getData()) ? result.getData() : Collections.emptyMap();
        }
        return Collections.emptyMap();
    }

    @Override
    @Slave
    public Map<String, String> queryYline(List<String> kkbers) {
        Map<String, String> ylineMap = new HashMap<>();
        Map<String, List<MdmSapSalesLine>> ylineKkberMap = queryYlineByKkber(kkbers);
        if (CollUtil.isEmpty(ylineKkberMap)) {
            return Collections.emptyMap();
        }
        ylineKkberMap.forEach((key, ylineList) ->
                ylineList.forEach(item ->
                        ylineMap.put(item.getKkber(), item.getYline())
                )
        );
        return ylineMap;

    }

    @Override
    public MdmSapBukrs queryBukrsByVkorg(String vkorg) {
        if (StringUtils.isEmpty(vkorg)) {
            return null;
        }
        List<MdmSalesOrgnization> vkorgList = mdmDataService.vkorgAll().getData();
        if (CollUtil.isNotEmpty(vkorgList)) {
            Optional<MdmSalesOrgnization> vkorgInfo = vkorgList.stream().filter(item -> vkorg.equals(item.getVkorg())).findFirst();
            if (vkorgInfo.isPresent()) {
                MdmSalesOrgnization salesOrgnization = vkorgInfo.get();
                R<MdmSapBukrs> byBukrs = mdmDataService.getByBukrs(salesOrgnization.getBukrs());
                if (HttpStatus.SUCCESS == byBukrs.getCode()) {
                    return byBukrs.getData();
                }
            }
        }
        return null;
    }

    @Slave
    @Override
    public MdmSapBukrs queryBukrsInfo(String bukrs) {
        if (StringUtils.isEmpty(bukrs)) {
            return null;
        }
        R<MdmSapBukrs> byBukrs = mdmDataService.getByBukrs(bukrs);
        if (HttpStatus.SUCCESS == byBukrs.getCode()) {
            return byBukrs.getData();
        }
        return null;
    }

    @Slave
    @Override
    public MdmCustomerBasic queryCustomerBasicInfo(String kunnr) {
        if (StringUtils.isEmpty(kunnr)) {
            return null;
        }
        R<MdmCustomerBasic> customerBasicR = custBasicService.getCustBasic(kunnr);
        if (HttpStatus.SUCCESS == customerBasicR.getCode()) {
            return customerBasicR.getData();
        }
        return null;
    }

    @Override
    public Map<String, String> queryAllBukrsVkorgMap() {
        List<MdmSalesOrgnization> vkorgList = mdmDataService.vkorgAll().getData();
        if (CollUtil.isNotEmpty(vkorgList)) {
            // log.info("All VKORG data: {}", vkorgList);
            return vkorgList.stream()
                    .filter(item -> item.getVkorg() != null && item.getBukrs() != null)
                    .collect(Collectors.toMap(
                            MdmSalesOrgnization::getVkorg,
                            MdmSalesOrgnization::getBukrs
                    ));
        }
        return Map.of();
    }

    @Override
    @Slave
    public Map<String, VkorgDTO> queryVkorgBukrsInfo() {
        Map<String, VkorgDTO> vkorgDTOMap = new HashMap<>();
        //查询销售组织，公司代码的表
        List<MdmSalesOrgnization> vkorgList = mdmDataService.vkorgAll().getData();
        if (CollUtil.isEmpty(vkorgList)) {
            return vkorgDTOMap;
        }
        R<List<MdmSapBukrs>> bukrsList = mdmDataService.getAllCompanies();
        Map<String, String> bukrsNameMap = new HashMap<>();
        Optional.ofNullable(bukrsList.getData())
                .orElseThrow()
                .forEach(
                        mdmSapBukrs -> bukrsNameMap.put(mdmSapBukrs.getBukrs(), mdmSapBukrs.getName1())
                );
        vkorgList.forEach(item ->
                vkorgDTOMap.put(item.getVkorg(), new VkorgDTO(item.getBukrs(), bukrsNameMap.get(item.getBukrs()), item.getVkorg(), item.getVtext()))
        );
        return vkorgDTOMap;
    }

    @Override
    @Slave
    public SysUser queryCurrentUser() {
        R<SysUser> userByAd = userService.getUserByAd(SecurityUtils.getUsername(), SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == userByAd.getCode() && ObjectUtil.isNotEmpty(userByAd.getData())) {
            return userByAd.getData();
        }
        return null;
    }

    @Override
    @Slave
    public SysUser querySysUser(String userIdInfo) {
        if (StringUtils.isEmpty(userIdInfo)) {
            return null;
        }
        if (StringUtils.isNumeric(userIdInfo)) {
            R<List<SysUser>> userById = userService.byhrUserId(userIdInfo, SecurityConstants.INNER);
            if (HttpStatus.SUCCESS == userById.getCode() && ObjectUtil.isNotEmpty(userById.getData())) {
                List<SysUser> userList = userById.getData();
                if (CollUtil.isNotEmpty(userList)) {
                    return userList.getFirst();
                }
            }
        } else {
            R<SysUser> userByAd = userService.getUserByAd(userIdInfo, SecurityConstants.INNER);
            if (HttpStatus.SUCCESS == userByAd.getCode() && ObjectUtil.isNotEmpty(userByAd.getData())) {
                return userByAd.getData();
            }
        }
        return null;
    }

    @Override
    public List<SysUser> querySysUserByBukrs(SysUser sysUser) {
        R<List<SysUser>> listR = userService.userInfo(sysUser, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == listR.getCode()) {
            return listR.getData();
        }
        return new ArrayList<>();
    }

    @Override
    public Map<String, SysUser> querySysUserMap(SysUser sysUser) {
        List<SysUser> userList = this.querySysUserByBukrs(sysUser);
        if (CollUtil.isNotEmpty(userList)) {
            return userList.stream().collect(Collectors.toMap(SysUser::getUserName, item -> item, (k1, k2) -> k1));
        }
        return new HashMap<>();
    }

    @Override
    public String genBusinessId(String bukrs, String procType) {
        return sysCommonService.generateBarcode(bukrs, procType, SecurityConstants.INNER).getData();
    }

    @Override
    public String queryProcStatus(String businessId) {
        if (StringUtils.isEmpty(businessId)) {
            return ProcessConstants.Status.APPL.getState();
        }
        List<CommCcpHead> list = ccpHeadService.list(new LambdaQueryWrapper<CommCcpHead>().eq(CommCcpHead::getBusinessId, businessId));
        if (CollUtil.isEmpty(list)) {
            return ProcessConstants.Status.APPL.getState();
        }
        CommCcpHead first = list.getFirst();
        if (ObjectUtil.isNotEmpty(first) && StringUtils.isNotEmpty(first.getFlowInstanceId())) {
            return flowInstanceService.getProcState(first.getBusinessId(), SecurityConstants.INNER).getData();
        }
        return ProcessConstants.Status.APPL.getState();
    }

    @Override
    public List<FlowInstance> queryProcStatusMap(List<String> busIdList) {
        List<FlowInstance> procStatusList = new ArrayList<>();
        if (CollUtil.isEmpty(busIdList)) {
            return procStatusList;
        }
        R<List<FlowInstance>> result = flowInstanceService.getProcInstByBIds(busIdList.toArray(String[]::new), SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == result.getCode()) {
            List<FlowInstance> procList = result.getData();
            if (CollUtil.isNotEmpty(procList)) {
                procStatusList.addAll(procList);
            }
        } else {
            throw new SecurityException("查询单据状态异常：" + result.getMsg());
        }
        // 使用Map优化处理流程
        Map<String, FlowInstance> statusMap = procStatusList.stream()
                .collect(Collectors.toMap(FlowInstance::getBusinessId, bean -> bean));

        // 添加未查询到的业务ID到procStatusList中
        List<String> draftList = busIdList.stream().filter(item -> !statusMap.containsKey(item)).toList();
        if (CollUtil.isNotEmpty(draftList)) {
            draftList.forEach(busId -> procStatusList.add(createDefaultFlowInstance(busId)));
        }
        return procStatusList;
    }

    @Override
    public String queryFlowInstanceId(String businessId) {
        if (StringUtils.isEmpty(businessId)) {
            return "";
        }
        try {
            List<CommCcpHead> list = ccpHeadService.list(new LambdaQueryWrapper<CommCcpHead>()
                    .select(CommCcpHead::getFlowInstanceId).eq(CommCcpHead::getBusinessId, businessId));
            // 检查列表是否为空或不含元素
            if (CollUtil.isNotEmpty(list) && ObjectUtil.isNotEmpty(list.getFirst())) {
                // 当列表非空且至少包含一个元素时，返回第一个元素的流程实例ID
                return list.getFirst().getFlowInstanceId();
            }
        } catch (Exception e) {
            log.error("查询流程实例ID时发生异常：" + e.getMessage());
        }
        // 如果查询结果为空，返回null (或根据业务需求抛出异常)
        return null;
    }

    /**
     * 创建默认状态的FlowInstance对象
     *
     * @param businessId 业务ID
     * @return FlowInstance对象
     */
    private FlowInstance createDefaultFlowInstance(String businessId) {
        FlowInstance bean = new FlowInstance();
        bean.setBusinessId(businessId);
        bean.setStatus(ProcessConstants.Status.APPL.getState());
        return bean;
    }

    /**
     * 获取客户信息
     *
     * @param: bukrs
     * @param: vkorg
     * @param: kunnr
     * @param: kkber
     * @return:
     */
    @Slave
    @Override
    public CustomerDTO queryCustomerInfo(String bukrs, String vkorg, String kunnr, String kkber) {
        CustomerDTO dto = new CustomerDTO();
        if (StringUtils.isEmpty(kunnr)) {
            //客户号为空时，直接返回空对象
            return dto;
        }
        if (StringUtils.isEmpty(bukrs)) {
            List<MdmSalesOrgnization> vkorgList = mdmDataService.vkorgAll().getData();
            if (CollUtil.isNotEmpty(vkorgList)) {
                List<MdmSalesOrgnization> list = vkorgList.stream().filter(item -> vkorg.equals(item.getVkorg())).toList();
                if (CollUtil.isNotEmpty(list) && ObjectUtil.isNotEmpty(list.getFirst())) {
                    bukrs = list.getFirst().getBukrs();
                }
            }
        }
        dto.setCustomer(kunnr);
        dto.setBukrs(bukrs);
        dto.setVkorg(vkorg);
        MdmCustomerBasic customerBasic = custBasicService.getCustBasic(kunnr).getData();
        if (ObjectUtil.isNotEmpty(customerBasic)) {
            dto.setGrpDesc(customerBasic.getKonzs());
            dto.setCustomerTxt(customerBasic.getName());
        }
        List<MdmCustomerCompany> customerCompanyList = custBasicService.getCustBukrs(kunnr, bukrs).getData();
        if (CollUtil.isNotEmpty(customerCompanyList)) {
            MdmCustomerCompany bean = customerCompanyList.getFirst();
            if (ObjectUtil.isNotEmpty(bean) && StringUtils.isNotEmpty(bean.getKverm())) {
                dto.setInvoiceType(loadDictDataMap(DictConstant.KVERM_TO_INVOICE_TYPE).get(bean.getKverm().toUpperCase()));
            }
        }
        //通过信贷范围获取产品组
        MdmCustomerSalesDTO salesDTO = new MdmCustomerSalesDTO();
        salesDTO.setVkorg(vkorg);
        salesDTO.setKunnr(kunnr);
        if (StringUtils.isNotEmpty(kkber)) {
            List<String> spartList = querySpart(kkber);
            salesDTO.setSpartList(spartList);
        }
        List<MdmCustomerSales> list = custBasicService.getCustSales(salesDTO).getData();
        if (CollUtil.isNotEmpty(list)) {
            MdmCustomerSales first = list.getFirst();
            if (ObjectUtil.isNotEmpty(first)) {
                dto.setSysCode(first.getKdgrp());
            }
        }
        return dto;
    }

    @Override
    public List<MdmCustomerCompany> batchQueryCustBukrs(ValidateList<MdmCustomerCompany> input) {
        return custBasicService.batchQueryCustBukrs(input).getData();
    }

    @Override
    public List<CustomerDTO> queryCustomer(String bukrs, String vkorg, String bu) {
        R<List<CustomerDTO>> listR = mdmDataService.customerList(bukrs, vkorg, bu);
        if (HttpStatus.SUCCESS == listR.getCode()) {
            Map<String, String> kvermMap = loadDictDataMap(DictConstant.KVERM_TO_INVOICE_TYPE);
            Map<String, String> invoiceTypeMap = loadDictDataMap(DictConstant.INVOICE_TYPE);
            R<List<MdmSapBelongSystem>> listR1 = mdmDataService.belongSystemList();
            Map<String, String> kdgrpMap = new HashMap<>();
            if (HttpStatus.SUCCESS == listR1.getCode() && CollUtil.isNotEmpty(listR1.getData())) {
                List<MdmSapBelongSystem> kdgrpList = listR1.getData();
                kdgrpMap.putAll(kdgrpList.stream().collect(Collectors.toMap(MdmSapBelongSystem::getKdgrp, MdmSapBelongSystem::getKtext, (key1, key2) -> key1)));
            }
            List<CustomerDTO> list = listR.getData();
            if (CollUtil.isNotEmpty(list)) {
                list.forEach(item -> {
                    item.setCustomerTxt(item.getCustomerTxt());
                    if (kvermMap.containsKey(item.getKverm())) {
                        String invoiceType = kvermMap.get(item.getKverm());
                        item.setInvoiceType(invoiceType);
                        if (invoiceTypeMap.containsKey(invoiceType)) {
                            item.setInvoiceTypeDesc(invoiceTypeMap.get(invoiceType));
                        }
                        if (kdgrpMap.containsKey(item.getSysCode())) {
                            item.setSysTxt(kdgrpMap.get(item.getSysCode()));
                        }
                    }
                });
                return list;
            }
        }
        return Collections.emptyList();
    }

    @Override
    public String queryCustomerName(String kunnr) {
        if (StringUtils.isNotEmpty(kunnr)) {
            MdmCustomerBasic customerBasic = custBasicService.getCustBasic(kunnr).getData();
            if (ObjectUtil.isNotEmpty(customerBasic)) {
                return customerBasic.getName();
            }
        }
        return null;
    }

    @Slave
    @Override
    public List<MdmCustomerSales> queryCustomerSales(String vkorg, String kunnr, String kkber) {
        //通过信贷范围获取产品组
        List<String> spartList = querySpart(kkber);
        MdmCustomerSalesDTO salesDTO = new MdmCustomerSalesDTO();
        salesDTO.setVkorg(vkorg);
        salesDTO.setKunnr(kunnr);
        salesDTO.setSpartList(spartList);
        return custBasicService.getCustSales(salesDTO).getData();
    }

    @Slave
    @Override
    public List<MdmSapSalesLine> querySapSalesLine(String yline, String kkber, String spart) {
        MdmSapSalesLine filter = new MdmSapSalesLine();
        filter.setYline(yline);
        filter.setKkber(kkber);
        filter.setSpart(spart);
        return mdmDataService.salesLineList(filter).getData();
    }

    @Slave
    @Override
    public List<CustomerKkberDTO> queryCustomerKkber(String salesOrg, String customer, String bu) {
        List<CustomerKkberDTO> list = new ArrayList<>();
        Map<String, VkorgDTO> vkorgDTOMap = queryVkorgBukrsInfo();
        if (CollUtil.isEmpty(vkorgDTOMap) || !vkorgDTOMap.containsKey(salesOrg)) {
            return list;
        }
        VkorgDTO vkorgDto = vkorgDTOMap.get(salesOrg);
        String bukrs = vkorgDto.getBukrs();
        MdmControlAreas filter = new MdmControlAreas();
        filter.setBukrs(bukrs);
        Map<String, String> kkberMap = new HashMap<>();
        List<MdmControlAreas> controlAreasList = mdmDataService.controlAreasList(filter).getData();
        //获取信贷范围
        if (CollUtil.isNotEmpty(controlAreasList)) {
            controlAreasList.forEach(item ->
                    kkberMap.put(item.getKkber(), item.getKkbtx())
            );
        }
        Map<String, String> kunnrAttrMap = loadDictDataMap(DictConstant.AR01_KUNNR_ATTR);
        if (StringUtils.isNotEmpty(bukrs)) {
            //默认取人民币
            List<MdmCustomerAvCredit> avCreditList = custBasicService.getCustAvCredit(
                    customer, bukrs, AcrcConstant.SAP_CURRENCY_RMB, SecurityConstants.INNER).getData();
            if (CollUtil.isEmpty(avCreditList)) {
                return list;
            }
            avCreditList.forEach(item -> {
                CustomerKkberDTO dto = new CustomerKkberDTO();
                dto.setKkber(item.getKkber());
                if (kkberMap.containsKey(item.getKkber())) {
                    dto.setKkberTxt(kkberMap.get(item.getKkber()));
                }
                String zqctrl = item.getZqctrl();
                dto.setAvCredit(zqctrl);
                if (kunnrAttrMap.containsKey(zqctrl)) {
                    dto.setAvCreditTxt(kunnrAttrMap.get(zqctrl));
                }
                list.add(dto);
            });
        }
        List<String> validKkberList = new ArrayList<>();
        MdmSapSalesLineFilter validKkberFilter = new MdmSapSalesLineFilter();
        validKkberFilter.setYline(bu);
        validKkberFilter.setKkbers(list.stream().map(CustomerKkberDTO::getKkber).distinct().toList());
        R<List<String>> listR = mdmDataService.validKkber(validKkberFilter);
        if (HttpStatus.SUCCESS == listR.getCode()) {
            List<String> data = listR.getData();
            if (CollUtil.isNotEmpty(data)) {
                validKkberList.addAll(listR.getData());
            }
        }
        if (CollUtil.isEmpty(validKkberList)) {
            list.clear();
            return list;
        }
        return list.stream().filter(item -> validKkberList.contains(item.getKkber())).toList();
    }

    @Override
    public Map<String, String> queryControlAreas(String bukrs) {
        Map<String, String> kkberMap = new HashMap<>();
        if (StringUtils.isEmpty(bukrs)) {
            return kkberMap;
        }
        MdmControlAreas filter = new MdmControlAreas();
        filter.setBukrs(bukrs);
        R<List<MdmControlAreas>> listR = mdmDataService.controlAreasList(filter);
        if (HttpStatus.SUCCESS == listR.getCode()) {
            List<MdmControlAreas> list = listR.getData();
            if (CollUtil.isNotEmpty(list)) {
                list.forEach(item ->
                        kkberMap.put(item.getKkber(), item.getKkbtx())
                );
            }
        }
        return kkberMap;
    }

    @Override
    public List<String> queryVendorBukrs() {
        List<String> list = new ArrayList<>();
        List<MdmVendorBukrs> vendorBukrsList = mdmDataService.vendorBukrsList().getData();
        if (CollUtil.isNotEmpty(vendorBukrsList)) {
            list = vendorBukrsList.stream().filter(item -> ObjectUtil.isNotEmpty(item.getJsdzsxrq())).map(MdmVendorBukrs::getKunnr).distinct().toList();
        }
        return list;
    }


    @Override
    public String queryOrgId(String bukrs, String vokrg) {
        R<String> result = mdmDataService.orgId(bukrs, vokrg);
        if (HttpStatus.SUCCESS == result.getCode()) {
            return result.getData();
        }
        return StacConstant.EMPTY_STR;
    }

    @Slave
    @Override
    public String getProcState(String businessId) {
        if (StringUtils.isEmpty(businessId)) {
            return ProcessConstants.Status.APPL.getState();
        }
        List<CommCcpHead> list = ccpHeadService.list(new LambdaQueryWrapper<CommCcpHead>()
                .eq(CommCcpHead::getBusinessId, businessId)
                .isNotNull(CommCcpHead::getFlowInstanceId)
                .select(CommCcpHead::getFlowInstanceId));
        if (CollUtil.isEmpty(list)) {
            //返回草稿
            return ProcessConstants.Status.APPL.getState();
        }
        return flowInstanceService.getProcState(businessId, SecurityConstants.INNER).getData();
    }

    @Override
    public String queryKdgrpTxt(String kdgrp) {
        String kdgrpTxt = "";
        if (StringUtils.isEmpty(kdgrp)) {
            return kdgrpTxt;
        }
        R<List<MdmSapBelongSystem>> listR = mdmDataService.belongSystemList();
        if (HttpStatus.SUCCESS == listR.getCode()) {
            List<MdmSapBelongSystem> kdgrpList = listR.getData();
            if (CollUtil.isNotEmpty(kdgrpList)) {
                List<MdmSapBelongSystem> list = kdgrpList.stream().filter(item -> kdgrp.equals(item.getKdgrp())).toList();
                if (CollUtil.isNotEmpty(list) && ObjectUtil.isNotEmpty(list.getFirst())) {
                    kdgrpTxt = list.getFirst().getKtext();
                }
            }
        }
        return kdgrpTxt;
    }

    @Slave
    @Override
    public Map<String, String> queryKdgrpMap() {
        Map<String, String> map = new HashMap<>();
        R<List<MdmSapBelongSystem>> listR = mdmDataService.belongSystemList();
        if (HttpStatus.SUCCESS == listR.getCode()) {
            List<MdmSapBelongSystem> kdgrpList = listR.getData();
            if (CollUtil.isNotEmpty(kdgrpList)) {
                map = kdgrpList.stream().collect(Collectors.toMap(MdmSapBelongSystem::getKdgrp, MdmSapBelongSystem::getKtext));
            }
        }
        return map;
    }

    @Override
    public String queryCustMgtAttrByBu(String vkorg, String bu, String kunnr) {
        R<MdmCustomerMgtAttr> remoteR = custBasicService.getCustMgtAttrByBu(vkorg, bu, kunnr, SecurityConstants.INNER);
        if (remoteR.getCode() == HttpStatus.SUCCESS && ObjectUtil.isNotNull(remoteR.getData())) {
            return remoteR.getData().getZkhxldm();
        }
        return StacConstant.EMPTY_STR;
    }

    @Override
    public List<MdmVendorBukrs> vendorBukrsList() {
        R<List<MdmVendorBukrs>> listR = mdmDataService.vendorBukrsList();
        if (HttpStatus.SUCCESS == listR.getCode()) {
            return listR.getData();
        }
        return new ArrayList<>();
    }

    @Override
    public List<MdmSapMaterialHead> getMdmSapMaterialHeadByList(List<String> matnrList) {
        R<List<MdmSapMaterialHead>> listR = sysCommonService.getMdmSapMaterialHeadByList(matnrList, SecurityConstants.INNER);
        if (R.SUCCESS == listR.getCode()) {
            return listR.getData();
        } else {
            throw new ServiceException("查询物料主数据失败！");
        }
    }

    @Override
    public Map<String, MdmSapMaterialHead> getSapMaterialByMatnrs(List<String> matnrList) {
        List<MdmSapMaterialHead> materialList = getMdmSapMaterialHeadByList(matnrList);
        return materialList.stream().collect(Collectors.toMap(
                MdmSapMaterialHead::getMatnr,
                dictData -> dictData,
                (existing, replacement) -> existing
        ));
    }

    @Override
    public List<MdmSapOrderChannel> getSapOrderChannelList() {
        R<List<MdmSapOrderChannel>> result = mdmDataService.SapOrderChannelList(SecurityConstants.INNER);
        if (R.SUCCESS == result.getCode()) {
            return result.getData();
        } else {
            throw new ServiceException("查询SAP订单渠道失败！");
        }
    }

    @Override
    public Map<String, String> getBukrsMap() {
        Map<String, String> bukrsMap = new HashMap<>();
        R<List<MdmSapBukrs>> getBukrsRet = remoteMdmBukrsService.getAllCompanies();
        if (R.SUCCESS == getBukrsRet.getCode() && CollUtil.isNotEmpty(getBukrsRet.getData())) {
            List<MdmSapBukrs> allBukrs = getBukrsRet.getData();
            allBukrs.forEach(bukrsItem -> {
                if (bukrsItem != null && StringUtils.isNotEmpty(bukrsItem.getBukrs())
                        && StringUtils.isNotEmpty(bukrsItem.getName1())) {
                    bukrsMap.put(bukrsItem.getBukrs(), bukrsItem.getName1());
                }
            });
        }
        return bukrsMap;
    }

    @Override
    public MdmCustomerBasic getCustBasic(String kunnr) {
        if (StringUtils.isNotEmpty(kunnr)) {
            R<MdmCustomerBasic> result = custBasicService.getCustBasic(kunnr);
            if (HttpStatus.SUCCESS == result.getCode()) {
                return result.getData();
            }
        }
        return null;
    }

    @Override
    public Map<String, String> getSysMap() {
        Map<String, String> kdgrpMap = new HashMap<>();
        R<List<MdmSapBelongSystem>> listR1 = mdmDataService.belongSystemList();
        if (HttpStatus.SUCCESS == listR1.getCode() && CollUtil.isNotEmpty(listR1.getData())) {
            List<MdmSapBelongSystem> kdgrpList = listR1.getData();
            kdgrpMap.putAll(kdgrpList.stream().collect(
                    Collectors.toMap(
                            MdmSapBelongSystem::getKdgrp,
                            MdmSapBelongSystem::getKtext,
                            (key1, key2) -> key1
                    )));
        }
        return kdgrpMap;
    }

    @Override
    public List<SysUser> getUserBySuggest(String suggestValue) {
        R<List<SysUser>> listR = userService.getUserBySuggest(suggestValue, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == listR.getCode()) {
            return listR.getData();
        }
        return new ArrayList<>();
    }

    @Slave
    @Override
    public List<String> getSettlementUnit(String matnr) {
        String trimmedMatnr = StringUtils.trimToNull(matnr);
        if (trimmedMatnr == null) {
            return Collections.emptyList();
        }

        List<String> wlList = List.of(trimmedMatnr);
        R<List<MdmSapMaterialUnit>> result = sysCommonService.getMdmSapMaterialUnitByList(wlList, SecurityConstants.INNER);

        if (HttpStatus.SUCCESS != result.getCode()) {
            // 可选：记录日志以便排查问题
            log.warn("Failed to fetch settlement unit for matnr: {}, code: {}", trimmedMatnr, result.getCode());
            return Collections.emptyList();
        }

        if (CollUtil.isEmpty(result.getData())) {
            return Collections.emptyList();
        }

        return result.getData().stream()
                .map(MdmSapMaterialUnit::getMeinh)
                .filter(StringUtils::isNotEmpty)
                .distinct()
                .toList();
    }

    /**
     * 根据公司代码获取成本中心信息
     *
     * @param companyCode 公司代码
     * @return: java.util.Map<java.lang.String, java.lang.String>
     * @author: zhanliangliang
     * @time: 2025/8/29 14:18
     */
    @Override
    public Map<String, String> getCostCenterByCompanyCode(String companyCode) {
        R<List<MdmSapCostCenter>> result = remoteMdmService.getCostCenterByCompanyCode(companyCode, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == result.getCode() && CollUtil.isNotEmpty(result.getData())) {
            return result.getData().stream()
                    .collect(Collectors.toMap(
                            MdmSapCostCenter::getCostCenter,
                            MdmSapCostCenter::getCostCenterTxt,
                            (key1, key2) -> key1
                    ));
        }
        return MapUtil.empty();
    }

    @Override
    public List<MdmCustomerSales> getCustomerSalesBatch(List<MdmCustomerSales> customerSalesList) {
        R<List<MdmCustomerSales>> result = custBasicService.getSalesBatch(customerSalesList, SecurityConstants.INNER);
        if (HttpStatus.SUCCESS == result.getCode()) {
            return result.getData();
        }
        return List.of();
    }

    @Override
    public String getCustomerSaleOfficeName(String saleOffice) {
        return remoteMdmService.getCustomerSaleOfficeName(saleOffice, SecurityConstants.INNER).getData();
    }

    @Override
    public MdmCustomerMgtAttr queryCustMgtAttr(String vkorg, String bu, String kunnr) {
        R<MdmCustomerMgtAttr> remoteR = custBasicService.getCustMgtAttrByBu(vkorg, bu, kunnr, SecurityConstants.INNER);
        if (remoteR.getCode() == HttpStatus.SUCCESS && ObjectUtil.isNotNull(remoteR.getData())) {
            return remoteR.getData();
        }
        return null;
    }

    @Override
    public List<CustomerDTO> getCustomerFreezeStatusInfo(String bukrs, String vkorg, String bu, String kunnr) {
        R<List<CustomerDTO>> customerFreezeStatusInfo = mdmDataService.getCustomerFreezeStatusInfo(bukrs, vkorg, bu, kunnr);
        if (customerFreezeStatusInfo.getCode() == HttpStatus.SUCCESS && ObjectUtil.isNotNull(customerFreezeStatusInfo.getData())) {
            return customerFreezeStatusInfo.getData();
        }
        return new ArrayList<>();
    }
}
