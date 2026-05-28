package com.ruoyi.common.security.handler;

import com.ruoyi.common.security.annotation.FormPermissionCheck;
import org.aspectj.lang.ProceedingJoinPoint;

/**
 * 「我的草稿」等场景下，按业务单号校验当前登录人是否为单据申请人的扩展点。
 *
 * @author ymr
 * @date 2026/04/02
 */
public interface FormMyDraftApplicantChecker {

    /**
     * 是否由当前实现处理该次调用
     *
     * @param joinPoint            连接点
     * @param formPermissionCheck 注解配置
     * @return true 表示由本实现执行 assertApplicant
     */
    boolean supports(ProceedingJoinPoint joinPoint, FormPermissionCheck formPermissionCheck);

    /**
     * 校验当前登录用户是否为该 businessId 对应单据的申请人（或业务约定的拥有者）
     *
     * @param businessId 业务单号
     */
    void assertApplicant(String businessId);
}
