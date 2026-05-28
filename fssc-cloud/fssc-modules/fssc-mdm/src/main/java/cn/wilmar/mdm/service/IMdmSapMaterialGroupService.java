package cn.wilmar.mdm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapMaterialGroup;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_material_group(SAP物料组(产线))】的数据库操作Service
 * @createDate 2025-02-26 13:50:06
 */
public interface IMdmSapMaterialGroupService extends IService<MdmSapMaterialGroup> {

    /**
     * @MethodName: listAll
     * @Description: 获取所有物料组
     * @Author: yangmingrui
     * @Date: 2025/2/26 13:57
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapMaterialGroup>
     */
    List<MdmSapMaterialGroup> listAll();

}
