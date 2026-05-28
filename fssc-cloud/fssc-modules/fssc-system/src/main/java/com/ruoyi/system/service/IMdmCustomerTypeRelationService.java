package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.domain.MdmCustomerTypeRelation;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_customer_type_relation(客户组3与客户大小类关系)】的数据库操作Service
 * @createDate 2024-05-09 15:14:48
 */
public interface IMdmCustomerTypeRelationService extends IService<MdmCustomerTypeRelation> {

    /**
     * 批量更新or保存
     *
     * @param list
     * @return: int
     * @author: zhanliangliang
     * @time: 2024/5/10 11:15
     */
    int saveOrUpdate(List<MdmCustomerTypeRelation> list);

}
