package cn.wilmar.mdm.service.impl;

import cn.wilmar.mdm.mapper.MdmSapMaterialGroupMapper;
import cn.wilmar.mdm.service.IMdmSapMaterialGroupService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.api.domain.MdmSapMaterialGroup;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_material_group(SAP物料组(产线))】的数据库操作Service实现
 * @createDate 2025-02-26 13:50:06
 */
@Service
public class MdmSapMaterialGroupServiceImpl extends ServiceImpl<MdmSapMaterialGroupMapper, MdmSapMaterialGroup>
        implements IMdmSapMaterialGroupService {

    @Cacheable(value = CacheConstants.MDM_SAP_MATERIAL_GROUP, key = "'list'")
    @Slave
    @Override
    public List<MdmSapMaterialGroup> listAll() {
        return super.list();
    }
}




