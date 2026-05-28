package cn.wilmar.flowable.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.wilmar.flowable.common.constant.RedisPrefixConstants;
import cn.wilmar.flowable.domain.dto.MasterData;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.DictUtils;
import com.ruoyi.system.api.RemoteMdmSapBukrsService;
import com.ruoyi.system.api.domain.MdmSapBukrs;
import com.ruoyi.system.api.domain.SysDictData;
import org.apache.commons.collections4.MapUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 缓存工具类
 *
 * @author zhouming
 * @date 2024年4月17日 08:54
 */
public class CacheHelper {

    /**
     * 获取未知流程状态的缓存key
     * @param businessId
     * @author zhouming
     * @date 2024年9月28日 11:10
     * @return
     */
    public static String getUnknownFlowCacheKey(String businessId) {
        return RedisPrefixConstants.FLOW_STATUS_UNKNOWN + businessId;
    }

    /**
     * @param dictType 字典类型
     * @return java.util.Map<com.ruoyi.system.api.domain.SysDictData>
     * 只查询状态为正常的字典码数据
     * @methodName loadDictMap
     * @description 查询字典转为map, 用于key获取描述
     * @author zhoum
     * @date 2024年4月16日 22:25
     */
    public static Map<String, SysDictData> loadDictMap(RedisService redisService, String dictType) {
        Map<String, SysDictData> dictMap = new HashMap<>();
        // 边界条件检查
        if (StringUtils.isEmpty(dictType)) {
            return dictMap;
        }

        List<SysDictData> dicList = redisService.getCacheObject(DictUtils.getCacheKey(dictType));
        if(CollUtil.isEmpty(dicList)){
            return dictMap;
        }

        return dicList.stream().collect(Collectors.toMap(
                SysDictData::getDictValue,
                dictData -> dictData,
                (existing, replacement) -> existing
        ));
    }

    /**
     * @methodName getDictDesc
     * @description 根据字典码数据查询key对应描述, 不存在返回key
     * @param dictMap 字典类型
     * @param dictValue 字典键值
     * @return String 字典标签
     * @author zhoum
     * @date 2024年4月16日 22:25
     */
    public static String getDictDesc(Map<String, SysDictData> dictMap, String dictValue) {
        if(CollUtil.isEmpty(dictMap)){
            return dictValue;
        }

        SysDictData defaultDictData = new SysDictData();
        defaultDictData.setDictValue(dictValue);
        defaultDictData.setDictLabel(dictValue);
        return MapUtils.getObject(dictMap, dictValue, defaultDictData).getDictLabel();
    }

    /**
     * @param remoteMdmBukrsService 远程获取公司描述
     * @return java.util.Map<com.ruoyi.system.api.domain.SysDictData>
     * 只查询状态为正常的字典码数据
     * @methodName loadDictMap
     * @description 查询字典转为map, 用于key获取描述
     * @author zhoum
     * @date 2024年4月16日 22:25
     */
    public static Map<String, String> loadBukrsMap(RemoteMdmSapBukrsService remoteMdmBukrsService) {
        Map<String, String> bukrsMap = new HashMap<>();
        // 边界条件检查
        if (remoteMdmBukrsService == null) {
            return bukrsMap;
        }

        R<List<MdmSapBukrs>> getBukrsRet = remoteMdmBukrsService.getAllCompanies();
        if (R.SUCCESS == getBukrsRet.getCode()) {
            List<MdmSapBukrs> allBukrs = getBukrsRet.getData();
            if(CollUtil.isEmpty(allBukrs)){
                return bukrsMap;
            }

            allBukrs.forEach(bukrsItem -> {
                if(bukrsItem != null && StringUtils.isNotEmpty(bukrsItem.getBukrs())
                        && StringUtils.isNotEmpty(bukrsItem.getName1())){
                    bukrsMap.put(bukrsItem.getBukrs(), bukrsItem.getName1());
                }
            });
        }

        return bukrsMap;
    }

    /**
     * @param redisService 缓存
     * @param dictType 字典类型
     * @return java.util.Map<com.ruoyi.system.api.domain.SysDictData>
     * 只查询状态为正常的字典码数据
     * @methodName getMasterDataByDic
     * @description 查询字典转为MasterData, 返回前端使用
     * @author zhoum
     * @date 2024年4月16日 22:25
     */
    public static List<MasterData> getMasterDataByDic(RedisService redisService, String dictType){
        // 边界条件检查
        if (StringUtils.isEmpty(dictType)) {
            return ListUtil.empty();
        }

        List<SysDictData> dicList = redisService.getCacheObject(DictUtils.getCacheKey(dictType));
        if(CollUtil.isEmpty(dicList)){
            return ListUtil.empty();
        }

        // 使用Stream API进行排序和转换
        return dicList.stream()
                .sorted(Comparator.comparingLong(SysDictData::getDictSort))
                .map(sysDict -> new MasterData(sysDict.getDictValue(), sysDict.getDictLabel()))
                .collect(Collectors.toList());
    }

}
