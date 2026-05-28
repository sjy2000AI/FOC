package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.SysHrUser;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【sys_hr_user(HR员工信息表)】的数据库操作Service
 * @createDate 2023-12-13 13:32:17
 */
public interface ISysHrUserService extends IService<SysHrUser> {

    /**
     * 查询所有数据
     *
     * @param
     * @return: java.util.List<com.ruoyi.system.domain.SysHrUser>
     * @author: zhanliangliang
     * @time: 2023/12/13 16:00
     */
    List<SysHrUser> listAll();

    /**
     * 批量更新或保存
     *
     * @param sysHrUsers
     * @return: com.ruoyi.system.domain.SysHrUser
     * @author: zhanliangliang
     * @time: 2023/12/19 15:53
     */
    int saveOrUpdateBactch(List<SysHrUser> sysHrUsers);

    /**
     * 根据ID查询HR用户信息
     *
     * @param id
     * @return: com.ruoyi.system.domain.SysHrUser
     * @author: zhanliangliang
     * @time: 2023/12/21 15:12
     */
    SysHrUser listById(Long id);

    /**
     * 根据HR员工号查询
     *
     * @param userId
     * @return: com.ruoyi.system.domain.SysHrUser
     * @author: zhanliangliang
     * @time: 2023/12/21 15:38
     */
    SysHrUser listByUserId(String userId);

    /**
     * 按公司代码加载员工主数据
     *
     * @param bukrs
     * @param epmInf
     * @return: List<SysHrUser>
     * @author: guofeng5
     * @time:2024年1月24日11:07:26
     */
    List<SysHrUser> listByBukrs(String bukrs, String epmInf);

    /**
     * 根据主岗查询员工信息
     *
     * @param plans
     * @return: java.util.List<com.ruoyi.system.api.domain.SysHrUser>
     * @author: zhanliangliang
     * @time: 2024/3/21 13:31
     */
    List<SysHrUser> getUserByMainJob(List<String> plans);
}
