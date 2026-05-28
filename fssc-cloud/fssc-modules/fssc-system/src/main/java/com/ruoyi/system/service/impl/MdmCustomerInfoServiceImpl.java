package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import org.apache.commons.lang3.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.system.api.domain.CustomerDTO;
import com.ruoyi.system.mapper.MdmCustomerInfoMapper;
import com.ruoyi.system.service.IMdmCustomerInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.service.impl
 * @className: MdmCustomerInfoServiceImpl
 * @description: 封装按公司代码，销售组织，事业部加载客户接口
 * @author: guofeng5
 * @createAt: 2024-04-26 16:29
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-04-26 16:29
 * @comments: 封装按公司代码，销售组织，事业部加载客户接口
 * @version: V1.0
 */
@Service
public class MdmCustomerInfoServiceImpl implements IMdmCustomerInfoService {

    private final MdmCustomerInfoMapper customerInfoMapper;

    @Autowired
    public MdmCustomerInfoServiceImpl(MdmCustomerInfoMapper customerInfoMapper) {
        this.customerInfoMapper = customerInfoMapper;
    }

    @Override
    public List<CustomerDTO> queryCustomerInfo(String bukrs, String vkorg, List<String> spartList) {
        return customerInfoMapper.selectCustomerInfo(bukrs, vkorg, spartList);
    }

    @Override
    public List<CustomerDTO> queryAllSalesStatusCustomerInfo(String bukrs, String vkorg, List<String> spartList) {
        return customerInfoMapper.selectAllSalesStatusCustomerInfo(bukrs, vkorg, spartList);
    }

    @Override
    public List<CustomerDTO> getCustomerFreezeStatusInfo(String bukrs, String vkorg, List<String> spartList, String kunnr) {
        if (StringUtils.isBlank(bukrs)) {
            throw new ServiceException("公司代码不能为空");
        }
        if (StringUtils.isBlank(vkorg)) {
            throw new ServiceException("销售组织不能为空");
        }
        if (CollUtil.isEmpty(spartList)) {
            throw new ServiceException("产品组列表不能为空");
        }
        if (StringUtils.isBlank(kunnr)) {
            throw new ServiceException("客户编码不能为空");
        }
        // spartList 条目数量在：200安全范围内，直接查询
        if (spartList.size() <= 500) {
            return customerInfoMapper.getCustomerFreezeStatusInfo(bukrs, vkorg, spartList, kunnr);
        }
        // spartList 过大时，分批查询并合并结果，防止单次 IN 子句过长影响性能
        List<CustomerDTO> result = new ArrayList<>();
        List<List<String>> partitions = CollUtil.split(spartList, 500);
        for (List<String> batch : partitions) {
            List<CustomerDTO> batchResult = customerInfoMapper.getCustomerFreezeStatusInfo(bukrs, vkorg, batch, kunnr);
            if (CollUtil.isNotEmpty(batchResult)) {
                result.addAll(batchResult);
            }
        }
        return result;
    }
}