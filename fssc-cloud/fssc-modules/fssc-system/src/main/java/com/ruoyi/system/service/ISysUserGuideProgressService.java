package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.domain.SysUserGuideProgress;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【sys_user_guide_progress(用户指引进度表)】的数据库操作Service
 * @createDate 2025-04-17 20:02:44
 */
public interface ISysUserGuideProgressService extends IService<SysUserGuideProgress> {

    /**
     * 获取用户指引信息
     *
     * @param userName 用户名
     * @return 用户指引信息
     */
    List<SysUserGuideProgress> getUserGuideProgress(String userName);
}
