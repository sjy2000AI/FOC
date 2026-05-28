package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmCustomerRelationship;
import com.ruoyi.system.mapper.MdmCustomerRelationshipMapper;
import com.ruoyi.system.service.IMdmCustomerRelationshipService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author zhanliangliang
* @description 针对表【mdm_customer_relationship(客户主子关系)】的数据库操作Service实现
* @createDate 2024-01-30 10:00:19
*/
@Service
public class MdmCustomerRelationshipServiceImpl extends ServiceImpl<MdmCustomerRelationshipMapper, MdmCustomerRelationship>
    implements IMdmCustomerRelationshipService {

    final
    MdmCustomerRelationshipMapper customerRelationshipMapper;

    public MdmCustomerRelationshipServiceImpl(MdmCustomerRelationshipMapper customerRelationshipMapper) {
        this.customerRelationshipMapper = customerRelationshipMapper;
    }

    @Override
    public int saveOrUpdate(List<MdmCustomerRelationship> customerRelationships) {
        return customerRelationshipMapper.saveOrUpdate(customerRelationships);
    }

    @Slave
    @Override
    public List<MdmCustomerRelationship> selectRelationshipByZykunnr(String zykunnr) {
        LambdaQueryWrapper<MdmCustomerRelationship> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MdmCustomerRelationship::getZykunnr, zykunnr);
        return customerRelationshipMapper.selectList(wrapper);
    }
}




