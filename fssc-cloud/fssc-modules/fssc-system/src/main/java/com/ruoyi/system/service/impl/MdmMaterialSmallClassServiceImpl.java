package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmMaterialSmallClass;
import com.ruoyi.system.mapper.MdmMaterialSamllClassMapper;
import com.ruoyi.system.service.IMdmMaterialSmallClassService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_material_samll_class(物料小类)】的数据库操作Service实现
 * @createDate 2024-05-11 14:51:37
 */
@Service
public class MdmMaterialSmallClassServiceImpl extends ServiceImpl<MdmMaterialSamllClassMapper, MdmMaterialSmallClass>
        implements IMdmMaterialSmallClassService {

    @CacheEvict(value = CacheConstants.MDM_MATERIAL_SMALL_CLASS, allEntries = true)
    @Override
    public boolean saveOrUpdate(List<MdmMaterialSmallClass> list) {
        return super.saveOrUpdateBatch(list);
    }

    @Cacheable(value = CacheConstants.MDM_MATERIAL_SMALL_CLASS, key = "'list'")
    @Slave
    @Override
    public List<MdmMaterialSmallClass> listAll() {
        return list(
                new LambdaQueryWrapper<MdmMaterialSmallClass>()
                        .select(
                                MdmMaterialSmallClass::getSmallClass,
                                MdmMaterialSmallClass::getSmallClassTxt,
                                MdmMaterialSmallClass::getBigClass,
                                MdmMaterialSmallClass::getMidClass
                        )
                        .eq(MdmMaterialSmallClass::getDeleteFlag, CommonConstants.NORMAL)
        );
    }
}




