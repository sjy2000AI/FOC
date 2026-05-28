package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.domain.SysHrUser;
import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: user的异步处理类
 * @date 2024/3/27 16:53
 */
@Service
public class AsyncUserService {

    private final RedisTemplate redisTemplate;

    private final ISysUserService sysUserService;

    @Autowired
    public AsyncUserService(RedisTemplate redisTemplate, ISysUserService sysUserService) {
        this.redisTemplate = redisTemplate;
        this.sysUserService = sysUserService;
    }

    /**
     * 清除用户的redis缓存
     *
     * @param hrUsers
     * @return: void
     * @author: zhanliangliang
     * @time: 2024/3/27 17:33
     */
    @Async
    public void clearUserCache(List<SysHrUser> hrUsers) {
        List<SysUser> sysUsers = sysUserService.selectUserByHrId(
                hrUsers.stream().map(SysHrUser::getUserId)
                        .filter(userId -> StringUtils.isNotEmpty(userId))
                        .toList()
        );

        if (CollUtil.isNotEmpty(sysUsers)) {
            List<String> keys = sysUsers.stream().map(s -> CacheConstants.SYS_USER + "::" + s.getUserName()).toList();
            redisTemplate.delete(keys);
        }
    }
}
