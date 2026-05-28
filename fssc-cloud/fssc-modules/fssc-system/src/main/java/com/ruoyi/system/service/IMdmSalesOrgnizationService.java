package com.ruoyi.system.service;

import com.ruoyi.system.api.domain.MdmSalesOrgnization;

import java.util.List;

/**
* @author guofeng5
* @description 针对表【mdm_sales_orgnization(SAP销售组织主数据)】的数据库操作Service
* @createDate 2024-01-15 11:14:42
*/
public interface IMdmSalesOrgnizationService {

    /**
     * 获取所有销售组织与公司代码映射关系
     * @return: 返回主数据信息
     */
    List<MdmSalesOrgnization> listAll();

    /**
     * 按公司代码获取销售组织
     * @param: bukrs
     * @return: 返回主数据信息
     */
    List<MdmSalesOrgnization> listByBukrs(String bukrs);

}
