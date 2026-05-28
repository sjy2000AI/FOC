package com.ruoyi.system.service;

import com.ruoyi.system.api.domain.CustomerDTO;

import java.util.List;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.service
 * @description: 封装按公司代码，销售组织，事业部加载客户接口
 * @author: guofeng5
 * @createAt: 2024-04-26 16:28
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-04-26 16:28
 * @comments: 封装按公司代码，销售组织，事业部加载客户接口
 * @version: V1.0
 */
public interface IMdmCustomerInfoService {
    List<CustomerDTO> queryCustomerInfo(String bukrs, String vkorg, List<String> spartList);

    List<CustomerDTO> queryAllSalesStatusCustomerInfo(String bukrs, String vkorg, List<String> spartList);

    List<CustomerDTO> getCustomerFreezeStatusInfo(String bukrs, String vkorg, List<String> spartList, String kunnr);
}
