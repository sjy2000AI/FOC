package cn.wilmar.acrc.security;

import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.controller.AcrcRuleController;
import cn.wilmar.acrc.service.IAcrcFormRuleService;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.security.annotation.FormPermissionCheck;
import com.ruoyi.common.security.handler.FormMyDraftApplicantChecker;
import com.ruoyi.common.security.utils.SecurityUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

/**
 * 客户结算规则配置：我的草稿场景下校验当前用户是否为单据申请人。
 *
 * @author ymr
 * @date 2026/04/02
 */
@Component
public class AcrcRuleFormMyDraftApplicantChecker implements FormMyDraftApplicantChecker {

    private final IAcrcFormRuleService ruleService;

    public AcrcRuleFormMyDraftApplicantChecker(IAcrcFormRuleService ruleService) {
        this.ruleService = ruleService;
    }

    @Override
    public boolean supports(ProceedingJoinPoint joinPoint, FormPermissionCheck formPermissionCheck) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        return AcrcRuleController.class.equals(signature.getDeclaringType());
    }

    @Override
    public void assertApplicant(String businessId) {
        AcrcRuleForm form = ruleService.queryRuleFormById(businessId);
        if (form == null || StringUtils.isEmpty(form.getCustomer())) {
            throw new ServiceException("无权限访问该单据");
        }
        String owner = StringUtils.isNotEmpty(form.getApplicant()) ? form.getApplicant() : form.getCreateBy();
        String username = SecurityUtils.getUsername();
        if (StringUtils.isEmpty(username) || StringUtils.isEmpty(owner) || !username.equals(owner)) {
            throw new ServiceException("无权限访问该单据");
        }
    }
}
