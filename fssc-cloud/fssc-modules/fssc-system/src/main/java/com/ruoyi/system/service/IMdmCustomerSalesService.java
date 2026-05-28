package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmCustomerSales;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_customer_sales(客户销售组织视图)】的数据库操作Service
 * @createDate 2024-01-15 16:12:25
 */
public interface IMdmCustomerSalesService extends IService<MdmCustomerSales> {

    /**
     * 批量插入or更新客户销售视图数据
     *
     * @param customerSalesList 户销售视图数据
     * @return: int
     * @author: zhanliangliang
     * @time: 2024/1/18 13:27
     */
    int saveOrUpdate(List<MdmCustomerSales> customerSalesList);

    /**
     * 根据客户编码查询销售信息
     *
     * @param kunnr 客户编码
     * @return 销售信息列表
     */
    List<MdmCustomerSales> selectSalesByKunnr(String kunnr);

    /**
     * 根据客户编码批量查询销售信息
     *
     * @param salesList 销售信息列表
     * @return 销售信息列表
     */
    List<MdmCustomerSales> getSalesBatch(List<MdmCustomerSales> salesList);
}
