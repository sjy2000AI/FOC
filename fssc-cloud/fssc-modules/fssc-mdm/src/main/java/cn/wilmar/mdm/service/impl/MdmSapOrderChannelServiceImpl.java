package cn.wilmar.mdm.service.impl;

import cn.wilmar.mdm.mapper.MdmSapOrderChannelMapper;
import cn.wilmar.mdm.service.IMdmSapOrderChannelService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapOrderChannel;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_order_channel(订单渠道-价格组(客户))】的数据库操作Service实现
 * @createDate 2025-02-20 18:19:26
 */
@Service
public class MdmSapOrderChannelServiceImpl extends ServiceImpl<MdmSapOrderChannelMapper, MdmSapOrderChannel>
        implements IMdmSapOrderChannelService {

    @Cacheable(value = CacheConstants.MDM_SAP_ORDER_CHANNEL, key = "'list'")
    @Slave
    @Override
    public List<MdmSapOrderChannel> listAll() {
        return super.list();
    }

    @CacheEvict(value = CacheConstants.MDM_SAP_ORDER_CHANNEL, allEntries = true)
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveBatch(List<MdmSapOrderChannel> list) {
        super.remove(new LambdaUpdateWrapper<>());
        super.saveBatch(list);
    }
}




