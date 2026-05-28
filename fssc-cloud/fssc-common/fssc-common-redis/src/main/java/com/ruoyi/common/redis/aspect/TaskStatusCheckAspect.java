package com.ruoyi.common.redis.aspect;

import cn.hutool.core.collection.CollUtil;
import com.ruoyi.common.core.annotation.TaskStatusCheck;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.redis.service.RedisService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.LocalVariableTableParameterNameDiscoverer;
import org.springframework.core.annotation.Order;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Set;

/**
 * 任务状态检查切面
 * 拦截标记了@TaskStatusCheck注解的方法，执行前置检查逻辑
 */
@Aspect
@Component
@Order(100) // 控制切面执行顺序
public class TaskStatusCheckAspect {
    /**
     * logger
     */
    private static final Logger logger = LoggerFactory.getLogger(TaskStatusCheckAspect.class);
    /**
     * Redis服务
     */
    private final RedisService redisService;
    private final ExpressionParser parser = new SpelExpressionParser();
    private final LocalVariableTableParameterNameDiscoverer discoverer = new LocalVariableTableParameterNameDiscoverer();


    @Autowired
    public TaskStatusCheckAspect(RedisService redisService) {
        this.redisService = redisService;
    }

    /**
     * 环绕通知处理@TaskStatusCheck注解
     *
     * @param joinPoint 连接点
     * @return 方法执行结果
     * @throws Throwable 异常
     */
    @Around("@annotation(taskStatusCheck)")
    public Object handleTaskStatusCheck(ProceedingJoinPoint joinPoint, TaskStatusCheck taskStatusCheck) throws Throwable {
        // 执行任务状态检查逻辑
        checkTaskStatus(joinPoint, taskStatusCheck);
        // 继续执行原方法
        return joinPoint.proceed();
    }

    /**
     * 检查任务状态的具体实现
     *
     * @param joinPoint 连接点
     */
    private void checkTaskStatus(ProceedingJoinPoint joinPoint, TaskStatusCheck taskStatusCheck) {
        Object[] args = joinPoint.getArgs();
        if (args.length == 0) {
            throw new ServiceException("参数错误，请检查参数");
        }
        // 解析注解中的表达式
        String businessId = parseExpression(taskStatusCheck.businessId(), joinPoint);
        String taskNodeId = parseExpression(taskStatusCheck.taskNodeId(), joinPoint);

        if (businessId != null && taskNodeId != null) {
            Set<String> taskNodeIds = redisService.getCacheSet(businessId);
            if (CollUtil.isNotEmpty(taskNodeIds) && taskNodeIds.contains(taskNodeId)) {
                throw new ServiceException("当前任务已完成，不允许进行修改操作！");
            }
        }
    }

    private String parseExpression(String expression, ProceedingJoinPoint joinPoint) {
        if (expression == null || expression.isEmpty()) {
            return null;
        }

        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            String[] paramNames = discoverer.getParameterNames(method);
            Object[] args = joinPoint.getArgs();

            EvaluationContext context = new StandardEvaluationContext();
            if (paramNames != null) {
                for (int i = 0; i < paramNames.length; i++) {
                    context.setVariable(paramNames[i], args[i]);
                }
            }

            Expression exp = parser.parseExpression(expression);
            return exp.getValue(context, String.class);
        } catch (Exception e) {
            logger.warn("解析表达式失败: {}", expression, e);
            return null;
        }
    }
}
