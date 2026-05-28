package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapVkorg;

import java.util.List;

/**
* @author guofeng5
* @description 针对表【mdm_sap_vkorg(销售组织主数据)】的数据库操作Service
* @createDate 2024-03-12 13:42:10
*/
public interface IMdmSapVkorgService extends IService<MdmSapVkorg> {

    /**
     * 批量保存数据
     * @param list
     * @return
     */
    void saveBatch(List<MdmSapVkorg> list);

    /**
     * 从缓存获取销售组织基础数据
     * @return
     */
    List<MdmSapVkorg> listAll();

    /**
     * 模糊搜索销售组织
     * @param keyword 搜索关键词
     * @return 销售组织列表
     */
    List<MdmSapVkorg> searchVkorgs(String keyword);

}
