package cn.wilmar.mdm.service;

import cn.wilmar.mdm.api.domain.vo.MdmMaterialBigClassVo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapMaterialHead;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_material_head(物料主数据ZSGMM016)】的数据库操作Service
 * @createDate 2024-03-19 21:28:42
 */
public interface IMdmSapMaterialHeadService extends IService<MdmSapMaterialHead> {

    /**
     * @MethodName: getMdmSapMaterial
     * @Description: 查询物料主数据
     * @Author: yangmingrui
     * @Date: 2024/3/19 21:51
     * @param: filter
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapMaterialHead>
     */
    List<MdmSapMaterialHead> getMdmSapMaterial(MdmSapMaterialHead filter);

    /**
     * @MethodName: getMdmSapMaterialByList
     * @Description: 根据物料编码列表查询物料主数据
     * @Author: yangmingrui
     * @Date: 2024/3/19 21:56
     * @param: matnrList
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapMaterialHead>
     */
    List<MdmSapMaterialHead> getMdmSapMaterialByList(List<String> matnrList);

    /**
     * @MethodName: saveOrUpdate
     * @Description: 批量新增或保存物料主数据
     * @Author: yangmingrui
     * @Date: 2024/3/19 21:51
     * @param: list
     * @return: int
     */
    int saveOrUpdate(List<MdmSapMaterialHead> list);

    /**
     * @MethodName: delete
     * @Description: 删除物料主数据
     * @MethodName: delete
     * @Description: 批量删除物料主数据
     * @Author: yangmingrui
     * @Date: 2024/3/19 21:51
     * @param: matnrList
     * @return: int
     */
    int delete(List<String> matnrList);

    /**
     * @Description 根据物料产线（产品组）查询物料大类数据
     * @param spart 物料产线（产品组）
     * @return java.util.List<cn.wilmar.mdm.api.domain.vo.MdmMaterialBigClassVo>
     */
    List<MdmMaterialBigClassVo> getMaterialBigClassBySpart(String spart);
}
