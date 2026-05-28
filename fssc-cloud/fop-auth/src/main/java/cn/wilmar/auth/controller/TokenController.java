package cn.wilmar.auth.controller;

import cn.wilmar.auth.cas.CasProperties;
import cn.wilmar.auth.form.IamUserInfo;
import cn.wilmar.auth.form.RegisterBody;
import cn.wilmar.auth.iam.IamLoginProperties;
import cn.wilmar.auth.iam.LogoutUrlFactory;
import cn.wilmar.auth.service.IamLoginService;
import cn.wilmar.auth.service.SysLoginService;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.JwtUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.security.auth.AuthUtil;
import com.ruoyi.common.security.service.TokenService;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.model.LoginUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * token 控制
 *
 * @author zhanll
 */
@RestController
@Slf4j
public class TokenController
{
    @Autowired
    private TokenService tokenService;

    @Autowired
    private SysLoginService sysLoginService;

    @Autowired
    private CasProperties casProperties;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    private final IamLoginProperties iamProperties;

    private final IamLoginService iamLoginService;

    @Autowired
    public TokenController(CasProperties casProperties,
                           SysLoginService sysLoginService,
                           TokenService tokenService,
                           IamLoginProperties iamProperties,
                           IamLoginService iamLoginService, LogoutUrlFactory logoutUrlFactory) {
        this.casProperties = casProperties;
        this.sysLoginService = sysLoginService;
        this.tokenService = tokenService;
        this.iamProperties = iamProperties;
        this.iamLoginService = iamLoginService;
    }
    /**
     * iam登录
     *
     * @return: com.ruoyi.common.core.web.domain.AjaxResult
     * @author: lujunda
     * @time: 2025/12/31 10:00
     */
    @GetMapping("iamLogin")
    public AjaxResult iamLogin(HttpServletRequest request, @RequestParam(value = "code", required = false) String code) {
        // 没有code就跳转iam进行登陆
        if (org.apache.commons.lang3.StringUtils.isBlank(code)) {
            String msg = StringUtils.format("请求访问：{}，认证失败，无法访问系统资源", request.getRequestURI());
            AjaxResult error = AjaxResult.error(HttpStatus.UNAUTHORIZED, msg);

            try {
                // 修复点1：只对参数值（redirect_uri）做URL编码，而非整个loginUrl
                String redirectUri = iamProperties.getAppServerUrl() + iamProperties.getAppLoginUrl();
                // 对 redirect_uri 参数值单独编码（指定UTF-8编码，捕获异常）
                String encodedRedirectUri = URLEncoder.encode(redirectUri, StandardCharsets.UTF_8.toString());

                // 拼接完整的 loginUrl（仅参数值编码，整体不编码）
                String loginUrl = iamProperties.getLoginUrl()
                        + "?client_id=" + iamProperties.getClientId()
                        + "&redirect_uri=" + encodedRedirectUri  // 使用编码后的参数值
                        + "&response_type=code";

                // 修复点2：直接返回原始 loginUrl，不做整体编码
                error.put("loginUrl", loginUrl);
            } catch (UnsupportedEncodingException e) {
                // 捕获编码异常（实际UTF-8不会触发，仅满足语法要求）
                log.error("URL编码失败", e);
                // 异常时给默认值，避免接口报错
                error.put("loginUrl", iamProperties.getLoginUrl() + "?client_id=" + iamProperties.getClientId() + "&response_type=code");
            }

            return error;
        }

        // 以下登录成功逻辑保持不变
        AjaxResult ajax = AjaxResult.success();
        IamUserInfo iamUserInfo;
        try {
            String token = iamLoginService.getAccessToken(code);
            iamUserInfo = iamLoginService.getIamUserInfoByToken(token);
        } catch (Exception e) {
            log.error("iam登陆失败", e);
            throw new ServiceException(e.getMessage());
        }
        LoginUser userInfo = sysLoginService.login(iamUserInfo.getAccount());
        ajax.put("token", tokenService.createToken(userInfo));
        ajax.put("user", userInfo.getSysUser());
        ajax.put("roles", userInfo.getRoles());
        ajax.put("permissions", userInfo.getPermissions());
        stringRedisTemplate.opsForValue().set("qrcode:" + userInfo.getUserid(),"0");
        String s = stringRedisTemplate.opsForValue().get("qrcode:" + userInfo.getUserid());
        log.error("redis存储",s);
        return ajax;
    }

