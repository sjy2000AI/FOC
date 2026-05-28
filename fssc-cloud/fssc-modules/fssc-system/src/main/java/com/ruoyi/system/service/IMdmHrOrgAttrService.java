package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.domain.MdmHrOrgAttr;

import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_hr_org_attr(IDOC推送的SAP组织属性)】的数据库操作Service
 * @createDate 2024-03-09 16:31:47
 */
public interface IMdmHrOrgAttrService extends IService<MdmHrOrgAttr> {

    /**
     * 批量新增or更新HR组织属性信息
     *
     * @param mdmHrOrgAttrList HR组织属性信息list
     * @return: int
     * @author: zhanliangliang
     * @time: 2024/3/12 13:49
     */
    int saveOrUpdate(List<MdmHrOrgAttr> mdmHrOrgAttrList);

    /**
     * 查询有效期内的or某天变更的数据
     *
     * @param someday 查询日期
     * @return: java.util.List<com.ruoyi.system.domain.MdmHrOrgAttr>
     * @author: zhanliangliang
     * @time: 2024/3/20 18:04
     */
    List<MdmHrOrgAttr> getUpdatedData(Date someday);

    /**
     * 根据HR组织ID查询某天的有效数据
     *
     * @param orgIds  HR组织ID
     * @param someday 查询日期
     * @return: java.util.List<com.ruoyi.system.domain.MdmHrOrgAttr>
     * @author: zhanliangliang
     * @time: 2024/3/21 13:29
     */
    List<MdmHrOrgAttr> getValidOrgByOrgIds(List<String> orgIds, Date someday);

    /**
     * 根据唯一约束和IDOC序列号查询
     *
     * @param originAttrList
     * @param serial
     * @return: java.util.List<com.ruoyi.system.domain.MdmHrOrgAttr>
     * @author: zhanliangliang
     * @time: 2024/4/2 18:19
     */
    List<MdmHrOrgAttr> getSerial(List<MdmHrOrgAttr> originAttrList, String serial);
}
