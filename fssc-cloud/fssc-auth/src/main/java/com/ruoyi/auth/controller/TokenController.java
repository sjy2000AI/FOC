package com.ruoyi.auth.controller;

import cn.hutool.core.util.ObjectUtil;
import com.ruoyi.auth.cas.CasProperties;
import com.ruoyi.auth.config.properties.TokenClientProperties;
import com.ruoyi.auth.form.*;
import com.ruoyi.auth.iam.IamLoginProperties;
import com.ruoyi.auth.iam.LogoutUrlFactory;
import com.ruoyi.auth.service.IamLoginService;
import com.ruoyi.auth.service.MobileLoginService;
import com.ruoyi.auth.service.OuterSysLoginService;
import com.ruoyi.auth.service.SysLoginService;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.JwtUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.auth.AuthUtil;
import com.ruoyi.common.security.service.TokenService;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.api.model.LoginUser;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.constraints.NotEmpty;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.Map;

/**
 * token 控制
 *
 * @author zhanll
 */
@Slf4j
@RestController
public class TokenController {

    private final TokenService tokenService;

    private final SysLoginService sysLoginService;

    private final CasProperties casProperties;

    private final MobileLoginService mobileLoginService;

    private final RemoteUserService remoteUserService;

    private final IamLoginProperties iamProperties;

    private final IamLoginService iamLoginService;
    private final LogoutUrlFactory logoutUrlFactory;

    private final TokenClientProperties tokenClientProperties;

    private final OuterSysLoginService outerSysLoginService;

    @Autowired
    public TokenController(CasProperties casProperties,
                           SysLoginService sysLoginService,
                           TokenService tokenService,
                           MobileLoginService mobileLoginService,
                           RemoteUserService remoteUserService,
                           IamLoginProperties iamProperties,
                           IamLoginService iamLoginService, LogoutUrlFactory logoutUrlFactory, TokenClientProperties tokenClientProperties, OuterSysLoginService outerSysLoginService) {
        this.casProperties = casProperties;
        this.sysLoginService = sysLoginService;
        this.tokenService = tokenService;
        this.mobileLoginService = mobileLoginService;
        this.remoteUserService = remoteUserService;
        this.iamProperties = iamProperties;
        this.iamLoginService = iamLoginService;
        this.logoutUrlFactory = logoutUrlFactory;
        this.tokenClientProperties = tokenClientProperties;
        this.outerSysLoginService = outerSysLoginService;
    }

    /**
     * iam登录
     *
     * @return: com.ruoyi.common.core.web.domain.AjaxResult
     * @author: zhouming
     * @time: 2023/10/31 14:00
     */
    @GetMapping("iamLogin")
    public AjaxResult iamLogin(HttpServletRequest request, @RequestParam(value = "code", required = false) String code) {
        //没有code就跳转iam进行登陆
        if (org.apache.commons.lang3.StringUtils.isBlank(code)) {
            String msg = StringUtils.format("请求访问：{}，认证失败，无法访问系统资源", request.getRequestURI());
            AjaxResult error = AjaxResult.error(HttpStatus.UNAUTHORIZED, msg);
            String loginUrl = iamProperties.getLoginUrl() + "?client_id=" + iamProperties.getClientId()
                    + "&redirect_uri=" + iamProperties.getAppServerUrl() + iamProperties.getAppLoginUrl()
                    + "&response_type=code";

            error.put("loginUrl", URLEncoder.encode(loginUrl));
            return error;
        }
        AjaxResult ajax = AjaxResult.success();
        IamUserInfo iamUserInfo;
        try {
            //根据iam的code获取token
            String token = iamLoginService.getAccessToken(code);
            //根据iam token获取用户信息
            iamUserInfo = iamLoginService.getIamUserInfoByToken(token);
        } catch (Exception e) {
            log.error("iam登陆失败", e);
            throw new ServiceException(e.getMessage());
        }
        //根据iam返回的账号查询用户信息返回token
        LoginUser userInfo = sysLoginService.login(iamUserInfo.getAccount());
        // 生成token
        ajax.put("token", tokenService.createToken(userInfo));
        ajax.put("user", userInfo.getSysUser());
        ajax.put("roles", userInfo.getRoles());
        ajax.put("permissions", userInfo.getPermissions());
        return ajax;
    }

    /**
     * cas登录
     *
     * @return: com.ruoyi.common.core.web.domain.AjaxResult
     * @author: zhanliangliang
     * @time: 2023/10/31 14:00
     */
    @GetMapping("casLogin")
    public AjaxResult casLogin() {
        AjaxResult ajax = AjaxResult.success();
        UserDetails loginUser = (UserDetails) SecurityUtils.getCasLoginUser();
        LoginUser userInfo = sysLoginService.login(loginUser.getUsername());
        Map<String, Object> tokenMap = tokenService.createToken(userInfo);
        ajax.put("user", userInfo.getSysUser());
        ajax.put("roles", userInfo.getRoles());
        ajax.put("permissions", userInfo.getPermissions());
        ajax.put("token", tokenMap);
        return ajax;
    }

