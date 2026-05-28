package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmCustomerCompany;

import java.util.List;

/**
* @author zhanliangliang
* @description 针对表【mdm_customer_company(客户公司代码层主数据)】的数据库操作Service
* @createDate 2024-01-15 13:09:26
*/
public interface IMdmCustomerCompanyService extends IService<MdmCustomerCompany> {

    /**
     * 批量新增or更新客户公司代码视图信息

     * @param mdmCustomerCompanies 客户公司代码视图信息
     * @return: int
     * @author: zhanliangliang
     * @time: 2024/1/16 17:39
     */
    int saveOrUpdate(List<MdmCustomerCompany> mdmCustomerCompanies);

    /**
     * @Description 根据公司代码，客户代码批量查询客户公司代码信息
     * @param input 查询条件：公司代码，客户代码
     * @return java.util.List<com.ruoyi.system.api.domain.MdmCustomerCompany>
     * @Author xinpu
     * @Date 2024-10-16 12:19
     */
    List<MdmCustomerCompany> batchQueryCustBukrs(List<MdmCustomerCompany> input);

    /**
     * 根据客户编码查询公司信息
     * @param kunnr 客户编码
     * @return 公司信息列表
     */
    List<MdmCustomerCompany> selectCompanyByKunnr(String kunnr);
}
