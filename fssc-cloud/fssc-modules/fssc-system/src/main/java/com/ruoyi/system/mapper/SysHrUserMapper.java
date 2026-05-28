package com.ruoyi.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.SysHrUser;

import java.util.List;

/**
* @author zhanliangliang
* @description 针对表【sys_hr_user(HR员工信息表)】的数据库操作Mapper
* @date 2023-12-13 13:32:17
* @Entity com.ruoyi.system.domain.SysHrUser
*/
public interface SysHrUserMapper extends BaseMapper<SysHrUser> {

    /**
     * 批量保存或更新HR员工信息（主要是JOB同步时使用）

     * @param sysHrUsers
     * @return: int
     * @author: zhanliangliang
     * @time: 2023/12/21 16:31
     */
    int saveOrUpdateBatch(List<SysHrUser> sysHrUsers);
}




