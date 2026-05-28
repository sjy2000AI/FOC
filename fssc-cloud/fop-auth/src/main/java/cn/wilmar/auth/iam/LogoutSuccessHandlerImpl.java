package cn.wilmar.auth.iam;

import com.alibaba.fastjson2.JSON;
import com.ruoyi.common.core.utils.ServletUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.security.service.TokenService;
import com.ruoyi.system.api.model.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 自定义退出处理类 返回成功
 *
 * @author ruoyi
 */
@Configuration
public class LogoutSuccessHandlerImpl implements LogoutSuccessHandler {
    private final TokenService tokenService;

    private final LogoutUrlFactory logoutUrlFactory;

    @Autowired
    public LogoutSuccessHandlerImpl(TokenService tokenService, LogoutUrlFactory logoutUrlFactory) {
        this.tokenService = tokenService;
        this.logoutUrlFactory = logoutUrlFactory;
    }

    /**
     * 退出处理
     *
     * @return
     */
    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        LoginUser loginUser = tokenService.getLoginUser(request);
        if (StringUtils.isNotNull(loginUser)) {
            // 删除用户缓存记录
            tokenService.delLoginUser(loginUser.getToken());
            SecurityContext context = SecurityContextHolder.getContext();
            SecurityContextHolder.clearContext();
            if (context != null) {
                context.setAuthentication(null);
            }
        }

        AjaxResult result = AjaxResult.success("退出成功");
        result.put("logoutUrl", logoutUrlFactory.getLogoutUrl());
        ServletUtils.renderString(response, JSON.toJSONString(result));
    }

}
