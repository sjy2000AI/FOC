package com.ruoyi.auth.controller;

import com.ruoyi.auth.form.Code2SessionBody;
import com.ruoyi.auth.service.MobileLoginService;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.security.annotation.InnerAuth;
import com.ruoyi.common.security.service.TokenService;
import com.ruoyi.system.api.model.LoginUser;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 针对企业微信的认证登录
 * @date 2024/8/9 16:24
 */
@RestController
@RequestMapping("/wx")
public class WxTokenController {

    private final MobileLoginService mobileLoginService;

    private final TokenService tokenService;

    @Autowired
    public WxTokenController(MobileLoginService mobileLoginService, TokenService tokenService) {
        this.mobileLoginService = mobileLoginService;
        this.tokenService = tokenService;
    }

    /**
     * 企业微信小程序登录认证
     *
     * @param code 小程序传入的用户登录凭证（有效期五分钟）
     * @return: com.ruoyi.common.core.domain.R<java.util.Map < java.lang.String, java.lang.Object>>
     * @author: zhanliangliang
     * @time: 2024/8/12 13:02
     */
    @ApiOperation(value = "企业微信小程序登录")
    @GetMapping("/login")
    public R<Map<String, Object>> login(@RequestParam("code") String code) {
        //1.获取企业微信access token
        String accessToken = mobileLoginService.getWxAccessToken();
        //2.临时登录凭证校验接口是一个服务端HTTPS 接口，开发者服务器使用临时登录凭证code获取 session_key、用户userid以及用户所在企业的corpid等信息。
        Code2SessionBody responseBody = mobileLoginService.code2Session(code, accessToken);
        //3.根据userId获取登录账号相关信息
        LoginUser user = null;
        try {
            user = mobileLoginService.login(responseBody.getUserId());
        } catch (ServiceException e) {
            //用户不存在前端需要重新登陆，这里需要特殊处理
            if (e.getCode() == HttpStatus.NOT_FOUND) {
                return R.fail(Map.of("code", -1), e.getMessage());
            }
            return R.fail(e.getMessage());
        }
        user.setLoginFrom(SecurityConstants.LOGIN_FROM_APP);
        //创建token并返回
        return R.ok(tokenService.createMiniAppToken(user, responseBody.getSessionKey()));
    }

    /**
     * 获取企业微信AccessToken
     *
     * @return: com.ruoyi.common.core.domain.R<String>
     * @author: zhouming
     * @time: 2024年9月29日 17:08
     */
    @ApiOperation(value = "获取企业微信access token")
    @GetMapping("/accessToken")
    @InnerAuth
    public R<String> getAccessToken() {
        return R.ok(mobileLoginService.getWxAccessToken());
    }

}
