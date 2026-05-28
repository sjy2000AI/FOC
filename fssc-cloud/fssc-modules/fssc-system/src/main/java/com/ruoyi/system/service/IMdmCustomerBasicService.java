package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmCustomerBasic;
import com.ruoyi.system.domain.MasterData;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_customer_basic(客户主数据基本信息)】的数据库操作Service
 * @createDate 2024-01-15 13:09:26
 */
public interface IMdmCustomerBasicService extends IService<MdmCustomerBasic> {

    /**
     * 批量新增或者更新
     *
     * @param customerBasicList 客户信息集合
     * @return: int
     * @author: zhanliangliang
     * @time: 2024/1/15 16:26
     */
    int saveOrUpdate(List<MdmCustomerBasic> customerBasicList);

    /**
     * 按客户号获取客户信息
     *
     * @param kunnr
     * @return
     */
    MdmCustomerBasic getCustBasic(String kunnr);

    List<MdmCustomerBasic> getCustBasicByTaxNo(List<String> stcegList);
    /**
     * @return java.util.List<java.util.Map < java.lang.String, java.lang.String>>
     * @Description 查询所有客户集团
     * @Author xinpu
     * @Date 2024-08-01 18:33
     */
    List<String> getAllGroup();

    /**
     * @param filter 模糊查询条件
     * @return java.util.List<com.ruoyi.system.api.domain.MdmCustomerBasic>
     * @Description 根据模糊查询条件查询客户编码和客户名称
     * @Author xinpu
     * @Date 2024-08-01 15:14
     */
    List<MasterData> searchNonRelatedPartiesCustomer(@NotBlank String filter);

    /**
     * 根据模糊查询条件查询客户编码和客户名称
     *
     * @param filter 模糊查询条件(客户代码or客户名称)
     * @return java.util.List<MdmCustomerBasic>
     * @author zhanliangliang
     * @date 2025-6-30 20:13:56
     */
    List<MdmCustomerBasic> getCustomer(String filter);

    /**
     * 根据客户编码查询客户基本信息
     *
     * @param kunnr 客户编码
     * @return 客户基本信息列表
     */
    List<MdmCustomerBasic> selectByKunnr(String kunnr);
}
