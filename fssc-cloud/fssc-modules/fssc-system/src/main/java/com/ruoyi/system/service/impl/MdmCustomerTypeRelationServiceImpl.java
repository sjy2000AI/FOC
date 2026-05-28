package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.system.domain.MdmCustomerTypeRelation;
import com.ruoyi.system.mapper.MdmCustomerTypeRelationMapper;
import com.ruoyi.system.service.IMdmCustomerTypeRelationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_customer_type_relation(客户组3与客户大小类关系)】的数据库操作Service实现
 * @createDate 2024-05-09 15:14:48
 */
@Service
public class MdmCustomerTypeRelationServiceImpl extends ServiceImpl<MdmCustomerTypeRelationMapper, MdmCustomerTypeRelation>
        implements IMdmCustomerTypeRelationService {

    private final MdmCustomerTypeRelationMapper customerTypeRelationMapper;

    @Autowired
    public MdmCustomerTypeRelationServiceImpl(MdmCustomerTypeRelationMapper customerTypeRelationMapper) {
        this.customerTypeRelationMapper = customerTypeRelationMapper;
    }

    @Override
    public int saveOrUpdate(List<MdmCustomerTypeRelation> list) {
        return customerTypeRelationMapper.saveOrUpdate(list);
    }
}