    /**
     * EPM使用的登录方法
     *
     * @param form 登录传入的表单
     * @return: com.ruoyi.common.core.domain.R<?>
     * @author: zhanliangliang
     * @time: 2023/10/8 8:47
     */
    @PostMapping("login")
    public R<?> login(@RequestBody LoginBody form) {
        // 用户登录
        LoginUser userInfo = sysLoginService.login(form.getUsername(), form.getPassword());
        // 获取登录token
        return R.ok(tokenService.createToken(userInfo));
    }

    /**
     * 集成了CAS的登出操作
     *
     * @param request http请求对象
     * @return: com.ruoyi.common.core.web.domain.AjaxResult
     * @author: zhanliangliang
     * @time: 2023/11/7 8:56
     */
    @DeleteMapping("casLogout")
    public AjaxResult casLogout(HttpServletRequest request) {
        String token = SecurityUtils.getToken(request);
        if (StringUtils.isNotEmpty(token)) {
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
            if (context != null) {
                context.setAuthentication(null);
            }
        }
        AjaxResult ajax = AjaxResult.success();
        ajax.put("logoutUrl", logoutUrlFactory.getLogoutUrl());
        return ajax;
    }

    /**
     * logout接口 cas登出后会跳转到前端，要设置允许跨域
     *
     * @param request http请求对象
     * @return: com.ruoyi.common.core.domain.R<?>
     * @author: zhanliangliang
     * @time: 2023/11/6 12:10
     */
    @DeleteMapping("logout")
    public R<?> logout(HttpServletRequest request) {
        String token = SecurityUtils.getToken(request);
        if (StringUtils.isNotEmpty(token)) {
            String username = JwtUtils.getUserName(token);
            // 删除用户缓存记录
            AuthUtil.logoutByToken(token);
            // 记录用户退出日志
            sysLoginService.logout(username);
        }
        return R.ok();
    }

    @PostMapping("refresh")
    public R<?> refresh(HttpServletRequest request) {
        LoginUser loginUser = tokenService.getLoginUser(request);
        if (StringUtils.isNotNull(loginUser)) {
            // 刷新令牌有效期
            tokenService.refreshToken(loginUser);
            return R.ok();
        }
        return R.ok();
    }

    @PostMapping("register")
    public R<?> register(@RequestBody RegisterBody registerBody) {
        // 用户注册
        sysLoginService.register(registerBody.getUsername(), registerBody.getPassword());
        return R.ok();
    }

    /**
     * 提供给外部系统的获取token的接口
     *
     * @param ssoBody 外部系统传入的SSO对象
     * @return: com.ruoyi.common.core.domain.R<?>
     * @author: zhanliangliang
     * @time: 2023/12/8 8:41
     */
    @PostMapping("createToken")
    public R<?> createToken(@RequestBody SsoBody ssoBody) {
        if (StringUtils.isEmpty(tokenClientProperties.getTokenClients().get(ssoBody.getClientId()))
                || !tokenClientProperties.getTokenClients().get(ssoBody.getClientId()).equals(ssoBody.getClientSecret())) {
            return R.fail("请传入正确的clientId和clientSecret!");
        }

        return R.ok(tokenService.createOuterToken(ssoBody.getClientId(), ssoBody.getClientSecret()));
    }

    /**
     * 构建企业微信oauth2登录的认证地址
     *
     * @param redirectUri 登录认证成功后需要跳转的地址
     * @return: R 返回企业微信的oauth2认证url
     * @author: zhanliangliang
     * @time: 2024/7/22 17:36
     */
    @ApiOperation(value = "构建企业微信oauth2登录的认证地址")
    @GetMapping("/wechat/oauth")
    @Log(title = "企业微信认证")
    public R<String> weChatLogin(@ApiParam(value = "登录认证成功后需要跳转的地址")
                                 @NotEmpty @RequestParam("redirectUri") String redirectUri) {
        //调用微信的OAuth2认证接口 构建OAUTH2接口
        return R.ok(mobileLoginService.wechatAuth(redirectUri));
    }

