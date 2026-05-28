package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.domain.MdmHrOrgRelation;

import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_hr_org_relation(IDOC推送的SAP组织关联关系)】的数据库操作Service
 * @createDate 2024-03-09 16:31:47
 */
public interface IMdmHrOrgRelationService extends IService<MdmHrOrgRelation> {

    /**
     * 批量新增or更新HR组织关联关系信息
     *
     * @param mdmHrOrgRelationList HR组织关联关系信息
     * @return: int
     * @author: zhanliangliang
     * @time: 2024/3/12 14:57
     */
    int saveOrUpdate(List<MdmHrOrgRelation> mdmHrOrgRelationList);

    /**
     * 查询有效期内的数据or某天更新的数据
     *
     * @param someday 查询日期
     * @return: java.util.List<com.ruoyi.system.domain.MdmHrOrgRelation>
     * @author: zhanliangliang
     * @time: 2024/3/20 17:59
     */
    List<MdmHrOrgRelation> getUpdatedData(Date someday);

    /**
     * 根据HR组织ID查询某天有效期内的数据
     *
     * @param orgIds  HR组织ID
     * @param someday 查询日期
     * @return: java.util.List<com.ruoyi.system.domain.MdmHrOrgRelation>
     * @author: zhanliangliang
     * @time: 2024/3/21 13:25
     */
    List<MdmHrOrgRelation> getValidOrgByOrgIds(List<String> orgIds, Date someday);

    /**
     * 根据HR组织ID查询某天有效期内的组织负责人数据
     *
     * @param orgIds  HR组织ID
     * @param someday 查询日期
     * @return: java.util.List<com.ruoyi.system.domain.MdmHrOrgRelation>
     * @author: zhanliangliang
     * @time: 2024/3/29 10:48
     */
    List<MdmHrOrgRelation> getValidOrgLeaderByOrgIds(List<String> orgIds, Date someday);

    /**
     * 根据唯一约束和IDOC序列号查询
     *
     * @param orgRelationList
     * @param serial
     * @return: java.util.List<com.ruoyi.system.domain.MdmHrOrgRelation>
     * @author: zhanliangliang
     * @time: 2024/4/2 18:26
     */
    List<MdmHrOrgRelation> getSerial(List<MdmHrOrgRelation> orgRelationList, String serial);
}
