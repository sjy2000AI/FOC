package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapOrderChannel;
import com.ruoyi.system.service.IMdmSapOrderChannelService;
import com.ruoyi.system.mapper.MdmSapOrderChannelMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【mdm_sap_order_channel(订单渠道-价格组(客户))】的数据库操作Service实现
* @createDate 2025-02-20 18:19:26
*/
@Service
public class MdmSapOrderChannelServiceImpl extends ServiceImpl<MdmSapOrderChannelMapper, MdmSapOrderChannel>
    implements IMdmSapOrderChannelService {

    @Cacheable(value = CacheConstants.MDM_SAP_ORDER_CHANNEL, key="'list'")
    @Slave
    @Override
    public List<MdmSapOrderChannel> listAll() {
        return super.list();
    }
}




