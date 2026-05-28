package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmMaterialMidClass;
import com.ruoyi.system.mapper.MdmMaterialMidClassMapper;
import com.ruoyi.system.service.IMdmMaterialMidClassService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_material_mid_class(物料中类)】的数据库操作Service实现
 * @createDate 2024-05-11 14:51:37
 */
@Service
public class MdmMaterialMidClassServiceImpl extends ServiceImpl<MdmMaterialMidClassMapper, MdmMaterialMidClass>
        implements IMdmMaterialMidClassService {

    @CacheEvict(value = CacheConstants.MDM_MATERIAL_MIDDLE_CLASS, allEntries = true)
    @Override
    public boolean saveOrUpdate(List<MdmMaterialMidClass> list) {
        return super.saveOrUpdateBatch(list);
    }

    @Cacheable(value = CacheConstants.MDM_MATERIAL_MIDDLE_CLASS, key = "'list'")
    @Slave
    @Override
    public List<MdmMaterialMidClass> listAll() {
        return list(
                new LambdaQueryWrapper<MdmMaterialMidClass>()
                        .select(MdmMaterialMidClass::getMidClass, MdmMaterialMidClass::getMidClassTxt, MdmMaterialMidClass::getBigClass)
                        .eq(MdmMaterialMidClass::getDeleteFlag, CommonConstants.NORMAL)
        );
    }
}




