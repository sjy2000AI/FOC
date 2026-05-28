package com.ruoyi.common.log.aspect;

import com.alibaba.fastjson2.JSON;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.utils.ServletUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.annotation.ExiLog;
import com.ruoyi.common.log.enums.BusinessStatus;
import com.ruoyi.common.log.enums.InterfaceDirection;
import com.ruoyi.common.log.filter.PropertyPreExcludeFilter;
import com.ruoyi.common.log.service.AsyncLogService;
import com.ruoyi.system.api.domain.SysInterfaceLog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.NamedThreadLocal;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.*;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 接口操作日志处理
 * @date 2024/2/7 11:03
 */
@Slf4j
@Component
@Aspect
public class ExiLogAspect {

    /**
     * 排除敏感属性字段
     */
    static final String[] EXCLUDE_PROPERTIES = {"password", "oldPassword", "newPassword", "confirmPassword"};
    /**
     * 计算操作消耗时间
     */
    static final ThreadLocal<Long> TIME_THREADLOCAL = new NamedThreadLocal<>("Cost Time");
    // 静态集合存储需要过滤的类型
    private static final Set<Class<?>> FILTER_TYPES = new HashSet<>(Arrays.asList(
            MultipartFile.class,
            HttpServletRequest.class,
            HttpServletResponse.class,
            BindingResult.class
    ));
    private final AsyncLogService asyncLogService;

    @Autowired
    public ExiLogAspect(AsyncLogService asyncLogService) {
        this.asyncLogService = asyncLogService;
    }

    /**
     * 处理请求前执行
     *
     * @param joinPoint     切点
     * @param controllerLog 日志记录的对象
     * @return: void
     * @author: zhanliangliang
     * @time: 2024/2/21 15:53
     */
    @Before(value = "@annotation(controllerLog)")
    public void doBefore(JoinPoint joinPoint, ExiLog controllerLog) {
        TIME_THREADLOCAL.set(System.currentTimeMillis());
    }

    /**
     * 请求返回后执行
     *
     * @param joinPoint     切点
     * @param controllerLog 日志记录的对象
     * @param jsonResult    返回的json对象
     * @return: void
     * @author: zhanliangliang
     * @time: 2024/2/21 16:17
     */
    @AfterReturning(pointcut = "@annotation(controllerLog)", returning = "jsonResult")
    public void doAfterReturning(JoinPoint joinPoint, ExiLog controllerLog, Object jsonResult) {
        handleLog(joinPoint, controllerLog, null, jsonResult);
    }

    /**
     * 抛出异常后执行
     *
     * @param joinPoint     切点
     * @param controllerLog 日志记录的对象
     * @param e             异常对象
     * @return: void
     * @author: zhanliangliang
     * @time: 2024/2/21 16:21
     */
    @AfterThrowing(pointcut = "@annotation(controllerLog)", throwing = "e")
    public void doAfterThrowing(JoinPoint joinPoint, ExiLog controllerLog, Exception e) {
        handleLog(joinPoint, controllerLog, e, null);
    }

    /**
     * 记录请求日志
     *
     * @param joinPoint     切点
     * @param controllerLog 日志记录的对象
     * @param e             异常对象
     * @param jsonResult    返回的json对象
     * @return: void
     * @author: zhanliangliang
     * @time: 2024/2/21 16:24
     */
    protected void handleLog(final JoinPoint joinPoint, ExiLog controllerLog, final Exception e, Object jsonResult) {
        //数据库日志
        SysInterfaceLog interfaceLog = new SysInterfaceLog();
        interfaceLog.setDirection(InterfaceDirection.IN.ordinal());
        // 设置trans_id
        interfaceLog.setTransId(ServletUtils.getRequest().getHeader(MuleHeaderContants.TRANS_ID));
        //来源系统
        interfaceLog.setSourceSysId(ServletUtils.getRequest().getHeader(MuleHeaderContants.SOURCE_SYS_ID));
        //目标系统
        interfaceLog.setTargetSysId(ServletUtils.getRequest().getHeader(MuleHeaderContants.TARGET_SYS_ID));
        // 执行结果
        interfaceLog.setStatus(BusinessStatus.SUCCESS.ordinal());
        try {
            // 接口地址
            interfaceLog.setUrl(ServletUtils.getRequest().getRequestURL().toString());
            //接口http method
            interfaceLog.setRequestMethod(ServletUtils.getRequest().getMethod());
            interfaceLog.setInterfaceName("");
            // 设置消耗时间
            interfaceLog.setCostTime(System.currentTimeMillis() - TIME_THREADLOCAL.get());
            if (e != null) {
                interfaceLog.setStatus(BusinessStatus.FAIL.ordinal());
                interfaceLog.setErrorMsg(StringUtils.substring(e.getMessage(), 0, 2000));
            }
            String className = joinPoint.getTarget().getClass().getName();
            String methodName = joinPoint.getSignature().getName();
            interfaceLog.setInterfaceName(className + "." + methodName + "()");
            // 设置请求方式
            interfaceLog.setRequestMethod(ServletUtils.getRequest().getMethod());
            // 处理设置注解上的参数
            getControllerMethodDescription(joinPoint, controllerLog, interfaceLog, jsonResult);
            interfaceLog.setCreateTime(new Date());
            interfaceLog.setCostTime(System.currentTimeMillis() - TIME_THREADLOCAL.get());
            // 保存数据库
            asyncLogService.saveExiLog(interfaceLog);
        } catch (Exception ex) {
            log.error("记录接口日志报错，", ex);
        } finally {
            TIME_THREADLOCAL.remove();
        }
    }

