package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmCustomerBank;
import com.ruoyi.system.mapper.MdmCustomerBankMapper;
import com.ruoyi.system.service.IMdmCustomerBankService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author zhanliangliang
* @description 针对表【mdm_customer_bank(客户银行视图)】的数据库操作Service实现
* @createDate 2024-01-15 13:09:26
*/
@Service
public class MdmCustomerBankServiceImpl extends ServiceImpl<MdmCustomerBankMapper, MdmCustomerBank>
    implements IMdmCustomerBankService {

    private final MdmCustomerBankMapper customerBankMapper;

    public MdmCustomerBankServiceImpl(MdmCustomerBankMapper customerBankMapper) {
        this.customerBankMapper = customerBankMapper;
    }

    @Override
    public int saveOrUpdate(List<MdmCustomerBank> customerBanks) {
        return customerBankMapper.saveOrUpdate(customerBanks);
    }

    @Slave
    @Override
    public List<MdmCustomerBank> selectBankByKunnr(String kunnr) {
        LambdaQueryWrapper<MdmCustomerBank> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MdmCustomerBank::getKunnr, kunnr);
        return customerBankMapper.selectList(wrapper);
    }
}