    /**
     * fop系统CAS单点登录

     * @param
     * @return: com.ruoyi.common.core.web.domain.AjaxResult
     * @author: zhanliangliang
     * @time: 2023/11/4 22:01
     */
    @GetMapping("casLogin")
    public AjaxResult casLogin()
    {
        UserDetails loginUser=(UserDetails) SecurityUtils.getCasLoginUser();
        AjaxResult ajax = AjaxResult.success();
        LoginUser userInfo = sysLoginService.login(loginUser.getUsername());
        Map<String, Object> tokenMap = tokenService.createToken(userInfo);
        ajax.put("user", userInfo.getSysUser());
        ajax.put("roles", userInfo.getRoles());
        ajax.put("permissions", userInfo.getPermissions());
        ajax.put("token",tokenMap);
        stringRedisTemplate.opsForValue().set("qrcode:" + userInfo.getUserid(),"0");
        String s = stringRedisTemplate.opsForValue().get("qrcode:" + userInfo.getUserid());
        log.error("redis存储",s);
        return ajax;
    }

    /**
     * 原生的登录方法

     * @param form
     * @return: com.ruoyi.common.core.domain.R<?>
     * @author: zhanliangliang
     * @time: 2023/10/8 8:47
     */
//    @PostMapping("login")
//    public R<?> login(@RequestBody LoginBody form)
//    {
//        // 用户登录
//        LoginUser userInfo = sysLoginService.login(form.getUsername(), form.getPassword());
//        return R.fail("该登录接口暂时停用，请使用其他方式登录");
//    }
    /**
     * CAS的登出接口

     * @param request
     * @return: com.ruoyi.common.core.web.domain.AjaxResult
     * @author: zhanliangliang
     * @time: 2023/11/9 9:45
     */
    @DeleteMapping("casLogout")
    public AjaxResult casLogout(HttpServletRequest request)
    {
        String token = SecurityUtils.getToken(request);
        if (StringUtils.isNotEmpty(token))
        {
            String username = JwtUtils.getUserName(token);
            // 删除用户缓存记录
            AuthUtil.logoutByToken(token);
            // 记录用户退出日志
            sysLoginService.logout(username);
            //清除session
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            SecurityContext context = SecurityContextHolder.getContext();
            SecurityContextHolder.clearContext();
            if(context != null){
                context.setAuthentication((Authentication)null);
            }
        }
        AjaxResult ajax = AjaxResult.success();
        ajax.put("logoutUrl", casProperties.getCasServerLogoutUrl());
        return ajax;
    }

    @DeleteMapping("logout")
    public R<?> logout(HttpServletRequest request)
    {
        String token = SecurityUtils.getToken(request);
        if (StringUtils.isNotEmpty(token))
        {
            String username = JwtUtils.getUserName(token);
            // 删除用户缓存记录
            AuthUtil.logoutByToken(token);
            // 记录用户退出日志
            sysLoginService.logout(username);
        }
        return R.ok();
    }

    @PostMapping("refresh")
    public R<?> refresh(HttpServletRequest request)
    {
        LoginUser loginUser = tokenService.getLoginUser(request);
        if (StringUtils.isNotNull(loginUser))
        {
            // 刷新令牌有效期
            tokenService.refreshToken(loginUser);
            return R.ok();
        }
        return R.ok();
    }

    @PostMapping("register")
    public R<?> register(@RequestBody RegisterBody registerBody)
    {
        // 用户注册
        sysLoginService.register(registerBody.getUsername(), registerBody.getPassword());
        return R.ok();
    }
}
