package cn.wilmar.mdm.service;

import com.ruoyi.system.api.domain.SysHrUser;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: HR员工数据服务
 * @date 2025/6/8 17:26
 */
public interface ISysHrUserService {
    /**
     * 根据主岗位查询用户
     *
     * @param plans
     * @return
     */
    List<SysHrUser> getUserByMainJob(List<String> plans);
}
