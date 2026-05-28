package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.*;
import com.ruoyi.system.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.service.impl
 * @className: MdmDataServiceImpl
 * @description: 用于封装需要关联查询主数据的服务
 * @author: guofeng5
 * @createAt: 2024-03-27 16:53
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-27 16:53
 * @comments: 用于封装需要关联查询主数据的服务
 * @version: V1.0
 */
@Service
public class MdmDataServiceImpl implements IMdmDataService {
    private final IMdmCustomerSalesService salesService;
    private final IMdmSapSalesLineService salesLineService;
    private final IMdmSalesOrgnizationService vkorgService;
    private final IMdmControlAreasService controlAreasService;
    private final IMdmCustomerInfoService customerInfoService;
    private final IMdmCustomerAreaService customerAreaService;

    @Autowired
    public MdmDataServiceImpl(IMdmCustomerSalesService salesService,
                              IMdmSapSalesLineService salesLineService,
                              IMdmSalesOrgnizationService vkorgService,
                              IMdmControlAreasService controlAreasService,
                              IMdmCustomerAreaService customerAreaService,
                              IMdmCustomerInfoService customerInfoService) {
        this.salesService = salesService;
        this.salesLineService = salesLineService;
        this.vkorgService = vkorgService;
        this.controlAreasService = controlAreasService;
        this.customerAreaService = customerAreaService;
        this.customerInfoService = customerInfoService;
    }

    @Slave
    @Override
    public List<CustomerDTO> queryCustomerInfo(String bukrs, String vkorg, String bu) {
        List<CustomerDTO> list = new ArrayList<>();
        if (StringUtils.isEmpty(bukrs)) {
            bukrs = queryBukrs(vkorg);
        }
        List<String> spartList = querySpart(bukrs, bu);
        if(CollUtil.isEmpty(spartList)){
            return list;
        }
        List<CustomerDTO> customerDTOS = customerInfoService.queryCustomerInfo(bukrs, vkorg, spartList);
        if(CollUtil.isEmpty(customerDTOS)){
            return list;
        }
        Map<String, CustomerDTO> customerMap = new HashMap<>();
        String format = "%s-%s";//销售组织+事业部拼key
        //如销售组织，事业部，客户，包含多条数据，
        //1、包含有系统和无系统的客户，取有系统的客户
        //2、包含多条有系统的客户，则取第一条有系统的客户
        customerDTOS.forEach(item->{
            String kunnrKey = String.format(format, item.getVkorg(), item.getCustomer());
            if(customerMap.containsKey(kunnrKey)){
                CustomerDTO customerDTO = customerMap.get(kunnrKey);
                if(StringUtils.isEmpty(customerDTO.getSysCode()) && StringUtils.isNotEmpty(item.getSysCode())){
                    customerMap.put(kunnrKey, item);
                }
            } else {
                customerMap.put(kunnrKey, item);
            }
        });
        return customerMap.values().stream().toList();
    }

    @Slave
    @Override
    public List<CustomerDTO> queryCustomerList(String vkorg, String bu) {
        List<CustomerDTO> list = new ArrayList<>();
        String bukrs = queryBukrs(vkorg);

        List<String> spartList = querySpart(bukrs, bu);

        List<CustomerDTO> customerDTOS = customerInfoService.queryCustomerInfo(bukrs, vkorg, spartList);
        if(CollUtil.isEmpty(customerDTOS)){
            return list;
        }
        Map<String, CustomerDTO> customerMap = new HashMap<>();
        String format = "%s-%s";//销售组织+事业部拼key
        //如销售组织，事业部，客户，包含多条数据，
        //1、包含有系统和无系统的客户，取有系统的客户
        //2、包含多条有系统的客户，则取第一条有系统的客户
        customerDTOS.forEach(item->{
            String kunnrKey = String.format(format, item.getVkorg(), item.getCustomer());
            if(customerMap.containsKey(kunnrKey)){
                CustomerDTO customerDTO = customerMap.get(kunnrKey);
                if(StringUtils.isEmpty(customerDTO.getSysCode()) && StringUtils.isNotEmpty(item.getSysCode())){
                    customerMap.put(kunnrKey, item);
                }
            } else {
                customerMap.put(kunnrKey, item);
            }
        });
        return customerMap.values().stream().toList();
    }

