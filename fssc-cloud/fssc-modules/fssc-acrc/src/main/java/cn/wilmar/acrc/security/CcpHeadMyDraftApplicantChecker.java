package cn.wilmar.acrc.security;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.service.ICommCcpHeadService;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.security.annotation.FormPermissionCheck;
import com.ruoyi.common.security.handler.FormMyDraftApplicantChecker;
import com.ruoyi.common.security.utils.SecurityUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.springframework.stereotype.Component;

/**
 * ACRC 模块内：凡使用 {@link FormPermissionCheck} 且切面判定需校验时，统一按 CCP 流程抬头（{@code comm_ccp_head}）校验申请人。
 * <p>
 * 若后续存在多种校验策略，可再增加其他 {@link FormMyDraftApplicantChecker} 实现，并在 {@link #supports} 中收窄匹配范围。
 * </p>
 *
 * @author ymr
 * @date 2026/04/02
 */
@Component
public class CcpHeadMyDraftApplicantChecker implements FormMyDraftApplicantChecker {

    private final ICommCcpHeadService commCcpHeadService;

    public CcpHeadMyDraftApplicantChecker(ICommCcpHeadService commCcpHeadService) {
        this.commCcpHeadService = commCcpHeadService;
    }

    @Override
    public boolean supports(ProceedingJoinPoint joinPoint, FormPermissionCheck formPermissionCheck) {
        return true;
    }

    @Override
    public void assertApplicant(String businessId) {
        CommCcpHead head = commCcpHeadService.searchHeadByBusinessId(businessId);
        if (head == null) {
            throw new ServiceException("无权限访问该单据");
        }
        String owner = StringUtils.isNotEmpty(head.getApplicant()) ? head.getApplicant() : head.getCreateBy();
        String username = SecurityUtils.getUsername();
        if (StringUtils.isEmpty(username) || StringUtils.isEmpty(owner) || !username.equals(owner)) {
            throw new ServiceException("无权限访问该单据");
        }
    }
}
