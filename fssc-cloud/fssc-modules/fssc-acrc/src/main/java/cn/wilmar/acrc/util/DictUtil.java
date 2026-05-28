package cn.wilmar.acrc.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.wilmar.acrc.domain.dto.DicDataDto;
import cn.wilmar.acrc.api.domain.MasterData;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.DictUtils;
import com.ruoyi.system.api.domain.SysDictData;
import org.apache.commons.collections4.MapUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 字典码封装类
 * @Author: xinpu
 * @Date: 2024-01-09 17:32
 * @Version: v1.0
 **/
public class DictUtil {
    private DictUtil() {
    }

    /***
     * @description 获取字典码key和value
     * @param keys 字典码编码
     * @return java.util.Map<java.lang.String,java.util.List<cn.wilmar.diff.domain.dto.DicDataDto>>
     * @author  xinpu
     * @date  2024/1/11 19:10
     */
    public static Map<String, List<DicDataDto>> getDicData(String... keys) {
        Map<String, List<DicDataDto>> output = new HashMap<>();
        for (String key : keys) {
            List<SysDictData> dictCache = DictUtils.getDictCache(key);
            if (dictCache == null) {
                output.put(key, null);
            } else {
                List<DicDataDto> valueList = new ArrayList<>();
                for (SysDictData sysDictData : dictCache) {
                    valueList.add(new DicDataDto(sysDictData.getDictCode(), sysDictData.getDictLabel(), sysDictData.getDictValue()));
                }
                // key：字典码编码驼峰式命名法转换
                output.put(StringUtils.toCamelCase(key), valueList);
            }
        }
        return output;
    }

    /***
     * @description 获取字典码key和value
     * @param keys 字典码编码
     * @return java.util.Map<java.lang.String,java.util.List<cn.wilmar.diff.domain.dto.DicDataDto>>
     * @author  xinpu
     * @date  2024/1/11 19:10
     */
    public static Map<String, List<DicDataDto>> getDicData(boolean linked, String... keys) {
        Map<String, List<DicDataDto>> output = new HashMap<>();
        for (String key : keys) {
            List<SysDictData> dictCache = DictUtils.getDictCache(key);
            if (dictCache == null) {
                output.put(key, null);
            } else {
                List<DicDataDto> valueList = new ArrayList<>();
                for (SysDictData sysDictData : dictCache) {
                    valueList.add(new DicDataDto(
                            sysDictData.getDictCode(),
                            linked ? sysDictData.getDictValue()+"-"+sysDictData.getDictLabel():sysDictData.getDictLabel(),
                            sysDictData.getDictValue()));
                }
                // key：字典码编码驼峰式命名法转换
                output.put(StringUtils.toCamelCase(key), valueList);
            }
        }
        return output;
    }

    /**
     * @MethodName: getDictDataMap
     * @Description: 获取字典码key和value
     * @Author: yangmingrui
     * @Date: 2024/11/6 21:39
     * @param: keys 字典码编码
     * @return: java.util.Map<java.lang.String, java.util.Map < java.lang.String, java.lang.String>>
     */
    public static Map<String, Map<String, String>> getDictDataMap(boolean linked, String... keys){
        Map<String, Map<String, String>> output = new HashMap<>();
        for (String key : keys) {
            List<SysDictData> dictCache = DictUtils.getDictCache(key);
            if (dictCache == null) {
                output.put(key, new HashMap<>());
            } else {
                List<DicDataDto> valueList = new ArrayList<>();
                for (SysDictData sysDictData : dictCache) {
                    valueList.add(new DicDataDto(sysDictData.getDictCode(), sysDictData.getDictLabel(), sysDictData.getDictValue()));
                }
                // key：字典码编码驼峰式命名法转换
                if(linked){
                    output.put(StringUtils.toCamelCase(key),
                            valueList.stream().collect(Collectors.toMap(
                                    DicDataDto::getValue,
                                    dto -> dto.getValue() + "-" + dto.getLabel()
                            )));
                }else{
                    output.put(StringUtils.toCamelCase(key),
                            valueList.stream().collect(Collectors.toMap(DicDataDto::getValue, DicDataDto::getLabel)));
                }
            }
        }

        return output;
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

}
