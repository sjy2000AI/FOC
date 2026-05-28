package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapVkorgBukrs;
import com.ruoyi.system.mapper.MdmSapVkorgBukrsMapper;
import com.ruoyi.system.service.IMdmSapVkorgBukrsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
* @author guofeng5
* @description 针对表【mdm_sap_vkorg_bukrs(销售组织与公司代码关系)】的数据库操作Service实现
* @createDate 2024-03-12 13:42:20
*/
@Service
public class MdmSapVkorgBukrsServiceImpl extends ServiceImpl<MdmSapVkorgBukrsMapper, MdmSapVkorgBukrs>
    implements IMdmSapVkorgBukrsService {

    @Autowired
    MdmSapVkorgBukrsMapper vkorgBukrsMapper;

    @CacheEvict(value = CacheConstants.MDM_VKORG_BUKRS, allEntries = true)
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveBatch(List<MdmSapVkorgBukrs> list) {
        vkorgBukrsMapper.delete(new LambdaUpdateWrapper<>());
        vkorgBukrsMapper.insertBatch(list);
    }

    @Cacheable(value = CacheConstants.MDM_VKORG_BUKRS, key="'list'")
    @Slave
    @Override
    public List<MdmSapVkorgBukrs> listAll() {
        return super.list();
    }

    @Slave
    @Override
    public List<MdmSapVkorgBukrs> selectMdmSapVkorgBukrsList(String vkorg, String bukrs) {
        return this.lambdaQuery()
                .eq(vkorg != null, MdmSapVkorgBukrs::getVkorg, vkorg)
                .eq(bukrs != null, MdmSapVkorgBukrs::getBukrs, bukrs)
                .list();
    }

    @Override
    public boolean insertMdmSapVkorgBukrs(MdmSapVkorgBukrs mdmSapVkorgBukrs) {
        return save(mdmSapVkorgBukrs);
    }

    @Override
    public boolean updateMdmSapVkorgBukrs(MdmSapVkorgBukrs mdmSapVkorgBukrs) {
        return updateById(mdmSapVkorgBukrs);
    }

    @Override
    public boolean deleteMdmSapVkorgBukrsById(Long id) {
        return removeById(id);
    }
}




