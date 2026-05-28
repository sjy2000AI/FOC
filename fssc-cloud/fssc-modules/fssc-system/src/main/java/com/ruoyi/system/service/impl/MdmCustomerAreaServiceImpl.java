package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmCustomerArea;
import com.ruoyi.system.mapper.MdmCustomerAreaMapper;
import com.ruoyi.system.service.IMdmCustomerAreaService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author zhanliangliang
* @description 针对表【mdm_customer_area(客户信贷范围视图)】的数据库操作Service实现
* @createDate 2024-01-15 13:09:26
*/
@Service
public class MdmCustomerAreaServiceImpl extends ServiceImpl<MdmCustomerAreaMapper, MdmCustomerArea>
    implements IMdmCustomerAreaService {

    private final MdmCustomerAreaMapper mdmCustomerAreaMapper;

    public MdmCustomerAreaServiceImpl(MdmCustomerAreaMapper mdmCustomerAreaMapper) {
        this.mdmCustomerAreaMapper = mdmCustomerAreaMapper;
    }

    @Override
    public int saveOrUpdate(List<MdmCustomerArea> customerAreas) {
        return mdmCustomerAreaMapper.saveOrUpdate(customerAreas);
    }

    @Slave
    @Override
    public List<MdmCustomerArea> selectAreaByKunnr(String kunnr) {
        LambdaQueryWrapper<MdmCustomerArea> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MdmCustomerArea::getKunnr, kunnr);
        return mdmCustomerAreaMapper.selectList(wrapper);
    }
}




