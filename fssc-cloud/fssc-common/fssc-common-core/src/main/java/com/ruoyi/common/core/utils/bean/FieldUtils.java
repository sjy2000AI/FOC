package com.ruoyi.common.core.utils.bean;

import com.baomidou.mybatisplus.core.toolkit.LambdaUtils;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import org.apache.ibatis.reflection.property.PropertyNamer;

import java.beans.Introspector;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: java bean的属性工具类
 * @date 2023/12/13 17:14
 */
public class FieldUtils {

    public static <T, R> String getFieldName(SFunction<T, R> func){
        // 1.获取lambda表达式实现的方法名称
        // 2.去掉前缀的get, is
        // 3.首字母小写
        return Introspector.decapitalize(
                PropertyNamer.methodToProperty(
                        LambdaUtils.extract(func).getImplMethodName()
                )
        );
    }

}
