package com.ruoyi.common.security.aspect;

import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.ServletUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.security.annotation.FormPermissionCheck;
import com.ruoyi.common.security.handler.FormMyDraftApplicantChecker;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.util.UriComponentsBuilder;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.List;

/**
 * 处理 {@link FormPermissionCheck}：当 from 为约定值时，委托业务模块校验申请人。
 *
 * @author ymr
 * @date 2026/04/02
 */
@Aspect
@Component
@Order(1)
public class FormPermissionCheckAspect {

    private static final Logger log = LoggerFactory.getLogger(FormPermissionCheckAspect.class);

    private final List<FormMyDraftApplicantChecker> checkers;

    public FormPermissionCheckAspect(List<FormMyDraftApplicantChecker> checkers) {
        this.checkers = checkers;
    }

    @Around("@annotation(formPermissionCheck)")
    public Object around(ProceedingJoinPoint joinPoint, FormPermissionCheck formPermissionCheck) throws Throwable {
        HttpServletRequest request = ServletUtils.getRequest();
        if (request == null) {
            return joinPoint.proceed();
        }

        String fromActual = resolveFrom(request, formPermissionCheck.fromParam());
        if (!formPermissionCheck.fromValue().equals(fromActual)) {
            return joinPoint.proceed();
        }

        String businessId = resolveBusinessId(joinPoint, formPermissionCheck.businessIdParam());
        if (StringUtils.isEmpty(businessId)) {
            return joinPoint.proceed();
        }

        FormMyDraftApplicantChecker matched = null;
        for (FormMyDraftApplicantChecker checker : checkers) {
            if (checker.supports(joinPoint, formPermissionCheck)) {
                matched = checker;
                break;
            }
        }
        if (matched == null) {
            log.warn("FormPermissionCheck active but no FormMyDraftApplicantChecker supports this method: {}",
                    joinPoint.getSignature().toShortString());
            throw new ServiceException("数据权限校验未配置，拒绝访问");
        }
        matched.assertApplicant(businessId);
        return joinPoint.proceed();
    }

    private static String resolveFrom(HttpServletRequest request, String fromParam) {
        String from = request.getParameter(fromParam);
        if (StringUtils.isNotEmpty(from)) {
            return from;
        }
        String referer = request.getHeader("Referer");
        if (StringUtils.isEmpty(referer)) {
            return null;
        }
        try {
            String v = UriComponentsBuilder.fromUriString(referer).build().getQueryParams().getFirst(fromParam);
            return v;
        } catch (Exception e) {
            log.debug("parse referer for {} failed: {}", fromParam, referer, e);
            return null;
        }
    }

    private static String resolveBusinessId(ProceedingJoinPoint joinPoint, String paramName) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Parameter[] parameters = method.getParameters();
        Object[] args = joinPoint.getArgs();
        for (int i = 0; i < parameters.length && i < args.length; i++) {
            PathVariable pv = parameters[i].getAnnotation(PathVariable.class);
            if (pv != null) {
                String name;
                if (StringUtils.isNotEmpty(pv.value())) {
                    name = pv.value();
                } else if (StringUtils.isNotEmpty(pv.name())) {
                    name = pv.name();
                } else {
                    name = parameters[i].getName();
                }
                if (paramName.equals(name) && args[i] != null) {
                    return String.valueOf(args[i]);
                }
            }
            RequestParam rq = parameters[i].getAnnotation(RequestParam.class);
            if (rq != null) {
                String name;
                if (StringUtils.isNotEmpty(rq.value())) {
                    name = rq.value();
                } else if (StringUtils.isNotEmpty(rq.name())) {
                    name = rq.name();
                } else {
                    name = parameters[i].getName();
                }
                if (paramName.equals(name) && args[i] != null) {
                    return String.valueOf(args[i]);
                }
            }
        }
        return null;
    }
}