    /**
     * 企业微信认证成功后，前端访问后端获取token
     *
     * @param code  访问企业微信OAUTH2认证接口时，通过成员授权获取到的code
     * @param state 重定向后会带上state参数，企业可以填写a-zA-Z0-9的参数值，长度不可超过128个字节
     * @return: com.ruoyi.common.core.domain.R<?>
     * @author: zhanliangliang
     * @time: 2024/7/24 14:08
     */
    @ApiOperation(value = "企业微信认证成功后，前端访问后端获取token")
    @GetMapping("/wechat/login")
    @Log(title = "企业微信登录")
    public R<Map<String, Object>> weChatLoginRedirect(@ApiParam(value = "访问企业微信OAUTH2认证接口时，通过成员授权获取到的code")
                                                      @NotEmpty @RequestParam("code") String code,
                                                      @ApiParam(value = "重定向后会带上state参数")
                                                      @RequestParam("state") String state) {
        //1.获取企业微信access token
        String accessToken = mobileLoginService.getWxAccessToken();
        //2.根据code参数调用获取员工的信息
        String wxUserId = mobileLoginService.getUserInfo(accessToken, code);
        LoginUser loginUser = null;
        try {
            //3.根据userId获取登录账号相关信息
            loginUser = mobileLoginService.login(wxUserId);
            loginUser.setLoginFrom(SecurityConstants.LOGIN_FROM_APP);
            //企业微信号
            loginUser.setWxUserId(wxUserId);
        } catch (ServiceException e) {
            //用户不存在前端需要重新登陆，这里需要特殊处理
            if (ObjectUtil.equal(e.getCode(), HttpStatus.NOT_FOUND)) {
                return R.fail(Map.of("code", -1, "wxUserId", wxUserId), e.getMessage());
            }
            return R.fail(e.getMessage());
        }
        return R.ok(tokenService.createToken(loginUser));
    }

    /**
     * 企业微信认证成功后，前端访问后端获取token
     *
     * @param code  访问企业微信OAUTH2认证接口时，通过成员授权获取到的code
     * @param state 重定向后会带上state参数，企业可以填写a-zA-Z0-9的参数值，长度不可超过128个字节
     * @return: com.ruoyi.common.core.domain.R<?>
     * @author: zhanliangliang
     * @time: 2024/7/24 14:08
     */
    @ApiOperation(value = "企业微信认证成功后，前端访问后端获取token")
    @GetMapping("/wechat/manager/login")
    @Log(title = "支付节点企业微信登录")
    public R<Map<String, Object>> weChatManagerLoginRedirect(@ApiParam(value = "访问企业微信OAUTH2认证接口时，通过成员授权获取到的code")
                                                             @NotEmpty @RequestParam("code") String code,
                                                             @ApiParam(value = "重定向后会带上state参数")
                                                             @RequestParam("state") String state) {
        LoginUser loginUser = buildWechatLoginUser(code, SecurityConstants.LOGIN_FROM_MANAGER_APP);
        return R.ok(tokenService.createPayMangerToken(loginUser));
    }

    /**
     * 移动端IAM登陆认证 登陆时如果根据企业微信账号未查询到用户，则输入用户名密码登陆
     *
     * @param loginBody
     * @return: com.ruoyi.common.core.domain.R<java.util.Map < java.lang.String, java.lang.Object>>
     * @author: zhanliangliang
     * @time: 2025/4/8 13:04
     */
    @Log(title = "移动端IAM登陆认证", businessType = BusinessType.OTHER)
    @PostMapping("/wechat/iam/login")
    public R<Map<String, Object>> wxIamLogin(@RequestBody WxLoginBody loginBody) {
        //去IAM进行账号密码认证
        try {
            if (!mobileLoginService.iamAuth(loginBody)) {
                return R.fail("IAM用户名密码认证失败！");
            }
        } catch (IOException e) {
            return R.fail("IAM用户名密码认证失败！" + e.getMessage());
        }
        SysUser user = new SysUser();
        user.setUserName(loginBody.getUsername());
        user.setWxUserId(loginBody.getWxUserId());
        R<Integer> result = remoteUserService.updateWxIdByUserName(user, SecurityConstants.INNER);
        if (Boolean.TRUE.equals(R.isSuccess(result))) {
            //根据userId获取登录账号相关信息
            LoginUser loginUser = mobileLoginService.login(loginBody.getWxUserId());
            loginUser.setLoginFrom(SecurityConstants.LOGIN_FROM_APP);
            //企业微信号
            loginUser.setWxUserId(loginBody.getWxUserId());
            return R.ok(tokenService.createToken(loginUser));
        }
        return R.fail("移动端IAM登陆认证失败！");
    }

    @ApiOperation(value = "创建外部系统单点登录的token")
    @PostMapping("/createOuterToken")
    public R<Map<String, Object>> createOuterToken(@RequestBody OuterLoginBody loginBody) {
        String userName = outerSysLoginService.decryptTicket(loginBody.getSsoTicket());
        LoginUser userInfo = sysLoginService.login(userName);
        userInfo.setLoginFrom(loginBody.getSourceSysId());
        return R.ok(tokenService.createToken(userInfo));
    }

    /**
     * 企业微信登录获取用户信息
     *
     * @param code      认证code
     * @param loginFrom 登录来源
     */
    private LoginUser buildWechatLoginUser(String code, String loginFrom) {
        //1.获取企业微信access token
        String accessToken = mobileLoginService.getWxAccessToken();
        //2.根据code参数调用获取员工的信息
        String wxUserId = mobileLoginService.getUserInfo(accessToken, code);
        //3.根据userId获取登录账号相关信息
        LoginUser user = mobileLoginService.login(wxUserId);
        user.setLoginFrom(loginFrom);
        //企业微信号
        user.setWxUserId(wxUserId);
        return user;
    }

}
