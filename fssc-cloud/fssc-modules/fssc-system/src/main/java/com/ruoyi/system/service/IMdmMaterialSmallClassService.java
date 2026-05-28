package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmMaterialSmallClass;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_material_samll_class(物料小类)】的数据库操作Service
 * @createDate 2024-05-11 14:51:37
 */
public interface IMdmMaterialSmallClassService extends IService<MdmMaterialSmallClass> {

    /**
     * 批量插入或更新物料小类
     *
     * @param list
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2024/5/13 10:33
     */
    boolean saveOrUpdate(List<MdmMaterialSmallClass> list);

    /**
     * 查询全部有效的物料小类
     *
     * @param
     * @return: java.util.List<com.ruoyi.system.domain.MdmMaterialSmallClass>
     * @author: zhanliangliang
     * @time: 2024/5/13 10:33
     */
    List<MdmMaterialSmallClass> listAll();
}
