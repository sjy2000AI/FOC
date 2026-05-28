package com.ruoyi.common.redis.utils;

import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.redis.service.RedisService;

/**
 * @author zhouming
 * @version 1.0
 * @description: sys_config的缓存工具类
 * @date 2025/2/13 10:26
 */
public class SysConfigCacheUtil {

    public static String getCacheObject(String configKey) {
        return SpringUtils.getBean(RedisService.class).getCacheObject(getCacheConfigKey(configKey));
    }

    /**
     * 设置cache key
     *
     * @param configKey 参数键
     * @return 缓存键key
     */
    public static String getCacheConfigKey(String configKey)
    {
        return CacheConstants.SYS_CONFIG_KEY + configKey;
    }

}
