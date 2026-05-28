package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import cn.wilmar.mdm.api.domain.MdmSapMaterialAttr;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_sap_material_attr(物料管理属性)】的数据库操作Mapper
 * @createDate 2025-08-27 16:38:00
 * @Entity cn.wilmar.mdm.domain.MdmSapMaterialAttr
 */
public interface MdmSapMaterialAttrMapper extends BaseMapper<MdmSapMaterialAttr> {

    boolean saveOrUpdateBatch(List<MdmSapMaterialAttr> attrList);
}




