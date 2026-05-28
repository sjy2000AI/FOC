package cn.wilmar.diff.util;

import cn.wilmar.diff.domain.dto.DicDataDto;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.security.utils.DictUtils;
import com.ruoyi.system.api.domain.SysDictData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
}
