package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmMaterialBigClass;
import com.ruoyi.system.mapper.MdmMaterialBigClassMapper;
import com.ruoyi.system.service.IMdmMaterialBigClassService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_material_big_class(物料大类)】的数据库操作Service实现
 * @createDate 2024-05-11 14:51:37
 */
@Service
public class MdmMaterialBigClassServiceImpl extends ServiceImpl<MdmMaterialBigClassMapper, MdmMaterialBigClass>
        implements IMdmMaterialBigClassService {

    @CacheEvict(value = CacheConstants.MDM_MATERIAL_BIG_CLASS, allEntries = true)
    @Override
    public boolean saveOrUpdate(List<MdmMaterialBigClass> list) {
        return super.saveOrUpdateBatch(list);
    }

    @Cacheable(value = CacheConstants.MDM_MATERIAL_BIG_CLASS, key = "'list'")
    @Slave
    @Override
    public List<MdmMaterialBigClass> listAll() {
        return list(
                new LambdaQueryWrapper<MdmMaterialBigClass>()
                        .select(MdmMaterialBigClass::getBigClass, MdmMaterialBigClass::getBigClassTxt)
                        .eq(MdmMaterialBigClass::getDeleteFlag, CommonConstants.NORMAL)
        );
    }
}




