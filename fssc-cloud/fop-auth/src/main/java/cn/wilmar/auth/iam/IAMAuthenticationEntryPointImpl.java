package cn.wilmar.auth.iam;

import com.alibaba.fastjson2.JSON;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.utils.ServletUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.Serializable;
import java.net.URLEncoder;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: IAM认证入口
 * @date 2023/10/20 10:37
 */
@Component
public class IAMAuthenticationEntryPointImpl implements AuthenticationEntryPoint, Serializable {

    private final IamLoginProperties iamProperties;

    @Autowired
    public IAMAuthenticationEntryPointImpl(IamLoginProperties iamProperties) {
        this.iamProperties = iamProperties;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
        StringBuffer requestURL = request.getRequestURL();
        System.out.println("requestURL => " + requestURL);
        int code = HttpStatus.UNAUTHORIZED;
        String msg = StringUtils.format("请求访问：{}，认证失败，无法访问系统资源", request.getRequestURI());
        AjaxResult error = AjaxResult.error(code, msg);
        String loginUrl = iamProperties.getLoginUrl() + "?client_id=" + iamProperties.getClientId() + "&redirect_uri=" + iamProperties.getAppServerUrl() + iamProperties.getAppLoginUrl() + "&response_type=code";
        error.put("loginUrl", URLEncoder.encode(loginUrl));
        System.out.println("loginUrl=>" + loginUrl);
        ServletUtils.renderString(response, JSON.toJSONString(error));
    }

}
