package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmCustomerMgtAttr;
import com.ruoyi.system.mapper.MdmCustomerMgtAttrMapper;
import com.ruoyi.system.service.IMdmCustomerMgtAttrService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_customer_mgt_attr(客户管理属性)】的数据库操作Service实现
 * @createDate 2024-05-08 20:27:36
 */
@Service
public class MdmCustomerMgtAttrServiceImpl extends ServiceImpl<MdmCustomerMgtAttrMapper, MdmCustomerMgtAttr>
        implements IMdmCustomerMgtAttrService {

    @Override
    public MdmCustomerMgtAttr getCustomerMgtAttrByBu(String vkorg, String bu, String kunnr) {
        return baseMapper.getCustomerMgtAttrByBu(vkorg, bu, kunnr);
    }

    @Slave
    @Override
    public List<MdmCustomerMgtAttr> selectMgtAttrByKunnr(String kunnr) {
        LambdaQueryWrapper<MdmCustomerMgtAttr> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MdmCustomerMgtAttr::getKunnr, kunnr);
        return baseMapper.selectList(wrapper);
    }
}