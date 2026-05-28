package cn.wilmar.mdm.service.impl;

import cn.wilmar.mdm.mapper.MdmSapVkorgMapper;
import cn.wilmar.mdm.service.IMdmSapVkorgService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapVkorg;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author guofeng5
 * @description 针对表【mdm_sap_vkorg(销售组织主数据)】的数据库操作Service实现
 * @createDate 2024-03-12 13:42:10
 */
@Service
public class MdmSapVkorgServiceImpl extends ServiceImpl<MdmSapVkorgMapper, MdmSapVkorg>
        implements IMdmSapVkorgService {

    @Autowired
    MdmSapVkorgMapper vkorgMapper;

    @CacheEvict(value = CacheConstants.MDM_VKORG, allEntries = true)
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveBatch(List<MdmSapVkorg> list) {
        vkorgMapper.delete(new LambdaUpdateWrapper<>());
        vkorgMapper.insertBatch(list);
    }

    @Cacheable(value = CacheConstants.MDM_VKORG, key = "'list'")
    @Slave
    @Override
    public List<MdmSapVkorg> listAll() {
        return super.list();
    }
}




