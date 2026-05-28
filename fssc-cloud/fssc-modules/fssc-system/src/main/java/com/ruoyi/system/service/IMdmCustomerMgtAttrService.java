package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmCustomerMgtAttr;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_customer_mgt_attr(客户管理属性)】的数据库操作Service
 * @createDate 2024-05-08 20:27:36
 */
public interface IMdmCustomerMgtAttrService extends IService<MdmCustomerMgtAttr> {
    /**
     * @Description 根据销售组织，事业部和客户编码查询客户管理属性
     * @param vkorg 销售组织编码
     * @param bu 事业部
     * @param kunnr 客户编码
     * @return com.ruoyi.system.api.domain.MdmCustomerMgtAttr
     * @Author xinpu
     * @Date 2024-05-17 9:12
     */
    MdmCustomerMgtAttr getCustomerMgtAttrByBu(String vkorg, String bu, String kunnr);

    /**
     * 根据客户编码查询管理属性
     * @param kunnr 客户编码
     * @return 管理属性列表
     */
    List<MdmCustomerMgtAttr> selectMgtAttrByKunnr(String kunnr);
}
