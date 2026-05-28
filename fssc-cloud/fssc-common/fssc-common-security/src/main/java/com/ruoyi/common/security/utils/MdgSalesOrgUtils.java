package com.ruoyi.common.security.utils;

import cn.hutool.core.collection.CollUtil;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.api.domain.MdmSalesOrgnization;

import java.util.Collection;
import java.util.List;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.common.security.utils
 * @className: MdgSalesOrgUtils
 * @description: 销售组织主数据工具类
 * @author: guofeng5
 * @createAt: 2024-01-24 21:52
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-01-24 21:52
 * @comments: 销售组织主数据工具类
 * @version: V1.0
 */
public class MdgSalesOrgUtils {

    /**
     * 保存公司代码主数据
     * @param vkorgList 字典数据列表
     */
    public static void setVkorgCache(List<MdmSalesOrgnization> vkorgList)
    {
        if(CollUtil.isNotEmpty(vkorgList)){
            vkorgList.forEach(item->
                SpringUtils.getBean(RedisService.class).setCacheMapValue(CacheConstants.MDM_VKORG, item.getVkorg(), item)
            );
        }
    }

    /**
     * 清空字典缓存
     */
    public static void clearVkorgCache()
    {
        Collection<String> keys = SpringUtils.getBean(RedisService.class).keys(CacheConstants.MDM_VKORG);
        SpringUtils.getBean(RedisService.class).deleteObject(keys);
    }
}