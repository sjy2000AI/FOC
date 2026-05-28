package cn.wilmar.reimb.controller;

import cn.hutool.core.codec.Base64;
import cn.wilmar.reimb.service.IMaycurService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.security.utils.SecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 单点登录controller
 * @date 2024/8/28 14:16
 */
@Api(tags = "所有外部系统单点登录的controller")
@RestController
@RequestMapping("/sso")
public class SsoController {

    private final IMaycurService maycurService;

    @Autowired
    public SsoController(IMaycurService maycurService) {
        this.maycurService = maycurService;
    }

    @ApiOperation(value = "单点登录到益报销(每刻)")
    @GetMapping("/maycur/login")
    public void maycurLogin(HttpServletResponse response) throws IOException {
        response.sendRedirect(maycurService.getMaycurUrl(SecurityUtils.getUsername()));
    }

    @ApiOperation(value = "获取益报销(每刻)单点登录的URL")
    @GetMapping("/maycur/url")
    public R<String> maycurUrl() {
        //获取益报销单点登录的地址后，进行base64加密，再返回给前端
        String encodeUrl = Base64.encode(maycurService.getMaycurUrl(SecurityUtils.getUsername()));
        return R.ok(encodeUrl);
    }

}
