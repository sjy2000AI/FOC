package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.domain.MdmHrOrgBasic;

import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_hr_org_basic(IDOC推送的SAP组织基本信息)】的数据库操作Service
 * @createDate 2024-03-09 16:31:47
 */
public interface IMdmHrOrgBasicService extends IService<MdmHrOrgBasic> {

    /**
     * 批量新增or更新HR组织基本信息
     *
     * @param mdmHrOrgBasicList HR组织基本信息list
     * @return: int
     * @author: zhanliangliang
     * @time: 2024/3/12 14:34
     */
    int saveOrUpdate(List<MdmHrOrgBasic> mdmHrOrgBasicList);

    /**
     * 查询某一天之后变更的数据or在有效期内的数据
     *
     * @param someday 查询日期
     * @return: void
     * @author: zhanliangliang
     * @time: 2024/3/20 17:51
     */
    List<MdmHrOrgBasic> getUpdatedData(Date someday);

    /**
     * 根据HR组织ID查询有效期内的数据
     *
     * @param orgIds  HR组织list
     * @param someday 查询日期
     * @return: java.util.List<com.ruoyi.system.domain.MdmHrOrgBasic>
     * @author: zhanliangliang
     * @time: 2024/3/21 9:36
     */
    List<MdmHrOrgBasic> getValidOrgByOrgIds(List<String> orgIds, Date someday);

    /**
     * 根据唯一约束和IDOC序列号查询
     *
     * @param originBasicList
     * @param serial
     * @return: java.util.List<com.ruoyi.system.domain.MdmHrOrgBasic>
     * @author: zhanliangliang
     * @time: 2024/4/2 15:14
     */
    List<MdmHrOrgBasic> getSerial(List<MdmHrOrgBasic> originBasicList, String serial);
}
