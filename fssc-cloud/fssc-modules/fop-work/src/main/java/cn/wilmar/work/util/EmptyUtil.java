package cn.wilmar.work.util;

import com.ruoyi.common.core.utils.StringUtils;

import java.util.List;

/**
 * @author kongjie
 * @version 1.0
 * @description:
 * @date 2024/1/18 9:48
 */
public class EmptyUtil {
    /**
     * 传入参数判断是否为null，且String判断是否为空串
     * @author kongjie
     */
    public static boolean isNotEmpty(Object item){
        // 如果为null，直接返回false
        if (item == null){
            return false;
        }
        // 字符串类型
        if (item instanceof String){
            String str = (String) item;
            return StringUtils.isNotEmpty(str);
        }
        //如果是List，size必须大于0
        else if(item instanceof List<?>){
            return item != null && ((List<?>) item).size() > 0;
        }
        else{
            return !(item == null);
        }
    }

    public static boolean isEmpty(Object item){
        return !isNotEmpty(item);
    }
}
