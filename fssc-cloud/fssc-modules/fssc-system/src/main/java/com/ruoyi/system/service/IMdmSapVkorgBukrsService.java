package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapVkorgBukrs;

import java.util.List;

/**
* @author guofeng5
* @description 针对表【mdm_sap_vkorg_bukrs(销售组织与公司代码关系)】的数据库操作Service
* @createDate 2024-03-12 13:42:20
*/
public interface IMdmSapVkorgBukrsService extends IService<MdmSapVkorgBukrs> {

    void saveBatch(List<MdmSapVkorgBukrs> list);

    List<MdmSapVkorgBukrs> listAll();

    /**
     * 查询销售组织与公司代码关系列表
     *
     * @param vkorg 销售组织
     * @param bukrs 公司代码
     * @return 销售组织与公司代码关系集合
     */
    List<MdmSapVkorgBukrs> selectMdmSapVkorgBukrsList(String vkorg, String bukrs);

    /**
     * 新增销售组织与公司代码关系
     *
     * @param mdmSapVkorgBukrs 销售组织与公司代码关系
     * @return 结果
     */
    boolean insertMdmSapVkorgBukrs(MdmSapVkorgBukrs mdmSapVkorgBukrs);

    /**
     * 修改销售组织与公司代码关系
     *
     * @param mdmSapVkorgBukrs 销售组织与公司代码关系
     * @return 结果
     */
    boolean updateMdmSapVkorgBukrs(MdmSapVkorgBukrs mdmSapVkorgBukrs);

    /**
     * 删除销售组织与公司代码关系信息
     *
     * @param id 销售组织与公司代码关系ID
     * @return 结果
     */
    boolean deleteMdmSapVkorgBukrsById(Long id);

}
