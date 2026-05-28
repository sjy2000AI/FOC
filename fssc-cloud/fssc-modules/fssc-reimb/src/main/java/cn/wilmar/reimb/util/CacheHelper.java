package cn.wilmar.reimb.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.wilmar.reimb.domain.vo.MasterData;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.DictUtils;
import com.ruoyi.system.api.domain.SysDictData;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 缓存工具类
 *
 * @author zhouming
 * @date 2024年4月17日 08:54
 */
public class CacheHelper {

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
