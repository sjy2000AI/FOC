package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmSapMaterialHead;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_material_head(物料主数据ZSGMM016)】的数据库操作Mapper
 * @createDate 2024-03-19 21:28:42
 * @Entity com.ruoyi.system.api.domain.MdmSapMaterialHead
 */
public interface MdmSapMaterialHeadMapper extends BaseMapper<MdmSapMaterialHead> {

    int saveOrUpdate(List<MdmSapMaterialHead> list);

    /**
     * 根据物料产线（产品组）查询物料大类数据
     * @param spart 物料产线（产品组）
     * @return 物料大类数据
     */
    List<MdmSapMaterialHead> getMaterialBigClassBySpart(@Param("spart") String spart);
}




