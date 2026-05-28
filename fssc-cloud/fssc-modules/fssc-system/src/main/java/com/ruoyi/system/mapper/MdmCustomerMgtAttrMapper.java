package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmCustomerMgtAttr;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_customer_mgt_attr(客户管理属性)】的数据库操作Mapper
 * @createDate 2024-05-08 20:27:36
 * @Entity com.ruoyi.system.domain.MdmCustomerMgtAttr
 */
public interface MdmCustomerMgtAttrMapper extends BaseMapper<MdmCustomerMgtAttr> {

    int saveOrUpdate(List<MdmCustomerMgtAttr> managementAttributes);

    /**
     * @Description 根据销售组织，事业部和客户编码查询客户管理属性
     * @param vkorg 销售组织编码
     * @param bu 事业部
     * @param kunnr 客户编码
     * @return com.ruoyi.system.api.domain.MdmCustomerMgtAttr
     * @Author xinpu
     * @Date 2024-05-17 9:24
     */
    MdmCustomerMgtAttr getCustomerMgtAttrByBu(@Param("vkorg") String vkorg, @Param("bu") String bu, @Param("kunnr") String kunnr);
}




