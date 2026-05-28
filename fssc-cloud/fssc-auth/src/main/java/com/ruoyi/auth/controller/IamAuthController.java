package com.ruoyi.auth.controller;

import cn.hutool.core.util.ObjectUtil;
import com.ruoyi.auth.form.WxLoginBody;
import com.ruoyi.auth.service.MobileLoginService;
import com.ruoyi.auth.service.SysLoginService;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.JwtUtils;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.auth.AuthUtil;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.api.model.LoginUser;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: IAM认证controller
 * @date 2025/4/2 14:51
 */
@RestController
@Api(tags = "IAM认证controller")
@RequestMapping("/iam")
public class IamAuthController {

    private final MobileLoginService mobileLoginService;

    private final RemoteUserService remoteUserService;

    private final SysLoginService sysLoginService;

    @Autowired
    public IamAuthController(MobileLoginService mobileLoginService, RemoteUserService remoteUserService, SysLoginService sysLoginService) {
        this.mobileLoginService = mobileLoginService;
        this.remoteUserService = remoteUserService;
        this.sysLoginService = sysLoginService;
    }

    @PostMapping("/reLogin")
    @Log(title = "移动端重新绑定账号", businessType = BusinessType.UPDATE)
    public R<Void> reLogin(HttpServletRequest request, @RequestBody WxLoginBody loginBody) {
        //去IAM进行账号密码认证
        try {
            if (!mobileLoginService.iamAuth(loginBody)) {
                return R.fail("IAM用户名密码认证失败！");
            }
        } catch (IOException e) {
            return R.fail("IAM用户名密码认证失败！" + e.getMessage());
        }

        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (ObjectUtil.isEmpty(loginUser) || ObjectUtil.isEmpty(loginUser.getWxUserId())) {
            return R.fail("未获取到企业微信账号！");
        }

        String currentUserName = loginUser.getUsername();
        SysUser currentUser = new SysUser();
        currentUser.setUserName(currentUserName);
        //先解绑当前用户的企业微信账号
        R<Integer> unbindResult = remoteUserService.updateWxIdByUserName(currentUser, SecurityConstants.INNER);
        if (Boolean.TRUE.equals(R.isSuccess(unbindResult))) {
            String wxUserId = loginUser.getWxUserId();
            SysUser sysUser = new SysUser();
            sysUser.setUserName(loginBody.getUsername());
            sysUser.setWxUserId(wxUserId);
            //认证通过后重新绑定企业微信账号和域账号的关联关系
            R<Integer> result = remoteUserService.updateWxIdByUserName(sysUser, SecurityConstants.INNER);
            if (Boolean.TRUE.equals(R.isSuccess(result))) {
                String token = SecurityUtils.getToken(request);
                // 删除用户缓存记录
                AuthUtil.logoutByToken(token);
                // 记录用户退出日志
                sysLoginService.logout(JwtUtils.getUserName(token));
                return R.ok();
            }
        }
        return R.fail("根据域账号更新企业微信账号失败！");
    }

}
