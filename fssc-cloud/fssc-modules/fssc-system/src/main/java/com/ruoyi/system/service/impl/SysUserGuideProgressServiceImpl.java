package com.ruoyi.system.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.system.domain.SysUserGuideProgress;
import com.ruoyi.system.mapper.SysUserGuideProgressMapper;
import com.ruoyi.system.service.ISysUserGuideProgressService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【sys_user_guide_progress(用户指引进度表)】的数据库操作Service实现
 * @createDate 2025-04-17 20:02:44
 */
@Service
public class SysUserGuideProgressServiceImpl extends ServiceImpl<SysUserGuideProgressMapper, SysUserGuideProgress>
        implements ISysUserGuideProgressService {

    @Override
    @Slave
    public List<SysUserGuideProgress> getUserGuideProgress(String userName) {
        // 根据用户获取已经浏览过的指引信息
        return list(Wrappers.lambdaQuery(SysUserGuideProgress.class)
                .eq(SysUserGuideProgress::getUserId, userName)
                .eq(SysUserGuideProgress::getCompleted, Integer.valueOf(CommonConstants.COMM_ENABLED_Y))
        );
    }
}




