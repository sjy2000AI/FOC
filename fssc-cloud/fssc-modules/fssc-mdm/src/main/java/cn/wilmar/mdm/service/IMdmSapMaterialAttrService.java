package cn.wilmar.mdm.service;

import cn.wilmar.mdm.api.domain.MdmSapMaterialAttr;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_sap_material_attr(物料管理属性)】的数据库操作Service
 * @createDate 2025-08-27 16:01:11
 */
public interface IMdmSapMaterialAttrService extends IService<MdmSapMaterialAttr> {

    boolean saveOrUpdateBatch(List<MdmSapMaterialAttr> attrList);

    /**
     * 根据业务线编码和物料编码查询物料管理属性
     *
     * @param businessLineCode 业务线编码
     * @param materialCodeList 物料编码集合
     * @return: java.util.List<cn.wilmar.mdm.api.domain.MdmSapMaterialAttr>
     * @author: zhanliangliang
     * @time: 2025/8/27 18:27
     */
    List<MdmSapMaterialAttr> getByMaterialCode(String businessLineCode, List<String> materialCodeList);

    /**
     * @MethodName: getMatAttrByList
     * @Description: 根据物料清单获取物料管理属性
     * @Author: yangmingrui
     * @Date: 2025/9/5 16:49
     * @param: matnrList
     * @return: java.util.List<cn.wilmar.mdm.api.domain.MdmSapMaterialAttr>
     *
     */
    List<MdmSapMaterialAttr> getMatAttrByList(List<String> matnrList);

    /**
     * 根据物料编号查询物料管理属性
     * @param materialCode 物料编号
     * @return 物料管理属性列表
     */
    List<MdmSapMaterialAttr> selectByMaterialCode(String materialCode);
}
