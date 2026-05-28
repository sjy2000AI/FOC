package com.ruoyi.system.service;

import com.ruoyi.system.api.domain.CustomerDTO;
import com.ruoyi.system.api.domain.MdmCustomerArea;
import com.ruoyi.system.api.domain.MdmCustomerSales;

import java.util.List;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.service
 * @interfaceName: IMdmDataService
 * @description: 用于封装需要关联查询主数据的服务
 * @author: guofeng5
 * @createAt: 2024-03-27 16:49
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-27 16:49
 * @comments: 用于封装需要关联查询主数据的服务
 * @version: V1.0
 */
public interface IMdmDataService {
    /**
     * 按公司代码、销售组织、事业部，加载客户主数据，只加载未冻结的客户信息
     * @param bukrs
     * @param vkorg
     * @param bu
     * @return
     */
    List<CustomerDTO> queryCustomerInfo(String bukrs, String vkorg, String bu);

    /**
     * @MethodName: queryCustomerList
     * @Description: 按销售组织、事业部，加载客户主数据，只加载未冻结的客户信息
     * @Author: yangmingrui
     * @Date: 2026/3/23 11:13
     * @param: vkorg
     * @param: bu
     * @return: java.util.List<com.ruoyi.system.api.domain.CustomerDTO>
     *
     */
    List<CustomerDTO> queryCustomerList(String vkorg, String bu);

    /**
     * 按公司代码、销售组织、事业部，加载客户主数据，只加载非销售组织视图的未冻结的客户信息
     * @param bukrs 公司编码
     * @param vkorg 销售组织编码
     * @param bu 事业部
     * @return
     */
    List<CustomerDTO> queryAllSalesStatusCustomerInfo(String bukrs, String vkorg, String bu);




    /**
     * @Description 根据公司编码，销售组织，事业部，加载客户销售信息
     * @param bukrs 公司编码
     * @param vkorg 销售组织编码
     * @param bu 事业部
     * @param kunnr 客户编码
     * @return java.util.List<com.ruoyi.system.api.domain.MdmCustomerSales>
     * @Author xinpu
     * @Date 2024-04-11 19:07
     */
    List<MdmCustomerSales> getCustSales(String bukrs, String vkorg, String bu, String kunnr);

    /**
     * @MethodName: custSalesList
     * @Description: 根据公司编码，销售组织，加载客户销售信息
     * @Author: yangmingrui
     * @Date: 2026/3/23 13:24
     * @param: bukrs
     * @param: vkorg
     * @param: kunnr
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmCustomerSales>
     *
     */
    List<MdmCustomerArea> custAreaList(String bukrs, String vkorg, String kunnr);

    /**
     * @Description 根据公司代码、销售组织、事业部，客户编码，查询客户冻结信息
     * @param bukrs 公司代码
     * @param vkorg 销售组织
     * @param bu 事业部
     * @param kunnr 客户编码
     * @return java.util.List<com.ruoyi.system.api.domain.CustomerDTO>
     */
    List<CustomerDTO> getCustomerFreezeStatusInfo(String bukrs, String vkorg, String bu, String kunnr);
}
