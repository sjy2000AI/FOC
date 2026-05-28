package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.domain.MdmHrEmplIdentity;

import java.util.Date;
import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_hr_empl_identity(IDOC推送的SAP员工的身份证件信息)】的数据库操作Service
 * @createDate 2024-03-09 13:53:13
 */
public interface IMdmHrEmplIdentityService extends IService<MdmHrEmplIdentity> {

    /**
     * 批量新增or更新
     *
     * @param mdmHrEmplIdentityList HR人员身份信息list
     * @return: int
     * @author: zhanliangliang
     * @time: 2024/3/11 16:01
     */
    int saveOrUpdate(List<MdmHrEmplIdentity> mdmHrEmplIdentityList);

    /**
     * 查询当前时间在有效期内和更新时间大于等于当前时间的员工身份数据
     *
     * @param someday 查询日期
     * @return: java.util.List<com.ruoyi.system.domain.MdmHrEmplIdentity>
     * @author: zhanliangliang
     * @time: 2024/3/15 9:32
     */
    List<MdmHrEmplIdentity> getBySomeday(Date someday);

    /**
     * 根据HR员工工号查询有效期内的员工身份数据
     *
     * @param hrUserIds HR员工工号的集合
     * @param someday   查询日期
     * @return: java.util.List<com.ruoyi.system.domain.MdmHrEmplIdentity>
     * @author: zhanliangliang
     * @time: 2024/3/15 9:33
     */
    List<MdmHrEmplIdentity> getValidUserByHrUserId(List<String> hrUserIds, Date someday);

    /**
     * 根据HR员工号批量删除HR员工身份信息
     *
     * @param userIds
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2024/3/19 18:31
     */
    boolean deleteByUserIds(List<String> userIds);

    /**
     * 根据HR员工号查询后发先至的数据
     *
     * @param userIds HR员工工号
     * @param serial  IDOC序列号
     * @return: java.util.List<com.ruoyi.system.domain.MdmHrEmplIdentity>
     * @author: zhanliangliang
     * @time: 2024/4/2 10:30
     */
    List<MdmHrEmplIdentity> getSerialByUserIds(List<String> userIds, String serial);
}
