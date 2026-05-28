package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.ListUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmCustomerCompany;
import com.ruoyi.system.mapper.MdmCustomerCompanyMapper;
import com.ruoyi.system.service.IMdmCustomerCompanyService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_customer_company(客户公司代码层主数据)】的数据库操作Service实现
 * @createDate 2024-01-15 13:09:26
 */
@Service
public class MdmCustomerCompanyServiceImpl extends ServiceImpl<MdmCustomerCompanyMapper, MdmCustomerCompany>
        implements IMdmCustomerCompanyService {

    private final MdmCustomerCompanyMapper customerCompanyMapper;

    public MdmCustomerCompanyServiceImpl(MdmCustomerCompanyMapper customerCompanyMapper) {
        this.customerCompanyMapper = customerCompanyMapper;
    }

    @Override
    public int saveOrUpdate(List<MdmCustomerCompany> mdmCustomerCompanies) {
        return customerCompanyMapper.saveOrUpdate(mdmCustomerCompanies);
    }

    @Override
    public List<MdmCustomerCompany> batchQueryCustBukrs(List<MdmCustomerCompany> input) {
        List<MdmCustomerCompany> output = new ArrayList<>();
        ListUtil.partition(input, 500).forEach(sublist -> output.addAll(customerCompanyMapper.batchQueryCustBukrs(sublist)));
        return output;
    }

    @Slave
    @Override
    public List<MdmCustomerCompany> selectCompanyByKunnr(String kunnr) {
        LambdaQueryWrapper<MdmCustomerCompany> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MdmCustomerCompany::getKunnr, kunnr);
        return customerCompanyMapper.selectList(wrapper);
    }
}




