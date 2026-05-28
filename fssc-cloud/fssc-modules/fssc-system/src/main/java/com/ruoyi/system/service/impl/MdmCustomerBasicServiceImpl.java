package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmCustomerBasic;
import com.ruoyi.system.domain.MasterData;
import com.ruoyi.system.mapper.MdmCustomerBasicMapper;
import com.ruoyi.system.service.IMdmCustomerBasicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_customer_basic(客户主数据基本信息)】的数据库操作Service实现
 * @createDate 2024-01-15 13:09:26
 */
@Service
public class MdmCustomerBasicServiceImpl extends ServiceImpl<MdmCustomerBasicMapper, MdmCustomerBasic>
        implements IMdmCustomerBasicService {

    @Autowired
    private MdmCustomerBasicMapper customerBasicMapper;

    @Override
    public int saveOrUpdate(List<MdmCustomerBasic> customerBasicList) {
        return customerBasicMapper.saveOrUpdate(customerBasicList);
    }

    @Slave
    @Override
    public MdmCustomerBasic getCustBasic(String kunnr) {
        List<MdmCustomerBasic> list = customerBasicMapper.selectList(new LambdaQueryWrapper<MdmCustomerBasic>().eq(MdmCustomerBasic::getKunnr, kunnr));
        if (CollUtil.isNotEmpty(list)) {
            return list.getFirst();
        }
        return null;
    }

    @Override
    public List<MdmCustomerBasic> getCustBasicByTaxNo(List<String> stcegList) {
        if (CollUtil.isEmpty(stcegList)) {
            return new ArrayList<>();
        }
        return customerBasicMapper.selectList(new LambdaQueryWrapper<MdmCustomerBasic>().in(MdmCustomerBasic::getStceg, stcegList));
    }

    @Slave
    @Override
    public List<String> getAllGroup() {
        return customerBasicMapper.getAllGroup();
    }

    @Slave
    @Override
    public List<MasterData> searchNonRelatedPartiesCustomer(String filter) {
        List<MasterData> output = new ArrayList<>();
        if (StringUtils.isNotEmpty(filter)) {
            // 根据输入的过滤条件模糊查询非关联方客户信息
            List<MdmCustomerBasic> nonRelatedPartyCustomers = customerBasicMapper.getNonRelatedPartyCustomers(filter);
            if (CollUtil.isNotEmpty(nonRelatedPartyCustomers)) {
                nonRelatedPartyCustomers.forEach(item -> output.add(new MasterData(item.getKunnr(), item.getName())));
            }
        }
        return output;
    }

    @Slave
    @Override
    public List<MdmCustomerBasic> getCustomer(String filter) {
        return list(
                new LambdaQueryWrapper<MdmCustomerBasic>()
                        .and(wrapper -> {
                            wrapper.like(MdmCustomerBasic::getKunnr, filter)
                                    .or()
                                    .like(MdmCustomerBasic::getName, filter);
                        })
                        .eq(MdmCustomerBasic::getLoevm, CommonConstants.NORMAL)
                        .eq(MdmCustomerBasic::getSperr, CommonConstants.NORMAL)
                        .eq(MdmCustomerBasic::getNodel, CommonConstants.NORMAL)

        );
    }

    @Slave
    @Override
    public List<MdmCustomerBasic> selectByKunnr(String kunnr) {
        LambdaQueryWrapper<MdmCustomerBasic> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MdmCustomerBasic::getKunnr, kunnr);
        return customerBasicMapper.selectList(wrapper);
    }

}




