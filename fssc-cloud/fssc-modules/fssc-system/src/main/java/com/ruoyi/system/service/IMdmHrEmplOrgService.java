package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.domain.MdmHrEmplOrg;

import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_hr_empl_org(IDOC推送的SAP员工的组织信息)】的数据库操作Service
 * @createDate 2024-03-09 11:29:13
 */
public interface IMdmHrEmplOrgService extends IService<MdmHrEmplOrg> {

    /**
     * 批量新增or更新
     *
     * @param mdmHrEmplOrgList HR人员组织关系信息list
     * @return: int
     * @author: zhanliangliang
     * @time: 2024/3/11 16:32
     */
    int saveOrUpdate(List<MdmHrEmplOrg> mdmHrEmplOrgList);

    /**
     * 查询当前时间在有效期内和更新时间大于等于当前时间的员工组织数据
     *
     * @param someday 查询日期
     * @return: java.util.List<com.ruoyi.system.domain.MdmHrEmplOrg>
     * @author: zhanliangliang
     * @time: 2024/3/15 9:32
     */
    List<MdmHrEmplOrg> getBySomeday(Date someday);

    /**
     * 根据HR员工工号查询有效期内的员工组织数据
     *
     * @param hrUserIds HR员工工号的集合
     * @param someday   查询日期
     * @return: java.util.List<com.ruoyi.system.domain.MdmHrEmplOrg>
     * @author: zhanliangliang
     * @time: 2024/3/15 9:33
     */
    List<MdmHrEmplOrg> getValidUserByHrUserId(List<String> hrUserIds, Date someday);

    /**
     * 根据HR员工号批量删除员工组织信息
     *
     * @param userIds
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2024/3/19 18:42
     */
    boolean deleteByUserIds(List<String> userIds);

    /**
     * 根据userId查询大于当前idoc的序列号
     *
     * @param userIds HR员工工号
     * @param serial  IDOC序列号
     * @return: java.util.List<com.ruoyi.system.domain.MdmHrEmplOrg>
     * @author: zhanliangliang
     * @time: 2024/4/2 11:08
     */
    List<MdmHrEmplOrg> getSerialByUserIds(List<String> userIds, String serial);
}
