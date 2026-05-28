package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.domain.MdmCustomerTypeRelation;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_customer_type_relation(客户组3与客户大小类关系)】的数据库操作Mapper
 * @createDate 2024-05-09 15:14:48
 * @Entity com.ruoyi.system.domain.MdmCustomerTypeRelation
 */
public interface MdmCustomerTypeRelationMapper extends BaseMapper<MdmCustomerTypeRelation> {

    int saveOrUpdate(List<MdmCustomerTypeRelation> list);
}




