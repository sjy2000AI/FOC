package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmCustomerPartner;
import com.ruoyi.system.mapper.MdmCustomerPartnerMapper;
import com.ruoyi.system.service.IMdmCustomerPartnerService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author zhanliangliang
* @description 针对表【mdm_customer_partner(客户合作伙伴视图)】的数据库操作Service实现
* @createDate 2024-01-15 13:09:26
*/
@Service
public class MdmCustomerPartnerServiceImpl extends ServiceImpl<MdmCustomerPartnerMapper, MdmCustomerPartner>
    implements IMdmCustomerPartnerService {

    private final MdmCustomerPartnerMapper customerPartnerMapper;

    public MdmCustomerPartnerServiceImpl(MdmCustomerPartnerMapper customerPartnerMapper) {
        this.customerPartnerMapper = customerPartnerMapper;
    }

    @Override
    public int saveOrUpdate(List<MdmCustomerPartner> customerPartners) {
        return customerPartnerMapper.saveOrUpdate(customerPartners);
    }

    @Slave
    @Override
    public List<MdmCustomerPartner> selectPartnerByKunnr(String kunnr) {
        LambdaQueryWrapper<MdmCustomerPartner> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MdmCustomerPartner::getKunnr, kunnr);
        return customerPartnerMapper.selectList(wrapper);
    }
}




