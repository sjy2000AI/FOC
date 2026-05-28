package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmCustomerRelationship;

import java.util.List;

/**
* @author zhanliangliang
* @description 针对表【mdm_customer_relationship(客户主子关系)】的数据库操作Service
* @createDate 2024-01-30 10:00:19
*/
public interface IMdmCustomerRelationshipService extends IService<MdmCustomerRelationship> {

    /**
     * 保存or更新客户主子关系

     * @param customerRelationships 客户主子关系信息
     * @return: int
     * @author: zhanliangliang
     * @time: 2024/1/30 10:24
     */
    int saveOrUpdate(List<MdmCustomerRelationship> customerRelationships);

    /**
     * 根据一级客户编码查询主子关系
     * @param zykunnr 一级客户编码
     * @return 主子关系列表
     */
    List<MdmCustomerRelationship> selectRelationshipByZykunnr(String zykunnr);
}