    @Slave
    @Override
    public List<CustomerDTO> queryAllSalesStatusCustomerInfo(String bukrs, String vkorg, String bu) {
        List<CustomerDTO> list = new ArrayList<>();
        if (StringUtils.isEmpty(bukrs)) {
            bukrs = queryBukrs(vkorg);
        }
        List<String> spartList = querySpart(bukrs, bu);
        if(CollUtil.isEmpty(spartList)){
            return list;
        }
        List<CustomerDTO> customerDTOS = customerInfoService.queryAllSalesStatusCustomerInfo(bukrs, vkorg, spartList);
        if(CollUtil.isEmpty(customerDTOS)){
            return list;
        }
        Map<String, CustomerDTO> customerMap = new HashMap<>();
        Map<String, List<CustomerDTO>> groupMap = new HashMap<>();
        String format = "%s-%s";//销售组织+事业部拼key
        //如销售组织，事业部，客户，包含多条数据，
        //1、包含有系统和无系统的客户，取有系统的客户
        //2、包含多条有系统的客户，则取第一条有系统的客户
        customerDTOS.forEach(item->{
            String kunnrKey = String.format(format, item.getVkorg(), item.getCustomer());
            if(customerMap.containsKey(kunnrKey)){
                CustomerDTO customerDTO = customerMap.get(kunnrKey);
                if(StringUtils.isEmpty(customerDTO.getSysCode()) && StringUtils.isNotEmpty(item.getSysCode())){
                    customerMap.put(kunnrKey, item);
                }
            } else {
                customerMap.put(kunnrKey, item);
            }
            // 同步构建分组Map，避免二次遍历
            groupMap.computeIfAbsent(kunnrKey, k -> new ArrayList<>()).add(item);
        });
        customerMap.forEach((kunnrKey, dto) -> {
            List<CustomerDTO> group = groupMap.get(kunnrKey);
            if (CollUtil.isNotEmpty(group)) {
                // aufsd：分组内所有记录的 aufsd 都为 01 或 02，则赋值 01，否则 null
                boolean allAufsd = group.stream().allMatch(d ->
                        "01".equals(d.getAufsd()) || "02".equals(d.getAufsd()));
                dto.setAufsd(allAufsd ? "01" : null);
                // companySperr：分组内所有记录都为 1，则赋值 1，否则 0
                boolean allCompanySperr = group.stream().allMatch(d ->
                        Integer.valueOf(1).equals(d.getCompanySperr()));
                dto.setCompanySperr(allCompanySperr ? 1 : 0);
                // basicSperr：分组内所有记录都为 1，则赋值 1，否则 0
                boolean allBasicSperr = group.stream().allMatch(d ->
                        Integer.valueOf(1).equals(d.getBasicSperr()));
                dto.setBasicSperr(allBasicSperr ? 1 : 0);
            }
        });
        return customerMap.values().stream().toList();
    }

    @Override
    @Slave
    public List<MdmCustomerSales> getCustSales(String bukrs, String vkorg, String bu, String kunnr) {
        // 获取产品组清单
        List<String> spartList = querySpart(bukrs, bu);
        if (CollUtil.isEmpty(spartList)) {
            return new ArrayList<>();
        }
        return Optional
                .ofNullable(salesService.list(new LambdaQueryWrapper<MdmCustomerSales>()
                        .eq(StringUtils.isNotEmpty(kunnr), MdmCustomerSales::getKunnr, kunnr)
                        .eq(StringUtils.isNotEmpty(vkorg), MdmCustomerSales::getVkorg, vkorg)
                        .in(CollUtil.isNotEmpty(spartList), MdmCustomerSales::getSpart, spartList)))
                .orElse(new ArrayList<>());
    }

    @Slave
    @Override
    public List<MdmCustomerArea> custAreaList(String bukrs, String vkorg, String kunnr) {
        // 获取产品组清单
        if(StringUtils.isEmpty(bukrs) && StringUtils.isEmpty(vkorg)){
            return Collections.emptyList();
        }
        if (StringUtils.isEmpty(bukrs)) {
            bukrs = queryBukrs(vkorg);
        }
        return Optional
                .ofNullable(customerAreaService.list(new LambdaQueryWrapper<MdmCustomerArea>()
                        .eq(StringUtils.isNotEmpty(bukrs), MdmCustomerArea::getBukrs, bukrs)
                        .eq(StringUtils.isNotEmpty(kunnr), MdmCustomerArea::getKunnr, kunnr)))
                .orElse(new ArrayList<>());
    }

    @Override
    @Slave
    public List<CustomerDTO> getCustomerFreezeStatusInfo(String bukrs, String vkorg, String bu, String kunnr) {
        List<CustomerDTO> list = new ArrayList<>();
        if (StringUtils.isEmpty(bukrs)) {
            bukrs = queryBukrs(vkorg);
        }
        List<String> spartList = querySpart(bukrs, bu);
        if(CollUtil.isEmpty(spartList)){
            return list;
        }
        return customerInfoService.getCustomerFreezeStatusInfo(bukrs, vkorg, spartList, kunnr);
    }

    /**
     * 按销售组织获取公司代码
     * @param: vkorg
     * @return:
     */
    private String queryBukrs(String vkorg) {
        String bukrs = "";
        List<MdmSalesOrgnization> vkorgList = vkorgService.listAll();
        if (CollUtil.isNotEmpty(vkorgList)) {
            List<MdmSalesOrgnization> list = vkorgList.stream().filter(item -> vkorg.equals(item.getVkorg())).toList();
            if (CollUtil.isNotEmpty(list) && ObjectUtil.isNotEmpty(list.getFirst())) {
                bukrs = list.getFirst().getBukrs();
            }
        }
        return bukrs;
    }

    /**
     * 按销售业务线获取产品组
     * @param: bu
     * @return:
     */
    @Slave
    private List<String> querySpart(String bukrs, String bu) {
        List<String> spartList = new ArrayList<>();
        if (StringUtils.isEmpty(bu)) {
            return spartList;
        }
        List<String> kkberList = new ArrayList<>();
        //按公司代码获取公司下的信贷范围
        List<MdmControlAreas> areasList = controlAreasService.list(new LambdaQueryWrapper<MdmControlAreas>()
                .eq(MdmControlAreas::getBukrs, bukrs).select(MdmControlAreas::getKkber));
        if (CollUtil.isNotEmpty(areasList)) {
            kkberList.addAll(areasList.stream().map(MdmControlAreas::getKkber).distinct().toList());
        }
        QueryWrapper<MdmSapSalesLine> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("distinct spart")
                .lambda().eq(MdmSapSalesLine::getYline, bu)
                .in(MdmSapSalesLine::getKkber, kkberList);

        List<MdmSapSalesLine> list = salesLineService.list(queryWrapper);
        if(CollUtil.isNotEmpty(list)){
            list.forEach(item->spartList.add(item.getSpart()));
        }
        return spartList;
    }
}