    public void getControllerMethodDescription(JoinPoint joinPoint, ExiLog log, SysInterfaceLog interfaceLog, Object jsonResult) throws Exception {
        interfaceLog.setInterfaceDesc(log.title());
        interfaceLog.setInterfaceType(log.type().getCode());
        interfaceLog.setResponseResult(JSON.toJSONString(jsonResult));
        setRequestValue(joinPoint, interfaceLog, log.excludeParamNames());
    }

    private void setRequestValue(JoinPoint joinPoint, SysInterfaceLog interfaceLog, String[] excludeParamNames) throws Exception {
        String requestMethod = interfaceLog.getRequestMethod();
        if (HttpMethod.PUT.name().equals(requestMethod) || HttpMethod.POST.name().equals(requestMethod)) {
            // POST/PUT 请求：优先从方法参数中获取 RequestBody
            String params = argsArrayToString(joinPoint.getArgs(), excludeParamNames);
            interfaceLog.setRequestBody(params);
        } else {
            // GET/DELETE 等请求：从 URL 参数中获取
            Map<?, ?> paramsMap = ServletUtils.getParamMap(ServletUtils.getRequest());
            interfaceLog.setRequestBody(JSON.toJSONString(paramsMap, excludePropertyPreFilter(excludeParamNames)));
        }
    }

    /**
     * 参数拼装
     */
    private String argsArrayToString(Object[] paramsArray, String[] excludeParamNames) {
        Map<String, String> map = new HashMap<>();
        if (paramsArray != null && paramsArray.length > 0) {
            int index = 0;
            for (Object o : paramsArray) {
                if (StringUtils.isNotNull(o) && !isFilterObject(o)) {
                    index++;
                    try {
                        String jsonObj = JSON.toJSONString(o, excludePropertyPreFilter(excludeParamNames));
                        if (paramsArray.length == 1) {
                            return jsonObj;
                        }
                        map.put(index + "", jsonObj);
                    } catch (Exception e) {
                    }
                }
            }
        }
        return JSON.toJSONString(map);
    }

    /**
     * 忽略敏感属性
     */
    public PropertyPreExcludeFilter excludePropertyPreFilter(String[] excludeParamNames) {
        return new PropertyPreExcludeFilter().addExcludes(ArrayUtils.addAll(EXCLUDE_PROPERTIES, excludeParamNames));
    }

    /**
     * 判断是否需要过滤的对象。
     *
     * @param o 对象信息。
     * @return 如果是需要过滤的对象，则返回true；否则返回false。
     */
    @SuppressWarnings("rawtypes")
    public boolean isFilterObject(final Object o) {
        if (o == null) {
            return false;
        }

        Class<?> clazz = o.getClass();

        // 处理数组类型（包括多维数组）
        if (clazz.isArray()) {
            Class<?> componentType = clazz.getComponentType();
            while (componentType.isArray()) {
                componentType = componentType.getComponentType();
            }
            return MultipartFile.class.isAssignableFrom(componentType);
        }

        // 处理集合类型
        if (Collection.class.isAssignableFrom(clazz)) {
            Collection collection = (Collection) o;
            for (Object value : collection) {
                if (value instanceof MultipartFile) {
                    return true;
                }
            }
            return false;
        }

        // 处理Map类型
        if (Map.class.isAssignableFrom(clazz)) {
            Map map = (Map) o;
            for (Object entryObj : map.entrySet()) {
                if (!(entryObj instanceof Map.Entry entry)) {
                    continue; // 跳过非Map.Entry的异常情况
                }
                if (entry.getValue() instanceof MultipartFile) {
                    return true;
                }
            }
            return false;
        }

        // 检查是否为预定义的过滤类型
        return FILTER_TYPES.contains(o.getClass());
    }

}
