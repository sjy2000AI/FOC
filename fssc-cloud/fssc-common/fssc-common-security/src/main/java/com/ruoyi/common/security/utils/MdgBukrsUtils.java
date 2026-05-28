package com.ruoyi.common.security.utils;

import cn.hutool.core.collection.CollUtil;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.api.domain.MdmSapBukrs;

import java.util.Collection;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.common.security.utils
 * @className: MdgBukrsUtils
 * @description: 公司代码主数据工具类
 * @author: guofeng5
 * @createAt: 2024-01-16 10:55
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-01-16 10:55
 * @comments: 公司代码主数据工具类
 * @version: V1.0
 */
public class MdgBukrsUtils {

    /**
     * 保存公司代码主数据
     * @param bukrsList 字典数据列表
     */
    public static void setBukrsCache(List<MdmSapBukrs> bukrsList)
    {
        if(CollUtil.isNotEmpty(bukrsList)){
            bukrsList.forEach(item->
                SpringUtils.getBean(RedisService.class).setCacheMapValue(CacheConstants.MDM_BUKRS, item.getBukrs(), item)
            );
        }
    }

    /**
     * 清空字典缓存
     */
    public static void clearBukrsCache()
    {
        Collection<String> keys = SpringUtils.getBean(RedisService.class).keys(CacheConstants.MDM_BUKRS);
        SpringUtils.getBean(RedisService.class).deleteObject(keys);
    }

}