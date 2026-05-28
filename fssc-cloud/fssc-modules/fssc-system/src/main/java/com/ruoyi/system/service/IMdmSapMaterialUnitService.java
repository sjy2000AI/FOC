package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapMaterialUnit;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_material_unit(物料计量单位ZSGMM018)】的数据库操作Service
 * @createDate 2024-03-19 21:28:42
 */
public interface IMdmSapMaterialUnitService extends IService<MdmSapMaterialUnit> {

    /**
     * @MethodName: getMdmSapMaterialUnit
     * @Description: 查询物料计量单位
     * @Author: yangmingrui
     * @Date: 2024/3/19 21:59
     * @param: filter
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapMaterialUnit>
     */
    List<MdmSapMaterialUnit> getMdmSapMaterialUnit(MdmSapMaterialUnit filter);

    /**
     * @MethodName: getMdmSapMaterialUnitByList
     * @Description: 根据物料编码列表查询物料计量单位
     * @Author: yangmingrui
     * @Date: 2024/3/19 21:59
     * @param: matnrList
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapMaterialUnit>
     */
    List<MdmSapMaterialUnit> getMdmSapMaterialUnitByList(List<String> matnrList);

    /**
     * @MethodName: saveOrUpdate
     * @Description: 批量新增或保存物料计量单位
     * @Author: yangmingrui
     * @Date: 2024/3/19 21:59
     * @param: list
     * @return: int
     */
    int saveOrUpdate(List<MdmSapMaterialUnit> list);

    /**
     * @MethodName: delete
     * @Description: 删除物料计量单位
     * @Author: yangmingrui
     * @Date: 2024/3/19 21:59
     * @param: matnrList
     * @return: int
     */
    int delete(List<String> matnrList);

    /**
     * 根据物料编号查询物料单位数据
     * @param matnr 物料编号
     * @return 物料单位数据列表
     */
    List<MdmSapMaterialUnit> selectByMatnr(String matnr);
}
