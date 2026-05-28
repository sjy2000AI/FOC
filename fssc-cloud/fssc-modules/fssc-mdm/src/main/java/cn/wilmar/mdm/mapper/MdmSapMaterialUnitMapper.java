package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmSapMaterialUnit;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_material_unit(物料计量单位ZSGMM018)】的数据库操作Mapper
 * @createDate 2024-03-19 21:28:42
 * @Entity com.ruoyi.system.api.domain.MdmSapMaterialUnit
 */
public interface MdmSapMaterialUnitMapper extends BaseMapper<MdmSapMaterialUnit> {

    int saveOrUpdate(List<MdmSapMaterialUnit> list);

}




