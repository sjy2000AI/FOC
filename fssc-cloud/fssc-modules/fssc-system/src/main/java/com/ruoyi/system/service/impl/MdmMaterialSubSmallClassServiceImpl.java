package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmMaterialSubSmallClass;
import com.ruoyi.system.mapper.MdmMaterialSubSamllClassMapper;
import com.ruoyi.system.service.IMdmMaterialSubSmallClassService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_material_sub_samll_class(物料小小类)】的数据库操作Service实现
 * @createDate 2024-05-11 14:51:37
 */
@Service
public class MdmMaterialSubSmallClassServiceImpl extends ServiceImpl<MdmMaterialSubSamllClassMapper, MdmMaterialSubSmallClass>
        implements IMdmMaterialSubSmallClassService {

    @CacheEvict(value = CacheConstants.MDM_MATERIAL_SUB_SMALL_CLASS, allEntries = true)
    @Override
    public boolean saveOrUpdate(List<MdmMaterialSubSmallClass> list) {
        return super.saveOrUpdateBatch(list);
    }

    @Cacheable(value = CacheConstants.MDM_MATERIAL_SUB_SMALL_CLASS, key = "'list'")
    @Slave
    @Override
    public List<MdmMaterialSubSmallClass> listAll() {
        return list(
                new LambdaQueryWrapper<MdmMaterialSubSmallClass>()
                        .select(
                                MdmMaterialSubSmallClass::getSubSmallClass,
                                MdmMaterialSubSmallClass::getSubSmallClassTxt,
                                MdmMaterialSubSmallClass::getBigClass,
                                MdmMaterialSubSmallClass::getMidClass,
                                MdmMaterialSubSmallClass::getBigClass
                        )
                        .eq(MdmMaterialSubSmallClass::getDeleteFlag, CommonConstants.NORMAL)
        );
    }
}




