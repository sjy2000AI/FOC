package cn.wilmar.voucher.factory.service.impl;

import cn.hutool.json.JSONUtil;
import cn.wilmar.voucher.dto.ScriptInfo;
import cn.wilmar.voucher.factory.service.ICalculateFieldValueService;
import com.ruoyi.common.core.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 代码取值service
 */
@Slf4j
@Service
public class ScriptCalculateFieldValueServiceImpl implements ICalculateFieldValueService {
    /**
     * Spring应用上下文
     */
    private final ApplicationContext applicationContext;
    /**
     * 参数解析正则表达式
     */
    private final static String REGEX = "([a-zA-Z0-9_]+)\\.([a-zA-Z0-9_]+)\\((.*)\\)$";

    @Autowired
    public ScriptCalculateFieldValueServiceImpl(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * @see #calculate(Map, String, String)
     */
    @Override
    public Object calculate(Map<String, Object> params, String fieldId, String rule) {
        try {
            ScriptInfo scriptInfo = JSONUtil.toBean(rule, ScriptInfo.class);
            // 解析规则字符串，格式如："beanName.methodName"
            Pattern pattern = Pattern.compile(REGEX);
            Matcher matcher = pattern.matcher(scriptInfo.getCodeContent().trim());
            if (matcher.matches()) {
                String beanName = matcher.group(1);
                String methodName = matcher.group(2);
                String argsStr = matcher.group(3);

                // 解析参数和参数类型
                List<Object> arguments = new ArrayList<>();
                List<Class<?>> argTypes = new ArrayList<>();
                parseArgumentsWithTypes(argsStr, arguments, argTypes, params);

                // 根据bean名称获取Bean实例
                Object bean = applicationContext.getBean(beanName);
                // 通过反射调用指定方法（考虑参数类型）
                Method method = findMethodWithBoxing(bean.getClass(), methodName, argTypes.toArray(new Class[0]));
                if (Objects.nonNull(method)) {
                    method.setAccessible(true);
                    return ReflectionUtils.invokeMethod(method, bean, arguments.toArray());
                } else {
                    throw new ServiceException("未找到方法: " + methodName + " with args: " + argTypes);
                }
            }

        } catch (Exception e) {
            log.error("代码取值异常: {}，字段{}，规则{},上下文{}", e.getMessage(), fieldId, rule, params);
            throw new ServiceException("调用Bean方法失败: " + e.getMessage());
        }
        return null;
    }

    /*public static void main(String[] args) {
        ScriptInfo scriptInfo = new ScriptInfo();
        scriptInfo.setCodeName("测试脚本");
        scriptInfo.setCodeContent("beanName.methodName('123', aaa, bbb,ccc,ddd)");
        Pattern pattern = Pattern.compile(REGEX);
        Matcher matcher = pattern.matcher(scriptInfo.getCodeContent().trim());
        if (matcher.matches()) {
            String beanName = matcher.group(1);
            String methodName = matcher.group(2);
            String argsStr = matcher.group(3);
            Map<String, Object> params = new HashMap<>();
            params.put("aaa", 1);
            params.put("bbb", "str1");
            Map<String, Object> cc = new HashMap<>();
            cc.put("key1", "value1");
            params.put("ccc", cc);
            params.put("ddd", scriptInfo);
            List<Object> arguments = new ArrayList<>();
            List<Class<?>> argTypes = new ArrayList<>();
            parseArgumentsWithTypes(argsStr, arguments, argTypes, params);
            System.out.println("beanName: " + beanName);
        }
    }
    */
    /**
     * 解析参数及其类型
     *
     * @param argsStr   参数字符串
     * @param arguments 参数列表
     * @param argTypes  参数类型列表
     */
    private void parseArgumentsWithTypes(String argsStr, List<Object> arguments, List<Class<?>> argTypes, Map<String, Object> params) {
        if (StringUtils.isBlank(argsStr)) {
            return;
        }

        String[] args = argsStr.split(",");
        for (String arg : args) {
            String trimmedArg = arg.trim();
            if (!trimmedArg.isEmpty()) {
                // 解析参数及其类型
                ArgumentWithType argWithType = parseArgumentWithExactType(trimmedArg, params);
                arguments.add(argWithType.value);
                argTypes.add(argWithType.type);
            }
        }
    }

    /**
     * 解析参数及其类型
     *
     * @param arg 参数值
     * @return 参数及其类型
     */
    private ArgumentWithType parseArgumentWithExactType(String arg, Map<String, Object> params) {
        // 移除可能的引号
        if (arg.startsWith("\"") && arg.endsWith("\"")) {
            String value = arg.substring(1, arg.length() - 1);
            return new ArgumentWithType(value, String.class);
        }

        // 处理显式类型声明，如 "int:123", "long:12345678901"
        if (arg.contains(":")) {
            String[] parts = arg.split(":", 2);
            String type = parts[0].trim().toLowerCase();
            String value = parts[1].trim();

            switch (type) {
                case "int":
                    return new ArgumentWithType(Integer.parseInt(value), int.class);
                case "long":
                    return new ArgumentWithType(Long.parseLong(value), long.class);
                case "double":
                    return new ArgumentWithType(Double.parseDouble(value), double.class);
                case "float":
                    return new ArgumentWithType(Float.parseFloat(value), float.class);
                case "boolean":
                    return new ArgumentWithType(Boolean.parseBoolean(value), boolean.class);
                case "map":
                    Map<String, Object> map = JSONUtil.toBean(value, Map.class);
                    return new ArgumentWithType(map, Map.class);
            }
        }

        // 尝试自动解析为数字
        try {
            if (arg.contains(".")) {
                double d = Double.parseDouble(arg);
                return new ArgumentWithType(d, double.class);
            } else {
                long l = Long.parseLong(arg);
                // 根据数值范围决定返回int还是long
                if (l >= Integer.MIN_VALUE && l <= Integer.MAX_VALUE) {
                    return new ArgumentWithType((int) l, int.class);
                } else {
                    return new ArgumentWithType(l, long.class);
                }
            }
        } catch (NumberFormatException e) {
            // 解析失败，返回原字符串
            arg = arg.replace("String:", "").replace("string:", "");
            if (arg.startsWith("\"") && arg.endsWith("\"")) {
                String value = arg.substring(1, arg.length() - 1);
                return new ArgumentWithType(value, String.class);
            }
            if (params.containsKey(arg)) {
                return new ArgumentWithType(params.get(arg), params.get(arg).getClass());
            }
            return new ArgumentWithType(arg, String.class);
        }
    }

    /**
     * 根据参数类型查找匹配的方法
     *
     * @param clazz      目标类
     * @param methodName 方法名
     * @param paramTypes 参数类型
     * @return 匹配的方法，如果没有匹配的方法，则返回null
     */
    private Method findMethodWithBoxing(Class<?> clazz, String methodName, Class<?>[] paramTypes) {
        Method[] methods = clazz.getMethods();
        for (Method method : methods) {
            if (method.getName().equals(methodName) && isAssignable(paramTypes, method.getParameterTypes())) {
                return method;
            }
        }
        return null;
    }

    /**
     * 判断参数类型是否兼容
     *
     * @param srcArgs  输入参数类型列表
     * @param destArgs 方法参数类型列表
     * @return 兼容则返回true，否则返回false
     */
    private boolean isAssignable(Class<?>[] srcArgs, Class<?>[] destArgs) {
        if (srcArgs.length != destArgs.length) {
            return false;
        }

        for (int i = 0; i < srcArgs.length; i++) {
            if (!isAssignable(srcArgs[i], destArgs[i])) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断参数类型是否兼容
     *
     * @param src  输入参数类型
     * @param dest 方法参数类型
     * @return 兼容则返回true，否则返回false
     */
    private boolean isAssignable(Class<?> src, Class<?> dest) {
        if (src == null || dest == null) {
            return false;
        }

        if (src.equals(dest)) {
            return true;
        }

        // 处理基本类型和包装类型
        if (dest.isPrimitive()) {
            if (dest == int.class && src == Integer.class) return true;
            if (dest == long.class && src == Long.class) return true;
            if (dest == double.class && src == Double.class) return true;
            if (dest == float.class && src == Float.class) return true;
            if (dest == boolean.class && src == Boolean.class) return true;
            if (dest == byte.class && src == Byte.class) return true;
            if (dest == char.class && src == Character.class) return true;
            if (dest == short.class && src == Short.class) return true;
        }

        if (src.isPrimitive()) {
            if (src == int.class && dest == Integer.class) return true;
            if (src == long.class && dest == Long.class) return true;
            if (src == double.class && dest == Double.class) return true;
            if (src == float.class && dest == Float.class) return true;
            if (src == boolean.class && dest == Boolean.class) return true;
            if (src == byte.class && dest == Byte.class) return true;
            if (src == char.class && dest == Character.class) return true;
            if (src == short.class && dest == Short.class) return true;
        }

        return dest.isAssignableFrom(src);
    }

    /**
     * 辅助类用于存储参数值和类型
     */
    private record ArgumentWithType(Object value, Class<?> type) {
    }
}

