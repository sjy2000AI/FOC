package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.domain.MdmBukrsVkorgOrgid;

import java.util.List;

/**
* @author guofeng5
* @description 针对表【mdm_bukrs_vkorg_orgid(公司代码-销售组织，映射hr组织id)】的数据库操作Service
* @createDate 2024-05-07 09:06:14
*/
public interface IMdmBukrsVkorgOrgidService extends IService<MdmBukrsVkorgOrgid> {

    /**
     * 从缓存所有所有公司代码-销售组织，映射hr组织id
     * @return:
     */
    List<MdmBukrsVkorgOrgid> listAll();

    /**
     * 按公司代码，销售组织，获取hr组织编号
     * 如公司代码只查询到一条记录，则直接返回hr组织编号
     * 如公司代码查询到多条记账，则按销售组织匹配HR组织编号，当销售组织为空时，返回第一条记录的hr组织编号
     * @param: bukrs
     * @param: vkorg
     * @return:
     */
    String getOrgIdByBukrsAndVkorg(String bukrs, String vkorg);
}
